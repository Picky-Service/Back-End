package com.example.pickly.content.repository

import com.example.pickly.content.domain.BannedWord
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface BannedWordRepository : JpaRepository<BannedWord, UUID> {

    fun findByWord(word: String): BannedWord?

    fun existsByWord(word: String): Boolean
}
