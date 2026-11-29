package com.serey.karpiaelearningapi.auth.service.implementation

import com.serey.karpiaelearningapi.auth.entity.RefreshTokenEntity
import com.serey.karpiaelearningapi.auth.repository.RefreshTokenRepository
import com.serey.karpiaelearningapi.auth.security.JwtProperties
import com.serey.karpiaelearningapi.auth.security.RefreshTokenGenerator
import com.serey.karpiaelearningapi.auth.service.RefreshTokenService
import com.serey.karpiaelearningapi.user.entity.UserEntity
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class RefreshTokenServiceImpl(
    private val refreshTokenRepository: RefreshTokenRepository,
    private val refreshTokenGenerator: RefreshTokenGenerator,
    private val jwtProperties: JwtProperties
): RefreshTokenService {
    @Transactional
    override fun createRefreshToken(user: UserEntity): String {
        val rawToken = refreshTokenGenerator.generateRawToken()

        val tokenHash = refreshTokenGenerator.hashToken(rawToken)

        // 3. Calculate expiration date
        val expiresAt = LocalDateTime.now()
            .plusSeconds(jwtProperties.refreshTokenExpiration)

        val refreshToken = RefreshTokenEntity(
            user = user,
            tokenHash = tokenHash,
            expiresAt = expiresAt,
        )

        refreshTokenRepository.save(refreshToken)
        return rawToken
    }
}