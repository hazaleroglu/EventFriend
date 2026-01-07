package com.hazalakkaya.eventfriend.domain.model

// Notification Domain Model
data class Notification(
    val id: String,
    val title: String,
    val message: String,
    val type: NotificationType,
    val referenceId: String?,
    val isRead: Boolean,
    val createdAt: String
)

enum class NotificationType {
    EVENT_JOINED, EVENT_LEFT, EVENT_UPDATED, EVENT_CANCELLED, NEW_PARTICIPANT, REMINDER, UNKNOWN
}