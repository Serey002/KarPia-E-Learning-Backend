package com.serey.karpiaelearningapi.dashbaord.repository

import com.serey.karpiaelearningapi.dashbaord.dto.response.CourseDistributionResponse
import com.serey.karpiaelearningapi.dashbaord.dto.response.MonthlyStudentGrowthResponse

interface DashboardRepository {
    fun countTotalStudios(): Long
    fun countTotalCourses(): Long
    fun countTotalCategories(): Long
    fun getCourseDistribution(): List<CourseDistributionResponse>
    fun getMonthlyStudentGrowth(): List<MonthlyStudentGrowthResponse>
}