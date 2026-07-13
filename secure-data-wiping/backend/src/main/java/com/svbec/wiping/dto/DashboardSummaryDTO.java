package com.svbec.wiping.dto;

import lombok.*;

import java.util.List;
import java.util.Map;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DashboardSummaryDTO {
    private Long totalUsers;
    private Long totalDevices;
    private Long pendingVerification;
    private Long certificatesIssued;
    private Long completedJobs;
    private Long rejectedJobs;
    private Map<String, Long> jobsByStandard;
    private List<WipeJobDTO> recentTransactions;
}
