package com.serey.karpiaelearningapi.auth.service.implementation

import com.serey.karpiaelearningapi.auth.dto.response.BaseAuthResponse
import com.serey.karpiaelearningapi.auth.dto.response.GoogleAuthResult
import com.serey.karpiaelearningapi.auth.dto.response.TokenDataResponse
import com.serey.karpiaelearningapi.auth.dto.response.UserDataResponse
import com.serey.karpiaelearningapi.auth.security.JwtProperties
import com.serey.karpiaelearningapi.auth.security.JwtService
import com.serey.karpiaelearningapi.auth.service.GoogleAccountLinkChallengeService
import com.serey.karpiaelearningapi.auth.service.GoogleAuthService
import com.serey.karpiaelearningapi.auth.service.RefreshTokenService
import com.serey.karpiaelearningapi.role.repository.RoleRepository
import com.serey.karpiaelearningapi.shared.exception.AccessDeniedException
import com.serey.karpiaelearningapi.shared.exception.DuplicateResourceException
import com.serey.karpiaelearningapi.shared.exception.NotVerifiedException
import com.serey.karpiaelearningapi.shared.exception.ResourceNotFoundException
import com.serey.karpiaelearningapi.user.entity.StudentEntity
import com.serey.karpiaelearningapi.user.entity.UserEntity
import com.serey.karpiaelearningapi.user.entity.UserRoleEntity
import com.serey.karpiaelearningapi.user.repository.StudentRepository
import com.serey.karpiaelearningapi.user.repository.UserRepository
import com.serey.karpiaelearningapi.user.repository.UserRoleRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class GoogleAuthServiceImpl(
    private val userRepository: UserRepository,
    private val studentRepository: StudentRepository,
    private val roleRepository: RoleRepository,
    private val userRoleRepository: UserRoleRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService,
    private val jwtProperties: JwtProperties,
    private val refreshTokenService: RefreshTokenService,
    private val googleAccountLinkChallengeService: GoogleAccountLinkChallengeService
): GoogleAuthService {
    @Transactional
    override fun   processGoogleUser(
        googleId: String,
        email: String,
        firstName: String,
        lastName: String,
        emailVerified: Boolean
    ): GoogleAuthResult {
        if(!emailVerified) {
            throw NotVerifiedException (
                "Google email is not verified."
            )
        }

        val normalizedEmail = email.trim().lowercase()

        val studentRole = roleRepository.findByName("STUDENT")
            .orElseThrow {
                ResourceNotFoundException(
                    "Student role not found."
                )
            }

        //find existing google user or create a new one
        val user = userRepository.findByGoogleId(googleId) ?: run {
            val emailUser = userRepository.findByEmail(normalizedEmail)
            if (emailUser != null) {

                if (!emailUser.active) {
                    throw NotVerifiedException(
                        "User is not active."
                    )
                }
                if (emailUser.googleId != null && emailUser.googleId != googleId) {
                    throw DuplicateResourceException(
                        "This KarPia account is already linked to another Google account."
                    )
                }

                val existingGoogleUser = userRepository.findByGoogleId(googleId)
                if (existingGoogleUser != null && existingGoogleUser.id != emailUser.id) {
                    throw DuplicateResourceException(
                        "This Google account is already linked to another Google user."
                    )
                }

                val hasStudentRole = userRoleRepository.existsByUser_IdAndRole_Id(
                    userId = requireNotNull(emailUser.id),
                    roleId = requireNotNull(studentRole.id)
                )

                if (!hasStudentRole) {
                    throw AccessDeniedException(
                        "You do not have permission to access this resource."
                    )
                }

                return googleAccountLinkChallengeService.createChallenge(
                    userId = requireNotNull(emailUser.id),
                    googleId = googleId,
                    email = requireNotNull(emailUser.email),
                )
            }

            val baseUsername = email.substringBefore("@")
            var username = baseUsername
            var counter = 1

            while (userRepository.existsByUsername(username)) {
                username = "$baseUsername$counter"
                counter++
            }

            val newUser = UserEntity(
                username = username,
                email = normalizedEmail,
                password = passwordEncoder.encode(UUID.randomUUID().toString()),
                googleId = googleId,
                active = true,
            )
            val savedUser = userRepository.save(newUser)

            val student = StudentEntity(
                user = newUser,
                firstName = firstName,
                lastName = lastName,
                phoneNumber = null,
            )
           studentRepository.save(student)

            val userRole = UserRoleEntity(
                user = savedUser,
                role = studentRole
            )
            userRoleRepository.save(userRole)
            savedUser
        }

        if (!user.active) {
            throw NotVerifiedException(
                "User is not active."
            )
        }

        val hasStudentRole = userRoleRepository.existsByUser_IdAndRole_Id(
            userId = requireNotNull(user.id),
            roleId = requireNotNull(studentRole.id),
        )
        if (!hasStudentRole) {
            throw AccessDeniedException(
                "You do not have permission to access this resource"
            )
        }

        val student = studentRepository.findByUser_Id(
            requireNotNull(user.id),
        ).orElseThrow {
            ResourceNotFoundException(
                "Student profile not found."
            )
        }

        val accessToken = jwtService.generateToken(
            userId = requireNotNull(user.id),
            email = user.email,
            roles = listOf("STUDENT")
        )

        val refreshToken = refreshTokenService.createRefreshToken(user)
        return GoogleAuthResult.LoginSuccess(
            authResponse = BaseAuthResponse(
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
        )
    }
}