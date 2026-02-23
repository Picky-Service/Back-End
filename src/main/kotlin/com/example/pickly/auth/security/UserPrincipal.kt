package com.example.pickly.auth.security

import java.util.UUID

data class UserPrincipal(
    val userId: UUID,
    val role: String,
)
