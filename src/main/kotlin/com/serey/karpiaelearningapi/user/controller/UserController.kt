package com.serey.karpiaelearningapi.user.controller

import com.serey.karpiaelearningapi.shared.Appconstants
import com.serey.karpiaelearningapi.shared.response.ApiResponse
import com.serey.karpiaelearningapi.user.dto.request.UserUpdateProfileRequest
import com.serey.karpiaelearningapi.user.dto.respone.UserProfileResponse
import com.serey.karpiaelearningapi.user.service.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping(Appconstants.MAIN_PATH+"/users")
class UserController(
    private val userService: UserService
) {

    @PreAuthorize("hasAuthority('PROFILE_READ')")
    @GetMapping("/me")
    fun getMyProfile(): ResponseEntity<ApiResponse<UserProfileResponse>> {
        val profile = userService.getMyProfile()

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse(
                    success = true,
                    statusCode = 200,
                    message = "User profile retrieved successfully",
                    data = profile
                )
            )
    }

    @PreAuthorize("hasAuthority('PROFILE_UPDATE')")
    @PutMapping("/me")
    fun updateMyProfile(
        @Valid @RequestBody request: UserUpdateProfileRequest
    ): ResponseEntity<ApiResponse<UserProfileResponse>> {
        val profile = userService.updateProfile(request)
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse(
                    success = true,
                    statusCode = 200,
                    message = "User profile updated successfully",
                    data = profile
                )
            )
    }
}