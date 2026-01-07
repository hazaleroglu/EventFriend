package com.hazalakkaya.eventfriend.data.remote.dto

// ==================== Common ====================
data class ApiResponseDto<T>(
    val success: Boolean,
    val data: T?,
    val message: String?
)

data class PageResponseDto<T>(
    val content: List<T>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int
)