package com.example.data.remote

import com.example.data.model.ChatMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * Lightweight Supabase Realtime (Phoenix Channels) WebSocket listener
 * for instant `chat_messages` INSERT events.
 */
class SupabaseRealtimeClient(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .pingInterval(25, TimeUnit.SECONDS)
        .build()
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val refCounter = AtomicInteger(1)

    private var webSocket: WebSocket? = null
    private var heartbeatJob: Job? = null
    private var connectedToken: String? = null

    private val _incomingMessages = MutableSharedFlow<ChatMessage>(extraBufferCapacity = 64)
    val incomingMessages: SharedFlow<ChatMessage> = _incomingMessages.asSharedFlow()

    fun connect(accessToken: String) {
        if (!SupabaseConfig.isConfigured || accessToken.isBlank()) return
        if (connectedToken == accessToken && webSocket != null) return

        disconnect()
        connectedToken = accessToken

        val request = Request.Builder()
            .url(SupabaseConfig.realtimeWebSocketUrl)
            .build()

        webSocket = httpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                joinChatChannel(webSocket, accessToken)
                startHeartbeat(webSocket)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                parseRealtimeEvent(text)?.let { message ->
                    _incomingMessages.tryEmit(message)
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                heartbeatJob?.cancel()
                heartbeatJob = null
                if (this@SupabaseRealtimeClient.webSocket === webSocket) {
                    this@SupabaseRealtimeClient.webSocket = null
                }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                heartbeatJob?.cancel()
                heartbeatJob = null
                if (this@SupabaseRealtimeClient.webSocket === webSocket) {
                    this@SupabaseRealtimeClient.webSocket = null
                }
            }
        })
    }

    fun disconnect() {
        heartbeatJob?.cancel()
        heartbeatJob = null
        connectedToken = null
        webSocket?.close(1000, "closed")
        webSocket = null
    }

    private fun joinChatChannel(socket: WebSocket, accessToken: String) {
        val pgChange = JSONObject()
            .put("event", "INSERT")
            .put("schema", "public")
            .put("table", "chat_messages")
        val config = JSONObject()
            .put("postgres_changes", JSONArray().put(pgChange))
        val payload = JSONObject()
            .put("config", config)
            .put("access_token", accessToken)

        val joinMsg = JSONObject()
            .put("topic", "realtime:public:chat_messages")
            .put("event", "phx_join")
            .put("payload", payload)
            .put("ref", refCounter.getAndIncrement().toString())
        socket.send(joinMsg.toString())
    }

    private fun startHeartbeat(socket: WebSocket) {
        heartbeatJob?.cancel()
        heartbeatJob = scope.launch {
            while (isActive) {
                delay(25_000L)
                val hb = JSONObject()
                    .put("topic", "phoenix")
                    .put("event", "heartbeat")
                    .put("payload", JSONObject())
                    .put("ref", refCounter.getAndIncrement().toString())
                runCatching { socket.send(hb.toString()) }
            }
        }
    }

    private fun parseRealtimeEvent(raw: String): ChatMessage? {
        return try {
            val root = JSONObject(raw)
            val event = root.optString("event")
            if (event != "postgres_changes") return null
            val data = root.optJSONObject("payload")?.optJSONObject("data") ?: return null
            val record = data.optJSONObject("record") ?: return null
            val id = record.optString("id")
            val senderId = record.optString("sender_id")
            val receiverId = record.optString("receiver_id")
            val body = record.optString("message")
            if (senderId.isBlank() || receiverId.isBlank() || body.isBlank()) return null
            ChatMessage(
                id = id.ifBlank { "${senderId}_${System.currentTimeMillis()}" },
                senderId = senderId,
                receiverId = receiverId,
                message = body,
                createdAt = record.optString("created_at", ""),
                isRead = record.optBoolean("is_read", false),
                isDemo = false
            )
        } catch (_: Exception) {
            null
        }
    }
}
