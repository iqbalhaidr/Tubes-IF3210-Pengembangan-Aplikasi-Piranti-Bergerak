package com.github.labpro22.a17.nimons360.data.websocket


import com.github.labpro22.a17.nimons360.data.auth.TokenManager
import com.github.labpro22.a17.nimons360.data.websocket.model.Message
import com.github.labpro22.a17.nimons360.data.websocket.model.Presence
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface LiveWebSocket {
    //
    fun openConnection(tokenManager: TokenManager)
    fun closeConnection()
    val connectionState: StateFlow<WebSocketState>

    fun ping()

    fun updatePresence(presence: Presence)
    val memberPresenceUpdated: Flow<Message.MemberPresenceUpdated>
}

sealed class WebSocketState {
    object Disconnected : WebSocketState()
    object Connecting : WebSocketState()
    object Connected : WebSocketState()
    data class Error(val message: String) : WebSocketState()
}