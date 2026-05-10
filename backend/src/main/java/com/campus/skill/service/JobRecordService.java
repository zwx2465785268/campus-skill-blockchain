package com.campus.skill.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.skill.dto.JobAddDTO;
import com.campus.skill.dto.JobEvaluateDTO;
import com.campus.skill.entity.JobRecord;

import java.util.List;

public interface JobRecordService extends IService<JobRecord> {
    void addJobRecord(String companyId, JobAddDTO dto);
    void evaluateJob(String companyId, JobEvaluateDTO dto);
    List<JobRecord> queryStudentJobs(String userId);
    List<JobRecord> queryCompanyJobs(String companyId);
    IPage<JobRecord> queryStudentJobsPage(String userId, long page, long size);
    IPage<JobRecord> queryCompanyJobsPage(String companyId, long page, long size);
}
