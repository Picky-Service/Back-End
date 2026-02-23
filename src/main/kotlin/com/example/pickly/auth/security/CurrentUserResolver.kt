package com.example.pickly.auth.security

import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import org.springframework.core.MethodParameter
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.bind.support.WebDataBinderFactory
import org.springframework.web.context.request.NativeWebRequest
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.method.support.ModelAndViewContainer
import java.util.UUID

@Component
class CurrentUserResolver : HandlerMethodArgumentResolver {

    override fun supportsParameter(parameter: MethodParameter): Boolean {
        return parameter.hasParameterAnnotation(CurrentUser::class.java)
                && parameter.parameterType == UUID::class.java
    }

    override fun resolveArgument(
        parameter: MethodParameter,
        mavContainer: ModelAndViewContainer?,
        webRequest: NativeWebRequest,
        binderFactory: WebDataBinderFactory?,
    ): UUID? {
        val annotation = parameter.getParameterAnnotation(CurrentUser::class.java)!!
        val authentication = SecurityContextHolder.getContext().authentication
        val principal = authentication?.principal as? UserPrincipal

        if (principal == null) {
            if (annotation.required) {
                throw BusinessException(ErrorCode.UNAUTHORIZED)
            }
            return null
        }

        return principal.userId
    }
}
