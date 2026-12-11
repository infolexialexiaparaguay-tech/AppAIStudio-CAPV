package com.example.lexiapy.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.lexiapy.ui.components.LexiaCorporateCard
import com.example.lexiapy.ui.components.LexiaEyebrow
import com.example.lexiapy.ui.components.LexiaGoldButton
import com.example.lexiapy.ui.components.LexiaPhotoSlot
import com.example.lexiapy.ui.components.LexiaPlatformUtils
import com.example.lexiapy.ui.components.LexiaSectionBanner
import com.example.lexiapy.ui.theme.GoldInk
import com.example.lexiapy.ui.theme.LocalLexiaColors

private data class ManualSection(
    val eyebrow: String,
    val title: String,
    val summary: String,
    val steps: List<String>
)

private val MANUAL_SECTIONS = listOf(
    ManualSection(
        eyebrow = "1 · Navegación y Tema Dual",
        title = "Inicio, Panel Jurídico y Modo Día / Noche",
        summary = "Estructura adaptativa para teléfono y tablet, con cambio automático de iluminación y fotografías diurnas o nocturnas.",
        steps = listOf(
            "En teléfonos usa la barra inferior (Inicio, Calculadoras, Jurisprudencia, Contratos, Asistente, Vigilancia) y la barra superior para Tema, Manual, Planes y Fuentes.",
            "En tablets o pantallas amplias se muestra la barra lateral corporativa completa.",
            "Toca el ícono de Luna/Sol en la parte superior para alternar entre Modo Claro (papel cálido + fotos diurnas) y Modo Oscuro (azul marino + fotos nocturnas). Tu preferencia queda guardada."
        )
    ),
    ManualSection(
        eyebrow = "2 · Módulo Arancelario y Cálculos",
        title = "Calculadoras Jurídicas y Anonimizador (7 pestañas)",
        summary = "Herramientas matemáticas ajustadas al Jornal Mínimo vigente (Gs. 117.077 · Res. MTESS N° 670/2026).",
        steps = listOf(
            "Honorarios (Ley 1376/88): Ingresa el monto en Guaraníes, elige Instancia (1ª, 2ª/3ª o Juicio Ejecutivo Art. 36) y modalidad (Porcentaje Art. 32, Jornales Arts. 44+ o Mixta).",
            "Laboral (Ley 213/93): Ingresa salario y antigüedad en años; activa el interruptor 'Incluir preaviso omitido (Art. 87)' para sumar automáticamente 30, 45, 60 o 90 días.",
            "Intereses Ejecutivos: Calcula intereses moratorios simples sobre capital, tasa mensual (%) y días de mora.",
            "Multas MTESS (Decreto 1989/24): Combina gravedad (Leve/Media/Grave) y tamaño de empresa (Pequeña/Mediana/Grande).",
            "Predicción Estratégica: Ajusta los deslizadores de Solidez Legal, Prueba Documental y Precedentes CSJ para estimar probabilidad y rango de éxito.",
            "Anonimizador Local (Ley 7593/2025): Oculta C.I., RUC, teléfonos, correos, empresas y nombres propios sin salir del dispositivo y copia el texto protegido.",
            "En todas las calculadoras podés usar Guardar (registra en la pestaña Historial), Copiar o Compartir."
        )
    ),
    ManualSection(
        eyebrow = "3 · Salas CSJ + Inteligencia Artificial",
        title = "Jurisprudencia CSJ y Análisis IA",
        summary = "Buscador de fallos de la Corte Suprema de Justicia desde 1995 con análisis doctrinal en tiempo real.",
        steps = listOf(
            "Filtra por Sala (Todas, Civil, Penal o Constitucional) o busca por autos, número de A. y S., tema o norma.",
            "Toca 'Analizar IA' en cualquier fallo para obtener en streaming su ratio decidendi, argumentos litigiosos y forma correcta de cita.",
            "Cuando escribas un tema en el buscador aparece el botón 'Investigación Semántica IA' para consultar doctrina paraguaya sobre ese tópico.",
            "Usa los botones de Copiar Cita o Abrir Portal CSJ para ir directamente a csj.gov.py/jurisprudencia/."
        )
    ),
    ManualSection(
        eyebrow = "4 · Contratación Civil y Laboral",
        title = "Generador y Revisor IA de Contratos",
        summary = "Minutas normalizadas con rellenado en vivo de partes y auditoría jurídica automatizada.",
        steps = listOf(
            "Selecciona un modelo (Locación Urbana Ley 1183/85, Trabajo Indefinido Ley 213/93 o Prestación de Servicios).",
            "Edita los campos superiores (arrendador/locatario, RUC/C.I., inmueble, canon, plazo, salario) y observa el contrato completo actualizarse al instante.",
            "Toca 'Copiar' o 'Exportar' para enviarlo por WhatsApp, correo o editor de documentos.",
            "Toca 'Revisar Cláusulas con Lexia IA' para recibir una auditoría de riesgos, vacíos legales y mejoras recomendadas."
        )
    ),
    ManualSection(
        eyebrow = "5 · Consultoría Conversacional",
        title = "Asistente IA • Lexia en Tiempo Real",
        summary = "Chat jurídico multi-turno conectado en tiempo real a Gemini mediante Firebase AI Logic, App Check y respaldo en la nube.",
        steps = listOf(
            "Inicia sesión con tu cuenta de Google para acceder a tu espacio privado.",
            "Escribe tu consulta jurídica en español sobre leyes paraguayas o elige uno de los chips rápidos superiores.",
            "Lexia responde en tiempo real y sincroniza tu historial en Cloud Firestore para conservarlo entre dispositivos. Puedes copiar cualquier dictamen o limpiar el hilo arriba a la derecha."
        )
    ),
    ManualSection(
        eyebrow = "6 · Seguimiento Judicial",
        title = "Vigilancia de Expedientes CSJ",
        summary = "Control sincronizado en la nube de tus causas judiciales y acceso directo a CSJ Gestión.",
        steps = listOf(
            "Completa N° de Expediente/Año, Carátula y (opcionalmente) Juzgado/Secretaría, y toca 'Monitorear Expediente'.",
            "Cada ficha se sincroniza de forma privada en Cloud Firestore asociada a tu cuenta de Google.",
            "Usa el ícono de actualizar para registrar la última fecha y hora de control, el ícono de basura para retirar un expediente o el botón 'CSJ Gestión' para abrir csj.gov.py/gestion/."
        )
    ),
    ManualSection(
        eyebrow = "7 · Portales Estatales y Planes",
        title = "Fuentes Oficiales y Planes de Uso",
        summary = "Acceso directo a portales .gov.py verificados y gestión del perfil de plan.",
        steps = listOf(
            "En Fuentes Oficiales toca cualquier tarjeta o el botón 'Abrir portal' para visitar BACN, Poder Judicial, CSJ Gestión, CSJ Jurisprudencia o CSJ Legislación, o copia su enlace.",
            "En Precios puedes alternar entre el Plan Explorar (gratuito) y el Plan Profesional Pro, quedando guardado tu estado activo."
        )
    )
)

