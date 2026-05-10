package com.campus.skill.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.skill.dto.LoginDTO;
import com.campus.skill.dto.RegisterDTO;
import com.campus.skill.entity.User;
import com.campus.skill.vo.LoginVO;

public interface UserService extends IService<User> {
    LoginVO login(LoginDTO loginDTO);
    void register(RegisterDTO registerDTO);
}
