package com.example.pickly.auth.security

@Target(AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.RUNTIME)
annotation class CurrentUser(
    val required: Boolean = true,
)
