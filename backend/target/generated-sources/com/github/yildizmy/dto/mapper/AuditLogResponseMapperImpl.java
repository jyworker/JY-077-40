package com.github.yildizmy.dto.mapper;

import com.github.yildizmy.domain.entity.AuditLog;
import com.github.yildizmy.dto.response.AuditLogResponse;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-06-15T22:34:30+0800",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.11 (Eclipse Adoptium)"
)
@Component
public class AuditLogResponseMapperImpl implements AuditLogResponseMapper {

    @Override
    public AuditLogResponse toAuditLogResponse(AuditLog entity) {
        if ( entity == null ) {
            return null;
        }

        AuditLogResponse auditLogResponse = new AuditLogResponse();

        auditLogResponse.setId( entity.getId() );
        auditLogResponse.setOperator( entity.getOperator() );
        auditLogResponse.setEntityType( entity.getEntityType() );
        auditLogResponse.setEntityId( entity.getEntityId() );
        auditLogResponse.setOperationType( entity.getOperationType() );
        auditLogResponse.setDescription( entity.getDescription() );
        auditLogResponse.setClientIp( entity.getClientIp() );
        auditLogResponse.setSignature( entity.getSignature() );

        formatCreatedAt( auditLogResponse, entity );

        return auditLogResponse;
    }
}
