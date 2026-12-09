package com.serey.karpiaelearningapi.user.service.implementation

import com.serey.karpiaelearningapi.auth.security.AuthenticatedUser
import com.serey.karpiaelearningapi.shared.exception.ResourceNotFoundException
import com.serey.karpiaelearningapi.user.dto.request.UserUpdateProfileRequest
import com.serey.karpiaelearningapi.user.dto.respone.UserProfileResponse
import com.serey.karpiaelearningapi.user.repository.AdminRepository
import com.serey.karpiaelearningapi.user.repository.StudentRepository
import com.serey.karpiaelearningapi.user.repository.UserRepository
import com.serey.karpiaelearningapi.user.service.UserService
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service

@Service
class UserServiceImpl(
    private val userRepository: UserRepository,
    private val studentRepository: StudentRepository,
    private val adminRepository: AdminRepository
): UserService {
    override fun getMyProfile(): UserProfileResponse{
        val authenticatedUser = getAuthenticatedUser()
        val user = userRepository.findById(authenticatedUser.userId?: throw ResourceNotFoundException("User Not Found"))
            .orElseThrow { ResourceNotFoundException("User not found") }

        return when{
            authenticatedUser.roles.contains("STUDENT") -> {
                val student = studentRepository.findByUser_Id(authenticatedUser.userId)
                    .orElseThrow { ResourceNotFoundException("Student not found") }
                UserProfileResponse(
                    id = requireNotNull(user.id),
                    username = user.username,
                    email = user.email,
                    gender = user.gender,
                    active = user.active,
                    firstName = student.firstName,
                    lastName = student.lastName,
                    phoneNumber = student.phoneNumber,
                    role = "STUDENT",
                    createdAt = user.createdAt
                )
            }

            authenticatedUser.roles.contains("ADMIN") -> {
                val admin = adminRepository.findByUser_Id(authenticatedUser.userId)
                    .orElseThrow { ResourceNotFoundException("Admin not found") }

                UserProfileResponse(
                    id = requireNotNull(admin.id),
                    username = user.username,
                    email = user.email,
                    gender = user.gender,
                    active = user.active,
                    firstName = admin.firstName,
                    lastName = admin.lastName,
                    phoneNumber = admin.phoneNumber,
                    role = "ADMIN",
                    createdAt = admin.createdAt
                )
            }

            else -> throw IllegalArgumentException("Unsupported user role")
        }
    }

    override fun updateProfile(userId: Long, request: UserUpdateProfileRequest): UserProfileResponse {
        TODO("Not yet implemented")
    }


    private fun getAuthenticatedUser(): AuthenticatedUser {
        val principal = SecurityContextHolder.getContext().authentication?.principal
        return principal as? AuthenticatedUser?: throw ResourceNotFoundException(
            "Authenticated user not found",
        )
    }
}