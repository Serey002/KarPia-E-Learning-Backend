package com.serey.karpiaelearningapi.course.repository

import com.serey.karpiaelearningapi.course.dto.request.CreateCourseRequest
import com.serey.karpiaelearningapi.course.entity.CourseEntity
import org.springframework.data.jpa.repository.JpaRepository

interface CourseRepository: JpaRepository<CourseEntity, Long> {
    fun existsBySlug(slug: String): Boolean
    fun findBySlug(slug: String): CourseEntity?
    fun findAllByCategoryId(categoryId: Long): List<CourseEntity>
}