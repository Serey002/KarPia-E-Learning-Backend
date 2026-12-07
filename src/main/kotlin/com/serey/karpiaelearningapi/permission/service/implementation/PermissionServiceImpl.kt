package com.serey.karpiaelearningapi.permission.service.implementation

import com.serey.karpiaelearningapi.permission.repository.RolePermissionRepository
import com.serey.karpiaelearningapi.permission.service.PermissionService
import com.serey.karpiaelearningapi.user.repository.UserRoleRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class PermissionServiceImpl(
    private val userRoleRepository: UserRoleRepository,
    private val rolePermissionRepository: RolePermissionRepository
): PermissionService {
    @Transactional(readOnly = true)
    override fun getPermissionByUserId(userId: Long): List<String> {
        val userRoles = userRoleRepository.findAllByUser_Id(userId)

        val roleIds = userRoles.mapNotNull { it.role.id }
        if (roleIds.isEmpty()) {
            return emptyList()
        }
        val rolePermissions = rolePermissionRepository.findAllByRole_IdIn(roleIds)
        return rolePermissions.map { it.permission.name }.distinct()
    }
}