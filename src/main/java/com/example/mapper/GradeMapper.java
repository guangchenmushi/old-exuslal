package com.example.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.example.entity.Grade;

public interface GradeMapper {
    int insertGrade(Grade g);
    int batchInsertGrades(List<Grade> list);
    int updateGrade(Grade g);
    Grade selectByExamAndStudent(@Param("examId") Integer examId, @Param("studentAccount") String studentAccount);
    List<Grade> selectByExamId(@Param("examId") Integer examId);
    List<Grade> selectByStudent(@Param("studentAccount") String studentAccount);
    /** 班级成绩统计：按examId查询带排名的成绩列表 */
    List<Grade> selectRankedByExamId(@Param("examId") Integer examId);
    /** 按学号+性别筛选成绩 */
    List<Grade> selectByExamIdFiltered(@Param("examId") Integer examId, @Param("stuId") String stuId, @Param("gender") String gender);
    /** 班级统计：平均分、及格率 */
    Grade selectExamStats(@Param("examId") Integer examId, @Param("classId") Integer classId);
}
