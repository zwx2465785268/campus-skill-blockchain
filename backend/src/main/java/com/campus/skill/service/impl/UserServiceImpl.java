package com.campus.skill.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.skill.dto.LoginDTO;
import com.campus.skill.dto.RegisterDTO;
import com.campus.skill.entity.User;
import com.campus.skill.mapper.UserMapper;
import com.campus.skill.service.UserService;
import com.campus.skill.util.JwtUtil;
import com.campus.skill.vo.LoginVO;
import com.campus.skill.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, loginDTO.getUsername());
        User user = this.getOne(wrapper);
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        String token = jwtUtil.createToken(user.getUserId(), user.getRole());
        return LoginVO.builder()
                .token(token)
                .userId(user.getUserId())
                .username(user.getUsername())
                .role(user.getRole())
                .build();
    }

    @Override
    public void register(RegisterDTO registerDTO) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, registerDTO.getUsername());
        if (this.count(wrapper) > 0) {
            throw new RuntimeException("用户名已存在");
        }
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setRole(registerDTO.getRole());
        if ("学生".equals(registerDTO.getRole()) && registerDTO.getTeacherId() != null) {
            user.setTeacherId(registerDTO.getTeacherId());
        }
        this.save(user);
    }

    @Override
    public List<UserVO> listStudents() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getRole, "学生").orderByAsc(User::getUsername);
        return this.list(wrapper).stream()
                .map(UserVO::fromUser)
                .collect(Collectors.toList());
    }

    @Override
    public User getByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = this.getOne(wrapper);
        if (user == null) {
            throw new RuntimeException("学生不存在：" + username);
        }
        return user;
    }

    @Override
    public List<UserVO> listTeachers() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getRole, "老师").orderByAsc(User::getUsername);
        return this.list(wrapper).stream()
                .map(UserVO::fromUser)
                .collect(Collectors.toList());
    }

    @Override
    public void assignTeacher(String studentId, String teacherId) {
        User student = this.getById(studentId);
        if (student == null) {
            throw new RuntimeException("学生不存在");
        }
        if (!"学生".equals(student.getRole())) {
            throw new RuntimeException("只能给学生分配教师");
        }
        User teacher = this.getById(teacherId);
        if (teacher == null || !"老师".equals(teacher.getRole())) {
            throw new RuntimeException("教师不存在");
        }
        student.setTeacherId(teacherId);
        this.updateById(student);
    }
}
