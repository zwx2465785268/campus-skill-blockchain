package com.campus.skill;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.campus.skill.mapper")
public class CampusSkillApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusSkillApplication.class, args);
    }
}
