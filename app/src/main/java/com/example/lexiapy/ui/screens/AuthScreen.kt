package com.example.lexiapy.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lexiapy.auth.GoogleAuthHelper
import com.example.lexiapy.auth.GoogleSignInOutcome
import com.example.lexiapy.ui.components.LexiaBrandEmblem
import com.example.lexiapy.ui.components.LexiaPhotoSlot
import com.example.lexiapy.ui.components.ThemedPhotoBackground
import com.example.lexiapy.ui.theme.DarkCreamText
import com.example.lexiapy.ui.theme.GoldInk
import com.example.lexiapy.ui.theme.GoldLight
import com.example.lexiapy.ui.theme.GoldPrimary
import com.example.lexiapy.ui.theme.LocalLexiaColors
import com.example.lexiapy.ui.theme.Navy800
import com.example.lexiapy.ui.theme.Navy900
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lexiaColors = LocalLexiaColors.current

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        when (val outcome = GoogleAuthHelper.attemptAutoSignIn(context)) {
            is GoogleSignInOutcome.Error -> errorMessage = outcome.message
            is GoogleSignInOutcome.Cancelled,
            is GoogleSignInOutcome.NoCredential,
            is GoogleSignInOutcome.Success -> Unit
        }
        isLoading = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(lexiaColors.background)
    ) {
        // Subtle editorial background photo header behind card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        ) {
            ThemedPhotoBackground(
                slot = LexiaPhotoSlot.HERO_SEDE,
                contentDescription = "Palacio de Justicia y Despacho Corporativo",
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0xCC081221),
                                0.6f to Color(0xB80C1B31),
                                1.0f to lexiaColors.background
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LexiaBrandEmblem(size = 38.dp)
                    Column {
                        Text(
                            text = "LexIAParaguay",
                            style = MaterialTheme.typography.titleLarge,
                            color = DarkCreamText
                        )
                        Text(
                            text = "ESTUDIO JURÍDICO CORPORATIVO",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            letterSpacing = 1.6.sp,
                            color = GoldLight
                        )
                    }
                }

                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("auth_theme_toggle")
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = if (isDarkTheme) "Cambiar a modo claro" else "Cambiar a modo oscuro",
                        tint = GoldLight
                    )
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                shape = RoundedCornerShape(18.dp),
                color = lexiaColors.paperCard,
                border = BorderStroke(1.dp, lexiaColors.cardBorder),
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "ACCESO PROFESIONAL SEGURO",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.8.sp,
                        color = if (lexiaColors.isDark) GoldLight else lexiaColors.goldDeep
                    )

                    Text(
                        text = "Ingresa a tu Estudio Jurídico Digital",
                        style = MaterialTheme.typography.headlineMedium,
                        color = lexiaColors.textPrimary
                    )

                    Text(
                        text = "Sincroniza tus expedientes CSJ, historial de calculadoras jurídicas, planes y conversaciones con Lexia IA en la nube de forma privada.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = lexiaColors.textMuted
                    )

                    HorizontalDivider(color = lexiaColors.cardBorder)

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        AuthFeatureRow(
                            icon = Icons.Default.CloudDone,
                            title = "Sincronización Cloud Firestore",
                            subtitle = "Respaldo instantáneo por cuenta profesional."
                        )
                        AuthFeatureRow(
                            icon = Icons.Default.Security,
                            title = "Aislamiento Zero-Trust",
                            subtitle = "Solo tú accedes a tus causas, minutas y consultas."
                        )
                        AuthFeatureRow(
                            icon = Icons.Default.Gavel,
                            title = "Suite Paraguay Completa",
                            subtitle = "Ley 1376/88, Ley 213/93, CSJ Gestión y Gemini IA."
                        )
                    }

                    if (errorMessage != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = errorMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = lexiaColors.textPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            if (isLoading) return@Button
                            errorMessage = null
                            isLoading = true
                            scope.launch {
                                when (val outcome = GoogleAuthHelper.signInInteractive(context)) {
                                    is GoogleSignInOutcome.Error -> errorMessage = outcome.message
                                    is GoogleSignInOutcome.Cancelled,
                                    is GoogleSignInOutcome.NoCredential,
                                    is GoogleSignInOutcome.Success -> Unit
                                }
                                isLoading = false
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("btn_google_signin"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = GoldInk,
                            disabledContainerColor = GoldPrimary.copy(alpha = 0.55f),
                            disabledContentColor = GoldInk.copy(alpha = 0.7f)
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = GoldInk,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Verificando credenciales...",
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Continuar con Google",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = "Protegido mediante Google Identity Services y Firebase App Check.",
                        style = MaterialTheme.typography.labelSmall,
                        color = lexiaColors.textSubtle
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthFeatureRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    val lexiaColors = LocalLexiaColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (lexiaColors.isDark) Navy800 else Navy900.copy(alpha = 0.08f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (lexiaColors.isDark) GoldLight else Navy800,
                modifier = Modifier
                    .padding(8.dp)
                    .size(20.dp)
            )
        }
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = lexiaColors.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = lexiaColors.textMuted
            )
        }
    }
}
