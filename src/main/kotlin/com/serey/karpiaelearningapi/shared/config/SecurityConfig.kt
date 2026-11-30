package com.serey.karpiaelearningapi.shared.config

import com.serey.karpiaelearningapi.auth.security.JwtAuthenticationFilter
import com.serey.karpiaelearningapi.auth.security.JwtService
import com.serey.karpiaelearningapi.shared.Appconstants
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

@Configuration
@EnableWebSecurity
class SecurityConfig(
    private val jwtService: JwtService
){

    val jwtAuthenticationFilter = JwtAuthenticationFilter(jwtService)

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .sessionManagement {
                it.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            }
            .authorizeHttpRequests {
                it.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                it.requestMatchers(Appconstants.MAIN_PATH+"/auth/**").permitAll()
                it.requestMatchers(Appconstants.MAIN_PATH+"/error").permitAll()

                it.requestMatchers(
                    HttpMethod.GET,
                    Appconstants.MAIN_PATH+"/categories",
                    Appconstants.MAIN_PATH+"/categories/**",
                ).permitAll()

                it.requestMatchers(
                    Appconstants.MAIN_PATH+"/admin/**"
                ).hasRole("ADMIN")

                it.requestMatchers(
                    Appconstants.MAIN_PATH+"/student/**"
                ).hasRole("STUDENT")

                it.anyRequest().authenticated()
            }

        //Return 401 when authentication is required
            .exceptionHandling { exception ->
                exception.authenticationEntryPoint { _, response, _ ->
                    response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Unauthorized"
                    )
                }
            }

        //Disable default authentication mechanisms
            .httpBasic { it.disable() }
            .formLogin { it.disable() }
            .logout { it.disable() }

        //Add JWT filter before username or password filter
            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter::class.java
            )

        return http.build()
    }
}