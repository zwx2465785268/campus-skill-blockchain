package com.campus.skill.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.campus.skill.entity.Credit;
import com.campus.skill.entity.JobRecord;
import com.campus.skill.service.CreditService;
import com.campus.skill.service.JobRecordService;
import com.campus.skill.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/credit")
@RequiredArgsConstructor
public class CreditController {

    private final CreditService creditService;
    private final JobRecordService jobRecordService;

    @GetMapping("/my")
    public Result<Credit> myCredit(Authentication authentication) {
        try {
            String userId = (String) authentication.getPrincipal();
            Credit credit = creditService.queryUserCredit(userId);
            return Result.success(credit);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/my-detail")
    public Result<List<Map<String, Object>>> myCreditDetail(Authentication authentication) {
        try {
            String userId = (String) authentication.getPrincipal();
            List<Map<String, Object>> details = new ArrayList<>();

            Map<String, Object> base = new LinkedHashMap<>();
            base.put("step", "基础分");
            base.put("score", 70);
            base.put("running", 70);
            base.put("jobTitle", "");
            base.put("description", "所有新用户初始信用分");
            base.put("type", "info");
            details.add(base);

            List<JobRecord> completedJobs = jobRecordService.list(
                Wrappers.<JobRecord>lambdaQuery()
                    .eq(JobRecord::getUserId, userId)
                    .eq(JobRecord::getStatus, "已完成")
                    .orderByAsc(JobRecord::getCompletionDate)
            );

            int running = 70;
            for (JobRecord job : completedJobs) {
                int score = job.getEvaluationScore() != null ? job.getEvaluationScore() : 0;
                running = Math.max(0, Math.min(100, running + score));
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("step", "兼职评价");
                item.put("score", score);
                item.put("running", running);
                item.put("jobTitle", job.getJobTitle() != null ? job.getJobTitle() : "");
                item.put("description", job.getEvaluationComment() != null ? job.getEvaluationComment() : "");
                item.put("type", score >= 8 ? "success" : score >= 5 ? "primary" : "warning");
                details.add(item);
            }

            Collections.reverse(details.subList(1, details.size()));

            return Result.success(details);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{userId}")
    public Result<Credit> queryCredit(@PathVariable String userId) {
        try {
            Credit credit = creditService.queryUserCredit(userId);
            return Result.success(credit);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
