package com.hazalakkaya.eventfriend.data.repository

import com.hazalakkaya.eventfriend.data.mapper.toDomain
import com.hazalakkaya.eventfriend.data.remote.api.ApiService
import com.hazalakkaya.eventfriend.domain.model.Notification
import com.hazalakkaya.eventfriend.domain.model.Page
import com.hazalakkaya.eventfriend.domain.repository.NotificationRepository
import jakarta.inject.Inject

class NotificationRepositoryImpl @Inject constructor(
    private val api: ApiService
) : NotificationRepository {

    override suspend fun getNotifications(page: Int, size: Int): Result<Page<Notification>> = safeApiCall {
        val response = api.getNotifications(page, size)
        val body = response.body()
        if (response.isSuccessful && body?.success == true && body.data != null) {
            body.data.toDomain { it.toDomain() }
        } else {
            throw Exception(body?.message ?: "Failed to get notifications")
        }
    }

    override suspend fun getUnreadCount(): Result<Long> = safeApiCall {
        val response = api.getUnreadCount()
        val body = response.body()
        if (response.isSuccessful && body?.success == true && body.data != null) {
            body.data.count
        } else {
            throw Exception(body?.message ?: "Failed to get unread count")
        }
    }

    override suspend fun markAsRead(notificationId: String): Result<Unit> = safeApiCall {
        val response = api.markAsRead(notificationId)
        if (!response.isSuccessful) throw Exception("Failed to mark as read")
    }

    override suspend fun markAllAsRead(): Result<Unit> = safeApiCall {
        val response = api.markAllAsRead()
        if (!response.isSuccessful) throw Exception("Failed to mark all as read")
    }

    private inline fun <T> safeApiCall(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: Exception) {
        Result.failure(e)
    }
}
