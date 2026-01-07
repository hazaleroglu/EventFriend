package com.hazalakkaya.eventfriend.data.remote.dto

// ==================== Notification ====================
data class NotificationResponseDto(
    val id: String,
    val title: String,
    val message: String,
    val type: String,
    val referenceId: String?,
    val isRead: Boolean,
    val createdAt: String
)

data class UnreadCountResponseDto(
    val count: Long
)