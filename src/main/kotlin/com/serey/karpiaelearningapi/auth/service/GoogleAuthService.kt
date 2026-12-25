package com.serey.karpiaelearningapi.auth.service

import com.serey.karpiaelearningapi.auth.dto.response.BaseAuthResponse
import com.serey.karpiaelearningapi.auth.dto.response.GoogleAuthResult
import com.serey.karpiaelearningapi.user.entity.UserEntity

interface GoogleAuthService{
    fun processGoogleUser(
        googleId: String,
        email: String,
        firstName: String,
        lastName: String,
        emailVerified: Boolean
    ): GoogleAuthResult
}