package com.serey.karpiaelearningapi.course.controller

import com.serey.karpiaelearningapi.course.dto.request.CreateCourseRequest
import com.serey.karpiaelearningapi.course.dto.request.UpdateCourseRequest
import com.serey.karpiaelearningapi.course.dto.response.CourseResponse
import com.serey.karpiaelearningapi.course.entity.CourseEntity
import com.serey.karpiaelearningapi.course.service.CourseService
import com.serey.karpiaelearningapi.shared.Appconstants
import com.serey.karpiaelearningapi.shared.response.ApiResponse
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping(Appconstants.MAIN_PATH+"/courses")
class CourseController(
    private val courseService: CourseService
){
    @GetMapping
    fun getAllCourse(
        @RequestParam(required = false) keyword: String?,
        @RequestParam(required = false) categoryId: Long?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
    ): ResponseEntity<ApiResponse<Page<CourseResponse>>> {
        val courses = courseService.getAllCourses(
            keyword = keyword,
            categoryId = categoryId,
            page = page,
            size = size
        )
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse(
                    success = true,
                    statusCode = 200,
                    message = "Courses retrieved successfully",
                    data = courses
                )
            )
    }

    @GetMapping("/{id}")
    fun getCourse(@PathVariable id: Long): ResponseEntity<ApiResponse<CourseResponse>> {
        val course = courseService.getCourseById(id)
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse(
                    success = true,
                    statusCode = 200,
                    message = "Course retrieved successfully",
                    data = course
                )
            )
    }
    @PreAuthorize("hasAuthority('COURSE_CREATE')")
    @PostMapping("/create")
    fun createCourse(
        @Valid @RequestBody request: CreateCourseRequest
    ): ResponseEntity<ApiResponse<CourseResponse>> {
        val course = courseService.createCourse(request)
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                ApiResponse(
                    success = true,
                    statusCode = 201,
                    message = "Course created successfully",
                    data = course
                )
            )
    }

    @PreAuthorize("hasAuthority('COURSE_UPDATE')")
    @PutMapping("/update/{id}")
    fun updateCourse(
        @PathVariable id: Long,
        @Valid @RequestBody request: UpdateCourseRequest
    ): ResponseEntity<ApiResponse<CourseResponse>> {
        val course = courseService.getCourseById(id)
        val updatedCourse = courseService.updateCourse(id, request)
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse(
                    success = true,
                    statusCode = 200,
                    message = "Course updated successfully",
                    data = course
                )
            )
    }

    @PreAuthorize("hasAuthority('COURSE_DELETE')")
    @DeleteMapping("/delete/{id}")
    fun deleteCourse(
        @PathVariable id: Long
    ): ResponseEntity<ApiResponse<String>> {
        val course = courseService.deleteCourse(id)
        return ResponseEntity
            .status(HttpStatus.NO_CONTENT)
            .body(
                ApiResponse(
                    success = false,
                    statusCode = 204,
                    message = "Course deleted successfully",
                    data = null
                )
            )
    }


}