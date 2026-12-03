package com.serey.karpiaelearningapi.user.service

import com.serey.karpiaelearningapi.user.dto.respone.UserProfileResponse

interface UserService {
    fun getMyProfile(): UserProfileResponse
}