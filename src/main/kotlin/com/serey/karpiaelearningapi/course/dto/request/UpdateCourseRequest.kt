package com.serey.karpiaelearningapi.course.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class UpdateCourseRequest(
    @field:NotNull("Category ID is required")
    val categoryId: Long,
    @field:Size(
        max = 200,
        message = "Title must not contain more than 200 characters."
    )
    val title: String?,

    @field:Size(max = 200, message = "Thumbnail URL must not exceed 200 characters")
    val description: String?,

    @field:Size(
        max = 500,
        message = "Thumbnail URL must not exceed 500 characters"
    )
    val thumbnailUrl: String?,

    @field:Size(max = 100, message = "Language mustn't exceed 100 characters")
    val language: String?,

    @field:Size(max = 100, message = "Skill Level mustn't exceed 100 characters")
    val skillLevel: String?,
)
