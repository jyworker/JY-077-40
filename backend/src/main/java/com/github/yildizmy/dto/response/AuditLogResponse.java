package com.github.yildizmy.dto.response;

import com.github.yildizmy.domain.enums.AuditOperationType;
import lombok.Data;

@Data
public class AuditLogResponse {

    private Long id;
    private String operator;
    private String entityType;
    private Long entityId;
    private AuditOperationType operationType;
    private String description;
    private String clientIp;
    private String createdAt;
    private String signature;
}
