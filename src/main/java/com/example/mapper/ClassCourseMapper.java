package com.example.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.example.entity.ClassCourse;

public interface ClassCourseMapper {
    List<ClassCourse> selectByClassId(@Param("classId") Integer classId);
    List<ClassCourse> selectByTeacher(@Param("teacherAccount") String teacherAccount);
    List<ClassCourse> selectAll();
    List<ClassCourse> selectByCourseId(@Param("courseId") Integer courseId);
    
    int insert(ClassCourse classCourse);
    int delete(@Param("id") Integer id);
}
