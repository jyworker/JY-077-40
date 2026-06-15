package com.github.yildizmy.controller;

import com.github.yildizmy.dto.request.AuditLogQueryRequest;
import com.github.yildizmy.dto.response.AuditLogResponse;
import com.github.yildizmy.service.AuditLogService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogService auditLogService;

    @PreAuthorize("hasRole(T(com.github.yildizmy.domain.enums.RoleType).ROLE_USER)")
    @GetMapping
    public ResponseEntity<Page<AuditLogResponse>> query(
            AuditLogQueryRequest request, Pageable pageable) {
        final Page<AuditLogResponse> response = auditLogService.query(request, pageable);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole(T(com.github.yildizmy.domain.enums.RoleType).ROLE_USER)")
    @GetMapping("/export")
    public void exportCsv(
            AuditLogQueryRequest request, HttpServletResponse response) throws IOException {
        auditLogService.exportCsv(request, response);
    }
}
