package com.example.lexiapy.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lexiapy.ai.LexiaAiViewModel
import com.example.lexiapy.ui.components.LexiaPhotoSlot
import com.example.lexiapy.ui.components.LexiaPlatformUtils
import com.example.lexiapy.ui.components.ThemedPhotoBackground
import com.example.lexiapy.ui.theme.DarkCreamText
import com.example.lexiapy.ui.theme.GoldInk
import com.example.lexiapy.ui.theme.GoldLight
import com.example.lexiapy.ui.theme.GoldPrimary
import com.example.lexiapy.ui.theme.LocalLexiaColors
import com.example.lexiapy.ui.theme.Navy800

@Composable
fun AsistenteScreen(viewModel: LexiaAiViewModel) {
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    var inputText by rememberSaveable { mutableStateOf("") }
    val lexiaColors = LocalLexiaColors.current
    val context = LocalContext.current
    val listState = rememberLazyListState()

    val suggestedPrompts = listOf(
        "Honorarios Ley 1376/88 en 1ª instancia",
        "Indemnización por despido injustificado",
        "Plazos de apelación en el CPC",
        "Cláusulas clave de locación Ley 1183/85"
    )

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val sendAction = {
        val text = inputText.trim()
        if (text.isNotBlank() && !isLoading) {
            inputText = ""
            viewModel.sendChatMessage(text)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(lexiaColors.background)
    ) {
        // Photographic corporate assistant header (switches Day/Night photo)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
        ) {
            ThemedPhotoBackground(
                slot = LexiaPhotoSlot.BIBLIOTECA,
                contentDescription = "Asistente IA Lexia",
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0xED081221),
                                0.65f to Color(0xBF0C1B31),
                                1.0f to Color(0x7A0C1B31)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "CONSULTORÍA JURÍDICA EN TIEMPO REAL · PARAGUAY",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.6.sp,
                        color = GoldLight
                    )
                    Text(
                        text = "Asistente IA • Lexia",
                        style = MaterialTheme.typography.headlineMedium,
                        color = DarkCreamText
                    )
                }
                if (messages.size > 1) {
                    IconButton(
                        onClick = { viewModel.clearChatHistory() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_clear_chat")
                    ) {
                        Icon(
                            Icons.Default.DeleteSweep,
                            contentDescription = "Nueva conversación",
                            tint = GoldLight
                        )
                    }
                }
            }
        }

        // Quick Legal Prompts strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(lexiaColors.warmSurface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            suggestedPrompts.forEach { prompt ->
                AssistChip(
                    onClick = {
                        if (!isLoading) viewModel.sendChatMessage(prompt)
                    },
                    label = {
                        Text(
                            prompt,
                            style = MaterialTheme.typography.labelMedium,
                            color = lexiaColors.textPrimary
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = lexiaColors.paperCard
                    ),
                    border = BorderStroke(1.dp, lexiaColors.cardBorder)
                )
            }
        }

        if (chatError != null) {
            Surface(
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = chatError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = lexiaColors.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { viewModel.dismissChatError() }) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Cerrar aviso",
                            tint = lexiaColors.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1.0f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 14.dp,
                            topEnd = 14.dp,
                            bottomStart = if (msg.isUser) 14.dp else 4.dp,
                            bottomEnd = if (msg.isUser) 4.dp else 14.dp
                        ),
                        color = if (msg.isUser) {
                            if (lexiaColors.isDark) GoldPrimary else Navy800
                        } else {
                            lexiaColors.paperCard
                        },
                        border = if (msg.isUser) null else BorderStroke(1.dp, lexiaColors.cardBorder),
                        modifier = Modifier.widthIn(max = 330.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            if (msg.isStreaming && msg.text.isBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = GoldPrimary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Analizando derecho vigente...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = lexiaColors.textMuted
                                    )
                                }
                            } else {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (msg.isUser) {
                                        if (lexiaColors.isDark) GoldInk else DarkCreamText
                                    } else {
                                        lexiaColors.textPrimary
                                    }
                                )
                                if (!msg.isUser && !msg.isStreaming && msg.id != "welcome") {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(
                                            onClick = {
                                                LexiaPlatformUtils.copyToClipboard(
                                                    context,
                                                    "Respuesta LexIA",
                                                    msg.text
                                                )
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.ContentCopy,
                                                contentDescription = null,
                                                tint = lexiaColors.iconTileTint,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                "Copiar",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = lexiaColors.iconTileTint
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(
            color = lexiaColors.paperCard,
            border = BorderStroke(1.dp, lexiaColors.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Consulta sobre Código Civil, Laboral, CPC o CSJ...") },
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { sendAction() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = lexiaColors.cardBorder,
                        focusedTextColor = lexiaColors.textPrimary,
                        unfocusedTextColor = lexiaColors.textPrimary,
                        focusedContainerColor = lexiaColors.warmSurface,
                        unfocusedContainerColor = lexiaColors.warmSurface
                    ),
                    modifier = Modifier
                        .weight(1.0f)
                        .testTag("input_chat"),
                    maxLines = 3
                )
                IconButton(
                    onClick = sendAction,
                    enabled = inputText.isNotBlank() && !isLoading,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = GoldPrimary,
                        contentColor = GoldInk,
                        disabledContainerColor = GoldPrimary.copy(alpha = 0.4f),
                        disabledContentColor = GoldInk.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_send_chat")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = GoldInk,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar consulta")
                    }
                }
            }
        }
    }
}
