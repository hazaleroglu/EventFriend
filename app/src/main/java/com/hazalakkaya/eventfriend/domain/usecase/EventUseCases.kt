package com.hazalakkaya.eventfriend.domain.usecase

import com.hazalakkaya.eventfriend.domain.model.Event
import com.hazalakkaya.eventfriend.domain.model.EventDetail
import com.hazalakkaya.eventfriend.domain.model.Page
import com.hazalakkaya.eventfriend.domain.repository.EventRepository
import jakarta.inject.Inject

class CreateEventUseCase @Inject constructor(
    private val eventRepository: EventRepository
) {
    suspend operator fun invoke(
        title: String,
        description: String?,
        category: String,
        eventDate: String,
        eventTime: String,
        location: String,
        maxParticipants: Int?
    ): Result<Event> {
        if (title.isBlank()) return Result.failure(IllegalArgumentException("Title is required"))
        if (category.isBlank()) return Result.failure(IllegalArgumentException("Category is required"))
        if (location.isBlank()) return Result.failure(IllegalArgumentException("Location is required"))

        return eventRepository.createEvent(title, description, category, eventDate, eventTime, location, maxParticipants)
    }
}

class GetEventUseCase @Inject constructor(
    private val eventRepository: EventRepository
) {
    suspend operator fun invoke(eventId: String): Result<EventDetail> = eventRepository.getEvent(eventId)
}

class GetEventsUseCase @Inject constructor(
    private val eventRepository: EventRepository
) {
    suspend operator fun invoke(
        category: String? = null,
        date: String? = null,
        page: Int = 0,
        size: Int = 20
    ): Result<Page<Event>> = eventRepository.listEvents(category, date, page, size)
}

class GetFeedUseCase @Inject constructor(
    private val eventRepository: EventRepository
) {
    suspend operator fun invoke(page: Int = 0, size: Int = 20): Result<Page<Event>> = eventRepository.getFeed(page, size)
}

class SearchEventsUseCase @Inject constructor(
    private val eventRepository: EventRepository
) {
    suspend operator fun invoke(
        query: String,
        category: String? = null,
        page: Int = 0,
        size: Int = 20
    ): Result<Page<Event>> {
        if (query.length < 3) return Result.failure(IllegalArgumentException("Search query must be at least 3 characters"))
        return eventRepository.searchEvents(query, category, page, size)
    }
}

class JoinEventUseCase @Inject constructor(
    private val eventRepository: EventRepository
) {
    suspend operator fun invoke(eventId: String): Result<Unit> = eventRepository.joinEvent(eventId)
}

class LeaveEventUseCase @Inject constructor(
    private val eventRepository: EventRepository
) {
    suspend operator fun invoke(eventId: String): Result<Unit> = eventRepository.leaveEvent(eventId)
}

class DeleteEventUseCase @Inject constructor(
    private val eventRepository: EventRepository
) {
    suspend operator fun invoke(eventId: String): Result<Unit> = eventRepository.deleteEvent(eventId)
}