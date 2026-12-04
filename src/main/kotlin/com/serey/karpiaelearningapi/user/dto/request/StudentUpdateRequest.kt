package com.serey.karpiaelearningapi.user.dto.request

import com.serey.karpiaelearningapi.shared.enum.Gender
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class StudentUpdateRequest(
    @field:Size(max = 100)
    val firstName: String?,

    @field:Size(max = 100)
    val lastName: String?,

    @field:Size(max = 30)
    val phoneNumber: String?,

    val gender: Gender?
)
