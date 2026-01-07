package com.hazalakkaya.eventfriend.domain.repository

import com.hazalakkaya.eventfriend.domain.model.Notification
import com.hazalakkaya.eventfriend.domain.model.Page

interface NotificationRepository {
    suspend fun getNotifications(page: Int = 0, size: Int = 20): Result<Page<Notification>>
    suspend fun getUnreadCount(): Result<Long>
    suspend fun markAsRead(notificationId: String): Result<Unit>
    suspend fun markAllAsRead(): Result<Unit>
}