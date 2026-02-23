package com.example.pickly.auth.infrastructure

import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

data class GoogleUserInfo(
    val sub: String,
    val email: String,
    val name: String?,
    val picture: String?,
)

@Component
class GoogleTokenVerifier(
    @Value("\${google.client-id}") private val clientId: String,
) {

    private val verifier: GoogleIdTokenVerifier = GoogleIdTokenVerifier.Builder(
        NetHttpTransport(),
        GsonFactory.getDefaultInstance(),
    )
        .setAudience(listOf(clientId))
        .build()

    fun verify(idToken: String): GoogleUserInfo {
        val googleIdToken: GoogleIdToken = verifier.verify(idToken)
            ?: throw BusinessException(ErrorCode.INVALID_TOKEN, "유효하지 않은 Google 토큰입니다")

        val payload = googleIdToken.payload
        return GoogleUserInfo(
            sub = payload.subject,
            email = payload.email,
            name = payload["name"] as? String,
            picture = payload["picture"] as? String,
        )
    }
}
