package com.serey.karpiaelearningapi.user.controller

import com.serey.karpiaelearningapi.auth.dto.request.StudentRegisterRequest
import com.serey.karpiaelearningapi.auth.dto.response.StudentRegisterResponse
import com.serey.karpiaelearningapi.shared.Appconstants
import com.serey.karpiaelearningapi.shared.response.ApiResponse
import com.serey.karpiaelearningapi.user.dto.request.StudentCreateRequest
import com.serey.karpiaelearningapi.user.dto.request.StudentUpdateRequest
import com.serey.karpiaelearningapi.user.dto.respone.StudentResponse
import com.serey.karpiaelearningapi.user.entity.StudentEntity
import com.serey.karpiaelearningapi.user.entity.UserEntity
import com.serey.karpiaelearningapi.user.repository.StudentRepository
import com.serey.karpiaelearningapi.user.service.StudentService
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping(Appconstants.MAIN_PATH+"/students")
class StudentController(
    val studentService: StudentService
) {

    @PreAuthorize("hasAuthority('STUDENT_CREATE')")
    @PostMapping("/create")
    fun createStudent(
        @Valid @RequestBody request: StudentCreateRequest
    ): ResponseEntity<ApiResponse<StudentResponse>> {

        val response = studentService.createStudent(request)

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                ApiResponse.success(
                    statusCode = 201,
                    message = "Student created successfully.",
                    data = response
                )
            )
    }

    @PreAuthorize("hasAuthority('STUDENT_READ')")
    @GetMapping
    fun getAllStudents(
        @RequestParam(required = false) keyword: String?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int
    ): ResponseEntity<ApiResponse<Page<StudentResponse>>> {

        val response = studentService.getAllStudents(
            keyword = keyword,
            page = page,
            size = size
        )

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse.success(
                    statusCode = 200,
                    message = "Students retrieved successfully.",
                    data = response
                )
            )
    }

    @PreAuthorize("hasAuthority('STUDENT_READ')")
    @GetMapping("/{id}")
    fun getStudentById(
        @PathVariable id: Long
    ): ResponseEntity<ApiResponse<StudentResponse>> {

        val response = studentService.getStudentById(id)

        return ResponseEntity
            .status(HttpStatus.OK)
        .body(
            ApiResponse.success(
                statusCode = 200,
                message = "Student retrieved successfully.",
                data = response
            )
        )
    }

    @PreAuthorize("hasAuthority('STUDENT_UPDATE')")
    @PutMapping("/update/{id}")
    fun updateStudent(
        @PathVariable id: Long,
        @Valid @RequestBody request: StudentUpdateRequest
    ): ResponseEntity<ApiResponse<StudentResponse>> {

        val response = studentService.updateStudent(id, request)

        return ResponseEntity
            .status(HttpStatus.OK)
        .body(
            ApiResponse.success(
                statusCode = 200,
                message = "Student updated successfully.",
                data = response
            )
        )
    }

    @PreAuthorize("hasAuthority('STUDENT_DELETE')")
    @DeleteMapping("/delete/{id}")
    fun deleteStudent(
        @PathVariable id: Long
    ): ResponseEntity<ApiResponse<Nothing>> {

        studentService.deleteStudent(id)

        return ResponseEntity
            .status(HttpStatus.NO_CONTENT)
            .body(
                ApiResponse.success(
                    statusCode = 204,
                    message = "Student deleted successfully."
                )
            )
    }

}