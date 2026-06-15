package com.github.yildizmy.domain.entity;

import com.github.yildizmy.domain.enums.AuditOperationType;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "audit_log", indexes = {
        @Index(name = "idx_audit_log_operator", columnList = "operator"),
        @Index(name = "idx_audit_log_entity_type", columnList = "entity_type"),
        @Index(name = "idx_audit_log_operation_type", columnList = "operation_type"),
        @Index(name = "idx_audit_log_created_at", columnList = "created_at"),
        @Index(name = "idx_audit_log_operator_created_at", columnList = "operator, created_at")
})
@EqualsAndHashCode(of = {"id"})
public class AuditLog {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "audit_log_seq_gen"
    )
    @SequenceGenerator(
            name = "audit_log_seq_gen",
            sequenceName = "audit_log_seq",
            allocationSize = 50
    )
    private Long id;

    @Column(name = "operator", length = 100, nullable = false)
    private String operator;

    @Column(name = "entity_type", length = 50, nullable = false)
    private String entityType;

    @Column(name = "entity_id", nullable = false)
    private Long entityId;

    @Column(name = "operation_type", length = 20, nullable = false)
    @Enumerated(EnumType.STRING)
    private AuditOperationType operationType;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "client_ip", length = 45)
    private String clientIp;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "signature", length = 128, nullable = false)
    private String signature;
}
