package com.activatenow.controller;

import com.activatenow.dto.DashboardResponse;
import com.activatenow.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /** No auth in the brief: defaults to the seeded student (id 1). */
    @GetMapping("/dashboard")
    public DashboardResponse dashboard(@RequestParam(defaultValue = "1") Long studentId) {
        return dashboardService.getDashboard(studentId);
    }
}
