package com.cognizant.notification.controller;

import com.cognizant.notification.dto.NotificationRequestDTO;
import com.cognizant.notification.dto.NotificationResponseDTO;
import com.cognizant.notification.enums.NotificationCategory;
import com.cognizant.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

   
    @PostMapping("/create")
    public ResponseEntity<NotificationResponseDTO> create(
            @Valid @RequestBody NotificationRequestDTO request) {

        NotificationResponseDTO response = notificationService.create(request);


        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

   
    @GetMapping
    public ResponseEntity<List<NotificationResponseDTO>> getAll(
            @RequestParam Long userId) {

        return ResponseEntity.ok(notificationService.getAll(userId));
    }
    
    @GetMapping("/user/{userId}/{category}")
    public ResponseEntity<List<NotificationResponseDTO>> getNotificationsByCategory(
            @PathVariable Long userId,
            @PathVariable NotificationCategory category) {
        
        List<NotificationResponseDTO> notifications = 
            notificationService.getByCategory(userId, category);
            
        return ResponseEntity.ok(notifications);
    }


   
    @GetMapping("/unread")
    public ResponseEntity<List<NotificationResponseDTO>> getUnread(
            @RequestParam Long userId) {

        return ResponseEntity.ok(notificationService.getUnread(userId));
    }

   
    @PutMapping("/{id}/read")
    public ResponseEntity<NotificationResponseDTO> markAsRead(
            @PathVariable Long id,
            @RequestParam Long userId) {

        return ResponseEntity.ok(notificationService.markAsRead(id, userId));
    }
    
    @PostMapping("/broadcast")
    public ResponseEntity<String> broadcast(@Valid @RequestBody NotificationRequestDTO request) {
        
       
        notificationService.sendGlobalNotification(request);
        
        return ResponseEntity.ok("Global Broadcast Successful! Every user has been notified.");
    }
}

