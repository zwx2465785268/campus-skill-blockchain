package com.campus.skill.service;

import com.campus.skill.entity.Credit;
import com.campus.skill.entity.JobRecord;
import com.campus.skill.entity.Skill;

import java.util.List;
import java.util.Map;

public interface FabricService {

    String createSkill(Skill skill);

    String verifySkill(String skillId, String teacherId, String status, String rejectReason);

    String schoolVerifySkill(String skillId, String reviewerId, String status, String rejectReason);

    String addJobRecord(JobRecord jobRecord);

    String evaluateUser(String jobId, int score, String comment);

    Skill querySkill(String skillId);

    JobRecord queryJobRecord(String jobId);

    Credit queryUserCredit(String userId);

    List<Skill> querySkillsByUser(String userId);

    List<JobRecord> queryJobsByUser(String userId);

    List<Map<String, Object>> getSkillHistory(String skillId);
}
