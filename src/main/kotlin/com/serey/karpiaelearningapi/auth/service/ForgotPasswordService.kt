package com.serey.karpiaelearningapi.auth.service

interface ForgotPasswordService {
    fun sendResetOtp(email: String)
    fun verifyResetOtp(email: String, otp: String): Boolean
    fun resetPassword(email: String, newPassword: String, confirmPassword: String)
}