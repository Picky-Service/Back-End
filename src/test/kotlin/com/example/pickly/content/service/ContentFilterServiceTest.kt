package com.example.pickly.content.service

import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.content.domain.BannedWord
import com.example.pickly.content.repository.BannedWordRepository
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@ExtendWith(MockKExtension::class)
class ContentFilterServiceTest {

    @MockK
    lateinit var bannedWordRepository: BannedWordRepository

    private lateinit var contentFilterService: ContentFilterService

    @BeforeEach
    fun setUp() {
        // DB에 이미 시드 데이터가 있는 시나리오
        val seedWords = listOf(
            BannedWord(word = "시발"),
            BannedWord(word = "씨발"),
            BannedWord(word = "병신"),
            BannedWord(word = "지랄"),
            BannedWord(word = "ㅅㅂ"),
            BannedWord(word = "ㅂㅅ"),
            BannedWord(word = "fuck"),
            BannedWord(word = "shit"),
            BannedWord(word = "damn"),
            BannedWord(word = "bitch"),
            BannedWord(word = "asshole"),
        )
        every { bannedWordRepository.findAll() } returns seedWords

        contentFilterService = ContentFilterService(bannedWordRepository)
        contentFilterService.init()
    }

    @Test
    fun `금칙어 탐지 - 포함`() {
        assertTrue(contentFilterService.containsBannedWord("시발 뭐야"))
    }

    @Test
    fun `금칙어 탐지 - 영문`() {
        assertTrue(contentFilterService.containsBannedWord("what the fuck"))
    }

    @Test
    fun `정상 텍스트 통과`() {
        assertFalse(contentFilterService.containsBannedWord("안녕하세요"))
    }

    @Test
    fun `대소문자 무관`() {
        assertTrue(contentFilterService.containsBannedWord("FUCK"))
        assertTrue(contentFilterService.containsBannedWord("Fuck"))
        assertTrue(contentFilterService.containsBannedWord("fUcK"))
    }

    @Test
    fun `validate 실패 시 CONTENT_REJECTED`() {
        val ex = assertThrows<BusinessException> {
            contentFilterService.validate("시발")
        }
        assertEquals(ErrorCode.CONTENT_REJECTED, ex.errorCode)
    }

    @Test
    fun `validate 성공`() {
        assertDoesNotThrow {
            contentFilterService.validate("정상 텍스트", "좋은 내용")
        }
    }

    @Test
    fun `금칙어 추가 - DB 저장 및 캐시 반영`() {
        // given
        every { bannedWordRepository.existsByWord("테스트금칙어") } returns false
        every { bannedWordRepository.save(any<BannedWord>()) } returns BannedWord(word = "테스트금칙어")

        assertFalse(contentFilterService.containsBannedWord("테스트금칙어"))

        // when
        contentFilterService.addBannedWord("테스트금칙어")

        // then
        assertTrue(contentFilterService.containsBannedWord("이건 테스트금칙어 입니다"))
        verify { bannedWordRepository.save(match<BannedWord> { it.word == "테스트금칙어" }) }
    }

    @Test
    fun `금칙어 제거 - DB 삭제 및 캐시 반영`() {
        // given: "fuck"은 이미 캐시에 있음
        val entity = BannedWord(word = "fuck")
        every { bannedWordRepository.findByWord("fuck") } returns entity
        every { bannedWordRepository.delete(entity) } returns Unit

        assertTrue(contentFilterService.containsBannedWord("fuck"))

        // when
        val removed = contentFilterService.removeBannedWord("fuck")

        // then
        assertTrue(removed)
        assertFalse(contentFilterService.containsBannedWord("fuck"))
        verify { bannedWordRepository.delete(entity) }
    }

    @Test
    fun `init - DB 비어있을 때 시드 데이터 저장`() {
        // given
        every { bannedWordRepository.findAll() } returns emptyList()
        every { bannedWordRepository.saveAll(any<List<BannedWord>>()) } returns emptyList()

        // when
        val service = ContentFilterService(bannedWordRepository)
        service.init()

        // then
        verify { bannedWordRepository.saveAll(any<List<BannedWord>>()) }
        assertTrue(service.containsBannedWord("시발"))
        assertTrue(service.containsBannedWord("fuck"))
    }
}
