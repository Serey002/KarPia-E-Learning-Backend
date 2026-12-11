package com.serey.karpiaelearningapi.auth.dto.response

import com.serey.karpiaelearningapi.shared.enum.Gender

data class StudentRegisterResponse(
    val userId: Long,
    val studentId: Long,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String?,
    val gender: Gender?,
)
