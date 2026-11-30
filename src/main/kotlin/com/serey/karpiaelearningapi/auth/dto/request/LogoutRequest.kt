package com.serey.karpiaelearningapi.auth.dto.request

import jakarta.validation.constraints.NotBlank

class LogoutRequest(
    @field:NotBlank(message = "Refresh token is required")
    val refreshToken: String,
)