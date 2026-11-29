package com.serey.karpiaelearningapi.auth.security

import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtException
import org.springframework.stereotype.Service
import java.time.Instant


@Service
class JwtService(
    private val jwtEncoder: JwtEncoder,
    private val jwtDecoder: JwtDecoder,
    private val jwtProperties: JwtProperties
) {

    fun generateToken(
        userId: Long,
        email: String,
        roles: List<String>
    ): String {
        val now = Instant.now()
        val expiration = now.plusSeconds(
            jwtProperties.accessTokenExpiration
        )

        val header = JwsHeader
            .with(MacAlgorithm.HS256)
            .build()

        val claims = JwtClaimsSet
            .builder()
            .issuer(jwtProperties.issuer)
            .subject(userId.toString())
            .issuedAt(now)
            .expiresAt(expiration)
            .claim("email", email)
            .claim("roles", roles)
            .claim("token_type", "Bearer")
            .build()

        val jwt = jwtEncoder.encode(
            JwtEncoderParameters.from(header, claims)
        )
        return jwt.tokenValue
    }

    fun decodeToken(token: String): Jwt {
        return jwtDecoder.decode(token)
    }

    fun isTokenValid(token: String): Boolean {
        return try {
            jwtDecoder.decode(token)
            true
        } catch (ex: JwtException) {
            false
        }
    }
}