package es.nebrija.vulnfollowup.mobile

import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import java.security.cert.X509Certificate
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
    val baseScore: Double?,
    val affectedAssets: List<String> = emptyList()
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

    fun extractServerError(body: String, fallback: String): String {
        val trimmed = body.trim()
        if (trimmed.startsWith("{")) {
            runCatching {
                val json = JSONObject(trimmed)
                val msg = json.optString("message").ifBlank { json.optString("error") }
                if (msg.isNotBlank()) return msg
            }
        }
        return fallback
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
            require(jwt.isNotBlank()) { "El servidor no devolvió un token JWT válido." }
            val tokenType = json.optString("tokenType", "Bearer").ifBlank { "Bearer" }
            val role = inferRole(username, json.optString("role").ifBlank { hintRole })
            return AuthSession(baseUrl, json.optString("username", username.trim()), role, "$tokenType $jwt")
        }

        throw IllegalStateException(extractServerError(body, "No se pudo iniciar sesión (HTTP $code)."))
    }

    fun fetchVulnerabilities(session: AuthSession): List<VulnItem> {
        val (code, body) = executeRequest("${session.baseUrl}/api/vulnerabilities", "GET", session.authHeader, null)
        if (code !in 200..299) {
            throw IllegalStateException(extractServerError(body, "Error al obtener vulnerabilidades (HTTP $code)."))
        }
        return parseVulnerabilitiesJson(body)
    }

    fun fetchProviders(session: AuthSession): List<ProviderItem> {
        val (code, body) = executeRequest("${session.baseUrl}/api/providers", "GET", session.authHeader, null)
        if (code !in 200..299) {
            throw IllegalStateException(extractServerError(body, "Error al obtener proveedores TIC (HTTP $code)."))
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
            val assetsArr = obj.optJSONArray("affectedAssets")
            val assetNames = mutableListOf<String>()
            if (assetsArr != null) {
                for (j in 0 until assetsArr.length()) {
                    val name = assetsArr.optString(j)
                    if (name.isNotBlank()) assetNames.add(name)
                }
            }
            items.add(
                VulnItem(
                    id = obj.optLong("id", (i + 1).toLong()),
                    cveId = obj.optString("cveId", obj.optString("cve_id", "SIN-ID")),
                    title = obj.optString("title", ""),
                    status = obj.optString("status", "ABIERTA"),
                    severity = obj.optString("severity", "MEDIA"),
                    baseScore = score,
                    affectedAssets = assetNames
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
        if (BuildConfig.DEBUG && conn is HttpsURLConnection && (url.host == "10.0.2.2" || url.host == "localhost" || url.host == "127.0.0.1")) {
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
            host == "10.0.2.2" || host == "localhost" || host == "127.0.0.1"
        }
    }
}
