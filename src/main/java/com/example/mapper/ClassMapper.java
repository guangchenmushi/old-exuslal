package com.example.mapper;

import java.util.List;

import com.example.entity.ClassInfo;

public interface ClassMapper {
    List<ClassInfo> selectAll();
    ClassInfo selectById(Integer id);
    int insertClass(ClassInfo c);
    int updateClass(ClassInfo c);
    int deleteById(Integer id);
    List<ClassInfo> searchByKeyword(String keyword);
    int selectCount();
}
