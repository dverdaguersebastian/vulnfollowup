package es.nebrija.vulnfollowup.web.controller;

import es.nebrija.vulnfollowup.repository.jdbc.DashboardJdbcDao;
import es.nebrija.vulnfollowup.web.dto.DashboardSummaryDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST de métricas agregadas del dashboard (respaldado por DAO JDBC puro).
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardJdbcDao dashboardJdbcDao;

    public DashboardController(DashboardJdbcDao dashboardJdbcDao) {
        this.dashboardJdbcDao = dashboardJdbcDao;
    }

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryDto> getSummary() {
        return ResponseEntity.ok(dashboardJdbcDao.getSummary());
    }
}
