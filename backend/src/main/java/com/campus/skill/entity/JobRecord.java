package com.campus.skill.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("job_record")
public class JobRecord {

    @TableId(type = IdType.ASSIGN_ID)
    private String jobId;

    private String userId;

    private String companyId;

    private String company;

    private String jobInfo;

    private String jobTitle;

    private Integer evaluationScore;

    private String evaluationComment;

    private String status;

    private String txId;

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime applyDate;

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completionDate;

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
