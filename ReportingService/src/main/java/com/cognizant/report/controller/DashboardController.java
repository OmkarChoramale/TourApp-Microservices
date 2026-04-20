package com.cognizant.report.controller;

import com.cognizant.report.dto.DashboardDTO;
import com.cognizant.report.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    
    @GetMapping("/stats")
    public ResponseEntity<DashboardDTO> getDashboardStats(
            @RequestParam String role, 
            @RequestParam Long userId) {
        
        return ResponseEntity.ok(dashboardService.getDashboardMetrics(role, userId));
    }
}
