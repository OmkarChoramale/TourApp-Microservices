package com.cognizant.report.client;

import com.cognizant.report.dto.EventDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@FeignClient(name = "tourismgov-app")
public interface EventClient {
    @GetMapping("/tourismgov/v1/events")
    List<EventDTO> getAllEvents();
}
