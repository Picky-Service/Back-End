package com.example.pickly.common.service

import org.springframework.context.MessageSource
import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.stereotype.Service

@Service
class MessageService(private val messageSource: MessageSource) {

    fun get(code: String, vararg args: Any): String =
        messageSource.getMessage(code, args, LocaleContextHolder.getLocale())

    fun getErrorMessage(errorCode: String): String = get("error.$errorCode")
}
