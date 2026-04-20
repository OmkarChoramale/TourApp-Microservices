package com.cognizant.report.client;

import com.cognizant.report.dto.NotificationDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

@FeignClient(name = "notification-service")
public interface NotificationClient {
    @GetMapping("/notifications/unread")
    List<NotificationDTO> getUnreadNotifications(@RequestParam("userId") Long userId);
}
