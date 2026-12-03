package com.serey.karpiaelearningapi.auth.service

import com.serey.karpiaelearningapi.auth.dto.response.RefreshTokenResponse
import com.serey.karpiaelearningapi.auth.dto.response.TokenDataResponse
import com.serey.karpiaelearningapi.auth.entity.RefreshTokenEntity
import com.serey.karpiaelearningapi.user.entity.UserEntity

interface RefreshTokenService {
    fun createRefreshToken(user: UserEntity): String
    fun refreshAccessToken(rawRefreshToken: String): TokenDataResponse
    fun revokeRefreshToken(rawRefreshToken: String)
}