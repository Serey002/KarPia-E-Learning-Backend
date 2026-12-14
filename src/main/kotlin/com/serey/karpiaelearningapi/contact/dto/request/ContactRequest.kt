package com.serey.karpiaelearningapi.contact.dto.request

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class ContactRequest(
    @field:NotBlank(message = "Full name is required")
    @field:Size(max = 100, message = "Name must be between 100 characters long")
    val fullName: String,

    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Email must be format.")
    @field:Size(max = 150, message = "Email must be between 150 characters long")
    val email: String,

    @field:NotBlank(message = "Subject is required")
    @field:Size(max = 150, message = "Subject must be between 150 characters long")
    val subject: String,

    @field:NotBlank(message = "Message is required")
    @field:Size(min = 5, max = 2000, message = "Message must be between 2000 characters long")
    val message: String
)