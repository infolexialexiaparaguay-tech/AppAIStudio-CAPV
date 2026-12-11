package com.example.lexiapy.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileEntity(
    @DocumentId
    val id: String = "",
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val activePlan: String = "explorar",
    val seededDefaults: Boolean = false,
    @ServerTimestamp
    val createdAt: Timestamp? = null,
    @ServerTimestamp
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExpedienteEntity(
    @DocumentId
    val id: String = "",
    val uid: String = "",
    val numero: String = "",
    val caratula: String = "",
    val ultimoProveido: String = "",
    val juzgado: String = "Poder Judicial · CSJ",
    val fechaControl: String = "Hoy",
    @ServerTimestamp
    val createdAt: Timestamp? = null,
    @ServerTimestamp
    val updatedAt: Timestamp? = null
) {
    fun toUiItem(): ExpedienteItem = ExpedienteItem(
        id = id,
        numero = numero,
        caratula = caratula,
        ultimoProveido = ultimoProveido,
        juzgado = juzgado,
        fechaControl = fechaControl
    )
}

@Keep
@IgnoreExtraProperties
data class CalcHistoryEntity(
    @DocumentId
    val id: String = "",
    val uid: String = "",
    val modulo: String = "",
    val resumen: String = "",
    val fecha: String = "",
    @ServerTimestamp
    val createdAt: Timestamp? = null
) {
    fun toUiItem(): CalcHistoryItem = CalcHistoryItem(
        id = id,
        modulo = modulo,
        resumen = resumen,
        fecha = fecha
    )
}

@Keep
@IgnoreExtraProperties
data class ChatMessageEntity(
    @DocumentId
    val id: String = "",
    val uid: String = "",
    val text: String = "",
    val fromUser: Boolean = false,
    val hasError: Boolean = false,
    @ServerTimestamp
    val createdAt: Timestamp? = null
) {
    fun toUiItem(): ChatMessageItem = ChatMessageItem(
        id = id,
        text = text,
        isUser = fromUser,
        isStreaming = false,
        isError = hasError
    )
}
