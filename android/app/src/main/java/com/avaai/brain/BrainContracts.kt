package com.avaai.brain

/** Provider-neutral request/response types; API keys must stay on the backend. */
data class BrainRequest(val text: String, val conversationId: String? = null)
data class BrainReply(val text: String, val conversationId: String? = null)

interface AiGateway {
    suspend fun reply(request: BrainRequest): BrainReply
}

interface ConversationMemory {
    suspend fun rememberUserMessage(conversationId: String?, text: String)
    suspend fun rememberAssistantReply(conversationId: String?, text: String)
}

/** Coordinates model access and memory without coupling the UI to a specific AI provider. */
class BrainManager(
    private val gateway: AiGateway,
    private val memory: ConversationMemory
) {
    suspend fun answer(request: BrainRequest): BrainReply {
        require(request.text.isNotBlank()) { "متن پیام خالی است." }
        memory.rememberUserMessage(request.conversationId, request.text)
        val reply = gateway.reply(request)
        memory.rememberAssistantReply(reply.conversationId ?: request.conversationId, reply.text)
        return reply
    }
}
