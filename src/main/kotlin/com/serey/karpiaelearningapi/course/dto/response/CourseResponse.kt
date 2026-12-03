package com.serey.karpiaelearningapi.course.dto.response

import java.time.LocalDateTime

data class CourseResponse(
    val id: Long,
    val categoryId: Long,
    val createdByAdminId: Long,
    val title: String,
    val slug: String,
    val description: String?,
    val thumbnailUrl: String?,
    val status: String,
    val language: String,
    val skillLevel: String,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
)
