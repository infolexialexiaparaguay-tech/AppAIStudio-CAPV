package com.example.lexiapy.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.lexiapy.data.LexiaCalc
import com.example.lexiapy.ui.components.LexiaCorporateCard
import com.example.lexiapy.ui.components.LexiaEyebrow
import com.example.lexiapy.ui.components.LexiaPhotoSlot
import com.example.lexiapy.ui.components.LexiaPlatformUtils
import com.example.lexiapy.ui.components.LexiaSectionBanner
import com.example.lexiapy.ui.theme.DarkCreamText
import com.example.lexiapy.ui.theme.GoldInk
import com.example.lexiapy.ui.theme.GoldLight
import com.example.lexiapy.ui.theme.GoldPrimary
import com.example.lexiapy.ui.theme.LocalLexiaColors

@Composable
private fun lexiaFieldColors() = LocalLexiaColors.current.let { c ->
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = GoldPrimary,
        unfocusedBorderColor = c.cardBorder,
        focusedLabelColor = if (c.isDark) GoldLight else c.goldDeep,
        unfocusedLabelColor = c.textMuted,
        focusedTextColor = c.textPrimary,
        unfocusedTextColor = c.textPrimary,
        focusedContainerColor = c.paperCard,
        unfocusedContainerColor = c.paperCard
    )
}

@Composable
private fun lexiaChipColors() = LocalLexiaColors.current.let { c ->
    FilterChipDefaults.filterChipColors(
        containerColor = c.paperCard,
        labelColor = c.textMuted,
        selectedContainerColor = GoldPrimary,
        selectedLabelColor = GoldInk
    )
}

