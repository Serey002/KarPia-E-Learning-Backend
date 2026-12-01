package com.serey.karpiaelearningapi.auth.service

import com.serey.karpiaelearningapi.auth.dto.request.StudentRegisterRequest
import com.serey.karpiaelearningapi.auth.dto.response.BaseAuthResponse
import com.serey.karpiaelearningapi.auth.dto.response.StudentRegisterResponse
import com.serey.karpiaelearningapi.shared.response.ApiResponse

interface StudentRegisterService {
    fun registerStudent(
        request: StudentRegisterRequest
    ): ApiResponse<StudentRegisterResponse>
}