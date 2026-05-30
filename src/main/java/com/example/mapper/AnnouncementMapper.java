package com.example.mapper;
import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.example.entity.Announcement;
public interface AnnouncementMapper {
    List<Announcement> selectAll();
    List<Announcement> selectByRole(@Param("role") String role);
    int insert(Announcement a);
    int deleteById(Integer id);
}
