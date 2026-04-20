package com.cognizant.report.client;

import com.cognizant.report.dto.ComplianceDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@FeignClient(name = "tourismgov-app")
public interface ComplianceClient {
    @GetMapping("/tourismgov/v1/compliance")
    List<ComplianceDTO> getAllComplianceRecords();
}
