package com.example.lexiapy.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lexiapy.ai.LexiaAiViewModel
import com.example.lexiapy.data.CalcHistoryItem
import com.example.lexiapy.ui.components.LexiaCorporateCard
import com.example.lexiapy.ui.components.LexiaPlatformUtils
import com.example.lexiapy.ui.theme.GoldLight
import com.example.lexiapy.ui.theme.GoldPrimary
import com.example.lexiapy.ui.theme.LocalLexiaColors
import com.example.lexiapy.ui.theme.Navy900

@Composable
fun CalculadorasScreen(viewModel: LexiaAiViewModel) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Honorarios", "Laboral", "Intereses", "Multas", "Predicción", "Anonimizador", "Historial")
    val lexiaColors = LocalLexiaColors.current
    val history by viewModel.calcHistory.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(lexiaColors.background)
    ) {
        Surface(
            color = lexiaColors.paperCard,
            border = BorderStroke(1.dp, lexiaColors.cardBorder)
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 16.dp,
                containerColor = Color.Transparent,
                contentColor = lexiaColors.textPrimary,
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = GoldPrimary
                        )
                    }
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    val label = if (index == 6 && history.isNotEmpty()) "$title (${history.size})" else title
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = label,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTab == index) {
                                    if (lexiaColors.isDark) GoldLight else Navy900
                                } else lexiaColors.textMuted
                            )
                        },
                        modifier = Modifier.testTag("tab_$index")
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> HonorariosCalculatorTab(onSaveHistory = { r, onResult -> viewModel.saveCalcHistory("Honorarios", r, onResult) })
            1 -> LaboralCalculatorTab(onSaveHistory = { r, onResult -> viewModel.saveCalcHistory("Laboral", r, onResult) })
            2 -> InteresesCalculatorTab(onSaveHistory = { r, onResult -> viewModel.saveCalcHistory("Intereses", r, onResult) })
            3 -> MultasCalculatorTab(onSaveHistory = { r, onResult -> viewModel.saveCalcHistory("Multas MTESS", r, onResult) })
            4 -> PrediccionCalculatorTab(onSaveHistory = { r, onResult -> viewModel.saveCalcHistory("Predicción", r, onResult) })
            5 -> AnonimizadorTab()
            6 -> CalcHistoryTab(
                history = history,
                onClear = { viewModel.clearCalcHistory() }
            )
        }
    }
}

@Composable
internal fun CalcActionRow(
    onSave: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        androidx.compose.material3.OutlinedButton(
            onClick = onSave,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f)),
            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = GoldLight)
        ) {
            Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text("Guardar", style = MaterialTheme.typography.labelMedium)
        }
        androidx.compose.material3.OutlinedButton(
            onClick = onCopy,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f)),
            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = GoldLight)
        ) {
            Text("Copiar", style = MaterialTheme.typography.labelMedium)
        }
        androidx.compose.material3.OutlinedButton(
            onClick = onShare,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f)),
            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = GoldLight)
        ) {
            Text("Compartir", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun CalcHistoryTab(
    history: List<CalcHistoryItem>,
    onClear: () -> Unit
) {
    val lexiaColors = LocalLexiaColors.current
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Historial de Cálculos",
                        style = MaterialTheme.typography.headlineSmall,
                        color = lexiaColors.textPrimary
                    )
                    Text(
                        "Registros sincronizados de forma segura en tu cuenta.",
                        style = MaterialTheme.typography.bodySmall,
                        color = lexiaColors.textMuted
                    )
                }
                if (history.isNotEmpty()) {
                    IconButton(
                        onClick = onClear,
                        modifier = Modifier.testTag("btn_clear_calc_history")
                    ) {
                        Icon(
                            Icons.Default.DeleteSweep,
                            contentDescription = "Vaciar historial",
                            tint = lexiaColors.iconTileTint
                        )
                    }
                }
            }
        }
        if (history.isEmpty()) {
            item {
                LexiaCorporateCard {
                    Text(
                        "Aún no guardaste cálculos.",
                        style = MaterialTheme.typography.titleMedium,
                        color = lexiaColors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Usa el botón \"Guardar\" en Honorarios, Laboral, Intereses, Multas o Predicción para conservar tus liquidaciones.",
                        style = MaterialTheme.typography.bodySmall,
                        color = lexiaColors.textMuted
                    )
                }
            }
        }
        items(history, key = { it.id }) { item ->
            LexiaCorporateCard(
                onClick = {
                    LexiaPlatformUtils.copyToClipboard(
                        context,
                        item.modulo,
                        "${item.modulo} (${item.fecha}): ${item.resumen}"
                    )
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        item.modulo.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = lexiaColors.iconTileTint
                    )
                    Text(
                        item.fecha,
                        style = MaterialTheme.typography.labelSmall,
                        color = lexiaColors.textSubtle
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    item.resumen,
                    style = MaterialTheme.typography.bodyMedium,
                    color = lexiaColors.textPrimary
                )
            }
        }
    }
}
