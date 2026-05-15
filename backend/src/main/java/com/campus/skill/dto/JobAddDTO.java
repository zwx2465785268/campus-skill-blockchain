package com.campus.skill.dto;

import lombok.Data;

@Data
public class JobAddDTO {
    /** 学生用户名（企业填写，后端自动转 userId） */
    private String studentUsername;
    private String company;
    private String jobTitle;
    private String jobInfo;
}
