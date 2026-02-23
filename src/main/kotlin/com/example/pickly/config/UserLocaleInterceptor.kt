package com.example.pickly.config

import com.example.pickly.auth.infrastructure.JwtTokenProvider
import com.example.pickly.user.repository.UserRepository
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.servlet.HandlerInterceptor
import java.util.Locale

@Component
class UserLocaleInterceptor(
    private val jwtTokenProvider: JwtTokenProvider,
    private val userRepository: UserRepository,
) : HandlerInterceptor {

    override fun preHandle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        handler: Any,
    ): Boolean {
        try {
            val authHeader = request.getHeader("Authorization") ?: return true
            if (!authHeader.startsWith("Bearer ")) return true

            val token = authHeader.substring(7)
            if (!jwtTokenProvider.validateAccessToken(token)) return true

            val userId = jwtTokenProvider.getUserIdFromToken(token)
            val user = userRepository.findById(userId).orElse(null) ?: return true

            val locale = Locale.forLanguageTag(user.language)
            LocaleContextHolder.setLocale(locale)
        } catch (_: Exception) {
            // Locale resolution failure is non-critical; fall back to Accept-Language
        }
        return true
    }
}