@Composable
fun ManualScreen(onNavigate: (String) -> Unit) {
    var expandedIndex by rememberSaveable { mutableIntStateOf(0) }
    val lexiaColors = LocalLexiaColors.current
    val context = LocalContext.current

    val fullManualText = rememberSaveableText()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(lexiaColors.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LexiaSectionBanner(
                slot = LexiaPhotoSlot.BIBLIOTECA,
                eyebrow = "Documentación Oficial de la App",
                title = "Manual de Funciones y Guía de Uso",
                subtitle = "Guía completa paso a paso de todas las herramientas jurídicas, calculadoras e IA en tiempo real."
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LexiaGoldButton(
                    text = "Compartir Manual",
                    onClick = {
                        LexiaPlatformUtils.sharePlainText(
                            context,
                            "Manual de Uso — LexIA Paraguay",
                            fullManualText
                        )
                    },
                    modifier = Modifier.weight(1f),
                    icon = {
                        Icon(
                            Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = GoldInk,
                            modifier = Modifier.height(16.dp)
                        )
                    }
                )
                androidx.compose.material3.OutlinedButton(
                    onClick = { onNavigate("asistente") },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Consultar a Lexia IA")
                }
            }
        }

        itemsIndexed(MANUAL_SECTIONS) { index, section ->
            val isExpanded = expandedIndex == index
            LexiaCorporateCard(
                onClick = { expandedIndex = if (isExpanded) -1 else index }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        LexiaEyebrow(section.eyebrow)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = section.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = lexiaColors.textPrimary
                        )
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "Contraer sección" else "Expandir sección",
                        tint = lexiaColors.iconTileTint
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = section.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = lexiaColors.textMuted
                )
                AnimatedVisibility(visible = isExpanded) {
                    Column(
                        modifier = Modifier.padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HorizontalDivider(color = lexiaColors.cardBorder)
                        section.steps.forEachIndexed { stepIdx, step ->
                            Text(
                                text = "${stepIdx + 1}. $step",
                                style = MaterialTheme.typography.bodyMedium,
                                color = lexiaColors.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun rememberSaveableText(): String {
    return buildString {
        appendLine("MANUAL DE FUNCIONES Y GUÍA DE USO — LEX IA PARAGUAY")
        appendLine()
        MANUAL_SECTIONS.forEach { sec ->
            appendLine("=== ${sec.title} (${sec.eyebrow}) ===")
            appendLine(sec.summary)
            sec.steps.forEachIndexed { idx, s ->
                appendLine("  ${idx + 1}. $s")
            }
            appendLine()
        }
    }
}
