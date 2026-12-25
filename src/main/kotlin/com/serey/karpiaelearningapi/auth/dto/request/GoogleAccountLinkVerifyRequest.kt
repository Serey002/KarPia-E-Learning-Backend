package com.serey.karpiaelearningapi.auth.dto.request

import jakarta.validation.constraints.NotBlank

data class GoogleAccountLinkVerifyRequest(
    @field:NotBlank(message = "ChallengeId is required.")
    val challengeId: String,
    @field:NotBlank(message = "OTP is required.")
    val otp: String,
)