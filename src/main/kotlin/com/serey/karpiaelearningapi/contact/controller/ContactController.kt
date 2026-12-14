package com.serey.karpiaelearningapi.contact.controller

import com.serey.karpiaelearningapi.contact.dto.request.ContactRequest
import com.serey.karpiaelearningapi.contact.service.ContactService
import com.serey.karpiaelearningapi.shared.Appconstants
import com.serey.karpiaelearningapi.shared.response.ApiResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping(Appconstants.MAIN_PATH+"/contact")
class ContactController(
    private val contactService: ContactService
) {

    @PostMapping
    fun sendContactMessage(
        @Valid @RequestBody request: ContactRequest
    ): ResponseEntity<ApiResponse<Nothing>> {
        contactService.sendContactMessage(request)
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse.success(
                    statusCode = 200,
                    message = "Your message has bean send successfully.",
                )
            )

    }
}