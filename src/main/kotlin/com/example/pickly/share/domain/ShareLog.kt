package com.example.pickly.share.domain

import com.example.pickly.common.domain.BaseEntity
import com.example.pickly.content.domain.ContentSet
import com.example.pickly.user.domain.User
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(
    name = "share_logs",
    indexes = [
        Index(name = "idx_share_logs_share_code", columnList = "share_code", unique = true),
        Index(name = "idx_share_logs_set_id", columnList = "set_id"),
    ],
)
class ShareLog(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "share_id", columnDefinition = "BINARY(16)")
    val shareId: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    val user: User? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "set_id", nullable = false)
    val contentSet: ContentSet,

    @Column(name = "share_code", nullable = false, unique = true, length = 8)
    val shareCode: String,

    @Column(length = 50)
    var channel: String? = null,
) : BaseEntity()
