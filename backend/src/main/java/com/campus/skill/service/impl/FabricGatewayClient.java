package com.campus.skill.service.impl;

import com.alibaba.fastjson.JSON;
import com.campus.skill.entity.Credit;
import com.campus.skill.entity.JobRecord;
import com.campus.skill.entity.Skill;
import com.campus.skill.service.FabricService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hyperledger.fabric.gateway.Contract;
import org.hyperledger.fabric.gateway.ContractException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeoutException;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "fabric.enabled", havingValue = "true")
public class FabricGatewayClient implements FabricService {

    private final Contract contract;

    @Override
    public String createSkill(Skill skill) {
        return submit("CreateSkill", JSON.toJSONString(skill));
    }

    @Override
    public String verifySkill(String skillId, String teacherId, String status, String rejectReason) {
        return submit("VerifySkill", skillId, teacherId, status,
                rejectReason != null ? rejectReason : "");
    }

    @Override
    public String addJobRecord(JobRecord jobRecord) {
        return submit("AddJobRecord", JSON.toJSONString(jobRecord));
    }

    @Override
    public String evaluateUser(String jobId, int score, String comment) {
        return submit("EvaluateUser", jobId, String.valueOf(score),
                comment != null ? comment : "");
    }

    @Override
    public Skill querySkill(String skillId) {
        byte[] result = evaluate("QuerySkill", skillId);
        return result != null ? JSON.parseObject(new String(result, StandardCharsets.UTF_8), Skill.class) : null;
    }

    @Override
    public JobRecord queryJobRecord(String jobId) {
        byte[] result = evaluate("QueryJobRecord", jobId);
        return result != null ? JSON.parseObject(new String(result, StandardCharsets.UTF_8), JobRecord.class) : null;
    }

    @Override
    public Credit queryUserCredit(String userId) {
        byte[] result = evaluate("QueryUserCredit", userId);
        return result != null ? JSON.parseObject(new String(result, StandardCharsets.UTF_8), Credit.class) : null;
    }

    @Override
    public List<Skill> querySkillsByUser(String userId) {
        byte[] result = evaluate("QuerySkillsByUser", userId);
        return result != null ? JSON.parseArray(new String(result, StandardCharsets.UTF_8), Skill.class) : new ArrayList<>();
    }

    @Override
    public List<JobRecord> queryJobsByUser(String userId) {
        byte[] result = evaluate("QueryJobsByUser", userId);
        return result != null ? JSON.parseArray(new String(result, StandardCharsets.UTF_8), JobRecord.class) : new ArrayList<>();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getSkillHistory(String skillId) {
        byte[] result = evaluate("GetSkillHistory", skillId);
        return result != null ? JSON.parseObject(new String(result, StandardCharsets.UTF_8), List.class) : new ArrayList<>();
    }

    private String submit(String fn, String... args) {
        try {
            byte[] result = contract.submitTransaction(fn, args);
            String txId = new String(result, StandardCharsets.UTF_8);
            log.info("[Fabric] {} 上链成功, txId={}", fn, txId);
            return txId;
        } catch (ContractException | TimeoutException | InterruptedException e) {
            log.error("[Fabric] {} 上链失败: {}", fn, e.getMessage());
            throw new RuntimeException("区块链上链失败: " + e.getMessage());
        }
    }

    private byte[] evaluate(String fn, String... args) {
        try {
            return contract.evaluateTransaction(fn, args);
        } catch (ContractException e) {
            log.error("[Fabric] {} 查询失败: {}", fn, e.getMessage());
            return null;
        }
    }
}
