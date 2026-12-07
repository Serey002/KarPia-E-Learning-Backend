package com.serey.karpiaelearningapi.user.controller

import com.serey.karpiaelearningapi.shared.Appconstants
import com.serey.karpiaelearningapi.shared.response.ApiResponse
import com.serey.karpiaelearningapi.user.dto.respone.UserProfileResponse
import com.serey.karpiaelearningapi.user.service.UserService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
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
                    message = "User profile retrieved successfully",
                    data = profile
                )
            )
    }
}