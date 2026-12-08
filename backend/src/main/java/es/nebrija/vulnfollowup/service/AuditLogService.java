package es.nebrija.vulnfollowup.service;

import es.nebrija.vulnfollowup.model.entity.AuditLog;
import es.nebrija.vulnfollowup.model.entity.User;
import es.nebrija.vulnfollowup.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio centralizado de auditoría para registrar trazabilidad en audit_logs (DORA).
 */
@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public AuditLog record(User user,
                           String action,
                           String entityType,
                           String entityId,
                           String details,
                           String ipAddress) {
        AuditLog entry = new AuditLog(user, action, entityType, entityId, details, ipAddress);
        return auditLogRepository.save(entry);
    }
}
