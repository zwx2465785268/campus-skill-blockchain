package com.campus.skill.service.impl;

import com.campus.skill.entity.Credit;
import com.campus.skill.entity.JobRecord;
import com.campus.skill.entity.Skill;
import com.campus.skill.service.FabricService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@ConditionalOnProperty(name = "fabric.enabled", havingValue = "false", matchIfMissing = true)
public class MockFabricService implements FabricService {

    @Override
    public String createSkill(Skill skill) {
        log.info("[MockFabric] 创建技能上链: skillId={}, name={}", skill.getSkillId(), skill.getSkillName());
        return "mock-tx-skill-" + System.currentTimeMillis();
    }

    @Override
    public String verifySkill(String skillId, String teacherId, String status, String rejectReason) {
        log.info("[MockFabric] 审核技能上链: skillId={}, status={}", skillId, status);
        return "mock-tx-verify-" + System.currentTimeMillis();
    }

    @Override
    public String schoolVerifySkill(String skillId, String reviewerId, String status, String rejectReason) {
        log.info("[MockFabric] 校级审核技能上链: skillId={}, status={}", skillId, status);
        return "mock-tx-school-verify-" + System.currentTimeMillis();
    }

    @Override
    public String addJobRecord(JobRecord jobRecord) {
        log.info("[MockFabric] 兼职记录上链: jobId={}, title={}", jobRecord.getJobId(), jobRecord.getJobTitle());
        return "mock-tx-job-" + System.currentTimeMillis();
    }

    @Override
    public String evaluateUser(String jobId, int score, String comment) {
        log.info("[MockFabric] 评价上链: jobId={}, score={}", jobId, score);
        return "mock-tx-evaluate-" + System.currentTimeMillis();
    }

    @Override
    public Skill querySkill(String skillId) {
        log.info("[MockFabric] 查询技能链上: skillId={}", skillId);
        return null;
    }

    @Override
    public JobRecord queryJobRecord(String jobId) {
        log.info("[MockFabric] 查询兼职链上: jobId={}", jobId);
        return null;
    }

    @Override
    public Credit queryUserCredit(String userId) {
        log.info("[MockFabric] 查询信用链上: userId={}", userId);
        return null;
    }

    @Override
    public List<Skill> querySkillsByUser(String userId) {
        log.info("[MockFabric] 查询用户技能链上: userId={}", userId);
        return new ArrayList<>();
    }

    @Override
    public List<JobRecord> queryJobsByUser(String userId) {
        log.info("[MockFabric] 查询用户兼职链上: userId={}", userId);
        return new ArrayList<>();
    }

    @Override
    public List<Map<String, Object>> getSkillHistory(String skillId) {
        log.info("[MockFabric] 查询技能历史链上: skillId={}", skillId);
        return new ArrayList<>();
    }
}
