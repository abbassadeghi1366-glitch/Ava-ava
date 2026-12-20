package com.avaai.core

import com.avaai.avatar.AvatarController
import com.avaai.avatar.AvatarExpression
import com.avaai.avatar.AvatarMotion
import com.avaai.avatar.AvatarState
import com.avaai.brain.BrainManager
import com.avaai.brain.BrainRequest
import com.avaai.voice.SpeechOutput

/** Connects the four domains while keeping Android UI and provider details separate. */
class AvaCoordinator(
    private val brain: BrainManager,
    private val avatar: AvatarController,
    private val voice: SpeechOutput
) {
    suspend fun respond(text: String, conversationId: String? = null): String {
        avatar.render(AvatarState(expression = AvatarExpression.THINKING))
        return try {
            val reply = brain.answer(BrainRequest(text, conversationId))
            avatar.render(AvatarState(expression = AvatarExpression.SPEAKING, motion = AvatarMotion.IDLE, isSpeaking = true))
            voice.speak(reply.text) {
                avatar.render(AvatarState())
            }
            reply.text
        } catch (error: Exception) {
            avatar.render(AvatarState(expression = AvatarExpression.CONCERNED))
            throw error
        }
    }

    fun stopVoice() {
        voice.stopSpeaking()
        avatar.render(AvatarState())
    }
}
