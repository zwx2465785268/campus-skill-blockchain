package com.campus.skill.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.skill.entity.User;
import com.campus.skill.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;

    private static final String REAL_PASSWORD = "123456";

    @Override
    public void run(String... args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String correctHash = encoder.encode(REAL_PASSWORD);

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(User::getUserId, "1", "2", "3", "4");
        List<User> users = userMapper.selectList(wrapper);

        for (User user : users) {
            user.setPassword(correctHash);
            userMapper.updateById(user);
        }

        log.info("已初始化 {} 个默认用户的密码（密码均为: {}）", users.size(), REAL_PASSWORD);
        log.info("生成的bcrypt哈希: {}", correctHash);
    }
}
