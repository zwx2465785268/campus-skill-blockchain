package com.campus.skill.controller;

import com.campus.skill.dto.LoginDTO;
import com.campus.skill.dto.RegisterDTO;
import com.campus.skill.service.UserService;
import com.campus.skill.vo.LoginVO;
import com.campus.skill.vo.Result;
import com.campus.skill.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody LoginDTO loginDTO) {
        try {
            LoginVO vo = userService.login(loginDTO);
            return Result.success(vo);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/register")
    public Result<String> register(@RequestBody RegisterDTO registerDTO) {
        try {
            userService.register(registerDTO);
            return Result.success("注册成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取所有学生列表，供企业发布兼职时搜索选择学生用户名
     * 返回 userId + username，不含密码等敏感信息
     */
    @GetMapping("/students")
    public Result<List<UserVO>> listStudents() {
        try {
            return Result.success(userService.listStudents());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/teachers")
    public Result<List<UserVO>> listTeachers() {
        try {
            return Result.success(userService.listTeachers());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
