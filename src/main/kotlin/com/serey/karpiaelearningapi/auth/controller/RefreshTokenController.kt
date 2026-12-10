package com.serey.karpiaelearningapi.auth.controller

import com.serey.karpiaelearningapi.auth.dto.request.LogoutRequest
import com.serey.karpiaelearningapi.auth.dto.request.RefreshTokenRequest
import com.serey.karpiaelearningapi.auth.dto.response.LogoutResponse
import com.serey.karpiaelearningapi.auth.dto.response.RefreshTokenResponse
import com.serey.karpiaelearningapi.auth.dto.response.TokenDataResponse
import com.serey.karpiaelearningapi.auth.service.RefreshTokenService
import com.serey.karpiaelearningapi.shared.Appconstants
import com.serey.karpiaelearningapi.shared.response.ApiResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping(Appconstants.MAIN_PATH+"/auth")
class RefreshTokenController(
    private val refreshTokenService: RefreshTokenService
) {

    @PostMapping("/refresh")
    fun refreshAccessToken(
        @Validated @RequestBody request: RefreshTokenRequest
    ): ResponseEntity<ApiResponse<TokenDataResponse>> {
        val response = refreshTokenService.refreshAccessToken(request.refreshToken)
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse(
                    success = true,
                    statusCode = 200,
                    message = "Token refreshed successfully",
                    data = response
                )
            )
    }

    @PostMapping("/logout")
    fun logout(
        @Valid @RequestBody request: LogoutRequest
    ): ResponseEntity<ApiResponse<LogoutResponse>> {
        refreshTokenService.revokeRefreshToken(request.refreshToken)
        val response = LogoutResponse(
            loggedOut = true
        )

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse(
                    success = true,
                    statusCode = 200,
                    message = "Logout successful",
                    data = response
                )
            )
    }
}