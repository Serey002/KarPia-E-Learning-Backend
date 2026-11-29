package com.serey.karpiaelearningapi.auth.repository

import com.serey.karpiaelearningapi.auth.entity.RefreshTokenEntity
import org.springframework.data.jpa.repository.JpaRepository

interface RefreshTokenRepository: JpaRepository<RefreshTokenEntity, Long> {

    fun findByTokenHash(tokenHash: String): RefreshTokenEntity?
    fun findAllByUser_IdAndRevokedAtIsNull(userId: Long): List<RefreshTokenEntity>
}