@Composable
fun HonorariosCalculatorTab(onSaveHistory: (String, (Boolean) -> Unit) -> Unit) {
    var montoStr by rememberSaveable { mutableStateOf("100000000") }
    var instancia by rememberSaveable { mutableStateOf("1a") }
    var modalidad by rememberSaveable { mutableStateOf("porcentaje") }

    val montoParsed = montoStr.replace(",", ".").toDoubleOrNull()
    val monto = montoParsed ?: 0.0
    val isValid = montoStr.isBlank() || montoParsed != null
    val resultado = remember(monto, instancia, modalidad) {
        LexiaCalc.calcularHonorarios(monto, instancia, modalidad)
    }
    val lexiaColors = LocalLexiaColors.current
    val context = LocalContext.current

    val summaryText = buildString {
        appendLine("LEX IA PARAGUAY — Liquidación de Honorarios (Ley 1376/88)")
        appendLine("Monto del juicio: ${LexiaCalc.formatGs(monto)}")
        appendLine("Instancia: $instancia · Modalidad: $modalidad")
        appendLine("Honorario Mínimo: ${LexiaCalc.formatGs(resultado.min)}")
        appendLine("Honorario Máximo: ${LexiaCalc.formatGs(resultado.max)}")
        if (resultado.jornalesMax > 0) {
            appendLine("Escala: ${resultado.jornalesMin} a ${resultado.jornalesMax} jornales")
        }
        append("Fundamento: ${resultado.fundamento}")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            LexiaSectionBanner(
                slot = LexiaPhotoSlot.DESPACHO,
                eyebrow = "Ley N° 1376/88 · Mod. Ley N° 4590/12",
                title = "Calculadora de Honorarios",
                subtitle = "Arancel de Abogados y Procuradores de la República del Paraguay."
            )
        }
        item {
            LexiaCorporateCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    OutlinedTextField(
                        value = montoStr,
                        onValueChange = { montoStr = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                        label = { Text("Monto del Juicio (Guaraníes)") },
                        isError = !isValid,
                        supportingText = if (!isValid) {
                            { Text("Ingresa el monto sin separadores de miles (usa un solo punto decimal).") }
                        } else null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(11.dp),
                        colors = lexiaFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_monto_juicio")
                    )

                    Text("Instancia procesal", style = MaterialTheme.typography.labelLarge, color = lexiaColors.textPrimary)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = instancia == "1a",
                            onClick = { instancia = "1a" },
                            label = { Text("1ª Instancia") },
                            colors = lexiaChipColors()
                        )
                        FilterChip(
                            selected = instancia == "2a",
                            onClick = { instancia = "2a" },
                            label = { Text("2ª / 3ª Instancia") },
                            colors = lexiaChipColors()
                        )
                        FilterChip(
                            selected = instancia == "ejecutivo",
                            onClick = { instancia = "ejecutivo" },
                            label = { Text("Juicio Ejecutivo") },
                            colors = lexiaChipColors()
                        )
                    }

                    Text("Modalidad de cálculo", style = MaterialTheme.typography.labelLarge, color = lexiaColors.textPrimary)
                    Column {
                        RadioButtonRow("Porcentaje (Art. 32)", modalidad == "porcentaje") { modalidad = "porcentaje" }
                        RadioButtonRow("Jornales (Arts. 44+)", modalidad == "jornales") { modalidad = "jornales" }
                        RadioButtonRow("Mixta", modalidad == "mixta") { modalidad = "mixta" }
                    }
                }
            }
        }
        item {
            LexiaCorporateCard(highlighted = true) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("RESUMEN ARANCELARIO", style = MaterialTheme.typography.labelSmall, color = GoldLight)
                    Text("Resultado Estimado", style = MaterialTheme.typography.headlineSmall, color = DarkCreamText)
                    Text(
                        "Honorario Mínimo: ${LexiaCalc.formatGs(resultado.min)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldLight
                    )
                    Text(
                        "Honorario Máximo: ${LexiaCalc.formatGs(resultado.max)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = DarkCreamText
                    )
                    if (resultado.jornalesMax > 0) {
                        Text(
                            "Rango en jornales: ${resultado.jornalesMin} a ${resultado.jornalesMax} jornales mínimos",
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldLight
                        )
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.16f))
                    Text("Fundamento: ${resultado.fundamento}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFD4CCBA))
                    Text("Jornal mínimo CSJ/MTESS: ${LexiaCalc.formatGs(LexiaCalc.JORNAL_MINIMO)}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFD4CCBA))
                    CalcActionRow(
                        onSave = {
                            onSaveHistory("${LexiaCalc.formatGs(resultado.min)} - ${LexiaCalc.formatGs(resultado.max)} (${resultado.fundamento})") { ok ->
                                if (ok) Toast.makeText(context, "Cálculo guardado en Historial", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onCopy = { LexiaPlatformUtils.copyToClipboard(context, "Honorarios Ley 1376/88", summaryText) },
                        onShare = { LexiaPlatformUtils.sharePlainText(context, "Liquidación Honorarios", summaryText) }
                    )
                }
            }
        }
    }
}

