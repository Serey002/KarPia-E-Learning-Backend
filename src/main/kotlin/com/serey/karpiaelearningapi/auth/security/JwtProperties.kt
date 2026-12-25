package com.serey.karpiaelearningapi.auth.security

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component
import org.springframework.validation.annotation.Validated
import java.util.concurrent.TimeUnit

@Component
@ConfigurationProperties(prefix = "spring.security.jwt")
@Validated
class JwtProperties {
    @field:NotBlank
    lateinit var secret: String

    @field:NotBlank
    lateinit var issuer: String

    @field:Positive
    var accessTokenExpiration: Long = TimeUnit.DAYS.toMillis(1)

    @field:Positive
    var refreshTokenExpiration: Long = TimeUnit.DAYS.toMillis(7)
}