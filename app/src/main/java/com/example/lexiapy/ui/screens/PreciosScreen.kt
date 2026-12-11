package com.example.lexiapy.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Badge
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lexiapy.ai.LexiaAiViewModel
import com.example.lexiapy.ui.components.LexiaCorporateCard
import com.example.lexiapy.ui.components.LexiaGoldButton
import com.example.lexiapy.ui.components.LexiaPhotoSlot
import com.example.lexiapy.ui.components.LexiaSectionBanner
import com.example.lexiapy.ui.theme.DarkCreamText
import com.example.lexiapy.ui.theme.GoldInk
import com.example.lexiapy.ui.theme.GoldLight
import com.example.lexiapy.ui.theme.GoldPrimary
import com.example.lexiapy.ui.theme.LocalLexiaColors

@Composable
fun PreciosScreen(viewModel: LexiaAiViewModel) {
    val activePlan by viewModel.activePlan.collectAsStateWithLifecycle()
    val lexiaColors = LocalLexiaColors.current
    val context = LocalContext.current

    val isExplorarActive = activePlan == "explorar"
    val isProActive = activePlan == "pro"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(lexiaColors.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            LexiaSectionBanner(
                slot = LexiaPhotoSlot.SEDE_RECEPCION,
                eyebrow = "Estudio Jurídico Corporativo",
                title = "Planes y Suscripciones",
                subtitle = "Plan activo actual: ${if (isProActive) "Profesional Pro" else "Explorar (Gratuito)"}."
            )
        }
        item {
            LexiaCorporateCard(highlighted = isExplorarActive) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Badge(
                        containerColor = if (isExplorarActive) GoldPrimary else lexiaColors.iconTileBg,
                        contentColor = if (isExplorarActive) GoldInk else lexiaColors.iconTileTint
                    ) {
                        Text(
                            if (isExplorarActive) "Plan Activo ✓" else "Gratis",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Plan Explorar",
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (isExplorarActive) DarkCreamText else lexiaColors.textPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Acceso básico a calculadoras de honorarios, liquidación laboral, anonimizador y consulta de jurisprudencia.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isExplorarActive) Color(0xFFD4CCBA) else lexiaColors.textMuted
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Gs. 0 / mes",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isExplorarActive) GoldLight else lexiaColors.iconTileTint
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = {
                        viewModel.selectPlan("explorar") { ok ->
                            if (ok) {
                                Toast.makeText(context, "Plan Explorar activado", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    enabled = !isExplorarActive,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_select_plan_explorar"),
                    shape = RoundedCornerShape(11.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isExplorarActive) GoldPrimary else lexiaColors.cardBorder
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (isExplorarActive) GoldLight else lexiaColors.textPrimary,
                        disabledContentColor = GoldLight
                    )
                ) {
                    if (isExplorarActive) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Plan Actual Activo", fontWeight = FontWeight.SemiBold)
                    } else {
                        Text("Cambiar a Plan Explorar", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        item {
            LexiaCorporateCard(highlighted = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Badge(
                        containerColor = GoldPrimary,
                        contentColor = GoldInk
                    ) {
                        Text(
                            if (isProActive) "Plan Activo ✓" else "Recomendado",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Plan Profesional Pro",
                    style = MaterialTheme.typography.headlineMedium,
                    color = DarkCreamText
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Suite completa para abogados y estudios: vigilancia ilimitada CSJ, asistente IA en tiempo real, auditoría contractual IA y exportación de minutas.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD4CCBA)
                )
                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier.padding(vertical = 10.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("✓ Asistente Jurídico Gemini IA sin límites de historial", style = MaterialTheme.typography.bodySmall, color = DarkCreamText)
                    Text("✓ Análisis de fallos CSJ y revisor contractual IA", style = MaterialTheme.typography.bodySmall, color = DarkCreamText)
                    Text("✓ Historial de cálculos y vigilancia CSJ persistente", style = MaterialTheme.typography.bodySmall, color = DarkCreamText)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Gs. 150.000 / mes",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = GoldLight
                )
                Spacer(modifier = Modifier.height(14.dp))
                if (isProActive) {
                    OutlinedButton(
                        onClick = {},
                        enabled = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(11.dp),
                        border = BorderStroke(1.dp, GoldLight),
                        colors = ButtonDefaults.outlinedButtonColors(disabledContentColor = GoldLight)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Plan Profesional Activo", fontWeight = FontWeight.Bold)
                    }
                } else {
                    LexiaGoldButton(
                        text = "Activar Plan Profesional",
                        onClick = {
                            viewModel.selectPlan("pro") { ok ->
                                if (ok) {
                                    Toast.makeText(context, "Plan Profesional Pro activado en tu perfil", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_select_plan_pro")
                    )
                }
            }
        }
    }
}
