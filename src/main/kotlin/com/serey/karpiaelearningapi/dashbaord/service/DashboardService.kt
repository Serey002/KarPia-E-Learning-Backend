package com.serey.karpiaelearningapi.dashbaord.service

import com.serey.karpiaelearningapi.dashbaord.dto.response.DashboardStatisticsResponse

interface DashboardService {

    fun getDashboardStatistics(): DashboardStatisticsResponse
}