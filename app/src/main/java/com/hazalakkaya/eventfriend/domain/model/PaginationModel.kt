package com.hazalakkaya.eventfriend.domain.model

// Pagination
data class Page<T>(
    val content: List<T>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int,
    val isLast: Boolean = page >= totalPages - 1
)