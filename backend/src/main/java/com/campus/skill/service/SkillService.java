package com.campus.skill.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.skill.dto.SkillSubmitDTO;
import com.campus.skill.dto.SkillVerifyDTO;
import com.campus.skill.entity.Skill;

import java.util.List;

public interface SkillService extends IService<Skill> {
    void submitSkill(String userId, SkillSubmitDTO dto);
    void verifySkill(String teacherId, SkillVerifyDTO dto);
    void schoolVerifySkill(String reviewerId, SkillVerifyDTO dto);
    List<Skill> queryStudentSkills(String userId);
    List<Skill> queryPendingSkills();
    List<Skill> queryPendingSchoolSkills();
    List<Skill> queryApprovedSkills();
    IPage<Skill> queryStudentSkillsPage(String userId, long page, long size);
    IPage<Skill> queryPendingSkillsPage(long page, long size);
    IPage<Skill> queryPendingSkillsByTeacher(String teacherId, long page, long size);
    IPage<Skill> queryPendingSchoolSkillsPage(long page, long size);
    IPage<Skill> queryApprovedSkillsPage(long page, long size);
    IPage<Skill> queryAllSkillsPage(long page, long size);
}
