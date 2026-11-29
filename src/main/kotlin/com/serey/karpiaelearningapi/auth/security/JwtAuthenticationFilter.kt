package com.serey.karpiaelearningapi.auth.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.jwt.JwtException
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.web.filter.OncePerRequestFilter

class JwtAuthenticationFilter(
    private val jwtService: JwtService
): OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val authorizationHeader = request.getHeader("Authorization")
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ", ignoreCase = true)) {
            filterChain.doFilter(request, response)
            return
        }

        val token = authorizationHeader.substring(7).trim()
        if (token.isBlank()) {
            filterChain.doFilter(request, response)
            return
        }
        try {
            val jwt = jwtService.decodeToken(token)
            val tokenType = jwt.getClaimAsString("token_type")
            if (tokenType != "access"){
                filterChain.doFilter(request, response)
                return
            }

            //get user info from jwt
            val userId = jwt.subject?.toLong()
            val email = jwt.getClaimAsString("email") ?:
            throw IllegalArgumentException("Email claim is missing")
            val roles = jwt.getClaimAsStringList("roles") ?: emptyList()
            val authenticatedUser = AuthenticatedUser(
                userId = userId,
                email = email,
                roles = roles,
            )

            val authorities = roles.map { role ->
                SimpleGrantedAuthority(
                    if (role.startsWith("ROLE_")) role else "ROLE_$role"
                )
            }

            val authentication = UsernamePasswordAuthenticationToken(
                authenticatedUser,
                null,
                authorities
            )

            authentication.details = WebAuthenticationDetailsSource().buildDetails(request)
            val context = SecurityContextHolder.createEmptyContext()
            context.authentication = authentication
            SecurityContextHolder.setContext(context)
        } catch (ex: JwtException) {
            SecurityContextHolder.clearContext()
        } catch (ex: IllegalArgumentException) {
            SecurityContextHolder.clearContext()
        }

        filterChain.doFilter(request, response)
    }
}