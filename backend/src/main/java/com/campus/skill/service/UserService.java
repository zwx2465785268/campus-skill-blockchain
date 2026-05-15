package com.campus.skill.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.skill.dto.LoginDTO;
import com.campus.skill.dto.RegisterDTO;
import com.campus.skill.entity.User;
import com.campus.skill.vo.LoginVO;
import com.campus.skill.vo.UserVO;

import java.util.List;

public interface UserService extends IService<User> {
    LoginVO login(LoginDTO loginDTO);
    void register(RegisterDTO registerDTO);
    /** 查询所有学生（角色=学生）的简要信息，供企业搜索使用 */
    List<UserVO> listStudents();
    /** 查询所有老师 */
    List<UserVO> listTeachers();
    /** 根据用户名查询用户（不存在则抛异常） */
    User getByUsername(String username);
    /** 管理员给学生分配教师 */
    void assignTeacher(String studentId, String teacherId);
}
