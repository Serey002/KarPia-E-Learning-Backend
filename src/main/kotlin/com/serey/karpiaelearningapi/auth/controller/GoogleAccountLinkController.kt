package com.serey.karpiaelearningapi.auth.controller

import com.serey.karpiaelearningapi.auth.dto.request.GoogleAccountLinkVerifyRequest
import com.serey.karpiaelearningapi.auth.security.AuthenticatedUser
import com.serey.karpiaelearningapi.auth.service.GoogleAccountLinkChallengeService
import com.serey.karpiaelearningapi.shared.Appconstants
import com.serey.karpiaelearningapi.shared.exception.AccessDeniedException
import com.serey.karpiaelearningapi.shared.exception.AuthenticationException
import com.serey.karpiaelearningapi.shared.response.ApiResponse
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping(Appconstants.MAIN_PATH+"/auth/google")
class GoogleAccountLinkController(
    private val googleAccountLinkChallengeService: GoogleAccountLinkChallengeService
) {
    @PostMapping("/link/verify")
    fun verifyGoogleAccountLink(
        @Valid @RequestBody request: GoogleAccountLinkVerifyRequest
    ): ResponseEntity<ApiResponse<*>> {
        val authResponse = googleAccountLinkChallengeService.verifyChallenge(
            challengeId = request.challengeId,
            otp = request.otp,
        )
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse.success(
                    statusCode = 200,
                    message = "Google account linked successfully",
                    data = authResponse
                )
            )
    }
}