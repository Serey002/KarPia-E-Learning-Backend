package com.serey.karpiaelearningapi.user.dto.request

import com.serey.karpiaelearningapi.shared.enum.Gender
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class UserUpdateProfileRequest(
    @field:NotBlank(message = "Username is required")
    @field:Size(min = 3, max = 100, message = "Username must be between 3 and 100 characters")
    val username: String,

    @field:NotBlank(message = "First name is required")
    @field:Size(max = 100, message = "First name must not exceed 100 characters")
    val firstName: String,

    @field:NotBlank(message = "Last name is required")
    @field:Size(max = 100, message = "Last name must not exceed 100 characters")
    val lastName: String,

    @field:NotBlank(message = "Phone number is required")
    @field:Pattern(
        regexp = "^[0-9]{8,15}$",
        message = "Phone number must contain 8 to 15 digits"
    )
    val phoneNumber: String,

    val gender: Gender? = null
)