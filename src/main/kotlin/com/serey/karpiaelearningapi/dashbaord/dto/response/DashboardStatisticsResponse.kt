package com.serey.karpiaelearningapi.dashbaord.dto.response

data class DashboardStatisticsResponse(
 val totalStudents: Long,
 val totalCourses: Long,
 val totalCategories: Long,
 val courseDistribution: List<CourseDistributionResponse>,
 val monthlyStudentGrowth: List<MonthlyStudentGrowthResponse>,
)
