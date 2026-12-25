package com.serey.karpiaelearningapi.auth.service

import com.serey.karpiaelearningapi.auth.dto.GoogleAccountLinkChallenge
import com.serey.karpiaelearningapi.auth.dto.response.BaseAuthResponse
import com.serey.karpiaelearningapi.auth.dto.response.GoogleAuthResult
import com.serey.karpiaelearningapi.auth.dto.response.TokenDataResponse
import com.serey.karpiaelearningapi.auth.dto.response.UserDataResponse
import com.serey.karpiaelearningapi.auth.security.JwtProperties
import com.serey.karpiaelearningapi.auth.security.JwtService
import com.serey.karpiaelearningapi.redis.service.RedisService
import com.serey.karpiaelearningapi.role.repository.RoleRepository
import com.serey.karpiaelearningapi.shared.exception.AccessDeniedException
import com.serey.karpiaelearningapi.shared.exception.DuplicateResourceException
import com.serey.karpiaelearningapi.shared.exception.NotVerifiedException
import com.serey.karpiaelearningapi.shared.exception.ResourceNotFoundException
import com.serey.karpiaelearningapi.user.repository.StudentRepository
import com.serey.karpiaelearningapi.user.repository.UserRepository
import com.serey.karpiaelearningapi.user.repository.UserRoleRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import tools.jackson.databind.ObjectMapper
import java.time.Duration
import java.util.UUID

@Service
class GoogleAccountLinkChallengeService(
    private val redisService: RedisService,
    private val otpService: OtpService,
    private val objectMapper: ObjectMapper,
    private val userRepository: UserRepository,
    private val jwtService: JwtService,
    private val refreshTokenService: RefreshTokenService,
    private val jwtProperties: JwtProperties,
    private val studentRepository: StudentRepository,
    private val userRoleRepository: UserRoleRepository,
    private val roleRepository: RoleRepository,
) {
    fun createChallenge(
        userId: Long,
        googleId: String,
        email: String,
    ): GoogleAuthResult.VerificationRequired {
        val challengeId = UUID.randomUUID().toString()
        val challenge = GoogleAccountLinkChallenge(
            userId = userId,
            googleId = googleId,
            email = email,
        )

        val redisKey = "karpia:google:link:challenge:$challengeId"
        redisService.set(
            redisKey,
            objectMapper.writeValueAsString(challenge),
            Duration.ofMinutes(5)
        )
        try {
            otpService.sendGoogleAccountLinkOtp(
                email = email,
                challengeId = challengeId,
            )
        } catch (e: Exception) {
            redisService.delete(redisKey)
            throw e
        }
        val maskedEmail = maskEmail(email)
        return GoogleAuthResult.VerificationRequired(
            challengeId = challengeId,
            email = maskedEmail,
            expiresIn = 300
        )
    }

    private fun maskEmail(email: String): String {
        val parts = email.split("@")
        if (parts.size != 2) return "***"
        val username = parts[0]
        val domain = parts[1]
        val visible = username.take(2)
        return "$visible***@$domain"
    }

    @Transactional
    fun verifyChallenge(
        challengeId: String,
        otp: String,
    ): BaseAuthResponse {
        val redisKey = "karpia:google:link:challenge:$challengeId"
        val lockKey = "karpia:google:link:verify-lock:$challengeId"
        val lockToken = UUID.randomUUID().toString()
        val lockAcquired = redisService.setIfAbsent(
            key = lockKey,
            value = lockToken,
            expiration = Duration.ofSeconds(30)
        )
        if (!lockAcquired) {
            throw NotVerifiedException(
                "This verification request is already being processed."
            )
        }
        try {
            //Retrieve pending challenge
            val challengeJson = redisService.get(redisKey) ?:
            throw NotVerifiedException(
                "Google account linking challenge has expired or is invalid."
            )

            val challenge = objectMapper.readValue(
                challengeJson,
                GoogleAccountLinkChallenge::class.java
            )

            val user = userRepository.findById(challenge.userId)
                .orElseThrow {
                    ResourceNotFoundException(
                        "User not found."
                    )
                }
            if (!user.active) {
                throw NotVerifiedException(
                    "User is not active."
                )
            }

            //check challenge email belongs to this user.
            if (!user.email.trim().equals(challenge.email, ignoreCase = true)) {
                throw NotVerifiedException(
                    "Google account email does not match teh existing account."
                )
            }

            //prevent overwriting another Google account
            if (user.googleId != null && user.googleId != challenge.googleId) {
                throw DuplicateResourceException(
                    "This KarPia account is already linked to another Google account."
                )
            }

            //Check whether the Google ID belongs to another user
            val existingGoogleUser = userRepository.findByGoogleId(challenge.googleId)
            if (existingGoogleUser != null && existingGoogleUser.id != user.id) {
                throw DuplicateResourceException(
                    "This Google account is already linked to another user."
                )
            }

            //confirm existing user has the STUDENT role
            val studentRole = roleRepository.findByName("STUDENT")
                .orElseThrow {
                    ResourceNotFoundException(
                        "Student role not found."
                    )
                }

            val hasStudentRole = userRoleRepository.existsByUser_IdAndRole_Id(
                userId = requireNotNull(user.id),
                roleId = requireNotNull(studentRole.id),
            )
            if (!hasStudentRole) {
                throw AccessDeniedException(
                    "You do not have permission to access this resource."
                )
            }

            //Retrieve existing student profile
            val student = studentRepository.findByUser_Id(requireNotNull(user.id))
                .orElseThrow {
                    ResourceNotFoundException(
                        "Student not found."
                    )
                }

            //verify OTP
            val isVerified = otpService.verifyGoogleAccountLinkOtp(
                challengeId = challengeId,
                otp = otp,
            )
            if (!isVerified) {
                throw NotVerifiedException(
                    "Invalid or expired OTP"
                )
            }

            //Link Google account
            user.googleId = challenge.googleId
            userRepository.save(user)

            val accessToken = jwtService.generateToken(
                userId = requireNotNull(user.id),
                email = user.email,
                roles = listOf("STUDENT")
            )
            val refreshToken = refreshTokenService.createRefreshToken(user)

            //delete pending challenge
            redisService.delete(redisKey)

            return BaseAuthResponse(
                user = UserDataResponse(
                    userId = requireNotNull(user.id),
                    username = user.username,
                    email = user.email,
                    firstName = student.firstName,
                    lastName = student.lastName,
                    phoneNumber = student.phoneNumber,
                ),
                token = TokenDataResponse(
                    accessToken = accessToken,
                    refreshToken = refreshToken,
                    tokenType = "Bearer",
                    expiresIn = jwtProperties.accessTokenExpiration
                )
            )
        } finally {
            redisService.deleteIfValueMatches(
                key = lockKey,
                expectedValue = lockToken
            )
        }



    }
}