@Composable
fun RadioButtonRow(text: String, selected: Boolean, onClick: () -> Unit) {
    val lexiaColors = LocalLexiaColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = GoldPrimary, unselectedColor = lexiaColors.textMuted)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, color = lexiaColors.textPrimary, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun LaboralCalculatorTab(onSaveHistory: (String, (Boolean) -> Unit) -> Unit) {
    var salarioStr by rememberSaveable { mutableStateOf("3000000") }
    var aniosStr by rememberSaveable { mutableStateOf("5") }
    var incluirPreaviso by rememberSaveable { mutableStateOf(false) }

    val salarioParsed = salarioStr.replace(",", ".").toDoubleOrNull()
    val aniosParsed = aniosStr.replace(",", ".").toDoubleOrNull()
    val salarioValid = salarioStr.isBlank() || salarioParsed != null
    val aniosValid = aniosStr.isBlank() || aniosParsed != null
    val salario = salarioParsed ?: 0.0
    val anios = aniosParsed ?: 0.0
    val detalle = remember(salario, anios, incluirPreaviso) {
        LexiaCalc.calcularLiquidacionDetallada(salario, anios, incluirPreaviso)
    }
    val lexiaColors = LocalLexiaColors.current
    val context = LocalContext.current

    val summaryText = buildString {
        appendLine("LEX IA PARAGUAY — Liquidación Laboral (Ley 213/93)")
        appendLine("Salario mensual: ${LexiaCalc.formatGs(salario)} · Antigüedad: $anios años")
        appendLine("Indemnización (Art. 91): ${LexiaCalc.formatGs(detalle.indemnizacion)}")
        appendLine("Vacaciones prop. (Art. 218): ${LexiaCalc.formatGs(detalle.vacacionesProp)}")
        appendLine("Aguinaldo prop. (Art. 243): ${LexiaCalc.formatGs(detalle.aguinaldoProp)}")
        if (incluirPreaviso) {
            appendLine("Preaviso (${detalle.diasPreaviso} días · Art. 87): ${LexiaCalc.formatGs(detalle.preaviso)}")
        }
        append("TOTAL ESTIMADO: ${LexiaCalc.formatGs(detalle.totalConPreaviso)}")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            LexiaSectionBanner(
                slot = LexiaPhotoSlot.BIBLIOTECA,
                eyebrow = "Código del Trabajo · Ley N° 213/93",
                title = "Liquidación Laboral Estimada",
                subtitle = "Artículos 87, 91, 218 y 243 — Indemnización, preaviso, aguinaldo y vacaciones."
            )
        }
        item {
            LexiaCorporateCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = salarioStr,
                        onValueChange = { salarioStr = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                        label = { Text("Salario Mensual (Gs.)") },
                        isError = !salarioValid,
                        supportingText = if (!salarioValid) {
                            { Text("Ingresa el salario sin puntos de miles.") }
                        } else null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(11.dp),
                        colors = lexiaFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = aniosStr,
                        onValueChange = { aniosStr = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                        label = { Text("Antigüedad (Años)") },
                        isError = !aniosValid,
                        supportingText = if (!aniosValid) {
                            { Text("Usa un solo punto o coma decimal.") }
                        } else null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(11.dp),
                        colors = lexiaFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Incluir preaviso omitido (Art. 87)", style = MaterialTheme.typography.labelLarge, color = lexiaColors.textPrimary)
                            Text("Corresponden ${detalle.diasPreaviso} días según antigüedad", style = MaterialTheme.typography.bodySmall, color = lexiaColors.textMuted)
                        }
                        Switch(
                            checked = incluirPreaviso,
                            onCheckedChange = { incluirPreaviso = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = GoldInk, checkedTrackColor = GoldPrimary)
                        )
                    }
                }
            }
        }
        item {
            LexiaCorporateCard(highlighted = true) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("DESGLOSE DE LIQUIDACIÓN", style = MaterialTheme.typography.labelSmall, color = GoldLight)
                    Text(
                        "Total Estimado: ${LexiaCalc.formatGs(detalle.totalConPreaviso)}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = DarkCreamText
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.16f), modifier = Modifier.padding(vertical = 4.dp))
                    Text("• Indemnización (Art. 91): ${LexiaCalc.formatGs(detalle.indemnizacion)}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFE9DFC8))
                    Text("• Vacaciones proporcionales: ${LexiaCalc.formatGs(detalle.vacacionesProp)}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFE9DFC8))
                    Text("• Aguinaldo proporcional: ${LexiaCalc.formatGs(detalle.aguinaldoProp)}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFE9DFC8))
                    if (incluirPreaviso) {
                        Text("• Preaviso (${detalle.diasPreaviso} días · Art. 87): ${LexiaCalc.formatGs(detalle.preaviso)}", style = MaterialTheme.typography.bodySmall, color = GoldLight)
                    }
                    CalcActionRow(
                        onSave = {
                            onSaveHistory("Salario ${LexiaCalc.formatGs(salario)} ($anios a) -> Total ${LexiaCalc.formatGs(detalle.totalConPreaviso)}") { ok ->
                                if (ok) Toast.makeText(context, "Liquidación guardada en Historial", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onCopy = { LexiaPlatformUtils.copyToClipboard(context, "Liquidación Laboral", summaryText) },
                        onShare = { LexiaPlatformUtils.sharePlainText(context, "Liquidación Laboral", summaryText) }
                    )
                }
            }
        }
    }
}

@Composable
fun InteresesCalculatorTab(onSaveHistory: (String, (Boolean) -> Unit) -> Unit) {
    var capitalStr by rememberSaveable { mutableStateOf("50000000") }
    var tasaStr by rememberSaveable { mutableStateOf("2.5") }
    var diasStr by rememberSaveable { mutableStateOf("180") }

    val capitalParsed = capitalStr.replace(",", ".").toDoubleOrNull()
    val tasaParsed = tasaStr.replace(",", ".").toDoubleOrNull()
    val capitalValid = capitalStr.isBlank() || capitalParsed != null
    val tasaValid = tasaStr.isBlank() || tasaParsed != null
    val capital = capitalParsed ?: 0.0
    val tasa = tasaParsed ?: 0.0
    val dias = diasStr.toIntOrNull() ?: 0
    val res = remember(capital, tasa, dias) { LexiaCalc.calcularIntereses(capital, tasa, dias) }
    val context = LocalContext.current

    val summaryText = "Capital: ${LexiaCalc.formatGs(capital)} | Tasa: $tasa%/mes | $dias días | Intereses: ${LexiaCalc.formatGs(res.intereses)} | Total: ${LexiaCalc.formatGs(res.total)}"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            LexiaSectionBanner(
                slot = LexiaPhotoSlot.EMPRESAS_DISTRITO,
                eyebrow = "Obligaciones Dinerarias",
                title = "Intereses Juicio Ejecutivo",
                subtitle = "Cálculo simple de intereses moratorios sobre capital exigible."
            )
        }
        item {
            LexiaCorporateCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = capitalStr,
                        onValueChange = { capitalStr = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                        label = { Text("Capital (Gs.)") },
                        isError = !capitalValid,
                        supportingText = if (!capitalValid) {
                            { Text("Ingresa el capital sin puntos de miles.") }
                        } else null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(11.dp),
                        colors = lexiaFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tasaStr,
                        onValueChange = { tasaStr = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                        label = { Text("Tasa Mensual (%)") },
                        isError = !tasaValid,
                        supportingText = if (!tasaValid) {
                            { Text("Usa un solo punto o coma decimal.") }
                        } else null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(11.dp),
                        colors = lexiaFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = diasStr,
                        onValueChange = { diasStr = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Días de mora") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(11.dp),
                        colors = lexiaFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        item {
            LexiaCorporateCard(highlighted = true) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("DESGLOSE DE DEUDA", style = MaterialTheme.typography.labelSmall, color = GoldLight)
                    Text("Intereses Calculados: ${LexiaCalc.formatGs(res.intereses)}", style = MaterialTheme.typography.titleMedium, color = DarkCreamText)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.16f))
                    Text("Total General (Capital + Intereses): ${LexiaCalc.formatGs(res.total)}", style = MaterialTheme.typography.headlineSmall, color = GoldLight)
                    CalcActionRow(
                        onSave = {
                            onSaveHistory(summaryText) { ok ->
                                if (ok) Toast.makeText(context, "Cálculo guardado en Historial", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onCopy = { LexiaPlatformUtils.copyToClipboard(context, "Intereses Ejecutivos", summaryText) },
                        onShare = { LexiaPlatformUtils.sharePlainText(context, "Liquidación Intereses", summaryText) }
                    )
                }
            }
        }
    }
}

@Composable
fun MultasCalculatorTab(onSaveHistory: (String, (Boolean) -> Unit) -> Unit) {
    var gravedad by rememberSaveable { mutableStateOf("Media") }
    var tamano by rememberSaveable { mutableStateOf("Mediana") }

    val multa = remember(gravedad, tamano) { LexiaCalc.calcularMulta(gravedad, tamano) }
    val lexiaColors = LocalLexiaColors.current
    val context = LocalContext.current
    val summaryText = "Multa MTESS (Dec. 1989/24) · Gravedad: $gravedad · Empresa: $tamano -> ${multa.jornales} jornales (${LexiaCalc.formatGs(multa.monto)})"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            LexiaSectionBanner(
                slot = LexiaPhotoSlot.SALA_JUNTAS,
                eyebrow = "Decreto N° 1989/24",
                title = "Multas MTESS",
                subtitle = "Infracciones laborales y cálculo en jornales mínimos vigentes."
            )
        }
        item {
            LexiaCorporateCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Gravedad de la Infracción", style = MaterialTheme.typography.labelLarge, color = lexiaColors.textPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Leve", "Media", "Grave").forEach { g ->
                            FilterChip(selected = gravedad == g, onClick = { gravedad = g }, label = { Text(g) }, colors = lexiaChipColors())
                        }
                    }
                    Text("Tamaño de la Empresa", style = MaterialTheme.typography.labelLarge, color = lexiaColors.textPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Pequeña", "Mediana", "Grande").forEach { t ->
                            FilterChip(selected = tamano == t, onClick = { tamano = t }, label = { Text(t) }, colors = lexiaChipColors())
                        }
                    }
                }
            }
        }
        item {
            LexiaCorporateCard(highlighted = true) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("SANCIÓN ESTIMADA", style = MaterialTheme.typography.labelSmall, color = GoldLight)
                    Text("Jornales Mínimos: ${multa.jornales} jornales", style = MaterialTheme.typography.titleMedium, color = DarkCreamText)
                    Text("Monto Estimado: ${LexiaCalc.formatGs(multa.monto)}", style = MaterialTheme.typography.headlineSmall, color = GoldLight)
                    CalcActionRow(
                        onSave = {
                            onSaveHistory(summaryText) { ok ->
                                if (ok) Toast.makeText(context, "Multa guardada en Historial", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onCopy = { LexiaPlatformUtils.copyToClipboard(context, "Multa MTESS", summaryText) },
                        onShare = { LexiaPlatformUtils.sharePlainText(context, "Estimación Multa MTESS", summaryText) }
                    )
                }
            }
        }
    }
}

