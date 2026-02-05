package com.hazalakkaya.eventfriend.domain.model

// Event Domain Models
data class Event(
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
    val owner: EventOwner
)

data class EventOwner(
    val id: String,
    val username: String,
    val fullName: String,
    val avatarUrl: String?
)

data class EventDetail(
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
    val owner: EventOwner,
    val isParticipating: Boolean,
    val isOwner: Boolean
)