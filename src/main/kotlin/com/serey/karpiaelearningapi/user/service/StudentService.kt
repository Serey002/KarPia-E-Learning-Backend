package com.serey.karpiaelearningapi.user.service

import com.serey.karpiaelearningapi.user.dto.request.StudentCreateRequest
import com.serey.karpiaelearningapi.user.dto.request.StudentUpdateRequest
import com.serey.karpiaelearningapi.user.dto.respone.StudentResponse
import org.springframework.data.domain.Page

interface StudentService {
    fun createStudent(request: StudentCreateRequest): StudentResponse

    fun getAllStudents(
        keyword: String?,
        page: Int,
        size: Int
    ): Page<StudentResponse>

    fun getStudentById(id: Long): StudentResponse

    fun updateStudent(
        id: Long,
        request: StudentUpdateRequest
    ): StudentResponse

    fun deleteStudent(id: Long)
}