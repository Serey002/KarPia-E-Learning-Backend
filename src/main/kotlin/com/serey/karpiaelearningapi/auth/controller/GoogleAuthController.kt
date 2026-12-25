package com.serey.karpiaelearningapi.auth.controller

import com.serey.karpiaelearningapi.auth.dto.request.GoogleAuthExchangeRequest
import com.serey.karpiaelearningapi.auth.dto.response.GoogleAuthResult
import com.serey.karpiaelearningapi.auth.service.GoogleAuthHandoffService
import com.serey.karpiaelearningapi.shared.Appconstants
import com.serey.karpiaelearningapi.shared.exception.AuthenticationException
import com.serey.karpiaelearningapi.shared.response.ApiResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping(Appconstants.MAIN_PATH+"/auth/google")
class GoogleAuthController (
    private val googleAuthHandoffService: GoogleAuthHandoffService
){
    @PostMapping("/exchange")
    fun exchange(
        @RequestBody request: GoogleAuthExchangeRequest
    ): ResponseEntity<ApiResponse<GoogleAuthResult>> {
        val authResult = googleAuthHandoffService.consume(request.code) ?:
        throw AuthenticationException(
            "Invalid or expired Google authentication code."
        )

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse.success(
                    statusCode = 200,
                    message = "Google authentication successful.",
                    data = authResult
                )
            )
    }
}

