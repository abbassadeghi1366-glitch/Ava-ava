package com.avaai.voice

/** Platform adapters can implement these contracts with Android SpeechRecognizer and TextToSpeech. */
data class VoiceConfig(
    val languageTag: String = "fa-IR",
    val warmVoicePreferred: Boolean = true
)

interface SpeechInput {
    fun startListening(onText: (String) -> Unit, onError: (String) -> Unit)
    fun stopListening()
}

interface SpeechOutput {
    fun speak(text: String, onFinished: (() -> Unit)? = null)
    fun stopSpeaking()
}
