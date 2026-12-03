package com.serey.karpiaelearningapi.category.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class UpdateCategoryRequest(
    @field:Size(
        max = 150,
        message = "Name must not contain more than 150 characters"
    )
    val name: String?,
    val description: String?,
)