package com.svbec.wiping.service.impl;

import com.svbec.wiping.dto.DashboardSummaryDTO;
import com.svbec.wiping.dto.WipeJobDTO;
import com.svbec.wiping.entity.JobStatus;
import com.svbec.wiping.entity.User;
import com.svbec.wiping.entity.WipeJob;
import com.svbec.wiping.entity.WipeStandard;
import com.svbec.wiping.exception.ResourceNotFoundException;
import com.svbec.wiping.repository.*;
import com.svbec.wiping.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final UserRepository userRepository;
    private final DeviceRepository deviceRepository;
    private final WipeJobRepository wipeJobRepository;
    private final CertificateRepository certificateRepository;

    @Override
    public DashboardSummaryDTO getAdminSummary() {
        Map<String, Long> byStandard = new HashMap<>();
        for (WipeStandard s : WipeStandard.values()) {
            byStandard.put(s.name(), wipeJobRepository.findAll().stream()
                    .filter(j -> j.getWipeStandard() == s).count());
        }

        return DashboardSummaryDTO.builder()
                .totalUsers(userRepository.count())
                .totalDevices(deviceRepository.count())
                .pendingVerification(wipeJobRepository.countByStatus(JobStatus.COMPLETED))
                .certificatesIssued(certificateRepository.count())
                .completedJobs(wipeJobRepository.countByStatus(JobStatus.VERIFIED))
                .rejectedJobs(wipeJobRepository.countByStatus(JobStatus.REJECTED))
                .jobsByStandard(byStandard)
                .recentTransactions(recentJobs())
                .build();
    }

    @Override
    public DashboardSummaryDTO getAuditorSummary(String username) {
        return DashboardSummaryDTO.builder()
                .pendingVerification(wipeJobRepository.countByStatus(JobStatus.COMPLETED))
                .completedJobs(wipeJobRepository.countByStatus(JobStatus.VERIFIED))
                .rejectedJobs(wipeJobRepository.countByStatus(JobStatus.REJECTED))
                .recentTransactions(recentJobs())
                .build();
    }

    @Override
    public DashboardSummaryDTO getTechnicianSummary(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        List<WipeJob> myJobs = wipeJobRepository.findByRequestedBy(user);

        return DashboardSummaryDTO.builder()
                .totalDevices((long) myJobs.size())
                .pendingVerification(myJobs.stream().filter(j -> j.getStatus() == JobStatus.COMPLETED).count())
                .completedJobs(myJobs.stream().filter(j -> j.getStatus() == JobStatus.VERIFIED).count())
                .rejectedJobs(myJobs.stream().filter(j -> j.getStatus() == JobStatus.REJECTED).count())
                .recentTransactions(myJobs.stream().map(this::toDto).collect(Collectors.toList()))
                .build();
    }

    private List<WipeJobDTO> recentJobs() {
        return wipeJobRepository.findTop10ByOrderByCreatedDateDesc().stream()
                .map(this::toDto).collect(Collectors.toList());
    }

    private WipeJobDTO toDto(WipeJob j) {
        return WipeJobDTO.builder()
                .id(j.getId())
                .deviceId(j.getDevice().getId())
                .deviceSerialNumber(j.getDevice().getSerialNumber())
                .wipeStandard(j.getWipeStandard())
                .status(j.getStatus())
                .passesCompleted(j.getPassesCompleted())
                .requestedByUsername(j.getRequestedBy().getUsername())
                .createdDate(j.getCreatedDate())
                .build();
    }
}
