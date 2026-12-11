package com.example.lexiapy.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Badge
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lexiapy.ai.AiTaskState
import com.example.lexiapy.ai.LexiaAiViewModel
import com.example.lexiapy.data.LexiaData
import com.example.lexiapy.ui.components.LexiaAiTaskPanel
import com.example.lexiapy.ui.components.LexiaCorporateCard
import com.example.lexiapy.ui.components.LexiaGoldButton
import com.example.lexiapy.ui.components.LexiaPhotoSlot
import com.example.lexiapy.ui.components.LexiaPlatformUtils
import com.example.lexiapy.ui.components.LexiaSectionBanner
import com.example.lexiapy.ui.theme.DarkCreamText
import com.example.lexiapy.ui.theme.GoldInk
import com.example.lexiapy.ui.theme.GoldLight
import com.example.lexiapy.ui.theme.GoldPrimary
import com.example.lexiapy.ui.theme.LocalLexiaColors

@Composable
fun ContratosScreen(viewModel: LexiaAiViewModel) {
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    val fieldValues = rememberSaveable(
        saver = listSaver<SnapshotStateMap<String, String>, String>(
            save = { map -> map.entries.flatMap { listOf(it.key, it.value) } },
            restore = { flat ->
                mutableStateMapOf<String, String>().apply {
                    flat.chunked(2).forEach { pair ->
                        if (pair.size == 2) put(pair[0], pair[1])
                    }
                }
            }
        )
    ) { mutableStateMapOf() }
    val aiState by viewModel.contratoAiState.collectAsStateWithLifecycle()
    val lexiaColors = LocalLexiaColors.current
    val context = LocalContext.current

    val selectedContrato = remember(selectedId) {
        LexiaData.CONTRATOS.find { it.id == selectedId }
    }

    val renderedContract = remember(selectedContrato, fieldValues.toMap()) {
        selectedContrato?.render(fieldValues) ?: ""
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(lexiaColors.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            LexiaSectionBanner(
                slot = LexiaPhotoSlot.SALA_JUNTAS,
                eyebrow = "Código Civil Paraguayo · Ley N° 1183/1985",
                title = "Generador de Contratos",
                subtitle = "Completa partes y montos en tiempo real, exporta la minuta y audita cláusulas con IA."
            )
        }
        if (selectedContrato != null) {
            item {
                LexiaCorporateCard(highlighted = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "EDITOR DE MINUTA EN TIEMPO REAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldLight
                            )
                            Text(
                                text = selectedContrato.titulo,
                                style = MaterialTheme.typography.headlineSmall,
                                color = DarkCreamText
                            )
                        }
                        IconButton(onClick = {
                            selectedId = null
                            viewModel.resetContratoAi()
                        }) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar editor", tint = GoldLight)
                        }
                    }

                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier.padding(vertical = 10.dp)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        selectedContrato.fields.forEach { field ->
                            val currentVal = fieldValues[field.key] ?: field.defaultValue
                            OutlinedTextField(
                                value = currentVal,
                                onValueChange = { fieldValues[field.key] = it },
                                label = { Text(field.label) },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GoldPrimary,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                                    focusedLabelColor = GoldLight,
                                    unfocusedLabelColor = Color(0xFFD4CCBA),
                                    focusedTextColor = DarkCreamText,
                                    unfocusedTextColor = DarkCreamText,
                                    focusedContainerColor = Color(0x26000000),
                                    unfocusedContainerColor = Color(0x1A000000)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    Text(
                        text = "VISTA PREVIA DEL DOCUMENTO",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldLight
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = renderedContract,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE9DFC8)
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                LexiaPlatformUtils.copyToClipboard(
                                    context,
                                    selectedContrato.titulo,
                                    renderedContract,
                                    "Contrato copiado al portapapeles"
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(11.dp),
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldLight)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copiar", fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = {
                                LexiaPlatformUtils.sharePlainText(
                                    context,
                                    selectedContrato.titulo,
                                    renderedContract
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(11.dp),
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldLight)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Exportar", fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LexiaGoldButton(
                        text = "Revisar Cláusulas con Lexia IA",
                        onClick = {
                            viewModel.reviewContrato(selectedContrato.titulo, renderedContract)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        icon = {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = GoldInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }
            }
            if (aiState !is AiTaskState.Idle) {
                item {
                    LexiaAiTaskPanel(
                        state = aiState,
                        onDismiss = { viewModel.resetContratoAi() },
                        onCopy = { text ->
                            LexiaPlatformUtils.copyToClipboard(context, "Auditoría de Contrato", text)
                        }
                    )
                }
            }
        }

        items(LexiaData.CONTRATOS, key = { it.id }) { contrato ->
            LexiaCorporateCard {
                Badge(
                    containerColor = lexiaColors.iconTileBg,
                    contentColor = lexiaColors.iconTileTint
                ) {
                    Text(
                        text = contrato.categoria,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    contrato.titulo,
                    style = MaterialTheme.typography.headlineSmall,
                    color = lexiaColors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    contrato.descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = lexiaColors.textMuted
                )
                Spacer(modifier = Modifier.height(12.dp))
                LexiaGoldButton(
                    text = if (selectedId == contrato.id) "Editando Minuta Activa" else "Personalizar y Ver Minuta",
                    onClick = {
                        selectedId = contrato.id
                        contrato.fields.forEach { f ->
                            if (!fieldValues.containsKey(f.key)) {
                                fieldValues[f.key] = f.defaultValue
                            }
                        }
                        viewModel.resetContratoAi()
                    },
                    icon = {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = null,
                            tint = GoldInk,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }
    }
}
