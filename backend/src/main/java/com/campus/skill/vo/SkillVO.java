package com.campus.skill.vo;

import com.campus.skill.entity.Skill;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SkillVO {
    private String skillId;
    private String userId;
    private String studentUsername;
    private String skillName;
    private String description;
    private String certificateUrl;
    private String imageUrl;
    private String status;
    private String teacherId;
    private String teacherUsername;
    private String rejectReason;
    private LocalDateTime teacherVerifyDate;
    private String schoolReviewerId;
    private String schoolRejectReason;
    private LocalDateTime schoolVerifyDate;
    private String txId;
    private LocalDateTime submissionDate;
    private LocalDateTime verifyDate;
    private LocalDateTime createTime;

    public static SkillVO fromSkill(Skill skill) {
        SkillVO vo = new SkillVO();
        vo.setSkillId(skill.getSkillId());
        vo.setUserId(skill.getUserId());
        vo.setSkillName(skill.getSkillName());
        vo.setDescription(skill.getDescription());
        vo.setCertificateUrl(skill.getCertificateUrl());
        vo.setImageUrl(skill.getImageUrl());
        vo.setStatus(skill.getStatus());
        vo.setTeacherId(skill.getTeacherId());
        vo.setRejectReason(skill.getRejectReason());
        vo.setTeacherVerifyDate(skill.getTeacherVerifyDate());
        vo.setSchoolReviewerId(skill.getSchoolReviewerId());
        vo.setSchoolRejectReason(skill.getSchoolRejectReason());
        vo.setSchoolVerifyDate(skill.getSchoolVerifyDate());
        vo.setTxId(skill.getTxId());
        vo.setSubmissionDate(skill.getSubmissionDate());
        vo.setVerifyDate(skill.getVerifyDate());
        vo.setCreateTime(skill.getCreateTime());
        return vo;
    }
}
