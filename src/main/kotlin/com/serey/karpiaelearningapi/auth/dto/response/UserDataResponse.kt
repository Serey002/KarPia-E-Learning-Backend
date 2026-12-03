package com.serey.karpiaelearningapi.auth.dto.response

data class UserDataResponse(
    val userId: Long,
    val adminId: Long,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String? = null,
)