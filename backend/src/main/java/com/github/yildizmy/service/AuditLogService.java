package com.github.yildizmy.service;

import com.github.yildizmy.domain.entity.AuditLog;
import com.github.yildizmy.domain.enums.AuditOperationType;
import com.github.yildizmy.dto.mapper.AuditLogResponseMapper;
import com.github.yildizmy.dto.request.AuditLogQueryRequest;
import com.github.yildizmy.dto.response.AuditLogResponse;
import com.github.yildizmy.exception.NoSuchElementFoundException;
import com.github.yildizmy.repository.AuditLogRepository;
import jakarta.persistence.criteria.Predicate;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final AuditLogResponseMapper auditLogResponseMapper;
    private final Clock clock;

    @Value("${app.security.auditSecret:default-audit-secret-key-change-me}")
    private String auditSecret;

    @Transactional
    public AuditLog log(String operator, String entityType, Long entityId,
                        AuditOperationType operationType, String description, String clientIp) {
        AuditLog auditLog = new AuditLog();
        auditLog.setOperator(operator);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setOperationType(operationType);
        auditLog.setDescription(description);
        auditLog.setClientIp(clientIp);
        auditLog.setCreatedAt(Instant.now(clock));
        auditLog.setSignature(computeSignature(auditLog));
        return auditLogRepository.save(auditLog);
    }

    @Transactional(readOnly = true)
    public Page<AuditLogResponse> query(AuditLogQueryRequest request, Pageable pageable) {
        Specification<AuditLog> spec = buildSpecification(request);
        Page<AuditLog> page = auditLogRepository.findAll(spec, pageable);
        if (page.isEmpty()) {
            throw new NoSuchElementFoundException("No audit log records found");
        }
        return page.map(auditLogResponseMapper::toAuditLogResponse);
    }

    @Transactional(readOnly = true)
    public void exportCsv(AuditLogQueryRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=audit_log_export.csv");

        Specification<AuditLog> spec = buildSpecification(request);
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        Pageable pageable = PageRequest.of(0, 1000, sort);

        try (PrintWriter writer = response.getWriter()) {
            writer.println("id,operator,entity_type,entity_id,operation_type,description,client_ip,created_at,signature");

            int page = 0;
            Page<AuditLog> auditLogPage;
            do {
                pageable = PageRequest.of(page, 1000, sort);
                auditLogPage = auditLogRepository.findAll(spec, pageable);
                for (AuditLog a : auditLogPage.getContent()) {
                    writer.printf("%d,%s,%s,%d,%s,%s,%s,%s,%s%n",
                            a.getId(),
                            escapeCsv(a.getOperator()),
                            escapeCsv(a.getEntityType()),
                            a.getEntityId(),
                            a.getOperationType(),
                            escapeCsv(a.getDescription()),
                            escapeCsv(a.getClientIp()),
                            a.getCreatedAt(),
                            a.getSignature());
                }
                page++;
            } while (auditLogPage.hasNext());
        }
    }

    public boolean verifySignature(AuditLog auditLog) {
        String expected = computeSignature(auditLog);
        return expected != null && expected.equals(auditLog.getSignature());
    }

    private String computeSignature(AuditLog auditLog) {
        try {
            String payload = auditLog.getOperator() + "|"
                    + auditLog.getEntityType() + "|"
                    + auditLog.getEntityId() + "|"
                    + auditLog.getOperationType() + "|"
                    + auditLog.getCreatedAt();
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(auditSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(keySpec);
            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (Exception e) {
            log.error("Failed to compute audit log signature", e);
            return null;
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private Specification<AuditLog> buildSpecification(AuditLogQueryRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (request.getOperator() != null && !request.getOperator().isBlank()) {
                predicates.add(cb.equal(root.get("operator"), request.getOperator()));
            }
            if (request.getEntityType() != null && !request.getEntityType().isBlank()) {
                predicates.add(cb.equal(root.get("entityType"), request.getEntityType()));
            }
            if (request.getOperationType() != null) {
                predicates.add(cb.equal(root.get("operationType"), request.getOperationType()));
            }
            if (request.getStartTime() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), request.getStartTime()));
            }
            if (request.getEndTime() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), request.getEndTime()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
