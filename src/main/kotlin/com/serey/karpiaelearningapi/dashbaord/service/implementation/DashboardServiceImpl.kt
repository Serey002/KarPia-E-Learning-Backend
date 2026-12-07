package com.serey.karpiaelearningapi.dashbaord.service.implementation

import com.serey.karpiaelearningapi.dashbaord.dto.response.DashboardStatisticsResponse
import com.serey.karpiaelearningapi.dashbaord.repository.DashboardRepository
import com.serey.karpiaelearningapi.dashbaord.service.DashboardService
import org.springframework.stereotype.Service

@Service
class DashboardServiceImpl(
    private val dashboardRepository: DashboardRepository
): DashboardService {
    override fun getDashboardStatistics(): DashboardStatisticsResponse {
        val totalStudents = dashboardRepository.countTotalStudios()
        val totalCourses = dashboardRepository.countTotalCourses()
        val totalCategories = dashboardRepository.countTotalCategories()
        val courseDistribution =  dashboardRepository.getCourseDistribution()
        val monthlyStudentGrowth = dashboardRepository.getMonthlyStudentGrowth()
        return DashboardStatisticsResponse(
            totalStudents = totalStudents,
            totalCourses = totalCourses,
            totalCategories = totalCategories,
            courseDistribution = courseDistribution,
            monthlyStudentGrowth = monthlyStudentGrowth,
        )
    }
}