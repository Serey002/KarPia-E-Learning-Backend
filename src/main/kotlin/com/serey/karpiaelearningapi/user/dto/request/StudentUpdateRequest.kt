package com.serey.karpiaelearningapi.user.dto.request

import com.serey.karpiaelearningapi.shared.enum.Gender
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class StudentUpdateRequest(
    @field:Size(min = 1, max = 100, message = "Name must be between 1 and 100")
    val username: String?,

    @field:Size(max = 100)
    val firstName: String?,

    @field:Size(max = 100)
    val lastName: String?,

    @field:Size(max = 30)
    @field:Pattern(
        regexp = "^[0-9]{8,15}$",
        message = "Phone number must contain 8 to 15 digits"
    )
    val phoneNumber: String?,

    val gender: Gender?
)
