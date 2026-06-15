package com.github.yildizmy.dto.mapper;

import com.github.yildizmy.domain.entity.AuditLog;
import com.github.yildizmy.dto.response.AuditLogResponse;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

import static com.github.yildizmy.common.Constants.DATE_TIME_FORMAT;

@Mapper(componentModel = "spring")
public interface AuditLogResponseMapper {

    @Mapping(target = "createdAt", ignore = true)
    AuditLogResponse toAuditLogResponse(AuditLog entity);

    @AfterMapping
    default void formatCreatedAt(@MappingTarget AuditLogResponse dto, AuditLog entity) {
        LocalDateTime datetime = LocalDateTime.ofInstant(entity.getCreatedAt(), ZoneOffset.UTC);
        dto.setCreatedAt(DateTimeFormatter.ofPattern(DATE_TIME_FORMAT).format(datetime));
    }
}
