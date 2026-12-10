package com.serey.karpiaelearningapi.shared.config

import com.serey.karpiaelearningapi.shared.response.ApiResponse
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.MediaType
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.web.access.AccessDeniedHandler
import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper
import java.nio.charset.StandardCharsets

@Component
class RestAccessDeniedHandler(
    private val objectMapper: ObjectMapper,
): AccessDeniedHandler {
    override fun handle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        accessDeniedException: AccessDeniedException
    ) {
        response.status = HttpServletResponse.SC_FORBIDDEN
        response.contentType = MediaType.APPLICATION_JSON_VALUE
        response.characterEncoding = StandardCharsets.UTF_8.name()

        val body = ApiResponse.failure(
            statusCode = response.status,
            message = "You are not have permission to access this resource.",
        )
        objectMapper.writeValue(response.outputStream, body)
    }

}