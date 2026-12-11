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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Badge
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lexiapy.ai.LexiaAiViewModel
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
fun VigilanciaScreen(viewModel: LexiaAiViewModel) {
    var nroExpediente by rememberSaveable { mutableStateOf("") }
    var caratula by rememberSaveable { mutableStateOf("") }
    var juzgado by rememberSaveable { mutableStateOf("") }
    var formError by rememberSaveable { mutableStateOf(false) }

    val expedientesList by viewModel.expedientes.collectAsStateWithLifecycle()
    val lexiaColors = LocalLexiaColors.current
    val context = LocalContext.current

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = GoldPrimary,
        unfocusedBorderColor = lexiaColors.cardBorder,
        focusedLabelColor = if (lexiaColors.isDark) GoldLight else lexiaColors.goldDeep,
        unfocusedLabelColor = lexiaColors.textMuted,
        focusedTextColor = lexiaColors.textPrimary,
        unfocusedTextColor = lexiaColors.textPrimary
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(lexiaColors.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            LexiaSectionBanner(
                slot = LexiaPhotoSlot.VIGILANCIA_CSJ,
                eyebrow = "Acordada CSJ N° 1798/25 · Nube Privada",
                title = "Vigilancia de Expedientes CSJ",
                subtitle = "Registro sincronizado en Cloud Firestore, control de proveídos y acceso directo al portal CSJ Gestión."
            )
        }
        item {
            LexiaCorporateCard {
                Text(
                    "Vincular Nuevo Expediente",
                    style = MaterialTheme.typography.headlineSmall,
                    color = lexiaColors.textPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = nroExpediente,
                    onValueChange = {
                        nroExpediente = it
                        formError = false
                    },
                    label = { Text("N° de Expediente / Año *") },
                    isError = formError && nroExpediente.isBlank(),
                    singleLine = true,
                    shape = RoundedCornerShape(11.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_expediente_numero")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = caratula,
                    onValueChange = {
                        caratula = it
                        formError = false
                    },
                    label = { Text("Carátula de los Autos *") },
                    isError = formError && caratula.isBlank(),
                    singleLine = true,
                    shape = RoundedCornerShape(11.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_expediente_caratula")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = juzgado,
                    onValueChange = { juzgado = it },
                    label = { Text("Juzgado / Secretaría (Opcional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(11.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_expediente_juzgado")
                )
                if (formError) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Completa el número de expediente y la carátula para vincular la causa.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                LexiaGoldButton(
                    text = "Monitorear Expediente",
                    onClick = {
                        if (nroExpediente.isNotBlank() && caratula.isNotBlank()) {
                            val num = nroExpediente
                            val car = caratula
                            val juz = juzgado
                            nroExpediente = ""
                            caratula = ""
                            juzgado = ""
                            formError = false
                            viewModel.addExpediente(num, car, juz) { ok ->
                                if (ok) {
                                    Toast.makeText(context, "Expediente guardado en vigilancia", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } else {
                            formError = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_add_expediente"),
                    icon = {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = null,
                            tint = GoldInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Expedientes Monitoreados (${expedientesList.size})",
                    style = MaterialTheme.typography.headlineSmall,
                    color = lexiaColors.textPrimary
                )
                OutlinedButton(
                    onClick = {
                        LexiaPlatformUtils.openExternalUrl(context, "https://www.csj.gov.py/gestion/")
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, lexiaColors.cardBorder)
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("CSJ Gestión")
                }
            }
        }
        if (expedientesList.isEmpty()) {
            item {
                LexiaCorporateCard {
                    Text(
                        "No hay expedientes vinculados.",
                        style = MaterialTheme.typography.titleMedium,
                        color = lexiaColors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Agrega una causa arriba para llevar el control permanente de sus movimientos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = lexiaColors.textMuted
                    )
                }
            }
        }
        items(expedientesList, key = { it.id }) { exp ->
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
                            text = "Exp. ${exp.numero}",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Activo",
                            tint = lexiaColors.iconTileTint,
                            modifier = Modifier.size(18.dp)
                        )
                        IconButton(
                            onClick = {
                                viewModel.refreshExpediente(exp.id) { ok ->
                                    if (ok) {
                                        Toast.makeText(context, "Fecha de control actualizada", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "Actualizar control",
                                tint = lexiaColors.iconTileTint
                            )
                        }
                        IconButton(
                            onClick = {
                                viewModel.removeExpediente(exp.id) { ok ->
                                    if (ok) {
                                        Toast.makeText(context, "Expediente eliminado", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        ) {
                            Icon(
                                Icons.Default.DeleteOutline,
                                contentDescription = "Eliminar expediente",
                                tint = lexiaColors.textMuted
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(exp.caratula, style = MaterialTheme.typography.titleMedium, color = lexiaColors.textPrimary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(exp.juzgado, style = MaterialTheme.typography.labelMedium, color = lexiaColors.iconTileTint)
                Spacer(modifier = Modifier.height(4.dp))
                Text(exp.ultimoProveido, style = MaterialTheme.typography.bodySmall, color = lexiaColors.textMuted)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Control: ${exp.fechaControl}", style = MaterialTheme.typography.labelSmall, color = lexiaColors.textSubtle)
            }
        }
    }
}
