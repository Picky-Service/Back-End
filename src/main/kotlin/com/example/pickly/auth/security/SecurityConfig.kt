package com.example.pickly.auth.security

import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.common.response.ApiResponse
import tools.jackson.databind.ObjectMapper
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

@Configuration
@EnableWebSecurity
class SecurityConfig(
    private val jwtAuthenticationFilter: JwtAuthenticationFilter,
    private val objectMapper: ObjectMapper,
) {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .cors {}
            .csrf { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)
            .authorizeHttpRequests { auth ->
                auth
                    // 인증 불필요
                    .requestMatchers(HttpMethod.POST, "/api/v1/auth/google").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/v1/auth/refresh").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/feed").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/rankings").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/share/**").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/v1/referral/track").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/sets/{id}").permitAll()
                    // 운영자 전용
                    .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                    // 나머지 API는 인증 필요
                    .requestMatchers("/api/v1/**").authenticated()
                    .anyRequest().permitAll()
            }
            .exceptionHandling { ex ->
                ex.authenticationEntryPoint { _, response, _ ->
                    writeErrorResponse(response, ErrorCode.UNAUTHORIZED)
                }
                ex.accessDeniedHandler { _, response, _ ->
                    writeErrorResponse(response, ErrorCode.FORBIDDEN)
                }
            }

        return http.build()
    }

    private fun writeErrorResponse(response: jakarta.servlet.http.HttpServletResponse, errorCode: ErrorCode) {
        response.status = errorCode.status.value()
        response.contentType = MediaType.APPLICATION_JSON_VALUE
        response.characterEncoding = "UTF-8"
        objectMapper.writeValue(response.writer, ApiResponse.error(errorCode.code, errorCode.message))
    }
}
