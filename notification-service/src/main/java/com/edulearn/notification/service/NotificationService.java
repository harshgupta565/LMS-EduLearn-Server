package com.edulearn.notification.service;

import com.edulearn.notification.dto.BulkNotificationRequest;
import com.edulearn.notification.dto.NotificationRequest;
import com.edulearn.notification.entity.Notification;

import java.util.List;

public interface NotificationService {

    Notification sendNotification(NotificationRequest request);

    List<Notification> sendBulkNotification(BulkNotificationRequest request);

    void markAsRead(Long notificationId, Long callerUserId);

    void markAllRead(Long userId, Long callerUserId);

    List<Notification> getByUser(Long userId, Long callerUserId);

    List<Notification> getUnreadByUser(Long userId, Long callerUserId);

    long getUnreadCount(Long userId, Long callerUserId);

    void deleteNotification(Long notificationId, Long callerUserId);

    List<Notification> getAllNotifications();

    void sendEmailAlert(String toEmail, String subject, String body);
}