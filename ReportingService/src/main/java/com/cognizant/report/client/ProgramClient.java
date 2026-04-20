package com.cognizant.report.client;

import com.cognizant.report.dto.ProgramDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@FeignClient(name = "tourismgov-app")
public interface ProgramClient {
    @GetMapping("/tourismgov/v1/programs")
    List<ProgramDTO> getAllPrograms();
}
