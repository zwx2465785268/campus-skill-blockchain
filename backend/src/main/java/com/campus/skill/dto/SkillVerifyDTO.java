package com.campus.skill.dto;

import lombok.Data;

@Data
public class SkillVerifyDTO {
    private String skillId;
    private String status;
    private String rejectReason;
}
