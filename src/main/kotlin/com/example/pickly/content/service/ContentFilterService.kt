package com.example.pickly.content.service

import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.content.domain.BannedWord
import com.example.pickly.content.repository.BannedWordRepository
import jakarta.annotation.PostConstruct
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.concurrent.ConcurrentHashMap

@Service
class ContentFilterService(
    private val bannedWordRepository: BannedWordRepository,
) {

    companion object {
        private val DEFAULT_BANNED_WORDS = setOf(
            "시발", "씨발", "병신", "지랄", "ㅅㅂ", "ㅂㅅ",
            "fuck", "shit", "damn", "bitch", "asshole",
        )
    }

    private val cache: MutableSet<String> = ConcurrentHashMap.newKeySet()

    @PostConstruct
    fun init() {
        val existing = bannedWordRepository.findAll()
        if (existing.isEmpty()) {
            val seeds = DEFAULT_BANNED_WORDS.map { BannedWord(word = it) }
            bannedWordRepository.saveAll(seeds)
            cache.addAll(DEFAULT_BANNED_WORDS)
        } else {
            cache.addAll(existing.map { it.word })
        }
    }

    fun validate(vararg texts: String) {
        texts.forEach { text ->
            if (containsBannedWord(text)) {
                throw BusinessException(ErrorCode.CONTENT_REJECTED)
            }
        }
    }

    fun containsBannedWord(text: String): Boolean {
        val lower = text.lowercase()
        return cache.any { lower.contains(it) }
    }

    fun getBannedWords(): Set<String> = cache.toSet()

    @Transactional
    fun addBannedWord(word: String) {
        val lower = word.lowercase()
        if (!bannedWordRepository.existsByWord(lower)) {
            bannedWordRepository.save(BannedWord(word = lower))
        }
        cache.add(lower)
    }

    @Transactional
    fun removeBannedWord(word: String): Boolean {
        val lower = word.lowercase()
        val entity = bannedWordRepository.findByWord(lower)
        if (entity != null) {
            bannedWordRepository.delete(entity)
        }
        return cache.remove(lower)
    }
}
