package com.serey.karpiaelearningapi.dashbaord.controller

import com.serey.karpiaelearningapi.dashbaord.dto.response.DashboardStatisticsResponse
import com.serey.karpiaelearningapi.dashbaord.service.DashboardService
import com.serey.karpiaelearningapi.shared.Appconstants
import com.serey.karpiaelearningapi.shared.response.ApiResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping(Appconstants.MAIN_PATH+"/dashboard/statistics")
class DashboardController(
    private val dashboardService: DashboardService
) {
    @PreAuthorize("hasAuthority('DASHBOARD_READ')")
    @GetMapping()
    fun getDashboardStatistics(): ResponseEntity<ApiResponse<DashboardStatisticsResponse>> {
        val dashboardStatistics = dashboardService.getDashboardStatistics()
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse(
                    success = true,
                    statusCode = 200,
                    message = "Dashboard statistics retrieved",
                    data = dashboardStatistics
                )
            )
    }

}