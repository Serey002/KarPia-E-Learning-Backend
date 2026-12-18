package com.serey.karpiaelearningapi.shared.exception

import com.serey.karpiaelearningapi.shared.response.ApiResponse
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.mail.MailException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.authorization.AuthorizationDeniedException
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.servlet.NoHandlerFoundException
import org.springframework.web.servlet.resource.NoResourceFoundException

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(AccessDeniedException::class)
    fun handleForbiddenException(
        e: AccessDeniedException
    ): ResponseEntity<ApiResponse<Nothing>> {
        val authentication = SecurityContextHolder.getContext().authentication
        val isAuthenticated = authentication != null
                && authentication.isAuthenticated
                && authentication !is AnonymousAuthenticationToken

        return if (!isAuthenticated) {
            ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(
                    ApiResponse.failure(
                        statusCode = 401,
                        message = "Authentication required. Please login"
                    )
                )
        } else {
            ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(
                    ApiResponse.failure(
                        statusCode = 403,
                        message = "You don't have permission to access this resource."
                    )
                )
        }
//        return ResponseEntity
//            .status(HttpStatus.FORBIDDEN)
//            .body(
//                ApiResponse.failure(
//                    statusCode = 403,
//                    message = "You are not have permission to perform this action",
//                )
//            )
    }

//    @ExceptionHandler(AuthorizationDeniedException::class)
//    fun handleAuthorizationException(
//        e: AuthorizationDeniedException
//    ): ResponseEntity<ApiResponse<Nothing>> {
//        return ResponseEntity
//            .status(HttpStatus.FORBIDDEN)
//            .body(
//                ApiResponse.failure(
//                    statusCode = 403,
//                    message = e.message ?: "You are not have permission to perform this action",
//                )
//            )
//    }

    @ExceptionHandler(AuthenticationException::class)
    fun handleAuthenticationException(
        e: AuthenticationException
    ): ResponseEntity<ApiResponse<Nothing>> {
        return ResponseEntity
            .status(HttpStatus.UNAUTHORIZED)
            .body(
                ApiResponse.failure(
                    statusCode = 401,
                    message = e.message ?: "Authentication error",
                )
            )
    }

    @ExceptionHandler(NoResourceFoundException::class)
    fun handleNoResourceException(
        e: NoResourceFoundException
    ): ResponseEntity<ApiResponse<Nothing>> {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(
                ApiResponse.failure(
                    statusCode = 404,
                    message = "The requested endpoint was not found",
                )
            )
    }

    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleResourceNotFoundException(e: ResourceNotFoundException):
            ResponseEntity<ApiResponse<Nothing>> {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ApiResponse.failure(
                statusCode = 404,
                message = e.message ?: "Resource not found",
                )
            )
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleMethodArgumentNotValidException(
        e: MethodArgumentNotValidException
    ): ResponseEntity<ApiResponse<Nothing>> {
        val errors = e.bindingResult.fieldErrors.associate {
            it.field to (it.defaultMessage ?: "Invalid value")
        }
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(
                ApiResponse.failure(
                    statusCode = 400,
                    message = "Validation failed",
                    errors = errors
                )
            )
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleInvalidRequestException(
        e: HttpMessageNotReadableException
    ): ResponseEntity<ApiResponse<Nothing>> {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(
                ApiResponse.failure(
                    statusCode = 400,
                    message = e.message ?: "Invalid request",
                )
            )
    }

    @ExceptionHandler(DataIntegrityViolationException::class)
    fun handleDataIntegrityViolationException(
        e: DataIntegrityViolationException
    ): ResponseEntity<ApiResponse<Nothing>> {
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(
                ApiResponse.failure(
                    statusCode = 400,
                    message = e.message ?: "Database constraint violation",
                )
            )
    }

    @ExceptionHandler(Exception::class)
    fun handleGlobalException(
        e: Exception
    ): ResponseEntity<ApiResponse<Nothing>> {
        e.printStackTrace()
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(
                ApiResponse.failure(
                    statusCode = 500,
                    message = e.message ?: "An unexpected error occurred",
                )
            )
    }

    @ExceptionHandler(DuplicateResourceException::class)
    fun handleDuplicateEmailException(
        e: DuplicateResourceException
    ): ResponseEntity<ApiResponse<Nothing>> {
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(ApiResponse.failure(
                statusCode = 409,
                message = e.message ?: "Resource already exists",
            )
        )
    }

    @ExceptionHandler(UsernameAlreadyExistException::class)
    fun handleUsernameAlreadyExistException(
        e: UsernameAlreadyExistException
    ): ResponseEntity<ApiResponse<Nothing>> {
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(
                ApiResponse.failure(
                    statusCode = 409,
                    message = e.message ?: "Username already exists",
                )
            )
    }

    @ExceptionHandler(BusinessException::class)
    fun handleBusinessException(
        e: BusinessException
    ): ResponseEntity<ApiResponse<Nothing>> {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
        .body(
            ApiResponse.failure(
                statusCode = 400,
                message = e.message ?: "An unexpected error occurred",
            )
        )
    }

    @ExceptionHandler(OtpCooldownException::class)
    fun handleOtpCooldownException(
        e: OtpCooldownException
    ): ResponseEntity<ApiResponse<Nothing>> {
        return ResponseEntity
            .status(HttpStatus.TOO_MANY_REQUESTS)
            .body(
                ApiResponse.failure(
                    statusCode = 429,
                    message = e.message ?: "Otp cooldown error",
                )
            )
    }

    @ExceptionHandler(NotVerifiedException::class)
    fun handleNotVerifiedException(
        e: NotVerifiedException
    ): ResponseEntity<ApiResponse<Nothing>> {
        return ResponseEntity
            .status(HttpStatus.FORBIDDEN)
            .body(
                ApiResponse.failure(
                    statusCode = 403,
                    message = e.message ?: "Please verify your account",
                )
            )
    }

    @ExceptionHandler(MailException::class)
    fun handleMailException(
        e: MailException
    ): ResponseEntity<ApiResponse<Nothing>> {
        return ResponseEntity
            .status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(
                ApiResponse.failure(
                    statusCode = 503,
                    message = "Unable to send mail at the moment. Pleases try again later.",
                )
            )
    }
}
