package com.serey.karpiaelearningapi.auth.controller

import com.serey.karpiaelearningapi.auth.dto.request.ForgetPasswordRequest
import com.serey.karpiaelearningapi.auth.dto.request.ResetPasswordRequest
import com.serey.karpiaelearningapi.auth.dto.request.VerifyPasswordResetOtpRequest
import com.serey.karpiaelearningapi.auth.service.ForgotPasswordService
import com.serey.karpiaelearningapi.auth.service.implementation.ForgotPasswordServiceImpl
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
@RequestMapping(Appconstants.MAIN_PATH+"/auth")
class ForgotPasswordController(
    private val forgotPasswordService: ForgotPasswordService
) {

    @PostMapping("/forgot-password")
    fun forgotPassword(
        @Valid @RequestBody request: ForgetPasswordRequest
    ): ResponseEntity<ApiResponse<Nothing>> {
        forgotPasswordService.sendResetOtp(request.email)
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse.success(
                    statusCode = 200,
                    message = "If the account exists, a password reset code has been sent to your email."
                )
            )
    }

    @PostMapping("/forget-password/verify-otp")
    fun verifyResetOtp(
        @Valid @RequestBody request: VerifyPasswordResetOtpRequest
    ): ResponseEntity<ApiResponse<Nothing>> {
        val isVerified = forgotPasswordService.verifyResetOtp(request.email, request.otp)
        println(isVerified)
        if (!isVerified) {
            return ResponseEntity.badRequest().body(
                ApiResponse.failure(
                    statusCode = 400,
                    message = "Invalid or expired OTP"
                )
            )
        }

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse.success(
                    statusCode = 200,
                    message = "Email verified successfully. You can now reset your password."
                )
            )
    }

    @PostMapping("/reset-password")
    fun resetPassword(
        @Valid @RequestBody request: ResetPasswordRequest
    ): ResponseEntity<ApiResponse<Nothing>> {
        forgotPasswordService.resetPassword(
            email = request.email,
            newPassword = request.newPassword,
            confirmPassword = request.confirmPassword
        )
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse.success(
                    statusCode = 200,
                    message = "Password reset successfully."
                )
            )
    }
}