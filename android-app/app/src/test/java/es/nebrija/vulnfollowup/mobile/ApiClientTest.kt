package es.nebrija.vulnfollowup.mobile

import org.junit.Assert.assertEquals
import org.junit.Test

class ApiClientTest {

    @Test
    fun normalizeUrlAndInferRoles() {
        assertEquals("https://10.0.2.2:8443", ApiClient.normalizeBaseUrl("https://10.0.2.2:8443///"))
        assertEquals("ADMIN", ApiClient.inferRole("admin_demo"))
        assertEquals("ANALYST", ApiClient.inferRole("analyst_demo"))
        assertEquals("VIEWER", ApiClient.inferRole("viewer_demo"))
        assertEquals("ADMIN", ApiClient.inferRole("custom", "admin"))
    }

    @Test
    fun parseProvidersAndVulnerabilitiesJson() {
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

        val vulnsJson = """
            [
              {
                "id": 1,
                "cveId": "CVE-2024-3094",
                "title": "XZ Utils",
                "status": "ABIERTA",
                "severity": "CRITICA",
                "baseScore": 10.0
              }
            ]
        """.trimIndent()
        val vulns = ApiClient.parseVulnerabilitiesJson(vulnsJson)
        assertEquals(1, vulns.size)
        assertEquals("CVE-2024-3094", vulns[0].cveId)
        assertEquals(10.0, vulns[0].baseScore ?: 0.0, 0.01)
    }
}
