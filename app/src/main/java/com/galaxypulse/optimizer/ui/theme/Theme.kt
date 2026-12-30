package com.galaxypulse.optimizer.ui.theme

import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.galaxypulse.optimizer.data.model.AccentPreset
import com.galaxypulse.optimizer.data.model.ThemeMode
import com.galaxypulse.optimizer.data.model.ThemeStyle
import kotlin.math.roundToInt

object PulseColors {
    val Sapphire = Color(0xFF3B82F6)
    val CyanGlow = Color(0xFF22D3EE)
    val Emerald = Color(0xFF10B981)
    val Amber = Color(0xFFF59E0B)
    val Coral = Color(0xFFEF4444)
    val Violet = Color(0xFF8B5CF6)

    val DarkBg = Color(0xFF0A0F1D)
    val DarkSurface = Color(0xFF121A2E)
    val DarkSurfaceHigh = Color(0xFF1A2540)
    val DarkBorder = Color(0xFF253252)

    val LightBg = Color(0xFFF3F6FB)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceHigh = Color(0xFFE9EEF7)
}

data class PulseSurfaceStyle(
    val isGlass: Boolean = false,
    val cardColor: Color = PulseColors.DarkSurface,
    val cardBorder: Color = PulseColors.DarkBorder.copy(alpha = 0.5f),
    val navBarColor: Color = PulseColors.DarkSurface,
    val isDark: Boolean = true,
    val glassOpacity: Float = 0.42f
)

val LocalPulseSurface = compositionLocalOf { PulseSurfaceStyle() }

@Composable
fun pulseCardColors(): CardColors {
    val style = LocalPulseSurface.current
    return CardDefaults.cardColors(
        containerColor = if (style.isGlass) style.cardColor else MaterialTheme.colorScheme.surface
    )
}

@Composable
fun pulseCardBorder(
    highlighted: Boolean = false,
    highlightColor: Color = MaterialTheme.colorScheme.primary
): BorderStroke {
    val style = LocalPulseSurface.current
    return if (highlighted) {
        BorderStroke(1.1.dp, highlightColor.copy(alpha = if (style.isGlass) 0.78f else 0.55f))
    } else if (style.isGlass) {
        BorderStroke(1.dp, style.cardBorder)
    } else {
        BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    }
}

