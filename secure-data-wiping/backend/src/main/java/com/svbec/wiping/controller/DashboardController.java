package com.svbec.wiping.controller;

import com.svbec.wiping.dto.DashboardSummaryDTO;
import com.svbec.wiping.entity.Role;
import com.svbec.wiping.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryDTO> summary(Authentication auth) {
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + Role.ADMIN.name()));
        boolean isAuditor = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + Role.AUDITOR.name()));

        if (isAdmin) {
            return ResponseEntity.ok(dashboardService.getAdminSummary());
        } else if (isAuditor) {
            return ResponseEntity.ok(dashboardService.getAuditorSummary(auth.getName()));
        } else {
            return ResponseEntity.ok(dashboardService.getTechnicianSummary(auth.getName()));
        }
    }
}
