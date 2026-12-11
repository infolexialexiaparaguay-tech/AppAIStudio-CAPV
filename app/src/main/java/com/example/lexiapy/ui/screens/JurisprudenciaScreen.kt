package com.example.lexiapy.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.example.lexiapy.ui.theme.GoldInk
import com.example.lexiapy.ui.theme.GoldLight
import com.example.lexiapy.ui.theme.GoldPrimary
import com.example.lexiapy.ui.theme.LocalLexiaColors

@Composable
fun JurisprudenciaScreen(viewModel: LexiaAiViewModel) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedSala by rememberSaveable { mutableStateOf("Todas") }
    val aiState by viewModel.jurisprudenciaAiState.collectAsStateWithLifecycle()
    val lexiaColors = LocalLexiaColors.current
    val context = LocalContext.current

    val fallosFiltrados = remember(searchQuery, selectedSala) {
        LexiaData.FALLOS.filter { fallo ->
            val matchQuery = searchQuery.isBlank() ||
                fallo.autos.contains(searchQuery, ignoreCase = true) ||
                fallo.resumen.contains(searchQuery, ignoreCase = true) ||
                fallo.id.contains(searchQuery, ignoreCase = true) ||
                fallo.articulosRelacionados.contains(searchQuery, ignoreCase = true)
            val matchSala = selectedSala == "Todas" || fallo.sala.equals(selectedSala, ignoreCase = true)
            matchQuery && matchSala
        }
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
                slot = LexiaPhotoSlot.JURISPRUDENCIA,
                eyebrow = "Salas Civil, Penal y Constitucional",
                title = "Jurisprudencia CSJ",
                subtitle = "Base de fallos de la Corte Suprema de Justicia con análisis jurídico IA y enlace oficial."
            )
        }
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Buscar por autos, N° de fallo, norma o tema...") },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = lexiaColors.iconTileTint
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = lexiaColors.cardBorder,
                    focusedContainerColor = lexiaColors.paperCard,
                    unfocusedContainerColor = lexiaColors.paperCard,
                    focusedTextColor = lexiaColors.textPrimary,
                    unfocusedTextColor = lexiaColors.textPrimary,
                    focusedLabelColor = if (lexiaColors.isDark) GoldLight else lexiaColors.goldDeep,
                    unfocusedLabelColor = lexiaColors.textMuted
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_jurisprudencia")
            )
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Todas", "Civil", "Penal", "Constitucional").forEach { sala ->
                    FilterChip(
                        selected = selectedSala == sala,
                        onClick = { selectedSala = sala },
                        label = { Text(sala) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = lexiaColors.paperCard,
                            labelColor = lexiaColors.textMuted,
                            selectedContainerColor = GoldPrimary,
                            selectedLabelColor = GoldInk
                        )
                    )
                }
            }
        }
        if (searchQuery.isNotBlank()) {
            item {
                LexiaGoldButton(
                    text = "Investigación Semántica IA: \"$searchQuery\"",
                    onClick = {
                        viewModel.analyzeJurisprudencia(
                            title = "Investigación Jurisprudencial · $searchQuery",
                            prompt = "Explica la doctrina jurisprudencial paraguaya y criterios habituales de la Corte Suprema de Justicia del Paraguay (Sala $selectedSala) sobre: \"$searchQuery\". Señala las normas aplicables del ordenamiento paraguayo y cómo verificar los Acuerdos y Sentencias en el portal oficial de la CSJ."
                        )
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
                    onDismiss = { viewModel.resetJurisprudenciaAi() },
                    onCopy = { text ->
                        LexiaPlatformUtils.copyToClipboard(context, "Análisis Jurisprudencial", text)
                    }
                )
            }
        }
        if (fallosFiltrados.isEmpty()) {
            item {
                LexiaCorporateCard {
                    Text(
                        text = "No se encontraron fallos locales para \"$searchQuery\".",
                        style = MaterialTheme.typography.titleMedium,
                        color = lexiaColors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Podés usar el botón superior \"Investigación Semántica IA\" o abrir directamente el buscador oficial de la Corte Suprema de Justicia.",
                        style = MaterialTheme.typography.bodySmall,
                        color = lexiaColors.textMuted
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            LexiaPlatformUtils.openExternalUrl(
                                context,
                                "https://www.csj.gov.py/jurisprudencia/"
                            )
                        },
                        border = BorderStroke(1.dp, lexiaColors.cardBorder),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Abrir Portal CSJ Jurisprudencia")
                    }
                }
            }
        }
        items(fallosFiltrados, key = { it.id }) { fallo ->
            LexiaCorporateCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Badge(
                        containerColor = lexiaColors.iconTileBg,
                        contentColor = lexiaColors.iconTileTint
                    ) {
                        Text(
                            text = "${fallo.id} · ${fallo.sala}",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        fallo.fecha,
                        style = MaterialTheme.typography.labelSmall,
                        color = lexiaColors.textSubtle
                    )
                }
                Text(
                    fallo.autos,
                    style = MaterialTheme.typography.headlineSmall,
                    color = lexiaColors.textPrimary,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Text(
                    fallo.tribunal,
                    style = MaterialTheme.typography.labelMedium,
                    color = lexiaColors.iconTileTint,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    "Normas citadas: ${fallo.articulosRelacionados}",
                    style = MaterialTheme.typography.labelSmall,
                    color = lexiaColors.textSubtle,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                HorizontalDivider(
                    color = lexiaColors.cardBorder,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
                Text(
                    fallo.resumen,
                    style = MaterialTheme.typography.bodyMedium,
                    color = lexiaColors.textMuted
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LexiaGoldButton(
                        text = "Analizar IA",
                        onClick = {
                            viewModel.analyzeJurisprudencia(
                                title = "Análisis IA · ${fallo.id}",
                                prompt = """
                                    Analiza jurídicamente el siguiente fallo de la Corte Suprema de Justicia del Paraguay:
                                    - Identificador: ${fallo.id} (${fallo.fecha})
                                    - Tribunal: ${fallo.tribunal}
                                    - Autos: ${fallo.autos}
                                    - Normas relacionadas: ${fallo.articulosRelacionados}
                                    - Doctrina resumida: ${fallo.resumen}
                                    Explica: 1) Ratio decidendi o núcleo doctrinal, 2) Argumentos útiles para invocación en juicio, 3) Cómo citarlo formalmente en un escrito judicial paraguayo.
                                """.trimIndent()
                            )
                        },
                        modifier = Modifier.weight(1f),
                        icon = {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = GoldInk,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                    OutlinedButton(
                        onClick = {
                            val cita = "${fallo.id} — ${fallo.tribunal} (${fallo.fecha}). Autos: \"${fallo.autos}\". ${fallo.resumen}"
                            LexiaPlatformUtils.copyToClipboard(context, "Cita CSJ ${fallo.id}", cita)
                        },
                        shape = RoundedCornerShape(11.dp),
                        border = BorderStroke(1.dp, lexiaColors.cardBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = lexiaColors.textPrimary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = "Copiar cita",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = { LexiaPlatformUtils.openExternalUrl(context, fallo.portalUrl) },
                        shape = RoundedCornerShape(11.dp),
                        border = BorderStroke(1.dp, lexiaColors.cardBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = lexiaColors.textPrimary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Abrir portal CSJ",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
