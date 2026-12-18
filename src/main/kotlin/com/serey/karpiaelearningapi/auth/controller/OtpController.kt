package com.serey.karpiaelearningapi.auth.controller

import com.serey.karpiaelearningapi.auth.dto.request.SendOtpRequest
import com.serey.karpiaelearningapi.auth.dto.request.VerifyOtpRequest
import com.serey.karpiaelearningapi.auth.service.OtpService
import com.serey.karpiaelearningapi.shared.Appconstants
import com.serey.karpiaelearningapi.shared.response.ApiResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping(Appconstants.MAIN_PATH+"/auth/otp")
class OtpController(
    private val otpService: OtpService
) {
    @PostMapping("/send")
    fun sendOtp(
        @Valid @RequestBody request: SendOtpRequest
    ): ResponseEntity<ApiResponse<Nothing>> {
        return try {
            otpService.sendOtp(request.email)
            ResponseEntity
                .status(HttpStatus.OK)
                .body(
                    ApiResponse.success(
                        statusCode = 200,
                        message = "OTP send successful. Please check your email."
                    )
                )
        } catch (e: IllegalArgumentException) {
            ResponseEntity
                .status(HttpStatus.TOO_MANY_REQUESTS)
                .body(
                    ApiResponse.failure(
                        statusCode = 429,
                        message = e.message ?: "Too many requests."
                    )
                )
        }
    }

    @PostMapping("/verify")
    fun verifyOtp(
        @Valid @RequestBody request: VerifyOtpRequest
    ): ResponseEntity<ApiResponse<Nothing>> {
       val isValid = otpService.verifyOtp(request.email, request.otp)

       if (!isValid) {
           return ResponseEntity
               .status(HttpStatus.BAD_REQUEST)
               .body(
                   ApiResponse.success(
                       statusCode = 400,
                       message = "Invalid or expired. Please try again later."
                   )
               )
       }

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse.success(
                    statusCode = 200,
                    message = "Email verified successful."
                )
            )
    }
}