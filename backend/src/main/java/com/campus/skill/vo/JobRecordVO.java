package com.campus.skill.vo;

import com.campus.skill.entity.JobRecord;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class JobRecordVO {
    private String jobId;
    private String userId;
    private String studentUsername;
    private String companyId;
    private String company;
    private String jobTitle;
    private String jobInfo;
    private Integer evaluationScore;
    private String evaluationComment;
    private String status;
    private String txId;
    private LocalDateTime applyDate;
    private LocalDateTime completionDate;
    private LocalDateTime createTime;

    public static JobRecordVO fromJobRecord(JobRecord job) {
        JobRecordVO vo = new JobRecordVO();
        vo.setJobId(job.getJobId());
        vo.setUserId(job.getUserId());
        vo.setCompanyId(job.getCompanyId());
        vo.setCompany(job.getCompany());
        vo.setJobTitle(job.getJobTitle());
        vo.setJobInfo(job.getJobInfo());
        vo.setEvaluationScore(job.getEvaluationScore());
        vo.setEvaluationComment(job.getEvaluationComment());
        vo.setStatus(job.getStatus());
        vo.setTxId(job.getTxId());
        vo.setApplyDate(job.getApplyDate());
        vo.setCompletionDate(job.getCompletionDate());
        vo.setCreateTime(job.getCreateTime());
        return vo;
    }
}
