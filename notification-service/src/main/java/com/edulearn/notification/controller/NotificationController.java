package com.edulearn.notification.controller;

import com.edulearn.notification.dto.BulkNotificationRequest;
import com.edulearn.notification.dto.NotificationRequest;
import com.edulearn.notification.entity.Notification;
import com.edulearn.notification.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    // POST /api/notifications/send — Instructor/Admin only (SecurityConfig)
    @PostMapping("/send")
    public ResponseEntity<Notification> sendNotification(
            @Valid @RequestBody NotificationRequest request) {
        return ResponseEntity.ok(notificationService.sendNotification(request));
    }

    // POST /api/notifications/send-bulk — Instructor/Admin only (SecurityConfig)
    @PostMapping("/send-bulk")
    public ResponseEntity<List<Notification>> sendBulk(
            @Valid @RequestBody BulkNotificationRequest request) {
        return ResponseEntity.ok(notificationService.sendBulkNotification(request));
    }

    // GET /api/notifications/user/{userId} — own notifications only
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Notification>> getByUser(
            @PathVariable Long userId,
            Authentication authentication) {
        Long callerUserId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(notificationService.getByUser(userId, callerUserId));
    }

    // GET /api/notifications/user/{userId}/unread — own notifications only
    @GetMapping("/user/{userId}/unread")
    public ResponseEntity<List<Notification>> getUnread(
            @PathVariable Long userId,
            Authentication authentication) {
        Long callerUserId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(notificationService.getUnreadByUser(userId, callerUserId));
    }

    // GET /api/notifications/user/{userId}/count — own count only
    @GetMapping("/user/{userId}/count")
    public ResponseEntity<Long> getUnreadCount(
            @PathVariable Long userId,
            Authentication authentication) {
        Long callerUserId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(notificationService.getUnreadCount(userId, callerUserId));
    }

    // PUT /api/notifications/{notificationId}/read — own notification only
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<String> markAsRead(
            @PathVariable Long notificationId,
            Authentication authentication) {
        Long callerUserId = (Long) authentication.getCredentials();
        notificationService.markAsRead(notificationId, callerUserId);
        return ResponseEntity.ok("Notification marked as read!");
    }

    // PUT /api/notifications/user/{userId}/read-all — own notifications only
    @PutMapping("/user/{userId}/read-all")
    public ResponseEntity<String> markAllRead(
            @PathVariable Long userId,
            Authentication authentication) {
        Long callerUserId = (Long) authentication.getCredentials();
        notificationService.markAllRead(userId, callerUserId);
        return ResponseEntity.ok("All notifications marked as read!");
    }

    // DELETE /api/notifications/{notificationId} — own notification only
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<String> deleteNotification(
            @PathVariable Long notificationId,
            Authentication authentication) {
        Long callerUserId = (Long) authentication.getCredentials();
        notificationService.deleteNotification(notificationId, callerUserId);
        return ResponseEntity.ok("Notification deleted!");
    }

    // GET /api/notifications/all — Admin only (SecurityConfig)
    @GetMapping("/all")
    public ResponseEntity<List<Notification>> getAll() {
        return ResponseEntity.ok(notificationService.getAllNotifications());
    }

    // POST /api/notifications/email — Admin only (SecurityConfig)
    @PostMapping("/email")
    public ResponseEntity<String> sendEmail(
            @RequestParam String toEmail,
            @RequestParam String subject,
            @RequestParam String body) {
        notificationService.sendEmailAlert(toEmail, subject, body);
        return ResponseEntity.ok("Email sent successfully!");
    }
}