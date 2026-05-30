package com.example.mapper;
import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.example.entity.HomeworkSubmission;
public interface HomeworkSubmissionMapper {
    int insert(HomeworkSubmission hs);
    int updateScore(@Param("id") Integer id, @Param("score") Double score);
    List<HomeworkSubmission> selectByHomework(@Param("homeworkId") Integer homeworkId);
    HomeworkSubmission selectByStudentAndHomework(
        @Param("studentAccount") String studentAccount,
        @Param("homeworkId") Integer homeworkId);
}
