package com.campus.skill.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.campus.skill.dto.SkillSubmitDTO;
import com.campus.skill.dto.SkillVerifyDTO;
import com.campus.skill.entity.Skill;
import com.campus.skill.service.SkillService;
import com.campus.skill.vo.PageResult;
import com.campus.skill.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/skill")
@RequiredArgsConstructor
public class SkillController {

    private final SkillService skillService;

    @PostMapping("/submit")
    public Result<String> submitSkill(Authentication authentication, @RequestBody SkillSubmitDTO dto) {
        try {
            String userId = (String) authentication.getPrincipal();
            skillService.submitSkill(userId, dto);
            return Result.success("技能提交成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/verify")
    public Result<String> verifySkill(Authentication authentication, @RequestBody SkillVerifyDTO dto) {
        try {
            String teacherId = (String) authentication.getPrincipal();
            skillService.verifySkill(teacherId, dto);
            return Result.success("审核完成");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/my-skills")
    public Result<List<Skill>> mySkills(Authentication authentication) {
        try {
            String userId = (String) authentication.getPrincipal();
            List<Skill> skills = skillService.queryStudentSkills(userId);
            return Result.success(skills);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/pending")
    public Result<List<Skill>> pendingSkills() {
        try {
            List<Skill> skills = skillService.queryPendingSkills();
            return Result.success(skills);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/pending/page")
    public Result<PageResult<Skill>> pendingSkillsPage(@RequestParam(defaultValue = "1") long page,
                                                        @RequestParam(defaultValue = "10") long size) {
        try {
            IPage<Skill> result = skillService.queryPendingSkillsPage(page, size);
            return Result.success(PageResult.of(result));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/all/page")
    public Result<PageResult<Skill>> allSkillsPage(@RequestParam(defaultValue = "1") long page,
                                                    @RequestParam(defaultValue = "10") long size) {
        try {
            IPage<Skill> result = skillService.queryAllSkillsPage(page, size);
            return Result.success(PageResult.of(result));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/student/{userId}")
    public Result<List<Skill>> studentSkills(@PathVariable String userId) {
        try {
            List<Skill> skills = skillService.queryStudentSkills(userId);
            return Result.success(skills);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/student/{userId}/page")
    public Result<PageResult<Skill>> studentSkillsPage(@PathVariable String userId,
                                                        @RequestParam(defaultValue = "1") long page,
                                                        @RequestParam(defaultValue = "10") long size) {
        try {
            IPage<Skill> result = skillService.queryStudentSkillsPage(userId, page, size);
            return Result.success(PageResult.of(result));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/search")
    public Result<List<Skill>> searchSkills(@RequestParam String keyword) {
        try {
            List<Skill> skills = skillService.list(
                Wrappers.<Skill>lambdaQuery()
                    .like(Skill::getSkillName, keyword)
                    .orderByDesc(Skill::getSubmissionDate)
            );
            return Result.success(skills);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/history/{skillId}")
    public Result<List<Map<String, Object>>> getSkillHistory(@PathVariable String skillId) {
        try {
            Skill skill = skillService.getById(skillId);
            if (skill == null) {
                return Result.error(404, "技能不存在");
            }
            List<Map<String, Object>> history = new ArrayList<>();

            Map<String, Object> submit = new LinkedHashMap<>();
            submit.put("action", "提交技能");
            submit.put("time", skill.getSubmissionDate() != null ? skill.getSubmissionDate().toString() : "");
            submit.put("detail", skill.getSkillName() + " - " + (skill.getDescription() != null ? skill.getDescription() : ""));
            submit.put("type", "primary");
            history.add(submit);

            if (skill.getVerifyDate() != null) {
                Map<String, Object> verify = new LinkedHashMap<>();
                verify.put("action", "已审核".equals(skill.getStatus()) ? "审核通过" : "审核拒绝");
                verify.put("time", skill.getVerifyDate().toString());
                verify.put("detail", "老师" + (skill.getTeacherId() != null ? skill.getTeacherId() : "") + "审核，结果：" + skill.getStatus()
                    + (skill.getRejectReason() != null && !skill.getRejectReason().isEmpty() ? "，原因：" + skill.getRejectReason() : ""));
                verify.put("type", "已审核".equals(skill.getStatus()) ? "success" : "danger");
                history.add(verify);
            }

            return Result.success(history);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
