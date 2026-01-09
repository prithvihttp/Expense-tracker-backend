package com.hcl.expensetracker.controller;

import com.hcl.expensetracker.dto.PnLSummaryResponse;
import com.hcl.expensetracker.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/pnl")
    public PnLSummaryResponse getPnL(Authentication authentication) {
        return dashboardService.getPnL(authentication.getName());
    }
}
