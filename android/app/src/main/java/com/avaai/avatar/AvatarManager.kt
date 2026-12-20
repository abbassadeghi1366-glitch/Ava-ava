package com.avaai.avatar

/** State holder used by the Compose screen; SceneView remains the 3D renderer. */
class AvatarManager(
    initialState: AvatarState = AvatarState(),
    private val onStateChanged: (AvatarState) -> Unit
) : AvatarController {
    var currentState: AvatarState = initialState
        private set

    override fun render(state: AvatarState) {
        currentState = state
        onStateChanged(state)
    }
}
