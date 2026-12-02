package com.serey.karpiaelearningapi.course.service

import com.serey.karpiaelearningapi.course.dto.request.CreateCourseRequest
import com.serey.karpiaelearningapi.course.dto.request.UpdateCourseRequest
import com.serey.karpiaelearningapi.course.dto.response.CourseResponse
import com.serey.karpiaelearningapi.course.entity.CourseEntity


interface CourseService {
    fun getAllCourses(): List<CourseResponse>
    fun getCourseById(id: Long): CourseResponse
    fun createCourse(request: CreateCourseRequest): CourseResponse
    fun updateCourse(id: Long, request: UpdateCourseRequest): CourseResponse
    fun deleteCourse(id: Long)
}