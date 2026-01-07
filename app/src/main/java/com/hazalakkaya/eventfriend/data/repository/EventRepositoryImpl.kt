package com.hazalakkaya.eventfriend.data.repository

import com.hazalakkaya.eventfriend.data.mapper.toDomain
import com.hazalakkaya.eventfriend.data.remote.api.ApiService
import com.hazalakkaya.eventfriend.data.remote.dto.CreateEventRequestDto
import com.hazalakkaya.eventfriend.data.remote.dto.UpdateEventRequestDto
import com.hazalakkaya.eventfriend.domain.model.Event
import com.hazalakkaya.eventfriend.domain.model.EventDetail
import com.hazalakkaya.eventfriend.domain.model.Page
import com.hazalakkaya.eventfriend.domain.repository.EventRepository
import javax.inject.Inject

class EventRepositoryImpl @Inject constructor(
    private val api: ApiService
) : EventRepository {

    override suspend fun createEvent(
        title: String,
        description: String?,
        category: String,
        eventDate: String,
        eventTime: String,
        location: String,
        maxParticipants: Int?
    ): Result<Event> = safeApiCall {
        val request = CreateEventRequestDto(
            title,
            description,
            category,
            eventDate,
            eventTime,
            location,
            maxParticipants
        )
        val response = api.createEvent(request)
        val body = response.body()

        if (response.isSuccessful && body?.success == true && body.data != null) {
            body.data.toDomain()
        } else {
            throw Exception(body?.message ?: "Failed to create event")
        }
    }

    override suspend fun getEvent(eventId: String): Result<EventDetail> = safeApiCall {
        val response = api.getEvent(eventId)
        val body = response.body()

        if (response.isSuccessful && body?.success == true && body.data != null) {
            body.data.toDomain()
        } else {
            throw Exception(body?.message ?: "Event not found")
        }
    }

    override suspend fun listEvents(category: String?, date: String?, page: Int, size: Int): Result<Page<Event>> = safeApiCall {
        val response = api.listEvents(category, date, page, size)
        val body = response.body()

        if (response.isSuccessful && body?.success == true && body.data != null) {
            body.data.toDomain { it.toDomain() }
        } else {
            throw Exception(body?.message ?: "Failed to list events")
        }
    }

    override suspend fun updateEvent(
        eventId: String,
        title: String?,
        description: String?,
        category: String?,
        eventDate: String?,
        eventTime: String?,
        location: String?,
        maxParticipants: Int?
    ): Result<Event> = safeApiCall {
        val request = UpdateEventRequestDto(
            title,
            description,
            category,
            eventDate,
            eventTime,
            location,
            maxParticipants
        )
        val response = api.updateEvent(eventId, request)
        val body = response.body()

        if (response.isSuccessful && body?.success == true && body.data != null) {
            body.data.toDomain()
        } else {
            throw Exception(body?.message ?: "Failed to update event")
        }
    }

    override suspend fun deleteEvent(eventId: String): Result<Unit> = safeApiCall {
        val response = api.deleteEvent(eventId)
        if (!response.isSuccessful) throw Exception("Failed to delete event")
    }

    override suspend fun joinEvent(eventId: String): Result<Unit> = safeApiCall {
        val response = api.joinEvent(eventId)
        if (!response.isSuccessful) throw Exception(response.body()?.message ?: "Failed to join event")
    }

    override suspend fun leaveEvent(eventId: String): Result<Unit> = safeApiCall {
        val response = api.leaveEvent(eventId)
        if (!response.isSuccessful) throw Exception(response.body()?.message ?: "Failed to leave event")
    }

    override suspend fun getFeed(page: Int, size: Int): Result<Page<Event>> = safeApiCall {
        val response = api.getFeed(page, size)
        val body = response.body()

        if (response.isSuccessful && body?.success == true && body.data != null) {
            body.data.toDomain { it.toDomain() }
        } else {
            throw Exception(body?.message ?: "Failed to get feed")
        }
    }

    override suspend fun searchEvents(query: String, category: String?, page: Int, size: Int): Result<Page<Event>> = safeApiCall {
        val response = api.searchEvents(query, category, page, size)
        val body = response.body()

        if (response.isSuccessful && body?.success == true && body.data != null) {
            body.data.toDomain { it.toDomain() }
        } else {
            throw Exception(body?.message ?: "Search failed")
        }
    }

    private inline fun <T> safeApiCall(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: Exception) {
        Result.failure(e)
    }
}