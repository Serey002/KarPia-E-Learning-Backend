package com.serey.karpiaelearningapi.auth.repository

import com.serey.karpiaelearningapi.auth.entity.RefreshTokenEntity
import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface RefreshTokenRepository: JpaRepository<RefreshTokenEntity, Long> {

    fun findByTokenHash(tokenHash: String): RefreshTokenEntity?

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT rt FROM RefreshTokenEntity rt
        WHERE rt.tokenHash = :tokenHash
    """)
    fun findByTokenHashForUpdate(@Param("tokenHash") tokenHash: String): RefreshTokenEntity?

    fun findAllByUser_IdAndRevokedAtIsNull(userId: Long): List<RefreshTokenEntity>
    fun existsByTokenHash(tokenHash: String): Boolean

    fun deleteAllByUser_Id(userId: Long)
}