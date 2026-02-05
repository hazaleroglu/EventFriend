package com.hazalakkaya.eventfriend.data.remote.api

import com.hazalakkaya.eventfriend.data.remote.dto.ApiResponseDto
import com.hazalakkaya.eventfriend.data.remote.dto.AuthResponseDto
import com.hazalakkaya.eventfriend.data.remote.dto.CreateEventRequestDto
import com.hazalakkaya.eventfriend.data.remote.dto.EventDetailResponseDto
import com.hazalakkaya.eventfriend.data.remote.dto.EventResponseDto
import com.hazalakkaya.eventfriend.data.remote.dto.ForgotPasswordRequestDto
import com.hazalakkaya.eventfriend.data.remote.dto.LoginRequestDto
import com.hazalakkaya.eventfriend.data.remote.dto.NotificationResponseDto
import com.hazalakkaya.eventfriend.data.remote.dto.PageResponseDto
import com.hazalakkaya.eventfriend.data.remote.dto.PublicUserResponseDto
import com.hazalakkaya.eventfriend.data.remote.dto.RegisterRequestDto
import com.hazalakkaya.eventfriend.data.remote.dto.TokenRefreshRequestDto
import com.hazalakkaya.eventfriend.data.remote.dto.TokenRefreshResponseDto
import com.hazalakkaya.eventfriend.data.remote.dto.UnreadCountResponseDto
import com.hazalakkaya.eventfriend.data.remote.dto.UpdateEventRequestDto
import com.hazalakkaya.eventfriend.data.remote.dto.UpdateUserRequestDto
import com.hazalakkaya.eventfriend.data.remote.dto.UserResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import okhttp3.MultipartBody

interface ApiService {

    // ==================== AUTH ====================
    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequestDto): Response<ApiResponseDto<AuthResponseDto>>

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<ApiResponseDto<AuthResponseDto>>

    @POST("api/v1/auth/refresh")
    suspend fun refreshToken(@Body request: TokenRefreshRequestDto): Response<ApiResponseDto<TokenRefreshResponseDto>>

    @POST("api/v1/auth/logout")
    suspend fun logout(): Response<ApiResponseDto<Unit>>

    @POST("api/v1/auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequestDto): Response<ApiResponseDto<Unit>>

    // ==================== USER ====================
    @GET("api/v1/users/me")
    suspend fun getCurrentUser(): Response<ApiResponseDto<UserResponseDto>>

    @PUT("api/v1/users/me")
    suspend fun updateCurrentUser(@Body request: UpdateUserRequestDto): Response<ApiResponseDto<UserResponseDto>>

    @GET("api/v1/users/{username}")
    suspend fun getPublicProfile(@Path("username") username: String): Response<ApiResponseDto<PublicUserResponseDto>>

    @Multipart
    @POST("api/v1/users/me/avatar")
    suspend fun uploadProfilePhoto(@Part photo: MultipartBody.Part): Response<ApiResponseDto<UserResponseDto>>

    @GET("api/v1/users/me/events/created")
    suspend fun getMyCreatedEvents(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): Response<ApiResponseDto<PageResponseDto<EventResponseDto>>>

    @GET("api/v1/users/me/events/joined")
    suspend fun getMyJoinedEvents(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): Response<ApiResponseDto<PageResponseDto<EventResponseDto>>>

    // ==================== EVENTS ====================
    @POST("api/v1/events")
    suspend fun createEvent(@Body request: CreateEventRequestDto): Response<ApiResponseDto<EventResponseDto>>

    @GET("api/v1/events/{id}")
    suspend fun getEvent(@Path("id") eventId: String): Response<ApiResponseDto<EventDetailResponseDto>>

    @GET("api/v1/events")
    suspend fun listEvents(
        @Query("category") category: String? = null,
        @Query("date") date: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): Response<ApiResponseDto<PageResponseDto<EventResponseDto>>>

    @PUT("api/v1/events/{id}")
    suspend fun updateEvent(
        @Path("id") eventId: String,
        @Body request: UpdateEventRequestDto
    ): Response<ApiResponseDto<EventResponseDto>>

    @DELETE("api/v1/events/{id}")
    suspend fun deleteEvent(@Path("id") eventId: String): Response<ApiResponseDto<Unit>>

    // ==================== PARTICIPATION ====================
    @POST("api/v1/events/{eventId}/join")
    suspend fun joinEvent(@Path("eventId") eventId: String): Response<ApiResponseDto<Unit>>

    @DELETE("api/v1/events/{eventId}/join")
    suspend fun leaveEvent(@Path("eventId") eventId: String): Response<ApiResponseDto<Unit>>

    // ==================== FEED ====================
    @GET("api/v1/feed")
    suspend fun getFeed(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): Response<ApiResponseDto<PageResponseDto<EventResponseDto>>>

    // ==================== SEARCH ====================
    @GET("api/v1/search")
    suspend fun searchEvents(
        @Query("query") query: String,
        @Query("category") category: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): Response<ApiResponseDto<PageResponseDto<EventResponseDto>>>

    // ==================== NOTIFICATIONS ====================
    @GET("api/v1/notifications")
    suspend fun getNotifications(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): Response<ApiResponseDto<PageResponseDto<NotificationResponseDto>>>

    @GET("api/v1/notifications/unread/count")
    suspend fun getUnreadCount(): Response<ApiResponseDto<UnreadCountResponseDto>>

    @POST("api/v1/notifications/{id}/read")
    suspend fun markAsRead(@Path("id") notificationId: String): Response<ApiResponseDto<Unit>>

    @POST("api/v1/notifications/read-all")
    suspend fun markAllAsRead(): Response<ApiResponseDto<Unit>>

}