package com.serey.karpiaelearningapi.auth.service

import com.serey.karpiaelearningapi.user.entity.UserEntity

interface RefreshTokenService {
    fun createRefreshToken(user: UserEntity): String
}