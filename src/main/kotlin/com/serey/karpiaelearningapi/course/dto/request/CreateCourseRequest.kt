package com.serey.karpiaelearningapi.course.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class CreateCourseRequest(
    @field:NotBlank("Category id is required")
    val categoryId: Long,
    @field:NotBlank("title is required")
    @field:Size(
        max = 200,
        message = "Title must not contain more than 200 characters."
    )
    val title: String,
    @field:Size(
        max = 500,
        message = "Thumbnail URL must not exceed 500 characters"
    )
    val thumbnailUrl: String? = null,
)
