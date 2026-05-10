package com.campus.skill.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.skill.dto.AdminStatsDTO;
import com.campus.skill.entity.Credit;
import com.campus.skill.entity.JobRecord;
import com.campus.skill.entity.Skill;
import com.campus.skill.entity.User;
import com.campus.skill.service.CreditService;
import com.campus.skill.service.JobRecordService;
import com.campus.skill.service.SkillService;
import com.campus.skill.service.UserService;
import com.campus.skill.vo.PageResult;
import com.campus.skill.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final SkillService skillService;
    private final JobRecordService jobRecordService;
    private final CreditService creditService;

    @GetMapping("/stats")
    public Result<AdminStatsDTO> stats() {
        try {
            AdminStatsDTO dto = new AdminStatsDTO();
            List<User> users = userService.list();
            List<Skill> skills = skillService.list();
            List<JobRecord> jobs = jobRecordService.list();
            List<Credit> credits = creditService.list();

            dto.setTotalUsers(users.size());
            dto.setTotalSkills(skills.size());
            dto.setTotalJobs(jobs.size());
            dto.setPendingSkills(skills.stream().filter(s -> "待审核".equals(s.getStatus())).count());
            dto.setApprovedSkills(skills.stream().filter(s -> "已审核".equals(s.getStatus())).count());
            dto.setRejectedSkills(skills.stream().filter(s -> "拒绝".equals(s.getStatus())).count());

            Map<String, Long> statusMap = new LinkedHashMap<>();
            for (Skill s : skills) {
                statusMap.merge(s.getStatus(), 1L, Long::sum);
            }
            List<Map<String, Object>> statusDist = new ArrayList<>();
            statusMap.forEach((k, v) -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("name", k);
                m.put("value", v);
                statusDist.add(m);
            });
            dto.setSkillStatusDistribution(statusDist);

            Map<String, Long> roleMap = new LinkedHashMap<>();
            for (User u : users) {
                roleMap.merge(u.getRole(), 1L, Long::sum);
            }
            List<Map<String, Object>> roleDist = new ArrayList<>();
            roleMap.forEach((k, v) -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("name", k);
                m.put("value", v);
                roleDist.add(m);
            });
            dto.setRoleDistribution(roleDist);

            Map<String, Long> creditMap = new TreeMap<>();
            for (Credit c : credits) {
                String range;
                int cs = c.getCreditScore() != null ? c.getCreditScore() : 70;
                if (cs >= 90) range = "90-100";
                else if (cs >= 80) range = "80-89";
                else if (cs >= 70) range = "70-79";
                else if (cs >= 60) range = "60-69";
                else range = "<60";
                creditMap.merge(range, 1L, Long::sum);
            }
            List<Map<String, Object>> creditDist = new ArrayList<>();
            creditMap.forEach((k, v) -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("name", k);
                m.put("value", v);
                creditDist.add(m);
            });
            dto.setCreditDistribution(creditDist);

            return Result.success(dto);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/users")
    public Result<List<User>> listUsers() {
        try {
            List<User> users = userService.list();
            users.forEach(u -> u.setPassword(null));
            return Result.success(users);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/users/page")
    public Result<PageResult<User>> listUsersPage(@RequestParam(defaultValue = "1") long page,
                                                   @RequestParam(defaultValue = "10") long size) {
        try {
            IPage<User> result = userService.page(new Page<>(page, size));
            result.getRecords().forEach(u -> u.setPassword(null));
            return Result.success(PageResult.of(result));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/user/{userId}")
    public Result<String> deleteUser(@PathVariable String userId) {
        try {
            userService.removeById(userId);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
