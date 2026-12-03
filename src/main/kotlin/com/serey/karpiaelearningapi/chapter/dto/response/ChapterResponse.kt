package com.serey.karpiaelearningapi.chapter.dto.response

import java.time.LocalDateTime

data class ChapterResponse(
    val id: Long,
    val courseId: Long,
    val title: String,
    val contentUrl: String?,
    val chapterOrder: Int,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
)
