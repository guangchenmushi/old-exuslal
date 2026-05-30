package com.example.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.example.entity.Exam;

public interface ExamMapper {
    List<Exam> selectAll();
    List<Exam> selectByClassId(@Param("classId") Integer classId);
    Exam selectById(Integer id);
    int insertExam(Exam e);
    int deleteById(Integer id);
}
