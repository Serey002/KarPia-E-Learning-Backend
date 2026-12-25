package com.serey.karpiaelearningapi.shared.config

import com.serey.karpiaelearningapi.auth.security.GoogleOAuth2SuccessHandler
import com.serey.karpiaelearningapi.auth.security.JwtAuthenticationFilter
import com.serey.karpiaelearningapi.auth.security.JwtService
import com.serey.karpiaelearningapi.permission.service.PermissionService
import com.serey.karpiaelearningapi.shared.Appconstants
import jakarta.servlet.DispatcherType
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

@Configuration
@EnableMethodSecurity
class SecurityConfig(
    private val jwtService: JwtService,
    private val authenticationEntryPoint: RestAuthenticationEntryPoint,
    private val accessDeniedHandler: RestAccessDeniedHandler,
    private val permissionService: PermissionService,
    private val googleOAuth2SuccessHandler: GoogleOAuth2SuccessHandler
){

    val jwtAuthenticationFilter = JwtAuthenticationFilter(jwtService, permissionService)

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .cors {  }
            .csrf { it.disable() }
            .sessionManagement {
                it.sessionCreationPolicy(
                    SessionCreationPolicy.IF_REQUIRED
                )
            }
            .authorizeHttpRequests {
                it.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                it.requestMatchers(Appconstants.MAIN_PATH+"/auth/**").permitAll()
                it.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                it.requestMatchers("/error").permitAll()
                it.requestMatchers(
                    HttpMethod.GET,
                    Appconstants.MAIN_PATH+"/catgories",
                    Appconstants.MAIN_PATH+"/categories/**"
                ).permitAll()
                it.requestMatchers(
                    HttpMethod.GET,
                    Appconstants.MAIN_PATH+"/courses",
                ).permitAll()
                it.requestMatchers(
                    HttpMethod.GET,
                    Appconstants.MAIN_PATH+"/courses/**"
                ).authenticated()
                it.requestMatchers(
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**",
                ).permitAll()

                it.requestMatchers(
                    HttpMethod.POST,
                    Appconstants.MAIN_PATH+"/contact",
                )

                it.requestMatchers(
                    HttpMethod.POST,
                    Appconstants.MAIN_PATH+"/auth/otp/**"
                ).permitAll()

                it.requestMatchers(
                    HttpMethod.POST,
                    Appconstants.MAIN_PATH+"/auth/forgot-password"
                ).permitAll()

                it.requestMatchers(
                    HttpMethod.POST,
                    Appconstants.MAIN_PATH+"/auth/google/link/verify"
                ).permitAll()

                it.requestMatchers(
                    HttpMethod.POST,
                    Appconstants.MAIN_PATH+"/auth/google/exchange"
                ).permitAll()

                it.anyRequest().permitAll()
            }

            //Return 401 and 403 when authentication and authorization are required
            .exceptionHandling {
                it.authenticationEntryPoint(authenticationEntryPoint)
                it.accessDeniedHandler(accessDeniedHandler)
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

            .oauth2Login {
                it.successHandler(googleOAuth2SuccessHandler)
            }

        return http.build()
    }

    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val configuration = CorsConfiguration()
        configuration.allowedOrigins = listOf("http://localhost:4200", "http://localhost:4300", "http://localhost:8081")
        configuration.allowedMethods = listOf("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        configuration.allowedHeaders = listOf("Authorization", "Content-Type", "Accept", "Origin")
        configuration.allowCredentials = true
        val source = UrlBasedCorsConfigurationSource()
        source.registerCorsConfiguration("/**", configuration)
        return source
    }
}