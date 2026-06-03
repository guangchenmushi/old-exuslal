package com.example.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.example.entity.CourseSelection;

public interface CourseSelectionMapper {

    List<CourseSelection> selectByStudent(@Param("studentAccount") String studentAccount);

    List<CourseSelection> selectByStudentAndClass(@Param("studentAccount") String studentAccount, @Param("classId") Integer classId);

    int insertSelection(@Param("studentAccount") String studentAccount, @Param("courseId") Integer courseId);

    int deleteSelection(@Param("studentAccount") String studentAccount, @Param("courseId") Integer courseId);

    int countByCourseId(@Param("courseId") Integer courseId);

    int checkExists(@Param("studentAccount") String studentAccount, @Param("courseId") Integer courseId);
}
