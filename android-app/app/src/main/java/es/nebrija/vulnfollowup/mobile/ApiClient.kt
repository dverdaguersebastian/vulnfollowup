package es.nebrija.vulnfollowup.mobile

import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.Base64
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

data class AuthSession(
    val baseUrl: String,
    val username: String,
    val role: String,
    val authHeader: String
)

data class VulnItem(
    val id: Long,
    val cveId: String,
    val title: String,
    val status: String,
    val severity: String,
    val baseScore: Double?
)

data class ProviderItem(
    val id: Long,
    val name: String,
    val serviceProvided: String,
    val criticality: String,
    val contractReviewDate: String,
    val doraStatus: String
)

object ApiClient {

    fun normalizeBaseUrl(raw: String): String = raw.trim().trimEnd('/')

    fun inferRole(username: String, explicitRole: String? = null): String {
        val upper = explicitRole?.uppercase().orEmpty()
        if (upper in setOf("ADMIN", "ANALYST", "VIEWER")) return upper
        val u = username.lowercase()
        return when {
            u.contains("admin") || u == "adm" -> "ADMIN"
            u.contains("analyst") || u == "ana" -> "ANALYST"
            else -> "VIEWER"
        }
    }

    fun basicHeader(username: String, password: String): String {
        val token = Base64.getEncoder()
            .encodeToString("$username:$password".toByteArray(StandardCharsets.UTF_8))
        return "Basic $token"
    }

    fun login(rawBaseUrl: String, username: String, password: String, hintRole: String? = null): AuthSession {
        val baseUrl = normalizeBaseUrl(rawBaseUrl)
        require(baseUrl.isNotBlank() && username.isNotBlank() && password.isNotBlank()) {
            "Completa la URL del backend HTTPS, usuario y contraseña."
        }

        val payload = JSONObject()
            .put("username", username.trim())
            .put("password", password)
            .toString()

        val (code, body) = executeRequest("$baseUrl/api/auth/login", "POST", null, payload)
        if (code in 200..299) {
            val json = JSONObject(body.ifBlank { "{}" })
            val jwt = json.optString("token").ifBlank { json.optString("accessToken") }
            val role = inferRole(username, json.optString("role").ifBlank { hintRole })
            val header = if (jwt.isNotBlank()) "Bearer $jwt" else basicHeader(username.trim(), password)
            return AuthSession(baseUrl, json.optString("username", username.trim()), role, header)
        }
        if (code == 401 || code == 403) {
            throw IllegalStateException("Credenciales rechazadas por el servidor (HTTP $code).")
        }

        // shortcut: HTTP Basic fallback against /api/providers until #10 exposes POST /api/auth/login
        if (code == 404 || code == 405) {
            val basic = basicHeader(username.trim(), password)
            val (probeCode, _) = executeRequest("$baseUrl/api/providers", "GET", basic, null)
            if (probeCode in 200..299) {
                return AuthSession(baseUrl, username.trim(), hintRole ?: inferRole(username), basic)
            }
            if (probeCode == 401 || probeCode == 403) {
                throw IllegalStateException("Usuario o contraseña incorrectos (HTTP $probeCode).")
            }
        }
        throw IllegalStateException("No se pudo iniciar sesión (HTTP $code).")
    }

    fun fetchVulnerabilities(session: AuthSession): List<VulnItem> {
        val (code, body) = executeRequest("${session.baseUrl}/api/vulnerabilities", "GET", session.authHeader, null)
        if (code == 404) {
            throw IllegalStateException("GET /api/vulnerabilities aún pendiente en backend (tarea #10).")
        }
        if (code !in 200..299) {
            throw IllegalStateException("Error al obtener vulnerabilidades (HTTP $code).")
        }
        return parseVulnerabilitiesJson(body)
    }

    fun fetchProviders(session: AuthSession): List<ProviderItem> {
        val (code, body) = executeRequest("${session.baseUrl}/api/providers", "GET", session.authHeader, null)
        if (code !in 200..299) {
            throw IllegalStateException("Error al obtener proveedores TIC (HTTP $code).")
        }
        return parseProvidersJson(body)
    }

    fun parseVulnerabilitiesJson(raw: String): List<VulnItem> {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return emptyList()
        val array = if (trimmed.startsWith("[")) {
            JSONArray(trimmed)
        } else {
            JSONObject(trimmed).optJSONArray("content") ?: JSONArray()
        }
        val items = mutableListOf<VulnItem>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val score = if (obj.has("baseScore") && !obj.isNull("baseScore")) obj.getDouble("baseScore") else null
            items.add(
                VulnItem(
                    id = obj.optLong("id", (i + 1).toLong()),
                    cveId = obj.optString("cveId", obj.optString("cve_id", "SIN-ID")),
                    title = obj.optString("title", ""),
                    status = obj.optString("status", "ABIERTA"),
                    severity = obj.optString("severity", "MEDIA"),
                    baseScore = score
                )
            )
        }
        return items
    }

    fun parseProvidersJson(raw: String): List<ProviderItem> {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return emptyList()
        val array = JSONArray(trimmed)
        val items = mutableListOf<ProviderItem>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            items.add(
                ProviderItem(
                    id = obj.optLong("id", (i + 1).toLong()),
                    name = obj.optString("name", ""),
                    serviceProvided = obj.optString("serviceProvided", ""),
                    criticality = obj.optString("criticality", "MEDIA"),
                    contractReviewDate = obj.optString("contractReviewDate", ""),
                    doraStatus = obj.optString("doraStatus", "CONFORME")
                )
            )
        }
        return items
    }

    private fun executeRequest(
        endpoint: String,
        method: String,
        authHeader: String?,
        jsonBody: String?
    ): Pair<Int, String> {
        val url = URL(endpoint)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/json")
            if (authHeader != null) setRequestProperty("Authorization", authHeader)
        }
        // shortcut: trust local emulator self-signed SSL cert in debug builds only, use CA-pinned cert in production
        if (BuildConfig.DEBUG && conn is HttpsURLConnection && (url.host == "10.0.2.2" || url.host == "localhost")) {
            configureLocalDevTls(conn)
        }
        try {
            if (jsonBody != null) {
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                OutputStreamWriter(conn.outputStream, StandardCharsets.UTF_8).use { it.write(jsonBody) }
            }
            val status = conn.responseCode
            val stream = if (status in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader(StandardCharsets.UTF_8)?.use { it.readText() }.orEmpty()
            return status to text
        } catch (ex: Exception) {
            throw IllegalStateException("Fallo de red contra $endpoint: ${ex.message}", ex)
        } finally {
            conn.disconnect()
        }
    }

    private fun configureLocalDevTls(conn: HttpsURLConnection) {
        val trustAll = arrayOf<TrustManager>(object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) = Unit
            override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) = Unit
            override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
        })
        val ctx = SSLContext.getInstance("TLS").apply { init(null, trustAll, SecureRandom()) }
        conn.sslSocketFactory = ctx.socketFactory
        conn.hostnameVerifier = javax.net.ssl.HostnameVerifier { host, _ ->
            host == "10.0.2.2" || host == "localhost"
        }
    }
}
