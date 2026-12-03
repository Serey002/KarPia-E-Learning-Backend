package com.serey.karpiaelearningapi.course.repository

import com.serey.karpiaelearningapi.course.entity.CourseEntity
import org.springframework.data.domain.Page
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.data.domain.Pageable

interface CourseRepository: JpaRepository<CourseEntity, Long> {
    fun existsBySlug(slug: String): Boolean
    fun findBySlug(slug: String): CourseEntity?
    fun findAllByCategoryId(categoryId: Long): List<CourseEntity>
    fun findByTitleContainingIgnoreCase(keyword: String): List<CourseEntity>

    @Query(
        """
        SELECT c FROM CourseEntity c
        WHERE (
                COALESCE(:keyword, '') = '' 
                OR LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%')))
        AND (:categoryId IS NULL OR c.category.id = :categoryId)
    """
    )
    fun searchAndFilterCourse(
        @Param("keyword") keyword: String?,
        @Param("categoryId") categoryId: Long?,
        pageable: Pageable
    ): Page<CourseEntity>
}