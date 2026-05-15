package com.campus.skill.dto;

import lombok.Data;

@Data
public class SkillSubmitDTO {
    private String skillName;
    private String description;
    private String certificateUrl;
    private String imageUrl;
}