@Composable
fun PrediccionCalculatorTab(onSaveHistory: (String, (Boolean) -> Unit) -> Unit) {
    var fuerza by rememberSaveable { mutableDoubleStateOf(70.0) }
    var prueba by rememberSaveable { mutableDoubleStateOf(80.0) }
    var precedente by rememberSaveable { mutableDoubleStateOf(65.0) }

    val pred = remember(fuerza, prueba, precedente) { LexiaCalc.calcularPrediccion(fuerza, prueba, precedente) }
    val lexiaColors = LocalLexiaColors.current
    val context = LocalContext.current
    val summaryText = "Simulador Estratégico: ${pred.prob}% favorable (rango ${pred.desde}%-${pred.hasta}%). ${pred.lectura}"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            LexiaSectionBanner(
                slot = LexiaPhotoSlot.JURISPRUDENCIA,
                eyebrow = "Análisis estratégico",
                title = "Simulador de Predicción de Sentencia",
                subtitle = "Ponderación basada en solidez legal, prueba y antecedentes jurisprudenciales."
            )
        }
        item {
            LexiaCorporateCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Solidez Legal: ${fuerza.toInt()}%", style = MaterialTheme.typography.labelLarge, color = lexiaColors.textPrimary)
                    Slider(
                        value = fuerza.toFloat(),
                        onValueChange = { fuerza = it.toDouble() },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(thumbColor = GoldPrimary, activeTrackColor = GoldPrimary)
                    )
                    Text("Prueba Documental: ${prueba.toInt()}%", style = MaterialTheme.typography.labelLarge, color = lexiaColors.textPrimary)
                    Slider(
                        value = prueba.toFloat(),
                        onValueChange = { prueba = it.toDouble() },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(thumbColor = GoldPrimary, activeTrackColor = GoldPrimary)
                    )
                    Text("Precedentes CSJ: ${precedente.toInt()}%", style = MaterialTheme.typography.labelLarge, color = lexiaColors.textPrimary)
                    Slider(
                        value = precedente.toFloat(),
                        onValueChange = { precedente = it.toDouble() },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(thumbColor = GoldPrimary, activeTrackColor = GoldPrimary)
                    )
                }
            }
        }
        item {
            LexiaCorporateCard(highlighted = true) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("PROBABILIDAD ESTIMADA", style = MaterialTheme.typography.labelSmall, color = GoldLight)
                    Text("Probabilidad Estimada: ${pred.prob}%", style = MaterialTheme.typography.headlineMedium, color = DarkCreamText)
                    Text("Rango probable: ${pred.desde}% al ${pred.hasta}%", style = MaterialTheme.typography.titleMedium, color = GoldLight)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.16f))
                    Text(pred.lectura, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFD4CCBA))
                    CalcActionRow(
                        onSave = {
                            onSaveHistory(summaryText) { ok ->
                                if (ok) Toast.makeText(context, "Simulación guardada en Historial", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onCopy = { LexiaPlatformUtils.copyToClipboard(context, "Predicción LexIA", summaryText) },
                        onShare = { LexiaPlatformUtils.sharePlainText(context, "Análisis Estratégico", summaryText) }
                    )
                }
            }
        }
    }
}

