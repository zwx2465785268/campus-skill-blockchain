package com.campus.skill.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.skill.dto.SkillSubmitDTO;
import com.campus.skill.dto.SkillVerifyDTO;
import com.campus.skill.entity.Skill;
import com.campus.skill.mapper.SkillMapper;
import com.campus.skill.service.FabricService;
import com.campus.skill.service.SkillService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SkillServiceImpl extends ServiceImpl<SkillMapper, Skill> implements SkillService {

    @Autowired(required = false)
    private FabricService fabricService;

    @Override
    public void submitSkill(String userId, SkillSubmitDTO dto) {
        Skill skill = new Skill();
        skill.setUserId(userId);
        skill.setSkillName(dto.getSkillName());
        skill.setDescription(dto.getDescription());
        skill.setCertificateUrl(dto.getCertificateUrl());
        skill.setStatus("待审核");
        this.save(skill);

        if (fabricService != null) {
            try {
                fabricService.createSkill(skill);
            } catch (Exception e) {
                log.warn("Fabric上链失败，已保存到数据库: {}", e.getMessage());
            }
        }
    }

    @Override
    public void verifySkill(String teacherId, SkillVerifyDTO dto) {
        Skill skill = this.getById(dto.getSkillId());
        if (skill == null) {
            throw new RuntimeException("技能记录不存在");
        }
        skill.setStatus(dto.getStatus());
        skill.setTeacherId(teacherId);
        skill.setRejectReason(dto.getRejectReason());
        skill.setVerifyDate(LocalDateTime.now());
        this.updateById(skill);

        if (fabricService != null) {
            try {
                fabricService.verifySkill(dto.getSkillId(), teacherId,
                        dto.getStatus(), dto.getRejectReason());
            } catch (Exception e) {
                log.warn("Fabric审核上链失败，已保存到数据库: {}", e.getMessage());
            }
        }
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
        wrapper.eq(Skill::getStatus, "待审核").orderByDesc(Skill::getSubmissionDate);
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
        wrapper.eq(Skill::getStatus, "待审核").orderByDesc(Skill::getSubmissionDate);
        return this.page(new Page<>(page, size), wrapper);
    }

    @Override
    public IPage<Skill> queryAllSkillsPage(long page, long size) {
        LambdaQueryWrapper<Skill> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Skill::getSubmissionDate);
        return this.page(new Page<>(page, size), wrapper);
    }
}
