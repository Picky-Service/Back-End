package com.example.pickly.content.domain

import com.example.pickly.common.domain.BaseEntity
import com.example.pickly.common.domain.SpiceLevel
import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(
    name = "content_set",
    indexes = [
        Index(name = "idx_status_created_at", columnList = "status, created_at"),
        Index(name = "idx_type_status", columnList = "type, status"),
        Index(name = "idx_created_by", columnList = "created_by"),
    ],
)
class ContentSet(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "set_id", columnDefinition = "BINARY(16)")
    val setId: UUID? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val type: ContentType,

    @Column(nullable = false, length = 100)
    val title: String,

    @Column(nullable = false, length = 50)
    val category: String,

    @Enumerated(EnumType.STRING)
    @Column(name = "spice_level", nullable = false)
    val spiceLevel: SpiceLevel,

    @Column(nullable = false)
    val language: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: ContentStatus = ContentStatus.PENDING,

    @Column(name = "reject_reason", length = 500)
    var rejectReason: String? = null,

    @Column(name = "created_by", columnDefinition = "BINARY(16)", nullable = false)
    val createdBy: UUID,

    @OneToMany(mappedBy = "contentSet", cascade = [CascadeType.ALL], orphanRemoval = true)
    val items: MutableList<Item> = mutableListOf(),
) : BaseEntity()
