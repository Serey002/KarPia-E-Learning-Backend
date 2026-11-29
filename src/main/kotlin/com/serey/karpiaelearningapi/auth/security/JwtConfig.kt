package com.serey.karpiaelearningapi.auth.security

import com.nimbusds.jose.jwk.source.ImmutableSecret
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtValidators
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import java.util.Base64
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec


@Configuration
class JwtConfig(
    private val jwtProperties: JwtProperties
) {
    private fun getSecretKey(): SecretKey {
        val secretBytes = Base64.getDecoder()
            .decode(jwtProperties.secret)

        require(secretBytes.size >= 32) {
            "JWT secret key needs to be 32 bytes."
        }

        return SecretKeySpec(secretBytes, "HmacSHA256")
    }

    @Bean
    fun jwtEncoder(): JwtEncoder {
        val secretKey = getSecretKey()
        return NimbusJwtEncoder(
            ImmutableSecret(secretKey)
        )
    }

    @Bean
    fun jwtDecoder(): JwtDecoder {
        val secretKey = getSecretKey()
        val decoder = NimbusJwtDecoder
            .withSecretKey(secretKey)
            .macAlgorithm(MacAlgorithm.HS256)
            .build()
        decoder.setJwtValidator(
            JwtValidators.createDefaultWithIssuer(
                jwtProperties.issuer
            )
        )
        return decoder
    }
}