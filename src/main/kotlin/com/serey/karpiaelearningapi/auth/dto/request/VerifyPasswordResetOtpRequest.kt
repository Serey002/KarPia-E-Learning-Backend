package com.serey.karpiaelearningapi.auth.dto.request

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size


data class VerifyPasswordResetOtpRequest(
    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Please provide a valid email.")
    @field:Size(max = 150, message = "Email must be 150 characters long.")
    val email: String,

    @field:NotBlank(message = "OTP is required")
    @field:Pattern(
        regexp = "^[0-9]{6}$",
        message = "OTP must contain exactly 6 characters long."
    )
    val otp: String
)