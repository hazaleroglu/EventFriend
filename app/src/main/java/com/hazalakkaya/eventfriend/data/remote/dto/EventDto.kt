package com.hazalakkaya.eventfriend.data.remote.dto

// ==================== Event ====================
data class CreateEventRequestDto(
    val title: String,
    val description: String? = null,
    val category: String,
    val eventDate: String,
    val eventTime: String,
    val location: String,
    val maxParticipants: Int? = null
)

data class UpdateEventRequestDto(
    val title: String? = null,
    val description: String? = null,
    val category: String? = null,
    val eventDate: String? = null,
    val eventTime: String? = null,
    val location: String? = null,
    val maxParticipants: Int? = null
)

data class EventOwnerResponseDto(
    val id: String,
    val username: String,
    val fullName: String,
    val avatarUrl: String?
)

data class EventResponseDto(
    val id: String,
    val title: String,
    val description: String?,
    val category: String,
    val eventDate: String,
    val eventTime: String,
    val location: String,
    val maxParticipants: Int?,
    val participantCount: Int,
    val createdAt: String,
    val owner: EventOwnerResponseDto
)

data class EventDetailResponseDto(
    val id: String,
    val title: String,
    val description: String?,
    val category: String,
    val eventDate: String,
    val eventTime: String,
    val location: String,
    val maxParticipants: Int?,
    val participantCount: Int,
    val createdAt: String,
    val owner: EventOwnerResponseDto,
    val isParticipating: Boolean,
    val isOwner: Boolean
)