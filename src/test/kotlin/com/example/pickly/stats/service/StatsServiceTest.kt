package com.example.pickly.stats.service

import com.example.pickly.common.domain.SpiceLevel
import com.example.pickly.content.domain.ContentSet
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.domain.ContentType
import com.example.pickly.content.domain.Item
import com.example.pickly.content.domain.SetStats
import com.example.pickly.content.repository.ContentSetRepository
import com.example.pickly.content.repository.SetStatsRepository
import com.example.pickly.infrastructure.redis.RedisService
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import java.util.UUID
import kotlin.test.assertEquals

@ExtendWith(MockKExtension::class)
class StatsServiceTest {

    @MockK
    lateinit var contentSetRepository: ContentSetRepository

    @MockK
    lateinit var setStatsRepository: SetStatsRepository

    @MockK
    lateinit var redisService: RedisService

    @InjectMockKs
    lateinit var statsService: StatsService

    private fun createContentSetWithItems(
        setId: UUID = UUID.randomUUID(),
        itemCount: Int = 2,
    ): ContentSet {
        val contentSet = ContentSet(
            type = ContentType.BALANCE,
            title = "Test Set",
            category = "entertainment",
            spiceLevel = SpiceLevel.MILD,
            language = "ko",
            status = ContentStatus.APPROVED,
            createdBy = UUID.randomUUID(),
        )
        val setIdField = ContentSet::class.java.getDeclaredField("setId")
        setIdField.isAccessible = true
        setIdField.set(contentSet, setId)

        repeat(itemCount) { i ->
            val item = Item(
                contentSet = contentSet,
                text = "Item $i",
                position = i,
            )
            val itemIdField = Item::class.java.getDeclaredField("itemId")
            itemIdField.isAccessible = true
            itemIdField.set(item, UUID.randomUUID())
            contentSet.items.add(item)
        }

        return contentSet
    }

    @Test
    fun `controversy_score 계산 - 50대50은 1점0`() {
        // given
        val setId = UUID.randomUUID()
        val contentSet = createContentSetWithItems(setId, 2)
        val item0Id = contentSet.items[0].itemId!!
        val item1Id = contentSet.items[1].itemId!!

        every { contentSetRepository.findByIdWithItems(setId) } returns contentSet
        // 50:50 votes: each item has 50 votes out of 100 total
        every { redisService.get("vote:count:$setId:$item0Id") } returns "50"
        every { redisService.get("vote:count:$setId:$item1Id") } returns "50"
        every { redisService.get("share:count:$setId") } returns "0"
        every { redisService.get("vote:completion:$setId") } returns "0"
        every { setStatsRepository.findByContentSetAndItem(contentSet, contentSet.items[0]) } returns null
        every { setStatsRepository.findByContentSetAndItem(contentSet, contentSet.items[1]) } returns null
        every { setStatsRepository.save(any<SetStats>()) } answers { firstArg() }

        // when
        statsService.recalculateSet(setId)

        // then: 50/100 = 0.5, controversyScore = 1 - |0.5 - 0.5| * 2 = 1.0
        verify(exactly = 2) { setStatsRepository.save(match { it.controversyScore == 1.0 }) }
    }

    @Test
    fun `controversy_score 계산 - 100대0은 0점0`() {
        // given
        val setId = UUID.randomUUID()
        val contentSet = createContentSetWithItems(setId, 2)
        val item0Id = contentSet.items[0].itemId!!
        val item1Id = contentSet.items[1].itemId!!

        every { contentSetRepository.findByIdWithItems(setId) } returns contentSet
        // 100:0 votes
        every { redisService.get("vote:count:$setId:$item0Id") } returns "100"
        every { redisService.get("vote:count:$setId:$item1Id") } returns "0"
        every { redisService.get("share:count:$setId") } returns "0"
        every { redisService.get("vote:completion:$setId") } returns "0"
        every { setStatsRepository.findByContentSetAndItem(contentSet, contentSet.items[0]) } returns null
        every { setStatsRepository.findByContentSetAndItem(contentSet, contentSet.items[1]) } returns null
        every { setStatsRepository.save(any<SetStats>()) } answers { firstArg() }

        // when
        statsService.recalculateSet(setId)

        // then: item0: 100/100 = 1.0 winRate, score = 1 - |1.0 - 0.5| * 2 = 0.0
        //       item1: 0/100 = 0.0 winRate, score = 1 - |0.0 - 0.5| * 2 = 0.0
        verify(exactly = 2) { setStatsRepository.save(match { it.controversyScore == 0.0 }) }
    }

