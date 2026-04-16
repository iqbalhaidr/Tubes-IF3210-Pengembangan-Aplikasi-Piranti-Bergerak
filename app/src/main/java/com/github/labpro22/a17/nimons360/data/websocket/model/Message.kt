package com.github.labpro22.a17.nimons360.data.websocket.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonClassDiscriminator
import kotlinx.serialization.json.JsonElement
import kotlin.time.Clock

@OptIn(ExperimentalSerializationApi::class)
@Serializable
@JsonClassDiscriminator("type")
sealed class Message {
    abstract val timestamp: String

    // === REQUESTS ===
    @Serializable
    @SerialName("ping")
    data class Ping(
        override val timestamp: String = Clock.System.now().toString(),
        val payload: Map<String, JsonElement> = emptyMap()
    ) : Message()

    @Serializable
    @SerialName("update_presence")
    data class UpdatePresence(
        override val timestamp: String = Clock.System.now().toString(),
        val payload: Presence
    ) : Message()

    // === RESPONSES ===
    @Serializable
    @SerialName("pong")
    data class Pong(
        override val timestamp: String,
        val payload: Map<String, JsonElement> = emptyMap()
    ) : Message()

    @Serializable
    @SerialName("member_presence_updated")
    data class MemberPresenceUpdated(
        override val timestamp: String,
        val payload: MemberPresence
    ) : Message()

    @Serializable
    @SerialName("error")
    data class Error(
        override val timestamp: String,
        val payload: ErrorPayload
    ) : Message()
}

@Serializable
data class Presence(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val rotation: Double,
    val batteryLevel: Int,
    val isCharging: Boolean,
    val internetStatus: String,
    val metadata: JsonElement
)
@Serializable
data class MemberPresence(
    val userId: Int,
    val email: String,
    val fullName: String,
    val latitude: Double,
    val longitude: Double,
    val rotation: Double,
    val batteryLevel: Int,
    val isCharging: Boolean,
    val internetStatus: String,
    val metadata: JsonElement
)
@Serializable
data class ErrorPayload(
    val message: String
)