@Composable
fun AnonimizadorTab() {
    val defaultSample = "Juan Pérez con C.I. 1.234.567, teléfono 0981 456 789 y RUC 80012345-6, domiciliado en Asunción, envió un correo a contacto@empresa.com.py contratando a ACME S.A."
    var textoInput by rememberSaveable { mutableStateOf(defaultSample) }
    val textoAnon = remember(textoInput) { LexiaCalc.anonimizar(textoInput) }
    val lexiaColors = LocalLexiaColors.current
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            LexiaSectionBanner(
                slot = LexiaPhotoSlot.SEDE_RECEPCION,
                eyebrow = "Ley N° 7593/2025 · Protección de Datos",
                title = "Anonimizador Local",
                subtitle = "Oculta C.I., RUC, teléfonos, correos, empresas y nombres propios en el dispositivo."
            )
        }
        item {
            LexiaCorporateCard {
                OutlinedTextField(
                    value = textoInput,
                    onValueChange = { textoInput = it },
                    label = { Text("Texto con datos sensibles") },
                    shape = RoundedCornerShape(11.dp),
                    colors = lexiaFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { textoInput = "" },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, lexiaColors.cardBorder)
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Limpiar")
                    }
                    OutlinedButton(
                        onClick = { textoInput = defaultSample },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, lexiaColors.cardBorder)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ejemplo")
                    }
                }
            }
        }
        item {
            LexiaCorporateCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LexiaEyebrow("Resultado protegido")
                    Text("Texto Anonimizado", style = MaterialTheme.typography.titleMedium, color = lexiaColors.textPrimary)
                    Text(
                        text = textoAnon.ifBlank { "Ingresa texto arriba para generar la versión anonimizada." },
                        style = MaterialTheme.typography.bodyMedium,
                        color = lexiaColors.textMuted
                    )
                    if (textoAnon.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                LexiaPlatformUtils.copyToClipboard(
                                    context,
                                    "Texto anonimizado",
                                    textoAnon,
                                    "Texto anonimizado copiado"
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, lexiaColors.cardBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = lexiaColors.textPrimary)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copiar texto anonimizado")
                        }
                    }
                }
            }
        }
    }
}
