package com.campus.skill.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("credit")
public class Credit {

    @TableId(type = IdType.ASSIGN_ID)
    private String creditId;

    private String userId;

    private Integer creditScore;

    private String txId;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime lastUpdate;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