@Composable
fun GalaxyPulseTheme(
    mode: ThemeMode = ThemeMode.DARK,
    style: ThemeStyle = ThemeStyle.MATERIAL_3,
    accent: AccentPreset = AccentPreset.SAPPHIRE,
    glassOpacity: Float = 0.42f,
    glassWallpaperUri: String? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val isDark = when (mode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val accentColor = Color(accent.colorHex)

    val colorScheme = when {
        style == ThemeStyle.MATERIAL_YOU && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        style == ThemeStyle.AMOLED_PURE && isDark -> darkColorScheme(
            primary = accentColor,
            onPrimary = Color.White,
            primaryContainer = accentColor.copy(alpha = 0.22f),
            onPrimaryContainer = Color.White,
            secondary = PulseColors.CyanGlow,
            onSecondary = Color(0xFF00232C),
            background = Color.Black,
            onBackground = Color(0xFFF8FAFC),
            surface = Color(0xFF0B0E14),
            onSurface = Color(0xFFF8FAFC),
            surfaceVariant = Color(0xFF151922),
            onSurfaceVariant = Color(0xFF94A3B8),
            outline = Color(0xFF262D3B),
            error = PulseColors.Coral
        )
        style == ThemeStyle.ONE_UI_OCEAN -> if (isDark) {
            darkColorScheme(
                primary = Color(0xFF38BDF8),
                onPrimary = Color(0xFF001F2E),
                primaryContainer = Color(0xFF0C4A6E),
                onPrimaryContainer = Color(0xFFE0F2FE),
                secondary = accentColor,
                onSecondary = Color.White,
                background = Color(0xFF061121),
                onBackground = Color(0xFFF0F9FF),
                surface = Color(0xFF0D2038),
                onSurface = Color(0xFFF0F9FF),
                surfaceVariant = Color(0xFF142E4D),
                onSurfaceVariant = Color(0xFF93C5FD),
                outline = Color(0xFF1E446E),
                error = PulseColors.Coral
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF0284C7),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFE0F2FE),
                onPrimaryContainer = Color(0xFF0C4A6E),
                secondary = accentColor,
                onSecondary = Color.White,
                background = Color(0xFFECF6FC),
                onBackground = Color(0xFF082F49),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF082F49),
                surfaceVariant = Color(0xFFD9EEF9),
                onSurfaceVariant = Color(0xFF356384),
                outline = Color(0xFFBAE6FD),
                error = Color(0xFFDC2626)
            )
        }
        style == ThemeStyle.CYBER_PULSE -> if (isDark) {
            darkColorScheme(
                primary = Color(0xFFA855F7),
                onPrimary = Color.White,
                primaryContainer = Color(0xFF3B0764),
                onPrimaryContainer = Color(0xFFF3E8FF),
                secondary = Color(0xFF22D3EE),
                onSecondary = Color(0xFF00232C),
                background = Color(0xFF0B0617),
                onBackground = Color(0xFFFAF5FF),
                surface = Color(0xFF160D2B),
                onSurface = Color(0xFFFAF5FF),
                surfaceVariant = Color(0xFF231542),
                onSurfaceVariant = Color(0xFFC4B5FD),
                outline = Color(0xFF3E2670),
                error = Color(0xFFFB7185)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF7E22CE),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFF3E8FF),
                onPrimaryContainer = Color(0xFF3B0764),
                secondary = Color(0xFF0891B2),
                onSecondary = Color.White,
                background = Color(0xFFF6F2FD),
                onBackground = Color(0xFF1E1038),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF1E1038),
                surfaceVariant = Color(0xFFECE4FA),
                onSurfaceVariant = Color(0xFF5B4A82),
                outline = Color(0xFFD8B4FE),
                error = Color(0xFFE11D48)
            )
        }
        style == ThemeStyle.FROSTED_GLASS -> if (isDark) {
            darkColorScheme(
                primary = accentColor,
                onPrimary = Color.White,
                primaryContainer = accentColor.copy(alpha = 0.32f),
                onPrimaryContainer = Color.White,
                secondary = PulseColors.CyanGlow,
                onSecondary = Color(0xFF00232C),
                background = Color.Transparent,
                onBackground = Color(0xFFF8FAFC),
                surface = Color(0xFF16223A).copy(alpha = glassOpacity.coerceIn(0.22f, 0.85f)),
                onSurface = Color(0xFFF8FAFC),
                surfaceVariant = Color(0xFF223354).copy(alpha = (glassOpacity + 0.08f).coerceIn(0.28f, 0.90f)),
                onSurfaceVariant = Color(0xFFCBD5E1),
                outline = Color.White.copy(alpha = 0.24f),
                error = PulseColors.Coral
            )
        } else {
            lightColorScheme(
                primary = accentColor,
                onPrimary = Color.White,
                primaryContainer = accentColor.copy(alpha = 0.18f),
                onPrimaryContainer = Color(0xFF0F172A),
                secondary = Color(0xFF0891B2),
                onSecondary = Color.White,
                background = Color.Transparent,
                onBackground = Color(0xFF0F172A),
                surface = Color.White.copy(alpha = (glassOpacity + 0.28f).coerceIn(0.45f, 0.92f)),
                onSurface = Color(0xFF0F172A),
                surfaceVariant = Color(0xFFE2ECFF).copy(alpha = (glassOpacity + 0.22f).coerceIn(0.40f, 0.88f)),
                onSurfaceVariant = Color(0xFF334155),
                outline = Color.White.copy(alpha = 0.72f),
                error = Color(0xFFDC2626)
            )
        }
        else -> if (isDark) {
            darkColorScheme(
                primary = accentColor,
                onPrimary = Color.White,
                primaryContainer = accentColor.copy(alpha = 0.25f),
                onPrimaryContainer = Color(0xFFDBEAFE),
                secondary = PulseColors.CyanGlow,
                onSecondary = Color(0xFF00232C),
                secondaryContainer = Color(0xFF0E3A4A),
                onSecondaryContainer = Color(0xFFCFFAFE),
                tertiary = PulseColors.Violet,
                background = PulseColors.DarkBg,
                onBackground = Color(0xFFF1F5F9),
                surface = PulseColors.DarkSurface,
                onSurface = Color(0xFFF1F5F9),
                surfaceVariant = PulseColors.DarkSurfaceHigh,
                onSurfaceVariant = Color(0xFF94A3B8),
                outline = PulseColors.DarkBorder,
                error = PulseColors.Coral
            )
        } else {
            lightColorScheme(
                primary = accentColor,
                onPrimary = Color.White,
                primaryContainer = accentColor.copy(alpha = 0.16f),
                onPrimaryContainer = Color(0xFF0F295C),
                secondary = Color(0xFF0891B2),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFCFFAFE),
                onSecondaryContainer = Color(0xFF083344),
                tertiary = PulseColors.Violet,
                background = PulseColors.LightBg,
                onBackground = Color(0xFF0F172A),
                surface = PulseColors.LightSurface,
                onSurface = Color(0xFF0F172A),
                surfaceVariant = PulseColors.LightSurfaceHigh,
                onSurfaceVariant = Color(0xFF475569),
                outline = Color(0xFFCBD5E1),
                error = Color(0xFFDC2626)
            )
        }
    }

    val isGlass = style == ThemeStyle.FROSTED_GLASS
    val surfaceStyle = PulseSurfaceStyle(
        isGlass = isGlass,
        cardColor = colorScheme.surface,
        cardBorder = if (isGlass) {
            if (isDark) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.80f)
        } else {
            colorScheme.outline.copy(alpha = 0.45f)
        },
        navBarColor = if (isGlass) {
            if (isDark) Color(0xFF0D1529).copy(alpha = 0.68f) else Color.White.copy(alpha = 0.78f)
        } else {
            colorScheme.surface
        },
        isDark = isDark,
        glassOpacity = glassOpacity
    )

    CompositionLocalProvider(LocalPulseSurface provides surfaceStyle) {
        MaterialTheme(colorScheme = colorScheme) {
            if (isGlass) {
                Box(modifier = Modifier.fillMaxSize()) {
                    FrostedGlassBackdrop(
                        isDark = isDark,
                        accent = accentColor,
                        wallpaperUri = glassWallpaperUri
                    )
                    content()
                }
            } else {
                content()
            }
        }
    }
}

