package com.example.lexiapy.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lexiapy.data.LexiaCalc
import com.example.lexiapy.data.LexiaData
import com.example.lexiapy.ui.components.LexiaPlatformUtils
import com.example.lexiapy.ui.components.LexiaCorporateCard
import com.example.lexiapy.ui.components.LexiaEyebrow
import com.example.lexiapy.ui.components.LexiaGhostButton
import com.example.lexiapy.ui.components.LexiaGoldButton
import com.example.lexiapy.ui.components.LexiaHeroBanner
import com.example.lexiapy.ui.components.LexiaPhotoShowcaseCard
import com.example.lexiapy.ui.components.LexiaPhotoSlot
import com.example.lexiapy.ui.theme.GoldInk
import com.example.lexiapy.ui.theme.LocalLexiaColors

@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit
) {
    val lexiaColors = LocalLexiaColors.current
    val context = LocalContext.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(lexiaColors.background)
    ) {
        val isWide = maxWidth >= 720.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = if (isWide) 28.dp else 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Hero Banner (Fotografía diurna/nocturna + degradado oscuro + botones corporativos)
            item {
                LexiaHeroBanner(
                    slot = LexiaPhotoSlot.HERO_SEDE,
                    eyebrow = "Asistente jurídico inteligente · Paraguay",
                    title = "LEX IA PY — Panel del despacho jurídico",
                    subtitle = "Inteligencia jurídica, cálculo de honorarios (Ley 1376/88), vigilancia CSJ y asistente legal especializado.",
                    modifier = Modifier.testTag("hero_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LexiaGoldButton(
                            text = "Calculadoras",
                            onClick = { onNavigate("calculadoras") },
                            modifier = Modifier.testTag("btn_goto_calc"),
                            icon = {
                                Icon(
                                    Icons.Default.Calculate,
                                    contentDescription = null,
                                    tint = GoldInk,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                        LexiaGhostButton(
                            text = "Asistente IA",
                            onClick = { onNavigate("asistente") },
                            modifier = Modifier.testTag("btn_goto_ai"),
                            icon = {
                                Icon(
                                    Icons.Default.SmartToy,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                    }
                }
            }

            // 2. Quick Stats Cards (Tarjetas limpias estilo papel cálido / azul marino, sin foto)
            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        StatCardItem(
                            title = "Jornal Vigente",
                            value = LexiaCalc.formatGs(LexiaCalc.JORNAL_MINIMO),
                            subtitle = "Res. MTESS N° 670/2026",
                            icon = Icons.Default.Payments,
                            modifier = Modifier.weight(1f)
                        )
                        StatCardItem(
                            title = "Salas CSJ",
                            value = "Civil, Penal, Const.",
                            subtitle = "Jurisprudencia desde 1995",
                            icon = Icons.Default.Gavel,
                            modifier = Modifier.weight(1f)
                        )
                        StatCardItem(
                            title = "Cifrado",
                            value = "AES-256",
                            subtitle = "Vigilancia Segura CSJ",
                            icon = Icons.Default.Lock,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatCardItem(
                            title = "Jornal Vigente",
                            value = LexiaCalc.formatGs(LexiaCalc.JORNAL_MINIMO),
                            subtitle = "Res. MTESS N° 670/2026",
                            icon = Icons.Default.Payments
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatCardItem(
                                title = "Salas CSJ",
                                value = "Civil, Penal, Const.",
                                subtitle = "Jurisprudencia",
                                icon = Icons.Default.Gavel,
                                modifier = Modifier.weight(1f)
                            )
                            StatCardItem(
                                title = "Cifrado",
                                value = "AES-256",
                                subtitle = "Vigilancia Segura",
                                icon = Icons.Default.Lock,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 3. Módulos Principales (Herramientas de trabajo)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LexiaEyebrow("Plataforma jurídica")
                    Text(
                        text = "Módulos Principales",
                        style = MaterialTheme.typography.headlineMedium,
                        color = lexiaColors.textPrimary
                    )
                }
            }

            items(LexiaData.MODULES) { module ->
                LexiaCorporateCard(
                    modifier = Modifier.testTag("module_card_${module.id}"),
                    onClick = {
                        when (module.id) {
                            1, 6 -> onNavigate("calculadoras")
                            2 -> onNavigate("jurisprudencia")
                            3 -> onNavigate("vigilancia")
                            4 -> onNavigate("contratos")
                            5 -> onNavigate("asistente")
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = lexiaColors.iconTileBg,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = when (module.id) {
                                        1 -> Icons.Default.Calculate
                                        2 -> Icons.Default.Gavel
                                        3 -> Icons.Default.Visibility
                                        4 -> Icons.Default.Description
                                        5 -> Icons.Default.SmartToy
                                        else -> Icons.Default.Folder
                                    },
                                    contentDescription = null,
                                    tint = lexiaColors.iconTileTint,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = module.code,
                                style = MaterialTheme.typography.titleMedium,
                                color = lexiaColors.textPrimary
                            )
                            Text(
                                text = module.short,
                                style = MaterialTheme.typography.bodySmall,
                                color = lexiaColors.textMuted
                            )
                            Text(
                                text = module.legal,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = 0.2.sp
                                ),
                                color = lexiaColors.iconTileTint
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = lexiaColors.textMuted
                        )
                    }
                }
            }

            // 4. Entorno Institucional (Tarjetas fotográficas Diurno / Nocturno según tema)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LexiaEyebrow("Entorno institucional")
                    Text(
                        text = "Espacios y práctica jurídica",
                        style = MaterialTheme.typography.headlineMedium,
                        color = lexiaColors.textPrimary
                    )
                }
            }

            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        LexiaPhotoShowcaseCard(
                            slot = LexiaPhotoSlot.DESPACHO,
                            title = "Espacios ejecutivos",
                            subtitle = "Cálculo arancelario y gestión del despacho.",
                            height = 200.dp,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate("calculadoras") }
                        )
                        LexiaPhotoShowcaseCard(
                            slot = LexiaPhotoSlot.SALA_JUNTAS,
                            title = "Estrategia legal",
                            subtitle = "Contratos normalizados y negociación.",
                            height = 200.dp,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate("contratos") }
                        )
                        LexiaPhotoShowcaseCard(
                            slot = LexiaPhotoSlot.EMPRESAS_DISTRITO,
                            title = "Empresas y justicia",
                            subtitle = "Jurisprudencia CSJ para organizaciones.",
                            height = 200.dp,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate("jurisprudencia") }
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        LexiaPhotoShowcaseCard(
                            slot = LexiaPhotoSlot.DESPACHO,
                            title = "Espacios ejecutivos",
                            subtitle = "Cálculo arancelario y gestión profesional del despacho.",
                            height = 175.dp,
                            onClick = { onNavigate("calculadoras") }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LexiaPhotoShowcaseCard(
                                slot = LexiaPhotoSlot.SALA_JUNTAS,
                                title = "Estrategia legal",
                                subtitle = "Contratos y minutas.",
                                height = 165.dp,
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate("contratos") }
                            )
                            LexiaPhotoShowcaseCard(
                                slot = LexiaPhotoSlot.EMPRESAS_DISTRITO,
                                title = "Jurisprudencia",
                                subtitle = "Fallos CSJ.",
                                height = 165.dp,
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate("jurisprudencia") }
                            )
                        }
                    }
                }
            }

            // 5. Identidad Corporativa (Sede + Vigilancia CSJ + Biblioteca/Fuentes)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LexiaEyebrow("Identidad corporativa")
                    Text(
                        text = "Un entorno jurídico a la altura de tus desafíos",
                        style = MaterialTheme.typography.headlineMedium,
                        color = lexiaColors.textPrimary
                    )
                    LexiaPhotoShowcaseCard(
                        slot = LexiaPhotoSlot.SEDE_RECEPCION,
                        eyebrow = "Sede institucional",
                        title = "Recepción y planes profesionales de LexIAParaguay",
                        subtitle = "Atención ejecutiva, archivo jurídico y acceso completo a herramientas Pro.",
                        height = 215.dp,
                        onClick = { onNavigate("precios") }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LexiaPhotoShowcaseCard(
                            slot = LexiaPhotoSlot.VIGILANCIA_CSJ,
                            eyebrow = "Palacio de Justicia",
                            title = "Vigilancia CSJ",
                            subtitle = "Monitoreo diario de expedientes.",
                            height = 175.dp,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate("vigilancia") }
                        )
                        LexiaPhotoShowcaseCard(
                            slot = LexiaPhotoSlot.JURISPRUDENCIA,
                            eyebrow = "Acervo oficial",
                            title = "Fuentes del Estado",
                            subtitle = "BACN, PJ y CSJ Legislación.",
                            height = 175.dp,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate("fuentes") }
                        )
                    }
                }
            }

            // 6. Acceso al Manual de Funciones y Guía de Uso + Pie institucional
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LexiaCorporateCard(
                        onClick = { onNavigate("manual") },
                        modifier = Modifier.testTag("card_manual_uso")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                LexiaEyebrow("Documentación interactiva")
                                Text(
                                    text = "Manual de Funciones y Guía de Uso",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = lexiaColors.textPrimary
                                )
                                Text(
                                    text = "Consulta cómo utilizar todas las calculadoras, el Asistente IA, contratos y vigilancia CSJ.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = lexiaColors.textMuted
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Abrir manual",
                                tint = lexiaColors.iconTileTint
                            )
                        }
                    }
                    HorizontalDivider(color = lexiaColors.cardBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "© 2026 LexIAParaguay · Estudio Jurídico Corporativo",
                            style = MaterialTheme.typography.labelSmall,
                            color = lexiaColors.textSubtle
                        )
                        Text(
                            text = "www.lexiapy.com",
                            style = MaterialTheme.typography.labelSmall,
                            color = lexiaColors.iconTileTint,
                            modifier = Modifier.clickable {
                                LexiaPlatformUtils.openExternalUrl(context, "https://www.lexiapy.com")
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun StatCardItem(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val lexiaColors = LocalLexiaColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(15.dp),
        color = lexiaColors.paperCard,
        border = BorderStroke(1.dp, lexiaColors.cardBorder)
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            Surface(
                shape = RoundedCornerShape(9.dp),
                color = lexiaColors.iconTileBg,
                modifier = Modifier
                    .size(30.dp)
                    .align(Alignment.TopEnd)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = lexiaColors.iconTileTint,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 36.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    color = lexiaColors.textMuted
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 21.sp),
                    fontWeight = FontWeight.Bold,
                    color = lexiaColors.textPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        letterSpacing = 0.2.sp
                    ),
                    color = lexiaColors.textSubtle
                )
            }
        }
    }
}
