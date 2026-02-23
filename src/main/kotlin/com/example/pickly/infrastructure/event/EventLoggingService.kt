package com.example.pickly.infrastructure.event

import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.stereotype.Service
import java.util.UUID

/**
 * GA4-ready structured event logging via SLF4J + MDC.
 *
 * Logs are emitted as key-value structured lines that log aggregators
 * (e.g. Cloud Logging, Datadog) can parse and forward to GA4 Measurement Protocol.
 * No direct GA4 HTTP calls here -- keeping it simple and decoupled.
 */
@Service
class EventLoggingService {

    private val log = LoggerFactory.getLogger("GA4_EVENTS")

    fun logVote(userId: UUID, setId: UUID, winnerItemId: UUID, contentType: String) {
        logEvent(
            eventName = "VOTE",
            userId = userId,
            params = mapOf(
                "set_id" to setId.toString(),
                "winner_item_id" to winnerItemId.toString(),
                "content_type" to contentType,
            ),
        )
    }

    fun logUgcCreate(userId: UUID, setId: UUID, contentType: String, category: String) {
        logEvent(
            eventName = "UGC_CREATE",
            userId = userId,
            params = mapOf(
                "set_id" to setId.toString(),
                "content_type" to contentType,
                "category" to category,
            ),
        )
    }

    fun logShare(userId: UUID?, setId: UUID, shareCode: String) {
        logEvent(
            eventName = "SHARE",
            userId = userId,
            params = mapOf(
                "set_id" to setId.toString(),
                "share_code" to shareCode,
            ),
        )
    }

    fun logReferral(userId: UUID?, setId: UUID, shareCode: String, channel: String?) {
        val params = mutableMapOf(
            "set_id" to setId.toString(),
            "share_code" to shareCode,
        )

        channel?.takeIf { it.isNotBlank() }?.let { params["channel"] = it }

        logEvent(
            eventName = "REFERRAL_TRACK",
            userId = userId,
            params = params,
        )
    }

    fun logPlayStart(userId: UUID, setId: UUID, contentType: String) {
        logEvent(
            eventName = "PLAY_START",
            userId = userId,
            params = mapOf(
                "set_id" to setId.toString(),
                "content_type" to contentType,
            ),
        )
    }

    fun logPlayComplete(userId: UUID, setId: UUID, contentType: String) {
        logEvent(
            eventName = "PLAY_COMPLETE",
            userId = userId,
            params = mapOf(
                "set_id" to setId.toString(),
                "content_type" to contentType,
            ),
        )
    }

    private fun logEvent(eventName: String, userId: UUID?, params: Map<String, String>) {
        try {
            MDC.put("event_name", eventName)
            MDC.put("user_id", userId?.toString() ?: "anonymous")
            params.forEach { (key, value) -> MDC.put(key, value) }

            val paramString = params.entries.joinToString(", ") { "${it.key}=${it.value}" }
            log.info("event={}, user_id={}, {}", eventName, userId ?: "anonymous", paramString)
        } finally {
            MDC.clear()
        }
    }
}
