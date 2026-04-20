package com.cognizant.notification.service;

import com.cognizant.notification.dto.NotificationRequestDTO;
import com.cognizant.notification.dto.NotificationResponseDTO;
import com.cognizant.notification.enums.NotificationCategory;

import java.util.List;

public interface NotificationService {

    NotificationResponseDTO create(NotificationRequestDTO request);

    List<NotificationResponseDTO> getAll(Long userId);

    List<NotificationResponseDTO> getUnread(Long userId);

    NotificationResponseDTO markAsRead(Long notificationId, Long userId);
    
    List<NotificationResponseDTO> getByCategory(Long userId, NotificationCategory category);
    
    void sendGlobalNotification(NotificationRequestDTO request);
}
