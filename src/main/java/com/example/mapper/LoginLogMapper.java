package com.example.mapper;
import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.example.entity.LoginLog;
public interface LoginLogMapper {
    int insert(LoginLog log);
    List<LoginLog> selectByAccount(@Param("account") String account);
    List<LoginLog> selectRecent(@Param("limit") Integer limit);
}
