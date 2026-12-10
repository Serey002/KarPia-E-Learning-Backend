package com.serey.karpiaelearningapi.shared.response

import java.time.Instant

data class ApiResponse<T>(
    val success: Boolean,
    val statusCode: Int,
    val message: String,
    val data: T?,
    val timestamp: Instant = Instant.now(),
    val errors: Map<String, String>? = null
) {
    companion object {
        fun <T> success( statusCode: Int, message: String, data: T? = null): ApiResponse<T> {
            return ApiResponse(
                success = true,
                statusCode = statusCode,
                message = message,
                data = data,
            )
        }

        fun failure(
            statusCode: Int,
            message: String,
            errors: Map<String, String>? = null
        ): ApiResponse<Nothing> {
            return ApiResponse(
                success = false,
                statusCode = statusCode,
                message = message,
                data = null,
                errors = errors
            )
        }
    }

}
