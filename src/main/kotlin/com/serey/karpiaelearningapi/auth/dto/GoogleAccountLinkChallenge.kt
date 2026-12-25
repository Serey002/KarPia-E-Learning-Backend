package com.serey.karpiaelearningapi.auth.dto

data class GoogleAccountLinkChallenge(
    val userId: Long,
    val googleId: String,
    val email: String,
)
