package com.example.pickly.user.repository

import com.example.pickly.user.domain.User
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface UserRepository : JpaRepository<User, UUID> {

    fun findByProviderAndProviderId(provider: String, providerId: String): User?

    fun findByEmail(email: String): User?

    fun existsByEmail(email: String): Boolean
}
