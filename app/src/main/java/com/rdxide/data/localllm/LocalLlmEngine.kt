package com.rdxide.data.localllm

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Compatibility for stored on-device chat records after removal of the inference runtime. */
@Suppress("UNUSED_PARAMETER")
object LocalLlmEngine {
    data class State(val loadedModel: String? = null, val backend: String? = null, val loading: String? = null, val error: String? = null)

    val state: StateFlow<State> = MutableStateFlow(State())

    data class ChatMessage(val role: String, val text: String, val images: List<ByteArray> = emptyList())

    data class Request(
        val model: LocalLlmModel,
        val runtimePath: String,
        val backend: String,
        val system: String,
        val messages: List<ChatMessage>,
        val temperature: Double?,
        val topP: Double?,
        val maxTokens: Int?,
        val topK: Int? = null,
        /** Let models that can (Gemma 4) think before answering; the thinking streams to [Sink.onThought]. */
        val thinking: Boolean = false,
        /** Keeps this chat's conversation apart from others (the chat id). */
        val slotId: String? = null,
        /** The chat has images: the model is loaded with its vision part (more memory). */
        val vision: Boolean = false
    )

    /** What the model produces, as it streams. */
    interface Sink {
        fun onText(delta: String)
        fun onThought(delta: String)
    }

    /** [totalTokens]: what the conversation holds now (its share of the context), 0 when not known (a stopped answer). */
    data class Result(val text: String, val completionTokens: Int, val totalTokens: Int = 0, val thought: String = "")

    class ContextOverflowException(message: String) : Exception(message)

    fun unload(modelPath: String? = null) = Unit
    fun encodeImage(image: ByteArray): ByteArray? = null
    fun warmUp(req: Request) = Unit
    fun generate(req: Request, sink: Sink): Result = error("On-device inference was removed from RDX IDE.")
    fun forget(slotId: String) = Unit
    fun cancel() = Unit
}
