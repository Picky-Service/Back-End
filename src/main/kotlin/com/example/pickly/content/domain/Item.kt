package com.example.pickly.content.domain

import com.example.pickly.common.domain.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(name = "item")
class Item(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "item_id", columnDefinition = "BINARY(16)")
    val itemId: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "set_id", nullable = false)
    val contentSet: ContentSet,

    @Column(nullable = false, length = 200)
    val text: String,

    @Column(name = "image_url", length = 500)
    val imageUrl: String? = null,

    @Column(nullable = false)
    val position: Int,
) : BaseEntity()
