package com.example.mapper;
import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.example.entity.Semester;
public interface SemesterMapper {
    List<Semester> selectAll();
    Semester selectCurrent();
    int insert(Semester s);
    int setCurrent(@Param("id") Integer id);
    int clearCurrent();
}
