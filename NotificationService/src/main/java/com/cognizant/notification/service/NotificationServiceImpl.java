package com.cognizant.notification.service;

import com.cognizant.notification.dto.NotificationRequestDTO;
import com.cognizant.notification.dto.NotificationResponseDTO;
import com.cognizant.notification.dto.UserDTO;
import com.cognizant.notification.model.Notification;
import com.cognizant.notification.enums.NotificationCategory;
import com.cognizant.notification.enums.NotificationStatus;
import com.cognizant.notification.enums.Role;
import com.cognizant.notification.exception.ResourceNotFoundException;
import com.cognizant.notification.repository.NotificationRepository;
import com.cognizant.notification.client.UserClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserClient userClient;
    private final EmailService emailService;

    @Override
    @Transactional
    public NotificationResponseDTO create(NotificationRequestDTO request) {
        UserDTO user = fetchUser(request.getUserId());

        Notification notification = Notification.builder()
                .userId(user.getUserId())
                .entityId(request.getEntityId())
                .subject(request.getSubject())
                .message(request.getMessage())
                .category(request.getCategory())
                .status(NotificationStatus.UNREAD)
                .build();

        Notification savedNotification = notificationRepository.saveAndFlush(notification);

        try {
            emailService.sendNotificationEmail(user.getEmail(), user.getName(), request.getSubject(), request.getMessage());
        } catch (Exception e) {
            log.error("EMAIL FAILED for user {}: {}. Notification is still saved in DB.", user.getEmail(), e.getMessage());
        }

        return toDTO(savedNotification, user.getName());
    }

    @Override
    @Transactional
    public void sendGlobalNotification(NotificationRequestDTO request) {
        UserDTO sender = fetchUser(request.getUserId());
        if (sender.getRole() == Role.TOURIST) {
            log.warn("Security Alert: User {} (TOURIST) attempted to send a global broadcast.", sender.getUserId());
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, 
                "Access Denied: Tourists are not authorized to send global announcements."
            );
        }

        List<UserDTO> allUsers = userClient.getAllUsers();
        log.info("Starting Global Broadcast for {} users.", allUsers.size());

        List<Notification> batch = allUsers.stream()
            .map(user -> Notification.builder()
                .userId(user.getUserId())
                .subject(request.getSubject())
                .message(request.getMessage())
                .category(request.getCategory())
                .entityId(request.getEntityId() != null ? request.getEntityId() : 0L)
                .status(NotificationStatus.UNREAD)
                .build())
            .toList();

        notificationRepository.saveAll(batch);
        notificationRepository.flush();

        allUsers.forEach(user -> sendEmailSafely(user, request.getSubject(), request.getMessage()));
        log.info("Global Broadcast completed successfully.");
    }

    private void sendEmailSafely(UserDTO user, String subject, String message) {
        try {
            emailService.sendNotificationEmail(user.getEmail(), user.getName(), subject, message);
        } catch (Exception e) {
            log.error("EMAIL FAILED for user {}: {}. Database notification is still saved.", user.getEmail(), e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponseDTO> getAll(Long userId) {
        verifyUserExists(userId);
        UserDTO user = fetchUser(userId);
        return notificationRepository.findByUserIdOrderByCreatedDateDesc(userId)
                .stream()
                .map(n -> toDTO(n, user.getName()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponseDTO> getUnread(Long userId) {
        verifyUserExists(userId);
        UserDTO user = fetchUser(userId);
        return notificationRepository
                .findByUserIdAndStatusOrderByCreatedDateDesc(userId, NotificationStatus.UNREAD)
                .stream()
                .map(n -> toDTO(n, user.getName()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public NotificationResponseDTO markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository
                .findByNotificationIdAndUserId(notificationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", notificationId));

        notification.setStatus(NotificationStatus.READ);
        UserDTO user = fetchUser(userId);
        return toDTO(notificationRepository.save(notification), user.getName());
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponseDTO> getByCategory(Long userId, NotificationCategory category) {
        verifyUserExists(userId);
        UserDTO user = fetchUser(userId);
        return notificationRepository
                .findByUserIdAndCategoryOrderByCreatedDateDesc(userId, category)
                .stream()
                .map(n -> toDTO(n, user.getName()))
                .collect(Collectors.toList());
    }

    private UserDTO fetchUser(Long userId) {
        List<UserDTO> allUsers = userClient.getAllUsers();
        return allUsers.stream().filter(u -> u.getUserId().equals(userId)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    private void verifyUserExists(Long userId) {
        fetchUser(userId);
    }

    private NotificationResponseDTO toDTO(Notification notification, String userName) {
        return NotificationResponseDTO.builder()
                .notificationId(notification.getNotificationId())
                .userId(notification.getUserId())
                .userName(userName)
                .entityId(notification.getEntityId())
                .subject(notification.getSubject())
                .message(notification.getMessage())
                .category(notification.getCategory())
                .status(notification.getStatus())
                .createdDate(notification.getCreatedDate())
                .build();
    }
}
