package com.avaai.voice

/** Small coordinator for the platform speech adapters. */
class VoiceManager(
    private val input: SpeechInput,
    private val output: SpeechOutput
) {
    fun listen(onText: (String) -> Unit, onError: (String) -> Unit) =
        input.startListening(onText, onError)

    fun stopListening() = input.stopListening()

    fun speak(text: String, onFinished: (() -> Unit)? = null) =
        output.speak(text, onFinished)

    fun stopSpeaking() = output.stopSpeaking()
}
