package com.example.lexiapy.data

data class ChatMessageItem(
    val id: String,
    val text: String,
    val isUser: Boolean,
    val isStreaming: Boolean = false,
    val isError: Boolean = false
)

data class ExpedienteItem(
    val id: String,
    val numero: String,
    val caratula: String,
    val ultimoProveido: String,
    val juzgado: String = "Poder Judicial · CSJ",
    val fechaControl: String = "Hoy"
)

data class CalcHistoryItem(
    val id: String,
    val modulo: String,
    val resumen: String,
    val fecha: String
)

object LexiaStorage {
    val INITIAL_WELCOME = ChatMessageItem(
        id = "welcome",
        text = "¡Hola! Soy Lexia, tu asistente jurídico especializado en derecho paraguayo (Código Civil, Laboral, Procesal, Ley 1376/88 y jurisprudencia CSJ). ¿En qué te ayudo hoy?",
        isUser = false
    )
}
