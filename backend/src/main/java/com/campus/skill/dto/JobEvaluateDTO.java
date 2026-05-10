package com.campus.skill.dto;

import lombok.Data;

@Data
public class JobEvaluateDTO {
    private String jobId;
    private Integer evaluationScore;
    private String evaluationComment;
}