    @Test
    fun `controversy_score 계산 - 70대30은 0점6`() {
        // given
        val setId = UUID.randomUUID()
        val contentSet = createContentSetWithItems(setId, 2)
        val item0Id = contentSet.items[0].itemId!!
        val item1Id = contentSet.items[1].itemId!!

        every { contentSetRepository.findByIdWithItems(setId) } returns contentSet
        // 70:30 votes
        every { redisService.get("vote:count:$setId:$item0Id") } returns "70"
        every { redisService.get("vote:count:$setId:$item1Id") } returns "30"
        every { redisService.get("share:count:$setId") } returns "0"
        every { redisService.get("vote:completion:$setId") } returns "0"
        every { setStatsRepository.findByContentSetAndItem(contentSet, contentSet.items[0]) } returns null
        every { setStatsRepository.findByContentSetAndItem(contentSet, contentSet.items[1]) } returns null
        every { setStatsRepository.save(any<SetStats>()) } answers { firstArg() }

        // when
        statsService.recalculateSet(setId)

        // then: item0: 70/100 = 0.7, score = 1 - |0.7 - 0.5| * 2 = 1 - 0.4 = 0.6
        //       item1: 30/100 = 0.3, score = 1 - |0.3 - 0.5| * 2 = 1 - 0.4 = 0.6
        verify(exactly = 2) { setStatsRepository.save(match { it.controversyScore == 0.6 }) }
    }

    @Test
    fun `배치 재집계 - 정상 흐름`() {
        // given
        val set1Id = UUID.randomUUID()
        val set2Id = UUID.randomUUID()
        val contentSet1 = createContentSetWithItems(set1Id, 2)
        val contentSet2 = createContentSetWithItems(set2Id, 2)

        // Page with 2 sets, no more pages
        val page = PageImpl(listOf(contentSet1, contentSet2), PageRequest.of(0, 100), 2)
        every { contentSetRepository.findByStatus(ContentStatus.APPROVED, PageRequest.of(0, 100)) } returns page

        // Mock recalculateSet for each set
        listOf(contentSet1 to set1Id, contentSet2 to set2Id).forEach { (cs, sid) ->
            every { contentSetRepository.findByIdWithItems(sid) } returns cs
            cs.items.forEach { item ->
                every { redisService.get("vote:count:$sid:${item.itemId}") } returns "10"
                every { setStatsRepository.findByContentSetAndItem(cs, item) } returns null
            }
            every { redisService.get("share:count:$sid") } returns "0"
            every { redisService.get("vote:completion:$sid") } returns "0"
            every { setStatsRepository.save(any<SetStats>()) } answers { firstArg() }
        }

        // when
        statsService.recalculate()

        // then: 2 sets * 2 items each = 4 saves
        verify(exactly = 4) { setStatsRepository.save(any<SetStats>()) }
    }

    @Test
    fun `빈 아이템 세트 건너뛰기`() {
        // given
        val setId = UUID.randomUUID()
        val contentSet = createContentSetWithItems(setId, 0) // no items

        every { contentSetRepository.findByIdWithItems(setId) } returns contentSet

        // when
        statsService.recalculateSet(setId)

        // then: no save calls since items is empty
        verify(exactly = 0) { setStatsRepository.save(any<SetStats>()) }
    }

    @Test
    fun `없는 세트 건너뛰기`() {
        // given
        val setId = UUID.randomUUID()
        every { contentSetRepository.findByIdWithItems(setId) } returns null

        // when
        statsService.recalculateSet(setId)

        // then: no interactions with stats repo
        verify(exactly = 0) { setStatsRepository.save(any<SetStats>()) }
    }
}
