package com.serey.karpiaelearningapi.user.service.implementation

import com.serey.karpiaelearningapi.auth.security.AuthenticatedUser
import com.serey.karpiaelearningapi.shared.exception.DuplicateResourceException
import com.serey.karpiaelearningapi.shared.exception.ResourceNotFoundException
import com.serey.karpiaelearningapi.user.dto.request.UserUpdateProfileRequest
import com.serey.karpiaelearningapi.user.dto.respone.UserProfileResponse
import com.serey.karpiaelearningapi.user.repository.AdminRepository
import com.serey.karpiaelearningapi.user.repository.StudentRepository
import com.serey.karpiaelearningapi.user.repository.UserRepository
import com.serey.karpiaelearningapi.user.service.UserService
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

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
                    id = requireNotNull(user.id),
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

    @Transactional
    override fun updateProfile(
        request: UserUpdateProfileRequest
    ): UserProfileResponse {
        val authenticatedUser = getAuthenticatedUser()
        val userId = authenticatedUser.userId ?: throw ResourceNotFoundException("User not found")
        val user = userRepository.findById(userId)
            .orElseThrow { ResourceNotFoundException("User not found") }
        val username = request.username
        val firstName = request.firstName
        val lastName = request.lastName
        val phoneNumber = request.phoneNumber
        if (userRepository.existsByUsernameAndIdNot(username, userId)) {
            throw DuplicateResourceException("User already exists")
        }

        user.username = username ?: user.username
        user.gender = request.gender ?: user.gender
        user.updatedAt = LocalDateTime.now()

        when {
            authenticatedUser.roles.contains("STUDENT") -> {
                val student = studentRepository.findByUser_Id(authenticatedUser.userId)
                    .orElseThrow { ResourceNotFoundException("Student not found") }
                if (studentRepository.existsByPhoneNumberAndIdNot(phoneNumber, requireNotNull(student.id))) {
                    throw DuplicateResourceException("Phone number already exists")
                }
                student.firstName = firstName ?: student.firstName
                student.lastName = lastName ?: student.lastName
                student.phoneNumber = phoneNumber ?: student.phoneNumber
                studentRepository.save(student)
            }

            authenticatedUser.roles.contains("ADMIN") -> {
                val admin = adminRepository.findByUser_Id(authenticatedUser.userId)
                    .orElseThrow { ResourceNotFoundException("Admin not found") }
                if (adminRepository.existsByPhoneNumberAndIdNot(phoneNumber, admin.id)) {
                    throw DuplicateResourceException("Phone number already exists")
                }
                admin.firstName = firstName ?: admin.firstName
                admin.lastName = lastName ?: admin.lastName
                admin.phoneNumber = phoneNumber ?: admin.phoneNumber

                adminRepository.save(admin)
            }
            else -> throw IllegalArgumentException("Unsupported user role")
        }
        userRepository.save(user)
        return getMyProfile()
    }


    private fun getAuthenticatedUser(): AuthenticatedUser {
        val principal = SecurityContextHolder.getContext().authentication?.principal
        return principal as? AuthenticatedUser?: throw ResourceNotFoundException(
            "Authenticated user not found",
        )
    }
}