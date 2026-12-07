package com.serey.karpiaelearningapi.auth.security

data class AuthenticatedUser(
    val userId: Long? = null,
    val email: String,
    val roles: List<String>,
    val permissions: List<String> = emptyList(),
)