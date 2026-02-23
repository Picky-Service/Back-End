package com.example.pickly.content.domain

import com.example.pickly.common.domain.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(name = "banned_word")
class BannedWord(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", columnDefinition = "BINARY(16)")
    val id: UUID? = null,

    @Column(nullable = false, unique = true, length = 100)
    val word: String,
) : BaseEntity()
