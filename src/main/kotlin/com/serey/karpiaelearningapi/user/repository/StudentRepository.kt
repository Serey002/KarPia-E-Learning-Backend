package com.serey.karpiaelearningapi.user.repository

import com.serey.karpiaelearningapi.user.entity.StudentEntity
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface StudentRepository: JpaRepository<StudentEntity, Long> {
    fun findByPhoneNumber(phoneNumber: String?): StudentEntity?
    fun findByUser_Id(userId: Long?): Optional<StudentEntity>
    fun existsByPhoneNumber(phoneNumber: String): Boolean

    @Query(
        value = """
            SELECT s
            FROM StudentEntity s
            WHERE (
                COALESCE(:keyword, '') = ''
                OR LOWER(s.firstName) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))
                OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))
            )
        """,
        countQuery = """
            SELECT COUNT(s)
            FROM StudentEntity s
            WHERE (
                :keyword IS NULL
                OR LOWER(s.firstName) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))
                OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))
            )
        """
    )
    fun searchStudents(
        @Param("keyword") keyword: String?,
        pageable: Pageable,
    ): Page<StudentEntity>

    fun existsByPhoneNumberAndIdNot(phoneNumber: String?, id: Long): Boolean
}