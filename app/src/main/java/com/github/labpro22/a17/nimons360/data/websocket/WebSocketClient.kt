package com.github.labpro22.a17.nimons360.data.websocket

import android.util.Log
import com.github.labpro22.a17.nimons360.data.remote.HttpProvider
import com.github.labpro22.a17.nimons360.data.auth.TokenManager
import com.github.labpro22.a17.nimons360.data.websocket.model.Message
import com.github.labpro22.a17.nimons360.data.websocket.model.Presence
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

object WebSocketClient: LiveWebSocket, WebSocketListener() {
    private const val BASE_URL = "wss://mad.labpro.hmif.dev/ws/live"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val json = HttpProvider.json
    private val client = HttpProvider.client

    private var webSocket: WebSocket? = null
    private val _connectionState = MutableStateFlow<WebSocketState>(WebSocketState.Disconnected)
    override val connectionState = _connectionState.asStateFlow()


    private val _memberPresenceUpdated = MutableSharedFlow<Message.MemberPresenceUpdated>(
        replay = 0, // Throw old updates
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    override val memberPresenceUpdated = _memberPresenceUpdated.asSharedFlow()

    private var pingJob: Job? = null
    private const val PING_INTERVAL = 5_000L
    private var lastToken: TokenManager? = null

    override fun openConnection(tokenManager: TokenManager) {
        lastToken = tokenManager // remember it for reconnects
        if (_connectionState.value is WebSocketState.Connecting
            || _connectionState.value is WebSocketState.Connected) return

        scope.launch {
            try {
                _connectionState.value = WebSocketState.Connecting

                val request = Request.Builder()
                    .url(BASE_URL)
                    .build()

                webSocket = client.newWebSocket(request, this@WebSocketClient)
            } catch (e: Exception) {
                Log.e("WebSocketClient", "Failed to create websocket connection")
                _connectionState.value = WebSocketState.Error("Failed to create websocket connection ${e.message}")
            }
        }
    }

    override fun closeConnection() {
        webSocket?.close(1000, "Client request closure")
        webSocket = null
    }

    private fun reconnect() {
        lastToken?.let { openConnection(it) }
    }

    override fun ping() {
        val pingMessage = Message.Ping()
        val jsonString = json.encodeToString(Message.serializer(),pingMessage)
        webSocket?.send(jsonString)
    }

    override fun updatePresence(presence: Presence) {
        val updateMessage = Message.UpdatePresence(payload = presence)
        val jsonString = json.encodeToString(Message.serializer(), updateMessage)
        webSocket?.send(jsonString)
    }

    override fun onMessage(webSocket: WebSocket, text: String) {
        try {
            val message = json.decodeFromString<Message>(text)

            when (message) {
                is Message.Pong -> {
                    Log.d("WebSocketClient", "PONG")
                }
                is Message.MemberPresenceUpdated -> {
                    scope.launch { _memberPresenceUpdated.emit(message) }
                }
                is Message.Error -> {
                    Log.e("WebSocketClient", message.payload.message)
                }
                else -> {
                    Log.e("WebSocketClient", "Unknown message type")
                }
            }
        } catch (e: Exception) {
            Log.e("WebSocketClient", e.message ?: "Unknown error")
        }
    }

    override fun onOpen(webSocket: WebSocket, response: Response) {
        _connectionState.value = WebSocketState.Connected
        startPinging()
        Log.d("WebSocketClient", "WebSocket opened")
    }

    override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
        _connectionState.value = WebSocketState.Disconnected
        stopPinging()
        this.webSocket = null
        Log.d("WebSocketClient", "WebSocket closed")
    }

    override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
        Log.e("WebSocketClient", "Connection failed", t)
        stopPinging()
        this.webSocket = null
        _connectionState.value = WebSocketState.Error("Connection failed: ${t.message}")

        // Auto-reconnect after delay
        scope.launch {
            delay(3000L)
            Log.d("WebSocketClient", "Attempting reconnect...")
            reconnect()
        }
    }

    private fun startPinging() {
        pingJob?.cancel()

        pingJob = scope.launch {
            while (isActive) {
                delay(PING_INTERVAL)
                ping()
                Log.d("WebSocketClient", "PING")
            }
        }
    }

    private fun stopPinging() {
        pingJob?.cancel()
        pingJob = null
    }
}