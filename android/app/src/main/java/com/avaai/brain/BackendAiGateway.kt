package com.avaai.brain

import com.avaai.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/** Calls the existing AVA backend. Provider credentials remain server-side. */
class BackendAiGateway(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .callTimeout(45, TimeUnit.SECONDS)
        .build()
) : AiGateway {
    override suspend fun reply(request: BrainRequest): BrainReply = withContext(Dispatchers.IO) {
        val body = JSONObject().put("message", request.text)
            .toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val httpRequest = Request.Builder()
            .url(BuildConfig.BASE_URL.trimEnd('/') + "/api/assistant")
            .post(body)
            .build()
        client.newCall(httpRequest).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            val json = try { JSONObject(raw) } catch (_: Exception) { JSONObject() }
            if (!response.isSuccessful) {
                throw IllegalStateException(json.optString("error").ifBlank { "ارتباط با سرویس آوا ناموفق بود (" + response.code + ")." })
            }
            BrainReply(
                text = json.optString("answer").ifBlank { "پاسخی دریافت نشد." },
                conversationId = request.conversationId
            )
        }
    }
}

/** Lightweight session memory. It is intentionally not persisted or sent to the server yet. */
class InMemoryConversationMemory : ConversationMemory {
    private val messages = mutableMapOf<String, MutableList<Pair<String, String>>>()

    override suspend fun rememberUserMessage(conversationId: String?, text: String) {
        add(conversationId, "user", text)
    }

    override suspend fun rememberAssistantReply(conversationId: String?, text: String) {
        add(conversationId, "assistant", text)
    }

    @Synchronized
    private fun add(id: String?, role: String, text: String) {
        val key = id ?: "default"
        val history = messages.getOrPut(key) { mutableListOf() }
        history.add(role to text)
        while (history.size > 40) history.removeAt(0)
    }
}
