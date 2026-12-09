package es.nebrija.vulnfollowup.mobile

import org.junit.Assert.assertEquals
import org.junit.Test

class ApiClientTest {

    @Test
    fun normalizeUrlInferRolesAndExtractErrors() {
        assertEquals("https://10.0.2.2:8443", ApiClient.normalizeBaseUrl("https://10.0.2.2:8443///"))
        assertEquals("ADMIN", ApiClient.inferRole("admin_demo"))
        assertEquals("ANALYST", ApiClient.inferRole("analyst_demo"))
        assertEquals("VIEWER", ApiClient.inferRole("viewer_demo"))
        assertEquals(
            "Credenciales inválidas o cuenta desactivada",
            ApiClient.extractServerError("""{"status":401,"message":"Credenciales inválidas o cuenta desactivada"}""", "Fallback")
        )
    }

    @Test
    fun parsePaginatedVulnerabilitiesAndProvidersJson() {
        val providersJson = """
            [
              {
                "id": 2,
                "name": "CloudShield Iberia S.L.",
                "serviceProvided": "WAF",
                "criticality": "CRITICA",
                "contractReviewDate": "2026-11-15",
                "doraStatus": "EN_RIESGO"
              }
            ]
        """.trimIndent()
        val providers = ApiClient.parseProvidersJson(providersJson)
        assertEquals(1, providers.size)
        assertEquals("EN_RIESGO", providers[0].doraStatus)

        val pagedVulnsJson = """
            {
              "content": [
                {
                  "id": 1,
                  "cveId": "CVE-2024-3094",
                  "title": "XZ Utils",
                  "status": "ABIERTA",
                  "severity": "CRITICA",
                  "baseScore": 10.0,
                  "affectedAssets": ["API de pagos", "Servidor de Aplicaciones Core"]
                }
              ]
            }
        """.trimIndent()
        val vulns = ApiClient.parseVulnerabilitiesJson(pagedVulnsJson)
        assertEquals(1, vulns.size)
        assertEquals("CVE-2024-3094", vulns[0].cveId)
        assertEquals(10.0, vulns[0].baseScore ?: 0.0, 0.01)
        assertEquals(listOf("API de pagos", "Servidor de Aplicaciones Core"), vulns[0].affectedAssets)
    }
}
