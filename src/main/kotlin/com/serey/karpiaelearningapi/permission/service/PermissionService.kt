package com.serey.karpiaelearningapi.permission.service

interface PermissionService {
    fun getPermissionByUserId(userId: Long): List<String>
}