@Composable
private fun FrostedGlassBackdrop(
    isDark: Boolean,
    accent: Color,
    wallpaperUri: String?
) {
    val context = LocalContext.current
    val customBitmap = remember(wallpaperUri) {
        if (wallpaperUri.isNullOrBlank()) null
        else runCatching {
            val uri = Uri.parse(wallpaperUri)
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                BitmapFactory.decodeStream(stream, null, opts)?.asImageBitmap()
            }
        }.getOrNull()
    }

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(if (customBitmap != null) 28.dp else 92.dp)
    } else {
        Modifier
    }

    val bgBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(Color(0xFF040919), Color(0xFF0C1E3C), Color(0xFF1A1038))
        )
    } else {
        Brush.linearGradient(
            colors = listOf(Color(0xFFDDEBFF), Color(0xFFDDF7FA), Color(0xFFECE7FE))
        )
    }

    // Subtle slow drift animation for glowing orbs
    val infinite = rememberInfiniteTransition(label = "glass_orbs")
    val driftX by infinite.animateFloat(
        initialValue = -24f,
        targetValue = 36f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "driftX"
    )
    val driftY by infinite.animateFloat(
        initialValue = -20f,
        targetValue = 32f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "driftY"
    )

    Box(modifier = Modifier.fillMaxSize().background(bgBrush)) {
        if (customBitmap != null) {
            Image(
                bitmap = customBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().then(blurModifier)
            )
            // Scrim for text readability over custom photo
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (isDark) Color.Black.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.30f))
            )
        } else {
            Box(modifier = Modifier.fillMaxSize().then(blurModifier)) {
                Box(
                    modifier = Modifier
                        .size(290.dp)
                        .align(Alignment.TopStart)
                        .offset { IntOffset((-70 + driftX).roundToInt(), (-40 + driftY).roundToInt()) }
                        .clip(CircleShape)
                        .background(accent.copy(alpha = if (isDark) 0.56f else 0.46f))
                )
                Box(
                    modifier = Modifier
                        .size(260.dp)
                        .align(Alignment.CenterEnd)
                        .offset { IntOffset((70 - driftX).roundToInt(), (-60 + driftY * 0.7f).roundToInt()) }
                        .clip(CircleShape)
                        .background(PulseColors.CyanGlow.copy(alpha = if (isDark) 0.38f else 0.40f))
                )
                Box(
                    modifier = Modifier
                        .size(310.dp)
                        .align(Alignment.BottomStart)
                        .offset { IntOffset((-55 + driftY * 0.8f).roundToInt(), (85 - driftX * 0.6f).roundToInt()) }
                        .clip(CircleShape)
                        .background(PulseColors.Violet.copy(alpha = if (isDark) 0.50f else 0.38f))
                )
            }
        }
    }
}
