package com.sabrina.shipnext.feature.chat.domain.model

data class ChatConversation(
    val id: String,
    val cargoId: String,
    val clientId: String,
    val driverId: String,
    val createdAt: String,
    val otherParticipantName: String? = null,
    val otherParticipantPhone: String? = null
)
