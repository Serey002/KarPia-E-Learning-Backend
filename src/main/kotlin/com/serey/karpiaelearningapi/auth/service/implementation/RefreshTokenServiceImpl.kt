package com.serey.karpiaelearningapi.auth.service.implementation

import com.serey.karpiaelearningapi.auth.dto.response.RefreshTokenResponse
import com.serey.karpiaelearningapi.auth.dto.response.TokenDataResponse
import com.serey.karpiaelearningapi.auth.entity.RefreshTokenEntity
import com.serey.karpiaelearningapi.auth.repository.RefreshTokenRepository
import com.serey.karpiaelearningapi.auth.security.JwtProperties
import com.serey.karpiaelearningapi.auth.security.JwtService
import com.serey.karpiaelearningapi.auth.security.RefreshTokenGenerator
import com.serey.karpiaelearningapi.auth.service.RefreshTokenService
import com.serey.karpiaelearningapi.shared.exception.AuthenticationException
import com.serey.karpiaelearningapi.user.entity.UserEntity
import com.serey.karpiaelearningapi.user.repository.UserRoleRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class RefreshTokenServiceImpl(
    private val refreshTokenRepository: RefreshTokenRepository,
    private val refreshTokenGenerator: RefreshTokenGenerator,
    private val jwtProperties: JwtProperties,
    private val userRoleRepository: UserRoleRepository,
    private val jwtService: JwtService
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

    @Transactional
    override fun refreshAccessToken(rawRefreshToken: String): TokenDataResponse {
        val tokenHash = refreshTokenGenerator.hashToken(rawRefreshToken)
        val storedToken = refreshTokenRepository.findByTokenHashForUpdate(tokenHash)
            ?: throw AuthenticationException("Invalid or expired refresh token")

        val now = LocalDateTime.now()
        if (storedToken.revokedAt != null) {
            throw AuthenticationException(
                "Invalid or expired refresh token"
            )
        }

        if (!storedToken.expiresAt.isAfter(now)) {
            throw AuthenticationException(
                "Expired refresh token"
            )
        }

        val user = storedToken.user
        if (!user.active) {
            throw AuthenticationException(
                "User is not active"
            )
        }

        val userId = requireNotNull(user.id)
        val roles = userRoleRepository
            .findAllByUser_Id(userId = userId)
            .map { it.role.name }

        if (roles.isEmpty()) {
            throw AuthenticationException(
                "No role exists"
            )
        }

        storedToken.revokedAt = now
        refreshTokenRepository.save(storedToken)

        val newAccessToken = jwtService.generateToken(
            userId = userId,
            email = user.email,
            roles = roles
        )

        val newRefreshToken = createRefreshToken(user)
        return TokenDataResponse(
            accessToken = newAccessToken,
            refreshToken = newRefreshToken,
            tokenType = "Bearer",
            expiresIn = jwtProperties.accessTokenExpiration
        )
    }

    @Transactional
    override fun revokeRefreshToken(rawRefreshToken: String) {
        val tokenHash = refreshTokenGenerator.hashToken(rawRefreshToken)
        val storedToken = refreshTokenRepository.findByTokenHashForUpdate(tokenHash) ?: return
        if (storedToken.revokedAt != null) {
            return
        }

        //Revoke refresh token
        storedToken.revokedAt = LocalDateTime.now()
        refreshTokenRepository.save(storedToken)
    }


}