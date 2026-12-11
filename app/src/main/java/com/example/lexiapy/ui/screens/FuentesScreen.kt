package com.example.lexiapy.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Badge
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lexiapy.data.LexiaData
import com.example.lexiapy.ui.components.LexiaCorporateCard
import com.example.lexiapy.ui.components.LexiaGoldButton
import com.example.lexiapy.ui.components.LexiaPhotoSlot
import com.example.lexiapy.ui.components.LexiaPlatformUtils
import com.example.lexiapy.ui.components.LexiaSectionBanner
import com.example.lexiapy.ui.theme.GoldInk
import com.example.lexiapy.ui.theme.LocalLexiaColors

@Composable
fun FuentesScreen() {
    val lexiaColors = LocalLexiaColors.current
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(lexiaColors.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            LexiaSectionBanner(
                slot = LexiaPhotoSlot.EMPRESAS_DISTRITO,
                eyebrow = "República del Paraguay",
                title = "Fuentes Oficiales",
                subtitle = "Toca cualquier institución para abrir directamente el portal oficial del Estado paraguayo."
            )
        }
        items(LexiaData.SOURCES, key = { it.url }) { source ->
            LexiaCorporateCard(
                onClick = { LexiaPlatformUtils.openExternalUrl(context, source.url) }
            ) {
                Badge(
                    containerColor = lexiaColors.iconTileBg,
                    contentColor = lexiaColors.iconTileTint
                ) {
                    Text(
                        text = source.uses,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    source.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = lexiaColors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    source.desc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = lexiaColors.textMuted
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    source.url,
                    style = MaterialTheme.typography.labelMedium,
                    color = lexiaColors.iconTileTint
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LexiaGoldButton(
                        text = "Abrir portal",
                        onClick = { LexiaPlatformUtils.openExternalUrl(context, source.url) },
                        modifier = Modifier.weight(1f),
                        icon = {
                            Icon(
                                Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                tint = GoldInk,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                    OutlinedButton(
                        onClick = {
                            LexiaPlatformUtils.copyToClipboard(context, source.name, source.url, "Enlace copiado")
                        },
                        shape = RoundedCornerShape(11.dp),
                        border = BorderStroke(1.dp, lexiaColors.cardBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = lexiaColors.textPrimary)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copiar URL", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copiar")
                    }
                }
            }
        }
    }
}
