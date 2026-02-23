package com.example.pickly.user.domain

import com.example.pickly.common.domain.BaseEntity
import com.example.pickly.common.domain.SpiceLevel
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.time.LocalDate
import java.util.UUID

@Entity
@Table(
    name = "users",
    uniqueConstraints = [
        UniqueConstraint(columnNames = ["provider", "provider_id"]),
        UniqueConstraint(columnNames = ["email"]),
    ],
)
class User(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "user_id", columnDefinition = "BINARY(16)")
    val userId: UUID? = null,

    @Column(nullable = false)
    val provider: String,

    @Column(name = "provider_id", nullable = false)
    val providerId: String,

    @Column(nullable = false)
    var email: String,

    var nickname: String? = null,

    @Column(name = "profile_image_url")
    var profileImageUrl: String? = null,

    @Column(nullable = false)
    var language: String = "ko",

    var country: String? = null,

    @Column(name = "birth_year")
    var birthYear: Int? = null,

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    var gender: Gender? = null,

    @Column(columnDefinition = "JSON")
    var interests: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "spice_level")
    var spiceLevel: SpiceLevel? = null,

    @Column(name = "onboarding_completed", nullable = false)
    var onboardingCompleted: Boolean = false,

    @Column(name = "daily_create_count", nullable = false)
    var dailyCreateCount: Int = 0,

    @Column(name = "last_create_date")
    var lastCreateDate: LocalDate? = null,

    @Column(name = "streak_count", nullable = false)
    var streakCount: Int = 0,

    @Column(name = "last_active_date")
    var lastActiveDate: LocalDate? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var role: UserRole = UserRole.USER,

    @Column(nullable = false)
    var banned: Boolean = false,
) : BaseEntity()
