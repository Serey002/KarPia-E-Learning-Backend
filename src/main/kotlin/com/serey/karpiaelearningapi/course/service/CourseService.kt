package com.serey.karpiaelearningapi.course.service

import com.serey.karpiaelearningapi.course.dto.request.CreateCourseRequest
import com.serey.karpiaelearningapi.course.dto.request.UpdateCourseRequest
import com.serey.karpiaelearningapi.course.dto.response.CourseResponse
import org.springframework.data.domain.Page


interface CourseService {
    fun getAllCourses(keyword: String?, categoryId: Long?, page: Int, size: Int): Page<CourseResponse>
    fun getCourseById(id: Long): CourseResponse
    fun createCourse(request: CreateCourseRequest): CourseResponse
    fun updateCourse(id: Long, request: UpdateCourseRequest): CourseResponse
    fun deleteCourse(id: Long)
}