package com.campus.skill.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.skill.dto.JobAddDTO;
import com.campus.skill.dto.JobEvaluateDTO;
import com.campus.skill.entity.JobRecord;
import com.campus.skill.entity.User;
import com.campus.skill.mapper.JobRecordMapper;
import com.campus.skill.service.CreditService;
import com.campus.skill.service.FabricService;
import com.campus.skill.service.JobRecordService;
import com.campus.skill.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobRecordServiceImpl extends ServiceImpl<JobRecordMapper, JobRecord> implements JobRecordService {

    private final CreditService creditService;
    private final UserService userService;

    @Autowired(required = false)
    private FabricService fabricService;

    @Override
    public void addJobRecord(String companyId, JobAddDTO dto) {
        // 根据学生用户名查出对应的 userId
        User student = userService.getByUsername(dto.getStudentUsername());
        if (!"\u5b66\u751f".equals(student.getRole())) {
            throw new RuntimeException("该用户不是学生：" + dto.getStudentUsername());
        }

        JobRecord record = new JobRecord();
        record.setUserId(student.getUserId());
        record.setCompanyId(companyId);
        record.setCompany(dto.getCompany());
        record.setJobTitle(dto.getJobTitle());
        record.setJobInfo(dto.getJobInfo());
        record.setStatus("进行中");
        this.save(record);

        if (fabricService != null) {
            try {
                fabricService.addJobRecord(record);
            } catch (Exception e) {
                log.warn("Fabric岗位上链失败，已保存到数据库: {}", e.getMessage());
            }
        }
    }

    @Override
    @Transactional
    public void evaluateJob(String companyId, JobEvaluateDTO dto) {
        JobRecord record = this.getById(dto.getJobId());
        if (record == null) {
            throw new RuntimeException("兼职记录不存在");
        }
        if (!record.getCompanyId().equals(companyId)) {
            throw new RuntimeException("无权评价此兼职记录");
        }
        record.setEvaluationScore(dto.getEvaluationScore());
        record.setEvaluationComment(dto.getEvaluationComment());
        record.setStatus("已完成");
        record.setCompletionDate(LocalDateTime.now());
        this.updateById(record);

        creditService.updateCredit(record.getUserId(), dto.getEvaluationScore());

        if (fabricService != null) {
            try {
                fabricService.evaluateUser(dto.getJobId(),
                        dto.getEvaluationScore(), dto.getEvaluationComment());
            } catch (Exception e) {
                log.warn("Fabric评价上链失败，已保存到数据库: {}", e.getMessage());
            }
        }
    }

    @Override
    public List<JobRecord> queryStudentJobs(String userId) {
        LambdaQueryWrapper<JobRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobRecord::getUserId, userId).orderByDesc(JobRecord::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    public List<JobRecord> queryCompanyJobs(String companyId) {
        LambdaQueryWrapper<JobRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobRecord::getCompanyId, companyId).orderByDesc(JobRecord::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    public IPage<JobRecord> queryStudentJobsPage(String userId, long page, long size) {
        LambdaQueryWrapper<JobRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobRecord::getUserId, userId).orderByDesc(JobRecord::getCreateTime);
        return this.page(new Page<>(page, size), wrapper);
    }

    @Override
    public IPage<JobRecord> queryCompanyJobsPage(String companyId, long page, long size) {
        LambdaQueryWrapper<JobRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobRecord::getCompanyId, companyId).orderByDesc(JobRecord::getCreateTime);
        return this.page(new Page<>(page, size), wrapper);
    }
}
