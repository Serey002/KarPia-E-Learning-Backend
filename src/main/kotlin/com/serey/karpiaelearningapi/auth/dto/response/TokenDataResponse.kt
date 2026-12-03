package com.serey.karpiaelearningapi.auth.dto.response

data class TokenDataResponse(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String = "Bearer",
    val expiresIn: Long
)
