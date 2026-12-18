package com.serey.karpiaelearningapi.auth.service.implementation

import com.serey.karpiaelearningapi.auth.enums.OtpPurpose
import com.serey.karpiaelearningapi.auth.service.ForgotPasswordService
import com.serey.karpiaelearningapi.auth.service.OtpService
import com.serey.karpiaelearningapi.shared.exception.ResourceNotFoundException
import com.serey.karpiaelearningapi.user.repository.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import java.util.Locale.getDefault


@Service
class ForgotPasswordServiceImpl(
    private val userRepository: UserRepository,
    private val otpService: OtpService,
    private val passwordEncoder: PasswordEncoder
): ForgotPasswordService {

    override fun sendResetOtp(email: String){
        val normalizedEmail = email.trim().lowercase(getDefault())
        val user = userRepository.findByEmail(normalizedEmail) ?: return
        otpService.sendOtp(
            email = user.email,
            purpose = OtpPurpose.PASSWORD_RESET)
    }

    override fun verifyResetOtp(email: String, otp: String): Boolean {
        val normalizedEmail = email.trim().lowercase(getDefault())
        val user = userRepository.findByEmail(normalizedEmail) ?: return false
        val result = otpService.verifyOtp(
            email = user.email,
            otp = otp,
            purpose = OtpPurpose.PASSWORD_RESET
        )

        return result
    }

    override fun resetPassword(
        email: String,
        newPassword: String,
        confirmPassword: String
    ){
        val normalizedEmail = email.trim().lowercase()
        require(newPassword == confirmPassword) {
            "New password and confirm password does not match."
        }

        require(otpService.isPasswordResetVerified(normalizedEmail)) {
            "Please verify your password reset OTP first."
        }

        val user = userRepository.findByEmail(normalizedEmail) ?:
        throw ResourceNotFoundException("User not found.")
        user.password  = passwordEncoder.encode(newPassword)

        userRepository.save(user)
        otpService.removeEmailVerification(normalizedEmail)
    }
}