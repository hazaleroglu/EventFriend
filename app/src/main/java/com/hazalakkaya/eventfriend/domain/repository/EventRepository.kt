package com.hazalakkaya.eventfriend.domain.repository

import com.hazalakkaya.eventfriend.domain.model.Event
import com.hazalakkaya.eventfriend.domain.model.EventDetail
import com.hazalakkaya.eventfriend.domain.model.Page

interface EventRepository {
    suspend fun createEvent(
        title: String,
        description: String?,
        category: String,
        eventDate: String,
        eventTime: String,
        location: String,
        maxParticipants: Int?
    ): Result<Event>

    suspend fun getEvent(eventId: String): Result<EventDetail>
    suspend fun listEvents(category: String? = null, date: String? = null, page: Int = 0, size: Int = 20): Result<Page<Event>>
    suspend fun updateEvent(eventId: String, title: String?, description: String?, category: String?, eventDate: String?, eventTime: String?, location: String?, maxParticipants: Int?): Result<Event>
    suspend fun deleteEvent(eventId: String): Result<Unit>
    suspend fun joinEvent(eventId: String): Result<Unit>
    suspend fun leaveEvent(eventId: String): Result<Unit>
    suspend fun getFeed(page: Int = 0, size: Int = 20): Result<Page<Event>>
    suspend fun searchEvents(query: String, category: String? = null, page: Int = 0, size: Int = 20): Result<Page<Event>>
}