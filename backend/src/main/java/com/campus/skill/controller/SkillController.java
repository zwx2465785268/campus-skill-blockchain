package com.campus.skill.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.campus.skill.dto.SkillSubmitDTO;
import com.campus.skill.dto.SkillVerifyDTO;
import com.campus.skill.entity.Skill;
import com.campus.skill.entity.User;
import com.campus.skill.service.SkillService;
import com.campus.skill.service.UserService;
import com.campus.skill.vo.PageResult;
import com.campus.skill.vo.Result;
import com.campus.skill.vo.SkillVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/skill")
@RequiredArgsConstructor
public class SkillController {

    private final SkillService skillService;
    private final UserService userService;

    private List<SkillVO> toSkillVOs(List<Skill> skills) {
        if (skills == null || skills.isEmpty()) return new ArrayList<>();
        List<String> userIds = skills.stream().map(Skill::getUserId).distinct().collect(Collectors.toList());
        Map<String, String> usernameMap = userService.listByIds(userIds).stream()
                .collect(Collectors.toMap(User::getUserId, User::getUsername, (a, b) -> a));
        List<String> teacherIds = skills.stream().map(Skill::getTeacherId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<String, String> teacherNameMap = new HashMap<>();
        if (!teacherIds.isEmpty()) {
            teacherNameMap = userService.listByIds(teacherIds).stream()
                    .collect(Collectors.toMap(User::getUserId, User::getUsername, (a, b) -> a));
        }
        Map<String, String> finalTeacherNameMap = teacherNameMap;
        return skills.stream().map(s -> {
            SkillVO vo = SkillVO.fromSkill(s);
            vo.setStudentUsername(usernameMap.getOrDefault(s.getUserId(), s.getUserId()));
            vo.setTeacherUsername(finalTeacherNameMap.getOrDefault(s.getTeacherId(), s.getTeacherId()));
            return vo;
        }).collect(Collectors.toList());
    }

    private PageResult<SkillVO> toSkillVOPage(IPage<Skill> page) {
        List<SkillVO> vos = toSkillVOs(page.getRecords());
        PageResult<SkillVO> result = new PageResult<>();
        result.setRecords(vos);
        result.setTotal(page.getTotal());
        result.setSize(page.getSize());
        result.setPage(page.getCurrent());
        return result;
    }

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
            return Result.success("教师审核完成");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/school-verify")
    public Result<String> schoolVerifySkill(Authentication authentication, @RequestBody SkillVerifyDTO dto) {
        try {
            String reviewerId = (String) authentication.getPrincipal();
            skillService.schoolVerifySkill(reviewerId, dto);
            return Result.success("校级审核完成");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/my-skills")
    public Result<List<SkillVO>> mySkills(Authentication authentication) {
        try {
            String userId = (String) authentication.getPrincipal();
            List<Skill> skills = skillService.queryStudentSkills(userId);
            return Result.success(toSkillVOs(skills));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/pending")
    public Result<List<SkillVO>> pendingSkills() {
        try {
            List<Skill> skills = skillService.queryPendingSkills();
            return Result.success(toSkillVOs(skills));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/pending/page")
    public Result<PageResult<SkillVO>> pendingSkillsPage(@RequestParam(defaultValue = "1") long page,
                                                        @RequestParam(defaultValue = "10") long size,
                                                        Authentication authentication) {
        try {
            String userId = (String) authentication.getPrincipal();
            User user = userService.getById(userId);
            IPage<Skill> result;
            if ("老师".equals(user.getRole())) {
                result = skillService.queryPendingSkillsByTeacher(userId, page, size);
            } else {
                result = skillService.queryPendingSkillsPage(page, size);
            }
            return Result.success(toSkillVOPage(result));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/school-pending")
    public Result<List<SkillVO>> pendingSchoolSkills() {
        try {
            List<Skill> skills = skillService.queryPendingSchoolSkills();
            return Result.success(toSkillVOs(skills));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/school-pending/page")
    public Result<PageResult<SkillVO>> pendingSchoolSkillsPage(@RequestParam(defaultValue = "1") long page,
                                                              @RequestParam(defaultValue = "10") long size) {
        try {
            IPage<Skill> result = skillService.queryPendingSchoolSkillsPage(page, size);
            return Result.success(toSkillVOPage(result));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/approved")
    public Result<List<SkillVO>> approvedSkills() {
        try {
            List<Skill> skills = skillService.queryApprovedSkills();
            return Result.success(toSkillVOs(skills));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/approved/page")
    public Result<PageResult<SkillVO>> approvedSkillsPage(@RequestParam(defaultValue = "1") long page,
                                                         @RequestParam(defaultValue = "10") long size) {
        try {
            IPage<Skill> result = skillService.queryApprovedSkillsPage(page, size);
            return Result.success(toSkillVOPage(result));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/all/page")
    public Result<PageResult<SkillVO>> allSkillsPage(@RequestParam(defaultValue = "1") long page,
                                                    @RequestParam(defaultValue = "10") long size) {
        try {
            IPage<Skill> result = skillService.queryAllSkillsPage(page, size);
            return Result.success(toSkillVOPage(result));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/student/{userId}")
    public Result<List<SkillVO>> studentSkills(@PathVariable String userId) {
        try {
            List<Skill> skills = skillService.queryStudentSkills(userId);
            return Result.success(toSkillVOs(skills));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/student/{userId}/page")
    public Result<PageResult<SkillVO>> studentSkillsPage(@PathVariable String userId,
                                                        @RequestParam(defaultValue = "1") long page,
                                                        @RequestParam(defaultValue = "10") long size) {
        try {
            IPage<Skill> result = skillService.queryStudentSkillsPage(userId, page, size);
            return Result.success(toSkillVOPage(result));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/search")
    public Result<List<SkillVO>> searchSkills(@RequestParam String keyword) {
        try {
            List<Skill> skills = skillService.list(
                Wrappers.<Skill>lambdaQuery()
                    .like(Skill::getSkillName, keyword)
                    .orderByDesc(Skill::getSubmissionDate)
            );
            return Result.success(toSkillVOs(skills));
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

            if (skill.getTeacherVerifyDate() != null) {
                Map<String, Object> teacher = new LinkedHashMap<>();
                boolean rejected = "拒绝".equals(skill.getStatus());
                teacher.put("action", rejected ? "教师拒绝" : "教师审核通过");
                teacher.put("time", skill.getTeacherVerifyDate().toString());
                teacher.put("detail", "教师ID: " + (skill.getTeacherId() != null ? skill.getTeacherId() : "")
                    + (skill.getRejectReason() != null && !skill.getRejectReason().isEmpty() ? "，原因：" + skill.getRejectReason() : ""));
                teacher.put("type", rejected ? "danger" : "success");
                history.add(teacher);
            }

            if (skill.getSchoolVerifyDate() != null) {
                Map<String, Object> school = new LinkedHashMap<>();
                boolean approved = "已审核".equals(skill.getStatus());
                school.put("action", approved ? "校级审核通过" : "校级拒绝");
                school.put("time", skill.getSchoolVerifyDate().toString());
                school.put("detail", "校级审核人ID: " + (skill.getSchoolReviewerId() != null ? skill.getSchoolReviewerId() : "")
                    + (skill.getSchoolRejectReason() != null && !skill.getSchoolRejectReason().isEmpty() ? "，原因：" + skill.getSchoolRejectReason() : ""));
                school.put("type", approved ? "success" : "danger");
                history.add(school);
            }

            if (skill.getTxId() != null) {
                Map<String, Object> chain = new LinkedHashMap<>();
                chain.put("action", "链上存证");
                chain.put("time", skill.getUpdateTime() != null ? skill.getUpdateTime().toString() : "");
                chain.put("detail", "交易ID: " + skill.getTxId());
                chain.put("type", "primary");
                history.add(chain);
            }

            return Result.success(history);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/upload-image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return Result.error("文件为空");
            }
            String originalName = file.getOriginalFilename();
            String suffix = "";
            if (originalName != null && originalName.contains(".")) {
                suffix = originalName.substring(originalName.lastIndexOf("."));
            }
            String fileName = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"))
                    + "_" + System.nanoTime() % 100000 + suffix;
            String uploadDir = System.getProperty("user.dir") + File.separator + "uploads";
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            Path filePath = Paths.get(uploadDir, fileName);
            Files.write(filePath, file.getBytes());

            String imageUrl = "/uploads/" + fileName;
            Map<String, String> result = new LinkedHashMap<>();
            result.put("url", imageUrl);
            result.put("fileName", fileName);
            return Result.success(result);
        } catch (IOException e) {
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }
}
