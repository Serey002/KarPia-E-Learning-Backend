package com.serey.karpiaelearningapi.auth.dto.response

data class BaseAuthResponse(
    val user: UserDataResponse,
    val token: TokenDataResponse
)
