package com.avaai.avatar

/** UI state sent from the assistant coordinator to the 3D avatar view. */
enum class AvatarExpression { NEUTRAL, HAPPY, THINKING, LISTENING, SPEAKING, CONCERNED }
enum class AvatarMotion { IDLE, WAVE, WALK, RUN }

data class AvatarState(
    val expression: AvatarExpression = AvatarExpression.NEUTRAL,
    val motion: AvatarMotion = AvatarMotion.IDLE,
    val isSpeaking: Boolean = false
)

/** Rendering remains in the existing SceneView composable. */
interface AvatarController {
    fun render(state: AvatarState)
}
