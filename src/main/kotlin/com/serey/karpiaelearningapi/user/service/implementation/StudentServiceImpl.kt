package com.serey.karpiaelearningapi.user.service.implementation

import com.serey.karpiaelearningapi.auth.dto.request.StudentRegisterRequest
import com.serey.karpiaelearningapi.auth.dto.response.StudentRegisterResponse
import com.serey.karpiaelearningapi.auth.repository.RefreshTokenRepository
import com.serey.karpiaelearningapi.role.repository.RoleRepository
import com.serey.karpiaelearningapi.shared.exception.DuplicateResourceException
import com.serey.karpiaelearningapi.shared.exception.ResourceNotFoundException
import com.serey.karpiaelearningapi.user.dto.request.StudentCreateRequest
import com.serey.karpiaelearningapi.user.dto.request.StudentUpdateRequest
import com.serey.karpiaelearningapi.user.dto.respone.StudentResponse
import com.serey.karpiaelearningapi.user.entity.StudentEntity
import com.serey.karpiaelearningapi.user.entity.UserEntity
import com.serey.karpiaelearningapi.user.entity.UserRoleEntity
import com.serey.karpiaelearningapi.user.repository.StudentRepository
import com.serey.karpiaelearningapi.user.repository.UserRepository
import com.serey.karpiaelearningapi.user.repository.UserRoleRepository
import com.serey.karpiaelearningapi.user.service.StudentService
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDateTime

@Service
@Transactional(readOnly = true)
class StudentServiceImpl(
    private val userRepository: UserRepository,
    private val studentRepository: StudentRepository,
    private val roleRepository: RoleRepository,
    private val userRoleRepository: UserRoleRepository,
    private val passwordEncoder: PasswordEncoder,
    private val refreshTokenRepository: RefreshTokenRepository
): StudentService {

    @Transactional
    override fun createStudent(
        request: StudentCreateRequest
    ): StudentResponse {
        val username = request.username.trim()
        val email = request.email.trim().lowercase()
        val phoneNumber = request.phoneNumber.trim()

        if (userRepository.existsByUsername(username)) {
            throw DuplicateResourceException(
                "Username $username is already taken"
            )
        }

        if (userRepository.existsByEmail(email)) {
            DuplicateResourceException(
                "Email $email is already taken"
            )
        }

        if (studentRepository.existsByPhoneNumber(phoneNumber)) {
            throw DuplicateResourceException(
                "Phone number $phoneNumber is already taken"
            )
        }

        val studentRole = roleRepository.findByName("STUDENT")
            .orElseThrow {
                ResourceNotFoundException(
                    "STUDENT role not found"
                )
            }

        val user = UserEntity(
            username = username,
            email = email,
            password = passwordEncoder.encode(request.password),
            gender = request.gender,
            active = true
        )

        val savedUser = userRepository.save(user)

        userRoleRepository.save(
            UserRoleEntity(
                user = savedUser,
                role = studentRole
            )
        )

        val student = StudentEntity(
            user = savedUser,
            firstName = request.firstName.trim(),
            lastName = request.lastName.trim(),
            phoneNumber = phoneNumber
        )

        val savedStudent = studentRepository.save(student)
        return savedStudent.toResponse()
    }

    override fun getAllStudents(keyword: String?, page: Int, size: Int): Page<StudentResponse> {
        val pageable = PageRequest.of(
            page,
            size,
            Sort.by(
                Sort.Order.asc("firstName"),
                Sort.Order.asc("lastName")
            )
        )

        val searchKeyword = keyword
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        return studentRepository
            .searchStudents(searchKeyword, pageable)
            .map { it.toResponse() }
    }

    override fun getStudentById(id: Long): StudentResponse {
        val student = studentRepository.findById(id)
            .orElseThrow {
                ResourceNotFoundException("Student not found")
            }
        return student.toResponse()
    }

    @Transactional
    override fun updateStudent(id: Long, request: StudentUpdateRequest): StudentResponse {
        val student = studentRepository.findById(id)
            .orElseThrow {
                ResourceNotFoundException("Student not found with ID: $id")
            }

        val phoneNumber = request.phoneNumber

        val existingStudent = studentRepository
            .findByPhoneNumber(phoneNumber)

        if (existingStudent != null && existingStudent.id != student.id) {
            throw DuplicateResourceException("Phone number already exists.")
        }

        student.user.username = request.username ?: student.user.username
        student.firstName = request.firstName ?: student.firstName
        student.lastName = request.lastName ?: student.firstName
        student.phoneNumber = phoneNumber ?: student.phoneNumber
        student.user.gender = request.gender ?: student.user.gender
        student.user.updatedAt = LocalDateTime.now()

        val updatedStudent = studentRepository.save(student)
        return updatedStudent.toResponse()
    }

    @Transactional
    override fun deleteStudent(id: Long) {
        val student = studentRepository.findById(id)
            .orElseThrow {
                ResourceNotFoundException("Student not found with ID: $id")
            }
        val user = student.user
        val userId = requireNotNull(user.id)
        refreshTokenRepository.deleteAllByUser_Id(userId)
        userRoleRepository.deleteAllByUser_Id(requireNotNull(user.id))
        studentRepository.delete(student)
        userRepository.delete(user)
    }

    private fun StudentEntity.toResponse(): StudentResponse {
        return StudentResponse(
            id = requireNotNull(id),
            userId = requireNotNull(user.id),
            username = this.user.username,
            email = this.user.email,
            firstName = this.firstName,
            lastName = this.lastName,
            phoneNumber = this.phoneNumber,
            gender = this.user.gender,
            active = this.user.active,
            createdAt = this.createdAt
        )
    }
}