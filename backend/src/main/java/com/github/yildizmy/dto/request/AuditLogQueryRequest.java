package com.github.yildizmy.dto.request;

import com.github.yildizmy.domain.enums.AuditOperationType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuditLogQueryRequest {

    private String operator;

    private String entityType;

    private AuditOperationType operationType;

    private Instant startTime;

    private Instant endTime;
}
