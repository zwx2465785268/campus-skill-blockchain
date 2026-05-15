package com.campus.skill.vo;

import com.campus.skill.entity.User;
import lombok.Data;

@Data
public class UserVO {
    private String userId;
    private String username;
    private String role;
    private String teacherId;
    private String teacherUsername;
    private Integer creditScore;

    public static UserVO fromUser(User user) {
        UserVO vo = new UserVO();
        vo.setUserId(user.getUserId());
        vo.setUsername(user.getUsername());
        vo.setRole(user.getRole());
        vo.setTeacherId(user.getTeacherId());
        return vo;
    }
}
