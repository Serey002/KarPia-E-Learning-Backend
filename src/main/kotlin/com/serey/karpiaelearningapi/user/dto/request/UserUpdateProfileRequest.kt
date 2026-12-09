package com.serey.karpiaelearningapi.user.dto.request

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class UserUpdateProfileRequest(
    @field:Size(min = 2, max = 100, message = "Username must be between 2 and 100!")
    val username: String?,
    @field:Email(message = "Email must be format!")
    @field:Size(max = 150, message = "Minimum length is 150")
    val email: String?,
    val gender: String?,
    @field:Size( min = 2,max = 100, message = "First name must be between 2 and 100!")
    val firstName: String?,
    @field:Size( min = 2,max = 100, message = "First name must be between 2 and 100!")
    val lastName: String?,
    @field:Size(min = 8, max = 100, message = "Phone number must be between 8 and 100!")
    val phoneNumber: String?,
    @field:Size(min = 8, max = 100, message = "Password must be between 8 and 100!")
    val password: String?,
)