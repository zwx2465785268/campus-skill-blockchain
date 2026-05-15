package com.campus.skill.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.skill.dto.SkillSubmitDTO;
import com.campus.skill.dto.SkillVerifyDTO;
import com.campus.skill.entity.Skill;
import com.campus.skill.entity.User;
import com.campus.skill.mapper.SkillMapper;
import com.campus.skill.mapper.UserMapper;
import com.campus.skill.service.FabricService;
import com.campus.skill.service.SkillService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SkillServiceImpl extends ServiceImpl<SkillMapper, Skill> implements SkillService {

    @Autowired(required = false)
    private FabricService fabricService;

    private final UserMapper userMapper;

    private static final String STATUS_PENDING = "待审核";
    private static final String STATUS_TEACHER_APPROVED = "教师已通过";
    private static final String STATUS_APPROVED = "已审核";
    private static final String STATUS_REJECTED = "拒绝";
    private static final String STATUS_SCHOOL_REJECTED = "校级拒绝";

    @Override
    public void submitSkill(String userId, SkillSubmitDTO dto) {
        Skill skill = new Skill();
        skill.setUserId(userId);
        skill.setSkillName(dto.getSkillName());
        skill.setDescription(dto.getDescription());
        skill.setCertificateUrl(dto.getCertificateUrl());
        skill.setImageUrl(dto.getImageUrl());
        skill.setStatus(STATUS_PENDING);
        this.save(skill);

        if (fabricService != null) {
            try {
                String txId = fabricService.createSkill(skill);
                skill.setTxId(txId);
                this.updateById(skill);
                log.info("[Skill] 技能提交上链成功: skillId={}, txId={}", skill.getSkillId(), txId);
            } catch (Exception e) {
                log.error("[Skill] 技能提交上链失败: skillId={}, error={}", skill.getSkillId(), e.getMessage());
                throw new RuntimeException("技能已保存到数据库，但区块链上链失败，请稍后重试: " + e.getMessage());
            }
        }
    }

    @Override
    public void verifySkill(String teacherId, SkillVerifyDTO dto) {
        Skill skill = this.getById(dto.getSkillId());
        if (skill == null) {
            throw new RuntimeException("技能记录不存在");
        }
        if (!STATUS_PENDING.equals(skill.getStatus())) {
            throw new RuntimeException("该技能当前状态不允许教师审核");
        }

        if (fabricService != null) {
            try {
                String txId = fabricService.verifySkill(dto.getSkillId(), teacherId,
                        dto.getStatus(), dto.getRejectReason());
                skill.setTxId(txId);
                log.info("[Skill] 教师审核上链成功: skillId={}, status={}, txId={}",
                        dto.getSkillId(), dto.getStatus(), txId);
            } catch (Exception e) {
                log.error("[Skill] 教师审核上链失败: skillId={}, error={}", dto.getSkillId(), e.getMessage());
                throw new RuntimeException("区块链上链失败，数据库未修改，请稍后重试: " + e.getMessage());
            }
        }

        skill.setStatus(dto.getStatus());
        skill.setTeacherId(teacherId);
        skill.setRejectReason(dto.getRejectReason());
        skill.setTeacherVerifyDate(LocalDateTime.now());
        if (STATUS_REJECTED.equals(dto.getStatus())) {
            skill.setVerifyDate(LocalDateTime.now());
        }
        this.updateById(skill);
    }

    @Override
    public void schoolVerifySkill(String reviewerId, SkillVerifyDTO dto) {
        Skill skill = this.getById(dto.getSkillId());
        if (skill == null) {
            throw new RuntimeException("技能记录不存在");
        }
        if (!STATUS_TEACHER_APPROVED.equals(skill.getStatus())) {
            throw new RuntimeException("该技能当前状态不允许校级审核");
        }

        if (fabricService != null) {
            try {
                String txId = fabricService.schoolVerifySkill(dto.getSkillId(), reviewerId,
                        dto.getStatus(), dto.getRejectReason());
                skill.setTxId(txId);
                log.info("[Skill] 校级审核上链成功: skillId={}, status={}, txId={}",
                        dto.getSkillId(), dto.getStatus(), txId);
            } catch (Exception e) {
                log.error("[Skill] 校级审核上链失败: skillId={}, error={}", dto.getSkillId(), e.getMessage());
                throw new RuntimeException("区块链上链失败，数据库未修改，请稍后重试: " + e.getMessage());
            }
        }

        skill.setStatus(dto.getStatus());
        skill.setSchoolReviewerId(reviewerId);
        skill.setSchoolRejectReason(dto.getRejectReason());
        skill.setSchoolVerifyDate(LocalDateTime.now());
        if (STATUS_APPROVED.equals(dto.getStatus()) || STATUS_SCHOOL_REJECTED.equals(dto.getStatus())) {
            skill.setVerifyDate(LocalDateTime.now());
        }
        this.updateById(skill);
    }

    @Override
    public List<Skill> queryStudentSkills(String userId) {
        LambdaQueryWrapper<Skill> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Skill::getUserId, userId).orderByDesc(Skill::getSubmissionDate);
        return this.list(wrapper);
    }

    @Override
    public List<Skill> queryPendingSkills() {
        LambdaQueryWrapper<Skill> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Skill::getStatus, STATUS_PENDING).orderByDesc(Skill::getSubmissionDate);
        return this.list(wrapper);
    }

    @Override
    public List<Skill> queryPendingSchoolSkills() {
        LambdaQueryWrapper<Skill> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Skill::getStatus, STATUS_TEACHER_APPROVED).orderByDesc(Skill::getSubmissionDate);
        return this.list(wrapper);
    }

    @Override
    public List<Skill> queryApprovedSkills() {
        LambdaQueryWrapper<Skill> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Skill::getStatus, STATUS_APPROVED).orderByDesc(Skill::getSubmissionDate);
        return this.list(wrapper);
    }

    @Override
    public IPage<Skill> queryStudentSkillsPage(String userId, long page, long size) {
        LambdaQueryWrapper<Skill> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Skill::getUserId, userId).orderByDesc(Skill::getSubmissionDate);
        return this.page(new Page<>(page, size), wrapper);
    }

    @Override
    public IPage<Skill> queryPendingSkillsPage(long page, long size) {
        LambdaQueryWrapper<Skill> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Skill::getStatus, STATUS_PENDING).orderByDesc(Skill::getSubmissionDate);
        return this.page(new Page<>(page, size), wrapper);
    }

    @Override
    public IPage<Skill> queryPendingSkillsByTeacher(String teacherId, long page, long size) {
        List<String> studentIds = userMapper.selectList(
                new LambdaQueryWrapper<User>().eq(User::getTeacherId, teacherId))
                .stream()
                .map(User::getUserId)
                .collect(Collectors.toList());
        if (studentIds.isEmpty()) {
            return new Page<>(page, size, 0);
        }
        LambdaQueryWrapper<Skill> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Skill::getUserId, studentIds)
               .eq(Skill::getStatus, STATUS_PENDING)
               .orderByDesc(Skill::getSubmissionDate);
        return this.page(new Page<>(page, size), wrapper);
    }

    @Override
    public IPage<Skill> queryPendingSchoolSkillsPage(long page, long size) {
        LambdaQueryWrapper<Skill> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Skill::getStatus, STATUS_TEACHER_APPROVED).orderByDesc(Skill::getSubmissionDate);
        return this.page(new Page<>(page, size), wrapper);
    }

    @Override
    public IPage<Skill> queryApprovedSkillsPage(long page, long size) {
        LambdaQueryWrapper<Skill> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Skill::getStatus, STATUS_APPROVED).orderByDesc(Skill::getSubmissionDate);
        return this.page(new Page<>(page, size), wrapper);
    }

    @Override
    public IPage<Skill> queryAllSkillsPage(long page, long size) {
        LambdaQueryWrapper<Skill> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Skill::getSubmissionDate);
        return this.page(new Page<>(page, size), wrapper);
    }
}
