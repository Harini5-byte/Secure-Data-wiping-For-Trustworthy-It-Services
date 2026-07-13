package com.svbec.wiping.service;

import com.svbec.wiping.dto.DashboardSummaryDTO;

public interface DashboardService {
    DashboardSummaryDTO getAdminSummary();
    DashboardSummaryDTO getAuditorSummary(String username);
    DashboardSummaryDTO getTechnicianSummary(String username);
}
