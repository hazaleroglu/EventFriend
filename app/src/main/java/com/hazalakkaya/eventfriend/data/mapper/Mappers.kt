package com.hazalakkaya.eventfriend.data.mapper

import com.hazalakkaya.eventfriend.data.remote.dto.AuthResponseDto
import com.hazalakkaya.eventfriend.data.remote.dto.EventDetailResponseDto
import com.hazalakkaya.eventfriend.data.remote.dto.EventOwnerResponseDto
import com.hazalakkaya.eventfriend.data.remote.dto.EventResponseDto
import com.hazalakkaya.eventfriend.data.remote.dto.NotificationResponseDto
import com.hazalakkaya.eventfriend.data.remote.dto.PageResponseDto
import com.hazalakkaya.eventfriend.data.remote.dto.PublicUserResponseDto
import com.hazalakkaya.eventfriend.data.remote.dto.UserResponseDto
import com.hazalakkaya.eventfriend.domain.model.AuthResult
import com.hazalakkaya.eventfriend.domain.model.Event
import com.hazalakkaya.eventfriend.domain.model.EventDetail
import com.hazalakkaya.eventfriend.domain.model.EventOwner
import com.hazalakkaya.eventfriend.domain.model.Notification
import com.hazalakkaya.eventfriend.domain.model.NotificationType
import com.hazalakkaya.eventfriend.domain.model.Page
import com.hazalakkaya.eventfriend.domain.model.PublicUser
import com.hazalakkaya.eventfriend.domain.model.User

// ==================== User Mappers ====================
fun UserResponseDto.toDomain(): User = User(
    id = id,
    fullName = fullName,
    username = username,
    email = email,
    avatarUrl = avatarUrl,
    birthday = birthday,
    phoneNumber = phoneNumber,
    createdAt = createdAt,
    interests = interests
)

fun PublicUserResponseDto.toDomain(): PublicUser = PublicUser(
    id = id,
    fullName = fullName,
    username = username,
    avatarUrl = avatarUrl,
    createdAt = createdAt,
    interests = interests
)

// ==================== Auth Mappers ====================
fun AuthResponseDto.toDomain(): AuthResult = AuthResult(
    user = user.toDomain(),
    accessToken = accessToken,
    refreshToken = refreshToken,
    expiresIn = expiresIn
)

// ==================== Event Mappers ====================
fun EventOwnerResponseDto.toDomain(): EventOwner = EventOwner(
    id = id,
    username = username,
    fullName = fullName,
    avatarUrl = avatarUrl
)

fun EventResponseDto.toDomain(): Event = Event(
    id = id,
    title = title,
    description = description,
    category = category,
    eventDate = eventDate,
    eventTime = eventTime,
    location = location,
    maxParticipants = maxParticipants,
    participantCount = participantCount,
    createdAt = createdAt,
    owner = owner.toDomain()
)

fun EventDetailResponseDto.toDomain(): EventDetail = EventDetail(
    id = id,
    title = title,
    description = description,
    category = category,
    eventDate = eventDate,
    eventTime = eventTime,
    location = location,
    maxParticipants = maxParticipants,
    participantCount = participantCount,
    createdAt = createdAt,
    owner = owner.toDomain(),
    isParticipating = isParticipating,
    isOwner = isOwner
)

// ==================== Notification Mappers ====================
fun NotificationResponseDto.toDomain(): Notification = Notification(
    id = id,
    title = title,
    message = message,
    type = try { NotificationType.valueOf(type) } catch (e: Exception) { NotificationType.UNKNOWN },
    referenceId = referenceId,
    isRead = isRead,
    createdAt = createdAt
)

// ==================== Page Mapper ====================
fun <T, R> PageResponseDto<T>.toDomain(mapper: (T) -> R): Page<R> = Page(
    content = content.map(mapper),
    page = page,
    size = size,
    totalElements = totalElements,
    totalPages = totalPages
)
