package com.serey.karpiaelearningapi.auth.dto.request

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class ForgetPasswordRequest(
    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Please enter a valid email address")
    @field:Size(max = 150, message = "Email must be 150 characters long")
    val email: String,
)
