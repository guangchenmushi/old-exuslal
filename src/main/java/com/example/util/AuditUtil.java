package com.example.util;

import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.AuditLog;
import com.example.mapper.AuditLogMapper;

public class AuditUtil {
    private static final Logger LOGGER = Logger.getLogger(AuditUtil.class.getName());

    public static void log(String operatorAccount, String action, String target, String detail, String ip) {
        try (SqlSession s = MyBatisUtil.openSession()) {
            AuditLog log = new AuditLog();
            log.setOperatorAccount(operatorAccount);
            log.setAction(action);
            log.setTarget(target);
            log.setDetail(detail);
            log.setIp(ip);
            s.getMapper(AuditLogMapper.class).insertLog(log);
            s.commit();
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "记录审计日志失败: " + action + " / " + target, e);
        }
    }
}
