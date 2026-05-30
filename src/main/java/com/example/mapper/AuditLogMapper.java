package com.example.mapper;

import java.util.List;

import com.example.entity.AuditLog;

public interface AuditLogMapper {
    int insertLog(AuditLog log);
    List<AuditLog> selectAll();
    List<AuditLog> selectByOperator(String operatorAccount);
}
