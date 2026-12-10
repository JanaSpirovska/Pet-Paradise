package com.example.PetParadise.service;

import com.example.PetParadise.entity.AuditLog;
import com.example.PetParadise.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String action,
                    String entityType,
                    Long entityId) {
        AuditLog log = new AuditLog();

        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setTimestamp(LocalDateTime.now());

        auditLogRepository.save(log);
        }
    }

