package com.campus.skill.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class AdminStatsDTO {
    private long totalUsers;
    private long totalSkills;
    private long totalJobs;
    private long pendingSkills;
    private List<Map<String, Object>> skillStatusDistribution;
    private List<Map<String, Object>> roleDistribution;
    private List<Map<String, Object>> creditDistribution;
    private long approvedSkills;
    private long rejectedSkills;
}
