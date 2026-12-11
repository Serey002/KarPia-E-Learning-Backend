package com.serey.karpiaelearningapi.user.dto.request

import com.serey.karpiaelearningapi.shared.enum.Gender
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class StudentCreateRequest(
    @field:NotBlank(message = "Username is required.")
    @field:Size(max = 100)
    val username: String,

    @field:NotBlank(message = "Email is required.")
    @field:Email(message = "Invalid email format.")
    @field:Size(max = 150)
    val email: String,

    @field:NotBlank(message = "Password is required.")
    @field:Size(min = 8, max = 100)
    val password: String,

    val gender: Gender? = null,

    @field:NotBlank(message = "First name is required.")
    @field:Size(max = 100)
    val firstName: String,

    @field:NotBlank(message = "Last name is required.")
    @field:Size(max = 100)
    val lastName: String,

    @field:NotBlank(message = "Phone number is required.")
    @field:Size(max = 30)
    @field:Pattern(
        regexp = "^[0-9]{8,15}$",
        message = "Phone number must contain 8 to 15 digits"
    )
    val phoneNumber: String
)