package com.serey.karpiaelearningapi.course.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Null
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size

data class CreateCourseRequest(
    @field:NotNull("Category id is required")
    @field:Positive(message = "Course id must be greater than 0")
    val categoryId: Long,
    @field:NotBlank("title is required")
    @field:Size(
        max = 200,
        message = "Title must not contain more than 200 characters."
    )
    val title: String,

    @field:Size(max = 200, message = "Thumbnail URL must not exceed 200 characters")
    val description: String? = null,

    @field:Size(
        max = 500,
        message = "Thumbnail URL must not exceed 500 characters"
    )
    val thumbnailUrl: String? = null,

    @field:NotBlank(message = "Language is required")
    @field:Size(max = 100, message = "Language mustn't exceed 100 characters")
    val language: String,

    @field:NotBlank(message = "Skill Level is required")
    val skillLevel: String,
)
