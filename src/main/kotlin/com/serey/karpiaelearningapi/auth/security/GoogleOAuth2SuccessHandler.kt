package com.serey.karpiaelearningapi.auth.security

import com.serey.karpiaelearningapi.auth.dto.response.GoogleAuthResult
import com.serey.karpiaelearningapi.auth.service.GoogleAuthHandoffService
import com.serey.karpiaelearningapi.auth.service.GoogleAuthService
import com.serey.karpiaelearningapi.shared.response.ApiResponse
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.core.OAuth2AuthenticationException
import org.springframework.security.oauth2.core.OAuth2Error
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.security.web.authentication.AuthenticationSuccessHandler
import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper

@Component
class GoogleOAuth2SuccessHandler(
    private val googleAuthService: GoogleAuthService,
    private val googleAuthHandoffService: GoogleAuthHandoffService,
): AuthenticationSuccessHandler {
    override fun onAuthenticationSuccess(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authentication: Authentication
    ) {
        val oauth2User = authentication.principal as OAuth2User
        val googleId = oauth2User.getAttribute<String>("sub") ?:
        throw OAuth2AuthenticationException(
            OAuth2Error("invalid_user_info")
        )

        val email = oauth2User.getAttribute<String>("email") ?:
        throw OAuth2AuthenticationException("invalid_email")

        val fullName = oauth2User.getAttribute<String>("name")?.trim().orEmpty()
        val nameParts = fullName.split(Regex("\\s+")).filter { it.isNotBlank() }
        val firstName = oauth2User.getAttribute<String>("given_name")?.takeIf { it.isNotBlank() } ?: nameParts.firstOrNull().orEmpty()
        val lastName = oauth2User.getAttribute<String>("family_name") ?.takeIf { it.isNotBlank() } ?: nameParts.drop(1).joinToString("")

        val emailVerified = oauth2User.getAttribute<Boolean>("email_verified") ?: false

        val authResult = googleAuthService.processGoogleUser(
            googleId = googleId,
            email = email,
            firstName = firstName,
            lastName = lastName,
            emailVerified = emailVerified,
        )
        val code = googleAuthHandoffService.create(authResult)
        response.sendRedirect(
            "http://localhost:4200/auth/callback?code=$code",
        )
    }
}