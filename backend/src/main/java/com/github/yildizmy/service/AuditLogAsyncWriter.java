package com.github.yildizmy.service;

import com.github.yildizmy.domain.entity.AuditLog;
import com.github.yildizmy.domain.enums.AuditOperationType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogAsyncWriter {

    private final AuditLogService auditLogService;

    @Async
    @EventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleAuditEvent(AuditLogEvent event) {
        try {
            auditLogService.log(
                    event.getOperator(),
                    event.getEntityType(),
                    event.getEntityId(),
                    event.getOperationType(),
                    event.getDescription(),
                    event.getClientIp()
            );
        } catch (Exception e) {
            log.error("Failed to write audit log: {}", e.getMessage(), e);
        }
    }

    public static class AuditLogEvent {
        private final String operator;
        private final String entityType;
        private final Long entityId;
        private final AuditOperationType operationType;
        private final String description;
        private final String clientIp;

        public AuditLogEvent(String operator, String entityType, Long entityId,
                             AuditOperationType operationType, String description, String clientIp) {
            this.operator = operator;
            this.entityType = entityType;
            this.entityId = entityId;
            this.operationType = operationType;
            this.description = description;
            this.clientIp = clientIp;
        }

        public String getOperator() { return operator; }
        public String getEntityType() { return entityType; }
        public Long getEntityId() { return entityId; }
        public AuditOperationType getOperationType() { return operationType; }
        public String getDescription() { return description; }
        public String getClientIp() { return clientIp; }
    }
}
