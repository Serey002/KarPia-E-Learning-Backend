package com.serey.karpiaelearningapi.course.service.implementation

import com.serey.karpiaelearningapi.auth.security.AuthenticatedUser
import com.serey.karpiaelearningapi.category.repository.CategoryRepository
import com.serey.karpiaelearningapi.chapter.repository.ChapterRepository
import com.serey.karpiaelearningapi.course.dto.request.CreateCourseRequest
import com.serey.karpiaelearningapi.course.dto.request.UpdateCourseRequest
import com.serey.karpiaelearningapi.course.dto.response.CourseResponse
import com.serey.karpiaelearningapi.course.entity.CourseEntity
import com.serey.karpiaelearningapi.course.repository.CourseRepository
import com.serey.karpiaelearningapi.course.service.CourseService
import com.serey.karpiaelearningapi.shared.enum.CourseStatus
import com.serey.karpiaelearningapi.shared.exception.BusinessException
import com.serey.karpiaelearningapi.shared.exception.ResourceNotFoundException
import com.serey.karpiaelearningapi.user.repository.AdminRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class CourseServiceImpl(
    private val courseRepository: CourseRepository,
    private val categoryRepository: CategoryRepository,
    private val adminRepository: AdminRepository,
    private val chapterRepository: ChapterRepository,
): CourseService {
    override fun getAllCourses(keyword: String?, categoryId: Long?, page: Int, size: Int): Page<CourseResponse> {
        val pageable = PageRequest.of(
            page,
            size,
            Sort.by(Sort.Direction.ASC, "title")
        )
        val courses = courseRepository.searchAndFilterCourse(
            keyword  = keyword?.trim()?.takeIf { it.isNotEmpty() },
            categoryId = categoryId,
            pageable = pageable
        )
        return courses.map { it.toResponse() }
    }

    override fun getCourseById(id: Long): CourseResponse {
        val course = findCourseById(id)
        return course.toResponse()
    }

    override fun createCourse(request: CreateCourseRequest): CourseResponse {
        val category = categoryRepository.findById(request.categoryId)
            .orElseThrow {
                ResourceNotFoundException(
                    "Category ${request.categoryId} not found",
                )
            }

        val authenticatedUser = getAuthenticatedUser()
        val admin = adminRepository.findByUser_Id(authenticatedUser.userId)
            .orElseThrow {
                ResourceNotFoundException(
                    "User ${authenticatedUser.userId} not found",
                )
            }
        val slug = generateUniqueSlug(request.title)
        val course = CourseEntity(
            category = category,
            createdByAdmin = admin,
            title = request.title.trim(),
            slug = slug,
            description = request.description,
            thumbnailUrl = request.thumbnailUrl,
            status = CourseStatus.PUBLISHED,
            language = request.language,
            skillLevel = request.skillLevel,
        )
        val savedCourse = courseRepository.save(course)
        return savedCourse.toResponse()

    }

    override fun updateCourse(id: Long, request: UpdateCourseRequest): CourseResponse {
        val course = findCourseById(id)
        val category = categoryRepository.findById(request.categoryId)
            .orElseThrow {
                ResourceNotFoundException(
                    "Category ${request.categoryId} not found"
                )
            }
        val newSlug = generateUniqueSlug(
            title = request.title?: course.title,
            excludeCourseId = id
        )

        course.category = category
        course.title = request.title?: course.title
        course.slug = newSlug
        course.description = request.description?: course.description
        course.thumbnailUrl = request.thumbnailUrl?: course.thumbnailUrl
        course.language = request.language ?: course.language
        course.skillLevel = request.skillLevel?: course.skillLevel
        val updateCourse = courseRepository.save(course)
        return updateCourse.toResponse()
    }

    override fun deleteCourse(id: Long) {
        val course = findCourseById(id)
        if (chapterRepository.existsByCourseId(id)) {
            throw BusinessException(
                "Cannot delete this course because it still has chapters"
            )
        }
        courseRepository.delete(course)
    }



    private fun findCourseById(id: Long): CourseEntity {
        return courseRepository.findById(id)
            .orElseThrow {
                ResourceNotFoundException(
                    "Course $id not found",
                )
            }
    }

    private fun getAuthenticatedUser(): AuthenticatedUser{
        val principal = SecurityContextHolder.getContext().authentication?.principal
        return principal as? AuthenticatedUser?:
        throw ResourceNotFoundException(
            "Authenticated user not found",
        )
    }

    private fun generateUniqueSlug(
        title: String,
        excludeCourseId: Long? = null,
    ): String {
        val baseSlug = title.trim()
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('-')
            .ifBlank { "Course" }

        var candidate = baseSlug
        var counter = 2
        while (true) {
            val existingCourse = courseRepository.findBySlug(candidate)
            if (existingCourse == null || existingCourse.id == excludeCourseId) {
                return candidate
            }
            candidate = "$baseSlug-$counter"
            counter++
        }
    }


    private fun CourseEntity.toResponse(): CourseResponse {
        return CourseResponse(
            id = requireNotNull(id),
            categoryId = requireNotNull(category.id),
            createdByAdminId = requireNotNull(createdByAdmin.id),
            title = title,
            slug = slug,
            description = description,
            thumbnailUrl = thumbnailUrl,
            status = status.name,
            language = language,
            skillLevel = skillLevel,
            createdAt = createdAt,
            updatedAt = updatedAt,

        )
    }
}