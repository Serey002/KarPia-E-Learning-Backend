package com.serey.karpiaelearningapi.chapter.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size


data class CreateChapterRequest(
    @field:NotBlank(message = "Chapter title is required")
    @field:Size(max = 200, message = "The chapter title name must be less than 200 characters")
    val title: String,
    val contentUrl: String?,
)
