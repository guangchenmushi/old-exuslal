package com.example.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.example.entity.Course;

public interface CourseMapper {
    List<Course> selectAll();
    List<Course> selectByTeacher(@Param("teacherAccount") String teacherAccount);
    Course selectById(@Param("id") Integer id);
    List<Course> selectAllWithCount();
    int insertCourse(Course c);
    int deleteById(Integer id);
    int selectCount();
}
