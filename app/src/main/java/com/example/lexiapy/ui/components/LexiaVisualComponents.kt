package com.example.lexiapy.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lexiapy.R
import com.example.lexiapy.ui.theme.DarkCreamText
import com.example.lexiapy.ui.theme.DarkGoldBorder
import com.example.lexiapy.ui.theme.GoldInk
import com.example.lexiapy.ui.theme.GoldLight
import com.example.lexiapy.ui.theme.GoldPrimary
import com.example.lexiapy.ui.theme.LocalLexiaColors
import com.example.lexiapy.ui.theme.Navy700
import com.example.lexiapy.ui.theme.Navy800
import com.example.lexiapy.ui.theme.Navy900
import com.example.lexiapy.ui.theme.Navy950

enum class LexiaPhotoSlot(
    @DrawableRes val dayRes: Int,
    @DrawableRes val nightRes: Int
) {
    HERO_SEDE(R.drawable.photo_day_csj, R.drawable.photo_night_sede),
    DESPACHO(R.drawable.photo_day_despacho, R.drawable.photo_night_despacho),
    SALA_JUNTAS(R.drawable.photo_day_juntas, R.drawable.photo_night_juntas),
    JURISPRUDENCIA(R.drawable.photo_day_palacio, R.drawable.photo_night_justicia),
    VIGILANCIA_CSJ(R.drawable.photo_day_csj, R.drawable.photo_night_csj),
    SEDE_RECEPCION(R.drawable.photo_day_biblioteca, R.drawable.photo_night_recepcion),
    EMPRESAS_DISTRITO(R.drawable.photo_day_palacio, R.drawable.photo_night_distrito),
    BIBLIOTECA(R.drawable.photo_day_biblioteca, R.drawable.photo_night_despacho)
}

@Composable
fun ThemedPhotoBackground(
    slot: LexiaPhotoSlot,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.Center
) {
    val isDark = LocalLexiaColors.current.isDark
    val targetRes = if (isDark) slot.nightRes else slot.dayRes

    Crossfade(
        targetState = targetRes,
        animationSpec = tween(durationMillis = 380),
        modifier = modifier,
        label = "themed_photo_${slot.name}"
    ) { resId ->
        Image(
            painter = painterResource(id = resId),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            alignment = alignment,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun LexiaBrandEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, DarkGoldBorder),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Navy700, Navy900)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(size * 0.62f)) {
                val w = this.size.width
                val h = this.size.height
                val stroke = Stroke(width = w * 0.08f, cap = StrokeCap.Round, join = StrokeJoin.Round)

                // Center pillar
                drawLine(GoldLight, Offset(w * 0.5f, h * 0.16f), Offset(w * 0.5f, h * 0.84f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
                // Base
                drawLine(GoldLight, Offset(w * 0.24f, h * 0.84f), Offset(w * 0.76f, h * 0.84f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
                // Crossbar
                val beam = Path().apply {
                    moveTo(w * 0.2f, h * 0.32f)
                    lineTo(w * 0.5f, h * 0.23f)
                    lineTo(w * 0.8f, h * 0.32f)
                }
                drawPath(beam, GoldLight, style = stroke)
                // Left pan
                val leftPan = Path().apply {
                    moveTo(w * 0.2f, h * 0.32f)
                    lineTo(w * 0.08f, h * 0.62f)
                    lineTo(w * 0.32f, h * 0.62f)
                    close()
                }
                drawPath(leftPan, GoldLight, style = stroke)
                // Right pan
                val rightPan = Path().apply {
                    moveTo(w * 0.8f, h * 0.32f)
                    lineTo(w * 0.68f, h * 0.62f)
                    lineTo(w * 0.92f, h * 0.62f)
                    close()
                }
                drawPath(rightPan, GoldLight, style = stroke)
            }
        }
    }
}

@Composable
fun LexiaGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(11.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = GoldInk
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(GoldLight, GoldPrimary)
                    ),
                    shape = RoundedCornerShape(11.dp)
                )
                .padding(horizontal = 18.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    icon()
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = GoldInk
                )
            }
        }
    }
}

@Composable
fun LexiaGhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(11.dp),
        border = BorderStroke(1.dp, Color(0x59F0E6D2)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color(0x1FFFFFFF),
            contentColor = Color(0xFFF0E6D2)
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (icon != null) {
            icon()
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFF0E6D2)
        )
    }
}

@Composable
fun LexiaHeroBanner(
    slot: LexiaPhotoSlot,
    eyebrow: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {}
) {
    val lexiaColors = LocalLexiaColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (lexiaColors.isDark) DarkGoldBorder else Color(0x331B2434)),
        shadowElevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 224.dp)
        ) {
            ThemedPhotoBackground(
                slot = slot,
                contentDescription = title,
                modifier = Modifier.matchParentSize()
            )
            // Top subtle depth scrim + horizontal dark editorial scrim (matches HTML .hero-banner)
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0x61081221), Color.Transparent)
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0xE8081221),
                                0.55f to Color(0xB80C1B31),
                                1.0f to Color(0x4D0C1B31)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 22.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 2.sp,
                    color = GoldLight
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color(0xFFF6EFDD)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD4CCBA)
                )
                Spacer(modifier = Modifier.height(6.dp))
                actions()
            }
        }
    }
}

@Composable
fun LexiaSectionBanner(
    slot: LexiaPhotoSlot,
    eyebrow: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val lexiaColors = LocalLexiaColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, lexiaColors.cardBorder),
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 148.dp)
        ) {
            ThemedPhotoBackground(
                slot = slot,
                contentDescription = title,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0xEE081221),
                                0.62f to Color(0xBD0C1B31),
                                1.0f to Color(0x660C1B31)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 2.sp,
                    color = GoldLight
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFFF6EFDD)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD4CCBA)
                )
            }
        }
    }
}

@Composable
fun LexiaPhotoShowcaseCard(
    slot: LexiaPhotoSlot,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    height: Dp = 195.dp,
    onClick: (() -> Unit)? = null
) {
    val lexiaColors = LocalLexiaColors.current
    val shape = RoundedCornerShape(15.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        border = BorderStroke(1.dp, lexiaColors.cardBorder),
        shadowElevation = 3.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ThemedPhotoBackground(
                slot = slot,
                contentDescription = title,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Transparent,
                                0.35f to Color(0x26081221),
                                1.0f to Color(0xE0081221)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                if (!eyebrow.isNullOrBlank()) {
                    Text(
                        text = eyebrow.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.8.sp,
                        color = GoldLight
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = DarkCreamText
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xD4F4EDDC)
                )
            }
        }
    }
}

@Composable
fun LexiaCorporateCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val lexiaColors = LocalLexiaColors.current
    val shape = RoundedCornerShape(15.dp)
    val bgColor = when {
        highlighted && lexiaColors.isDark -> Navy800
        highlighted && !lexiaColors.isDark -> Navy900
        else -> lexiaColors.paperCard
    }
    val borderColor = if (highlighted) GoldPrimary.copy(alpha = 0.65f) else lexiaColors.cardBorder

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (lexiaColors.isDark) 2.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}

@Composable
fun LexiaEyebrow(
    text: String,
    modifier: Modifier = Modifier
) {
    val lexiaColors = LocalLexiaColors.current
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        letterSpacing = 2.sp,
        color = if (lexiaColors.isDark) GoldLight else lexiaColors.goldDeep,
        modifier = modifier
    )
}
