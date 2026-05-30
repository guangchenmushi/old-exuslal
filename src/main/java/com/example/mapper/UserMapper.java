package com.example.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.example.entity.User;

public interface UserMapper {
    int insertUser(User user);

    User selectByAccount(String account);

    User selectByStuIdOrAccount(@Param("stuId") String stuId, @Param("account") String account);

    int updatePassword(@Param("account") String account, @Param("newPassword") String newPassword);

    int updateUser(User user);

    int deleteByAccount(String account);

    List<User> selectByKeyword(@Param("keyword") String keyword);

    List<User> selectByStuId(@Param("stuId") String stuId);

    /** 批量插入 */
    int batchInsertUsers(List<User> users);

    /** 模糊搜索：姓名或学号 */
    List<User> fuzzySearch(@Param("keyword") String keyword, @Param("gender") String gender, @Param("classId") Integer classId);

    /** 仅搜索学生 */
    List<User> searchStudents(@Param("keyword") String keyword, @Param("gender") String gender, @Param("classId") Integer classId);

    /** 按角色和性别统计 */
    int selectGenderCount(@Param("gender") String gender, @Param("role") String role);

    /** 按班级查学生 */
    List<User> selectByClassId(@Param("classId") Integer classId);

    /** 查无班级学生 */
    List<User> selectNoClass();

    /** 分配班级 */
    int assignClass(@Param("account") String account, @Param("classId") Integer classId);

    /** 批量分配班级 */
    int batchAssignClass(@Param("accounts") List<String> accounts, @Param("classId") Integer classId);

    /** 按角色统计人数 */
    int selectCountByRole(@Param("role") String role);

    /** 更新用户资料（自助修改） */
    int updateProfile(User user);
}