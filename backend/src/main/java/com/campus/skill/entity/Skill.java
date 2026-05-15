package com.campus.skill.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("skill")
public class Skill {

    @TableId(type = IdType.ASSIGN_ID)
    private String skillId;

    private String userId;

    private String skillName;

    private String description;

    private String certificateUrl;

    private String imageUrl;

    private String status;

    private String teacherId;

    private String rejectReason;

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime teacherVerifyDate;

    private String schoolReviewerId;

    private String schoolRejectReason;

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime schoolVerifyDate;

    private String txId;

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime submissionDate;

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime verifyDate;

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
