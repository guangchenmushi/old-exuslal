package com.example.mapper;
import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.example.entity.Homework;
public interface HomeworkMapper {
    List<Homework> selectAll();
    List<Homework> selectByClass(@Param("classId") Integer classId);
    List<Homework> selectByTeacher(@Param("teacherAccount") String teacherAccount);
    List<Homework> selectByStudent(@Param("classId") Integer classId);
    Homework selectById(Integer id);
    int insert(Homework h);
    int deleteById(Integer id);
}
