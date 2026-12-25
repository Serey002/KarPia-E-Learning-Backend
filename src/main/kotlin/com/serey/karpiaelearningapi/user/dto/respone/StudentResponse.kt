package com.serey.karpiaelearningapi.user.dto.respone

import com.serey.karpiaelearningapi.shared.enum.Gender
import java.time.LocalDateTime

data class StudentResponse(
    val id: Long,
    val userId: Long,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String?,
    val gender: Gender?,
    val active: Boolean,
    val createdAt: LocalDateTime
)
