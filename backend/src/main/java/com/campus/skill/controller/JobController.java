package com.campus.skill.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.skill.dto.JobAddDTO;
import com.campus.skill.dto.JobEvaluateDTO;
import com.campus.skill.entity.JobRecord;
import com.campus.skill.entity.User;
import com.campus.skill.service.JobRecordService;
import com.campus.skill.service.UserService;
import com.campus.skill.vo.JobRecordVO;
import com.campus.skill.vo.PageResult;
import com.campus.skill.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/job")
@RequiredArgsConstructor
public class JobController {

    private final JobRecordService jobRecordService;
    private final UserService userService;

    private List<JobRecordVO> toJobVOs(List<JobRecord> jobs) {
        if (jobs == null || jobs.isEmpty()) return new ArrayList<>();
        List<String> userIds = jobs.stream().map(JobRecord::getUserId).distinct().collect(Collectors.toList());
        Map<String, String> usernameMap = userService.listByIds(userIds).stream()
                .collect(Collectors.toMap(User::getUserId, User::getUsername, (a, b) -> a));
        return jobs.stream().map(j -> {
            JobRecordVO vo = JobRecordVO.fromJobRecord(j);
            vo.setStudentUsername(usernameMap.getOrDefault(j.getUserId(), j.getUserId()));
            return vo;
        }).collect(Collectors.toList());
    }

    private PageResult<JobRecordVO> toJobVOPage(IPage<JobRecord> page) {
        List<JobRecordVO> vos = toJobVOs(page.getRecords());
        PageResult<JobRecordVO> result = new PageResult<>();
        result.setRecords(vos);
        result.setTotal(page.getTotal());
        result.setSize(page.getSize());
        result.setPage(page.getCurrent());
        return result;
    }

    @PostMapping("/add")
    public Result<String> addJob(Authentication authentication, @RequestBody JobAddDTO dto) {
        try {
            String companyId = (String) authentication.getPrincipal();
            jobRecordService.addJobRecord(companyId, dto);
            return Result.success("兼职记录添加成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/evaluate")
    public Result<String> evaluate(Authentication authentication, @RequestBody JobEvaluateDTO dto) {
        try {
            String companyId = (String) authentication.getPrincipal();
            jobRecordService.evaluateJob(companyId, dto);
            return Result.success("评价完成");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/my-jobs")
    public Result<List<JobRecordVO>> myJobs(Authentication authentication) {
        try {
            String userId = (String) authentication.getPrincipal();
            List<JobRecord> jobs = jobRecordService.queryStudentJobs(userId);
            return Result.success(toJobVOs(jobs));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/company-jobs")
    public Result<List<JobRecordVO>> companyJobs(Authentication authentication) {
        try {
            String companyId = (String) authentication.getPrincipal();
            List<JobRecord> jobs = jobRecordService.queryCompanyJobs(companyId);
            return Result.success(toJobVOs(jobs));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/company-jobs/page")
    public Result<PageResult<JobRecordVO>> companyJobsPage(Authentication authentication,
                                                          @RequestParam(defaultValue = "1") long page,
                                                          @RequestParam(defaultValue = "10") long size) {
        try {
            String companyId = (String) authentication.getPrincipal();
            IPage<JobRecord> result = jobRecordService.queryCompanyJobsPage(companyId, page, size);
            return Result.success(toJobVOPage(result));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/student/{userId}")
    public Result<List<JobRecordVO>> studentJobs(@PathVariable String userId) {
        try {
            List<JobRecord> jobs = jobRecordService.queryStudentJobs(userId);
            return Result.success(toJobVOs(jobs));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/student/{userId}/page")
    public Result<PageResult<JobRecordVO>> studentJobsPage(@PathVariable String userId,
                                                          @RequestParam(defaultValue = "1") long page,
                                                          @RequestParam(defaultValue = "10") long size) {
        try {
            IPage<JobRecord> result = jobRecordService.queryStudentJobsPage(userId, page, size);
            return Result.success(toJobVOPage(result));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
