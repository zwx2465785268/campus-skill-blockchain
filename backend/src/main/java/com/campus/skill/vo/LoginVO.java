package com.campus.skill.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginVO {
    private String token;
    private String userId;
    private String username;
    private String role;
}
