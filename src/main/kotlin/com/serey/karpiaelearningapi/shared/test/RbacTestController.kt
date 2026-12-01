package com.serey.karpiaelearningapi.shared.test

import com.serey.karpiaelearningapi.shared.Appconstants
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController


@RestController
@RequestMapping("${Appconstants.MAIN_PATH}/test")
class RbacTestController {
    @GetMapping("/public")
    fun publicEndpoint(): String {
        return "Public endpoint"
    }

    @GetMapping("/admin")
    fun adminEndpoint(): String {
        return "Admin endpoint"
    }

    @GetMapping("/student")
    fun studentEndpoint(): String {
        return "Student endpoint"
    }
}