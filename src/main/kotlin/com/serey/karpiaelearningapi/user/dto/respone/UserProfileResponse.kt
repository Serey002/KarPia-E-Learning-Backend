package com.serey.karpiaelearningapi.user.dto.respone

import com.serey.karpiaelearningapi.shared.enum.Gender
import java.time.LocalDateTime

data class UserProfileResponse(
    val id: Long,
    val username: String,
    val email: String,
    val gender: Gender?,
    val active: Boolean,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String?,
    val role: String,
    val createdAt: LocalDateTime
) {

}