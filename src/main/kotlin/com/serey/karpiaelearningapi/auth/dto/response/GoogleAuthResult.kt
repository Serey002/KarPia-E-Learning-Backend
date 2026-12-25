package com.serey.karpiaelearningapi.auth.dto.response

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo


@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type"
)

@JsonSubTypes(
    JsonSubTypes.Type(
        value = GoogleAuthResult.LoginSuccess::class,
        name = "Login_success"
    ),
    JsonSubTypes.Type(
        value = GoogleAuthResult.VerificationRequired::class,
        name = "Verification_required"
    )
)
sealed class GoogleAuthResult {
    data class LoginSuccess(
        val authResponse: BaseAuthResponse
    ): GoogleAuthResult()
    data class VerificationRequired(
        val challengeId: String,
        val email: String,
        val expiresIn: Long,
    ): GoogleAuthResult()
}