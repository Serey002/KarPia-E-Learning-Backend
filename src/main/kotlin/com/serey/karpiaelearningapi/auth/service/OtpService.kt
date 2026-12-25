package com.serey.karpiaelearningapi.auth.service

import com.serey.karpiaelearningapi.auth.enums.OtpPurpose
import com.serey.karpiaelearningapi.redis.service.RedisService
import com.serey.karpiaelearningapi.shared.exception.OtpCooldownException
import org.springframework.beans.factory.annotation.Value
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Service
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Duration
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

@Service
class OtpService(
    private val redisService: RedisService,
    private val mailSender: JavaMailSender,

    @Value("\${OTP_HASH_SECRET}")
    private val otpHashSecret: String
) {
    private val secureRandom = SecureRandom()
    private fun generateHashOtp(email: String, otp: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        val secretKey = SecretKeySpec(
            otpHashSecret.toByteArray(StandardCharsets.UTF_8),
            "HmacSHA256"
        )
        mac.init(secretKey)
        val input = "$email:$otp"
        return mac.doFinal(
            input.toByteArray(StandardCharsets.UTF_8)
        ).joinToString(""){"%02x".format(it)}
    }

    private fun getOtpKey(email: String, purpose: OtpPurpose): String {
        return when (purpose) {
            OtpPurpose.EMAIL_VERIFICATION -> "karpia:otp:$email"
            OtpPurpose.PASSWORD_RESET -> "karpia:otp:PASSWORD_RESET:$email"
            OtpPurpose.GOOGLE_ACCOUNT_LINK -> "karpia:otp:GOOGLE_ACCOUNT_LINK:$email"
        }
    }

    private fun getCooldownKy(email: String, purpose: OtpPurpose): String {
        return when (purpose) {
            OtpPurpose.EMAIL_VERIFICATION -> "karpia:otp:cooldown:$email"
            OtpPurpose.PASSWORD_RESET -> "karpia:otp:cooldown:PASSWORD_RESET:$email"
            OtpPurpose.GOOGLE_ACCOUNT_LINK -> "karpia:otp:cooldown:GOOGLE_ACCOUNT_LINK:$email"
        }
    }

    private fun getAttemptKey(email: String, purpose: OtpPurpose): String {
        return when (purpose) {
            OtpPurpose.EMAIL_VERIFICATION -> "karpia:otp:attempt:$email"
            OtpPurpose.PASSWORD_RESET -> "karpia:otp:attempt:PASSWORD_RESET:$email"
            OtpPurpose.GOOGLE_ACCOUNT_LINK -> "karpia:otp:attempt:GOOGLE_ACCOUNT_LINK:$email"
        }
    }

    fun sendOtp(email: String, purpose: OtpPurpose = OtpPurpose.EMAIL_VERIFICATION){
        val cooldownKey = if (purpose == OtpPurpose.EMAIL_VERIFICATION){
            "karpia:otp:cooldown:$email"
        } else {
            "karpia:otp:cooldown:PASSWORD_RESET:$email"
        }

        val allowed = redisService.setIfAbsent(
            cooldownKey,
            "1",
            Duration.ofSeconds(60)
        )
        if (!allowed) {
            throw OtpCooldownException(
                "Please wait 60 seconds for request another OTP.",
            )
        }

        val otp = (100000 + secureRandom.nextInt(900000)).toString()
        val otpHash = generateHashOtp(email, otp)

        val key = getOtpKey(email, purpose)

        redisService.set(key, otpHash, Duration.ofMinutes(5))

        val message = SimpleMailMessage().apply {
            setTo(email)
            subject = when(purpose) {
                OtpPurpose.EMAIL_VERIFICATION -> "KarPia - Email Verification OTP"
                OtpPurpose.PASSWORD_RESET -> "KarPia - Password Reset OTP"
                OtpPurpose.GOOGLE_ACCOUNT_LINK -> "KarPia - Google Account Linking OTP"
            }
            text = """
                Hello,
                Your KarPia verification OTP is: $otp
                This OTP will expire in 5 minutes.
                
                Please do not share code OTP to anyone!
                
                Thank you!
                KarPia Team
            """.trimIndent()
        }
        try {
            mailSender.send(message)
        } catch (e: Exception){
            redisService.delete(key)
            redisService.delete(cooldownKey)
            throw e
        }
    }

    fun sendGoogleAccountLinkOtp(
        email: String,
        challengeId: String
    ) {
        val cooldownKey = "karpia:otp:cooldown:GOOGLE_ACCOUNT_LINK:$email"
        val allowed = redisService.setIfAbsent(
            cooldownKey,
            "1",
            Duration.ofSeconds(60)
        )
        if (!allowed) {
            throw OtpCooldownException(
                "Please wait 60 seconds for request another OTP.",
            )
        }

        val otp = (100000 + secureRandom.nextInt(900000)).toString()
        val otpHash = generateHashOtp(challengeId, otp)
        val otpKey = "karpia:google:link:otp:$challengeId"
        val attemptKey = "karpia:google:link:attempts:$challengeId"
        redisService.set(
            otpKey,
            otpHash,
            Duration.ofMinutes(5)
        )
        redisService.delete(attemptKey)

        val message = SimpleMailMessage().apply {
            setTo(email)
            subject = "KarPia - Google Account Linking OTP"
            text = """
                Hello,
                Your KarPia Google account linking OTP is: $otp
                This OTP will expire in 5 minutes.
                
                Please do not share code OTP to anyone!
                
                Thank you!
                KarPia Team
            """.trimIndent()
        }
        try {
            mailSender.send(message)
        } catch (e: Exception){
            redisService.delete(otpKey)
            redisService.delete(cooldownKey)
            throw e
        }
    }

    fun verifyGoogleAccountLinkOtp(
        challengeId: String,
        otp: String,
    ): Boolean {
        val otpKey = "karpia:google:link:otp:$challengeId"
        val attemptKey = "karpia:google:link:attempts:$challengeId"
        val storedOtp = redisService.get(otpKey) ?: return false
        val submittedOtpHash = generateHashOtp(challengeId, otp)
        val isCorrect = MessageDigest.isEqual(
            storedOtp.toByteArray(StandardCharsets.UTF_8),
            submittedOtpHash.toByteArray(StandardCharsets.UTF_8)
        )
        if (!isCorrect) {
            val attempts = redisService.increment(
                attemptKey,
                Duration.ofMinutes(5)
            )
            if (attempts >= 5) {
                redisService.delete(otpKey)
                redisService.delete(attemptKey)
            }
            return false
        }
        redisService.delete(otpKey)
        redisService.delete(attemptKey)
        return true
    }

    fun verifyOtp(
        email: String,
        otp: String,
        purpose: OtpPurpose = OtpPurpose.EMAIL_VERIFICATION
    ): Boolean {
        val key = getOtpKey(email, purpose)


        val attemptKey = getAttemptKey(email, purpose)
        val storedOtp = redisService.get(key) ?: return false
        val submittedOtpHash = generateHashOtp(email, otp)
        val isCorrect = MessageDigest.isEqual(
            storedOtp.toByteArray(StandardCharsets.UTF_8),
            submittedOtpHash.toByteArray(StandardCharsets.UTF_8)
        )
        if (!isCorrect) {
            val attempts = redisService.increment(attemptKey, Duration.ofMinutes(5))
            if (attempts >= 5) {
                redisService.delete(key)
                redisService.delete(attemptKey)
            }
            return false
        }

        redisService.delete(key)
        redisService.delete(attemptKey)

        when (purpose) {
            OtpPurpose.EMAIL_VERIFICATION -> {
                val verifiedKey = "karpia:email:verified:$email"
                redisService.set(
                    verifiedKey,
                    "VERIFIED",
                    Duration.ofMinutes(10))
            }
            OtpPurpose.PASSWORD_RESET -> {
                val verifiedKay = "karpia:password:reset:verified:$email"
                redisService.set(
                    verifiedKay,
                    "VERIFIED",
                    Duration.ofMinutes(10),
                )
            }
            OtpPurpose.GOOGLE_ACCOUNT_LINK -> {
                val verifiedKay = "karpia:google:link:verified:$email"
                redisService.set(
                    verifiedKay,
                    "VERIFIED",
                    Duration.ofMinutes(10),
                )
            }
        }
        return true
    }

    fun isEmailVerified(email: String): Boolean {
        val verifiedKey = "karpia:email:verified:$email"
        return redisService.get(verifiedKey) == "VERIFIED"
    }

    fun removeEmailVerification(email: String) {
        val verifiedKey = "karpia:email:verified:$email"
        redisService.delete(verifiedKey)
    }

    fun isPasswordResetVerified(email: String): Boolean {
        val resetKey = "karpia:password:reset:verified:$email"
        return redisService.get(resetKey) == "VERIFIED"
    }

    fun isGoogleAccountLinkVeriried(email: String): Boolean {
        val verifiedKey = "karpia:google:link:verified:$email"
        return redisService.get(verifiedKey) == "VERIFIED"
    }

    fun removeGoogleAccountLinkVerification(email: String) {
        val verifiedKey = "karpia:google:link:verified:$email"
        redisService.delete(verifiedKey)
    }

}