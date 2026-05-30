package com.example.mapper;
import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.example.entity.Attendance;
public interface AttendanceMapper {
    List<Attendance> selectByClass(
        @Param("courseId") Integer courseId,
        @Param("classId") Integer classId,
        @Param("date") String date);
    List<Attendance> selectByCourseAndDate(
        @Param("courseId") Integer courseId,
        @Param("date") String date);
    List<Attendance> selectByStudent(@Param("studentAccount") String studentAccount);
    int upsert(Attendance a);
    int batchUpsert(List<Attendance> list);
}
