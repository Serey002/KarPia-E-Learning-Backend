package com.serey.karpiaelearningapi.category.dto.response

import java.time.LocalDateTime

data class CategoryResponse(
    val id: Long,
    val name: String,
    val description: String?,
    val createAt: LocalDateTime,
    val updateAt: LocalDateTime?
)
