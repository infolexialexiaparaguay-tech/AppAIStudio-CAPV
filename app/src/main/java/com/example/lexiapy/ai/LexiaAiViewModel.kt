package com.example.lexiapy.ai

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lexiapy.data.CalcHistoryItem
import com.example.lexiapy.data.ChatMessageItem
import com.example.lexiapy.data.ExpedienteItem
import com.example.lexiapy.data.LexiaFirestoreRepository
import com.example.lexiapy.data.LexiaStorage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private const val TAG = "LexiaAiViewModel"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

sealed interface AiTaskState {
    data object Idle : AiTaskState
    data class Loading(val label: String) : AiTaskState
    data class Streaming(val title: String, val text: String) : AiTaskState
    data class Success(val title: String, val text: String) : AiTaskState
    data class Error(val message: String) : AiTaskState
}

class LexiaAiViewModel(
    private val repository: LexiaFirestoreRepository,
    private val user: FirebaseUser
) : ViewModel() {

    private val userId: String = user.uid

    private var chatJob: Job? = null
    private var jurisprudenciaJob: Job? = null
    private var contratoJob: Job? = null

    private val legalSystemInstruction: Content by lazy {
        content {
            text(
                """
                Eres Lexia, asistente jurídico corporativo especializado en el ordenamiento positivo de la República del Paraguay.
                Reglas estrictas de respuesta:
                1. Responde siempre en español jurídico claro, preciso y profesional (trato formal o técnico acorde a abogados y ciudadanos en Paraguay).
                2. Fundamenta tus respuestas únicamente en normativa paraguaya vigente conocida: Constitución Nacional de 1992, Código Civil (Ley 1183/85), Código Procesal Civil (Ley 1337/88), Código del Trabajo (Ley 213/93), Arancel de Honorarios (Ley 1376/88 mod. Ley 4590/12 con Jornal Mínimo vigente Gs. 117.077 según Res. MTESS N° 670/2026), Ley 7593/2025 de Protección de Datos Personales y Acordada CSJ N° 1798/25.
                3. No inventes números de leyes, decretos ni fallos de la Corte Suprema si no estás seguro; cuando corresponda, orienta al usuario a verificar en BACN (bacn.gov.py) o CSJ Jurisprudencia (csj.gov.py).
                4. Estructura las respuestas con viñetas claras, fundamentos normativos y pasos prácticos. Aclara brevemente cuando corresponda que el análisis es orientativo y no sustituye patrocinio letrado formal.
                """.trimIndent()
            )
        }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = legalSystemInstruction
        )

    private val primaryModel by lazy {
        createModel(modelName = PRIMARY_MODEL, level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = FALLBACK_MODEL, level = ThinkingLevel.MINIMAL)
    }

    // --- Cloud Sync Status / Errors ---
    private val _syncError = MutableStateFlow<String?>(null)
    val syncError: StateFlow<String?> = _syncError.asStateFlow()

    fun dismissSyncError() {
        _syncError.value = null
    }

    // --- Chat State (Firestore-backed + flicker-free streaming overlay) ---
    private val _pendingChatTurns = MutableStateFlow<List<ChatMessageItem>>(emptyList())

    private val persistedChatFlow = repository.observeChatMessages(userId)
        .onEach { persisted ->
            if (persisted.isNotEmpty()) {
                val persistedIds = persisted.mapTo(HashSet()) { it.id }
                _pendingChatTurns.update { pending ->
                    pending.filter { item -> item.isStreaming || item.id !in persistedIds }
                }
            }
        }
        .catch { e ->
            _syncError.value = "Error al sincronizar el historial de chat: ${e.localizedMessage ?: "Verifica tu conexión"}"
            emit(emptyList())
        }

    val chatMessages: StateFlow<List<ChatMessageItem>> = combine(
        persistedChatFlow,
        _pendingChatTurns
    ) { persisted, pending ->
        val base = listOf(LexiaStorage.INITIAL_WELCOME) + persisted
        val existingIds = base.mapTo(HashSet()) { it.id }
        base + pending.filter { it.id !in existingIds }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = listOf(LexiaStorage.INITIAL_WELCOME)
    )

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    // --- Jurisprudencia AI State ---
    private val _jurisprudenciaAiState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val jurisprudenciaAiState: StateFlow<AiTaskState> = _jurisprudenciaAiState.asStateFlow()

    // --- Contratos AI Review State ---
    private val _contratoAiState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val contratoAiState: StateFlow<AiTaskState> = _contratoAiState.asStateFlow()

    // --- Vigilancia Expedientes (Firestore-backed) ---
    val expedientes: StateFlow<List<ExpedienteItem>> = repository.observeExpedientes(userId)
        .catch { e ->
            _syncError.value = "Error al sincronizar expedientes CSJ: ${e.localizedMessage ?: "Verifica permisos o red"}"
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // --- Calculadoras Historial (Firestore-backed) ---
    val calcHistory: StateFlow<List<CalcHistoryItem>> = repository.observeCalcHistory(userId)
        .catch { e ->
            _syncError.value = "Error al sincronizar historial de cálculos: ${e.localizedMessage ?: "Verifica permisos o red"}"
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // --- Active Plan (Firestore-backed) ---
    val activePlan: StateFlow<String> = repository.observeUserProfile(userId)
        .map { profile -> profile?.activePlan ?: "explorar" }
        .catch { e ->
            _syncError.value = "Error al cargar el perfil profesional: ${e.localizedMessage ?: "Verifica permisos o red"}"
            emit("explorar")
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = "explorar"
        )

    init {
        viewModelScope.launch {
            repository.syncUserProfileAndSeedIfNeeded(user)
                .onFailure { e ->
                    _syncError.value = "No se pudo inicializar el perfil en Firestore: ${e.localizedMessage ?: "Error de red"}"
                }
        }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    // 1. Multi-turn streaming Legal Chat (persisted in Cloud Firestore with deterministic Q->A order)
    fun sendChatMessage(rawPrompt: String) {
        val userText = rawPrompt.trim()
        if (userText.isBlank() || _isChatLoading.value) return

        val previousHistory = chatMessages.value
            .filter { !it.isStreaming && !it.isError && it.id != LexiaStorage.INITIAL_WELCOME.id }
            .takeLast(14)
            .map { msg ->
                content(if (msg.isUser) "user" else "model") { text(msg.text) }
            }

        val seqPrefix = System.currentTimeMillis().toString().padStart(15, '0')
        val shortToken = UUID.randomUUID().toString().take(8)
        val userMsgId = "${seqPrefix}_1_u_$shortToken"
        val assistantMsgId = "${seqPrefix}_2_a_$shortToken"

        val userMsg = ChatMessageItem(
            id = userMsgId,
            text = userText,
            isUser = true
        )
        val placeholderBot = ChatMessageItem(
            id = assistantMsgId,
            text = "",
            isUser = false,
            isStreaming = true
        )

        _chatError.value = null
        _isChatLoading.value = true
        _pendingChatTurns.value = _pendingChatTurns.value + userMsg + placeholderBot

        chatJob = viewModelScope.launch {
            try {
                val fullReply = runWithFallback { model ->
                    val chat = model.startChat(history = previousHistory)
                    val buffer = StringBuilder()
                    chat.sendMessageStream(userText).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            updatePendingBotMessage(assistantMsgId, buffer.toString(), isStreaming = true)
                        }
                    }
                    buffer.toString()
                }

                if (fullReply.isNotBlank()) {
                    updatePendingBotMessage(assistantMsgId, fullReply, isStreaming = false)
                    repository.saveChatTurn(
                        userMessageId = userMsgId,
                        userText = userText,
                        assistantMessageId = assistantMsgId,
                        assistantText = fullReply
                    ).onFailure { e ->
                        _chatError.value = "Respuesta generada, pero falló el respaldo en la nube: ${e.localizedMessage ?: "Error Firestore"}"
                    }
                } else {
                    removePendingTurn(userMsgId, assistantMsgId)
                    _chatError.value = "El modelo devolvió una respuesta vacía. Intenta reformular tu consulta."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat timed out after fallback", e)
                removePendingTurn(userMsgId, assistantMsgId)
                _chatError.value = "Tiempo de espera agotado al consultar el motor jurídico IA. Verifica tu conexión e inténtalo de nuevo."
            } catch (e: CancellationException) {
                removePendingTurn(userMsgId, assistantMsgId)
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat generation failed", e)
                removePendingTurn(userMsgId, assistantMsgId)
                _chatError.value = "No se pudo completar la consulta IA: ${e.localizedMessage ?: "Error de conexión"}"
            } finally {
                _isChatLoading.value = false
            }
        }
    }

    private fun updatePendingBotMessage(id: String, text: String, isStreaming: Boolean) {
        _pendingChatTurns.update { list ->
            list.map { msg ->
                if (msg.id == id) msg.copy(text = text, isStreaming = isStreaming) else msg
            }
        }
    }

    private fun removePendingTurn(vararg ids: String) {
        val toRemove = ids.toSet()
        _pendingChatTurns.update { list ->
            list.filterNot { it.id in toRemove }
        }
    }

    fun clearChatHistory() {
        chatJob?.cancel()
        _isChatLoading.value = false
        _chatError.value = null
        _pendingChatTurns.value = emptyList()
        viewModelScope.launch {
            repository.clearChatHistory()
                .onFailure { e ->
                    _chatError.value = "No se pudo vaciar el historial en la nube: ${e.localizedMessage ?: "Error"}"
                }
        }
    }

    fun dismissChatError() {
        _chatError.value = null
    }

    // 2. Real-time Jurisprudence Analysis / Semantic Search (cancels prior job to avoid interleaved chunks)
    fun analyzeJurisprudencia(title: String, prompt: String) {
        jurisprudenciaJob?.cancel()
        jurisprudenciaJob = viewModelScope.launch {
            _jurisprudenciaAiState.value = AiTaskState.Loading("Analizando criterio jurídico con Lexia IA...")
            try {
                val result = runWithFallback { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _jurisprudenciaAiState.value = AiTaskState.Streaming(title, buffer.toString())
                        }
                    }
                    buffer.toString()
                }
                if (result.isNotBlank()) {
                    _jurisprudenciaAiState.value = AiTaskState.Success(title, result)
                } else {
                    _jurisprudenciaAiState.value = AiTaskState.Error("El asistente no generó texto para esta consulta.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Jurisprudencia AI timed out", e)
                _jurisprudenciaAiState.value = AiTaskState.Error("Tiempo de espera agotado al analizar el fallo.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Jurisprudencia AI failed", e)
                _jurisprudenciaAiState.value = AiTaskState.Error(e.localizedMessage ?: "Error al consultar IA.")
            }
        }
    }

    fun resetJurisprudenciaAi() {
        jurisprudenciaJob?.cancel()
        _jurisprudenciaAiState.value = AiTaskState.Idle
    }

    // 3. Real-time Contract Review with Lexia AI (cancels prior job to avoid interleaved chunks)
    fun reviewContrato(titulo: String, contenido: String) {
        contratoJob?.cancel()
        val prompt = """
            Realiza una auditoría jurídica breve y práctica del siguiente borrador de "$titulo" bajo la legislación vigente de Paraguay (Código Civil Ley 1183/85, Código del Trabajo Ley 213/93, Ley 7593/2025 según corresponda).
            Señala:
            1) Fortalezas legales de la minuta.
            2) Posibles riesgos, vacíos o datos faltantes antes de la firma.
            3) 2 recomendaciones concretas de mejora de cláusulas.

            TEXTO DEL CONTRATO:
            $contenido
        """.trimIndent()

        contratoJob = viewModelScope.launch {
            _contratoAiState.value = AiTaskState.Loading("Auditando cláusulas según derecho paraguayo...")
            try {
                val result = runWithFallback { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _contratoAiState.value = AiTaskState.Streaming("Auditoría IA · $titulo", buffer.toString())
                        }
                    }
                    buffer.toString()
                }
                if (result.isNotBlank()) {
                    _contratoAiState.value = AiTaskState.Success("Auditoría IA · $titulo", result)
                } else {
                    _contratoAiState.value = AiTaskState.Error("No se recibió respuesta de auditoría.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Contract review timed out", e)
                _contratoAiState.value = AiTaskState.Error("Tiempo de espera agotado al auditar el contrato.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Contract review failed", e)
                _contratoAiState.value = AiTaskState.Error(e.localizedMessage ?: "Error al auditar el contrato.")
            }
        }
    }

    fun resetContratoAi() {
        contratoJob?.cancel()
        _contratoAiState.value = AiTaskState.Idle
    }

    // 4. Vigilancia CSJ Actions (Persisted in Cloud Firestore)
    fun addExpediente(
        numero: String,
        caratula: String,
        juzgado: String,
        onResult: (Boolean) -> Unit = {}
    ) {
        val now = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            val result = repository.addExpediente(
                numero = numero,
                caratula = caratula,
                ultimoProveido = "Vinculado el $now — Pendiente de verificación en CSJ Gestión",
                juzgado = juzgado,
                fechaControl = now
            )
            result.onFailure { e ->
                _syncError.value = "Error al guardar expediente en la nube: ${e.localizedMessage ?: "Error"}"
            }
            onResult(result.isSuccess)
        }
    }

    fun refreshExpediente(id: String, onResult: (Boolean) -> Unit = {}) {
        val now = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            val result = repository.refreshExpediente(id, "Controlado $now")
            result.onFailure { e ->
                _syncError.value = "Error al actualizar expediente: ${e.localizedMessage ?: "Error"}"
            }
            onResult(result.isSuccess)
        }
    }

    fun removeExpediente(id: String, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.removeExpediente(id)
            result.onFailure { e ->
                _syncError.value = "Error al eliminar expediente: ${e.localizedMessage ?: "Error"}"
            }
            onResult(result.isSuccess)
        }
    }

    // 5. Calculation History (Persisted in Cloud Firestore)
    fun saveCalcHistory(modulo: String, resumen: String, onResult: (Boolean) -> Unit = {}) {
        val now = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            val result = repository.addCalcHistory(
                modulo = modulo,
                resumen = resumen,
                fecha = now
            )
            result.onFailure { e ->
                _syncError.value = "Error al guardar cálculo en la nube: ${e.localizedMessage ?: "Error"}"
            }
            onResult(result.isSuccess)
        }
    }

    fun clearCalcHistory(onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.clearCalcHistory()
            result.onFailure { e ->
                _syncError.value = "Error al limpiar historial en la nube: ${e.localizedMessage ?: "Error"}"
            }
            onResult(result.isSuccess)
        }
    }

    // 6. Active Plan (Persisted in Cloud Firestore)
    fun selectPlan(planId: String, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.updateActivePlan(planId)
            result.onFailure { e ->
                _syncError.value = "Error al guardar el plan seleccionado: ${e.localizedMessage ?: "Error"}"
            }
            onResult(result.isSuccess)
        }
    }
}
