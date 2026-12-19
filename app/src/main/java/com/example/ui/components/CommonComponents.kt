package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AmberDeep
import com.example.ui.theme.CreamParchment
import com.example.ui.theme.OliveMeadow
import com.example.ui.theme.PlumSoft
import com.example.ui.theme.RoyalSapphire
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.StarGold
import com.example.ui.theme.SunlightGold
import com.example.ui.theme.SunlightGoldLight
import com.example.ui.theme.SunlightGoldPale
import com.example.ui.theme.WarmCoral
import com.example.ui.theme.WarmWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun StorybookBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit = {},
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(SkyBlueLight, CreamParchment, SunlightGoldPale.copy(alpha = 0.7f))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Soft sunlit golden halo behind top center
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SunlightGoldLight.copy(alpha = 0.35f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.5f, h * 0.08f),
                    radius = w * 0.65f,
                ),
                center = Offset(w * 0.5f, h * 0.08f),
                radius = w * 0.65f,
            )
            // Delicate decorative four-point stars scattered softly
            val stars = listOf(
                Triple(0.12f, 0.14f, 12f),
                Triple(0.86f, 0.11f, 15f),
                Triple(0.92f, 0.34f, 9f),
                Triple(0.08f, 0.42f, 11f),
                Triple(0.20f, 0.85f, 13f),
                Triple(0.84f, 0.78f, 10f),
            )
            for ((rx, ry, r) in stars) {
                val cx = w * rx
                val cy = h * ry
                val path = Path().apply {
                    moveTo(cx, cy - r)
                    quadraticTo(cx, cy, cx + r, cy)
                    quadraticTo(cx, cy, cx, cy + r)
                    quadraticTo(cx, cy, cx - r, cy)
                    quadraticTo(cx, cy, cx, cy - r)
                    close()
                }
                drawPath(path, color = SunlightGold.copy(alpha = 0.25f))
            }
        }
        content()
    }
}

@Composable
fun CurrencyPill(
    coins: Int,
    stars: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val coinCd = stringResource(R.string.cd_coins)
    val starCd = stringResource(R.string.cd_stars)
    Surface(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .semantics { contentDescription = "$coins $coinCd, $stars $starCd" },
        shape = RoundedCornerShape(50),
        color = WarmWhite,
        border = BorderStroke(1.5.dp, SoftBorder),
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.MonetizationOn,
                    contentDescription = null,
                    tint = AmberDeep,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = coins.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(14.dp)
                    .background(SoftBorder)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = StarGold,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = stars.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
fun AudioToggleButtons(
    musicEnabled: Boolean,
    sfxEnabled: Boolean,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = if (musicEnabled) WarmWhite else WarmWhite.copy(alpha = 0.6f),
            border = BorderStroke(1.5.dp, if (musicEnabled) RoyalSapphire.copy(alpha = 0.3f) else SoftBorder),
        ) {
            IconButton(
                onClick = onToggleMusic,
                modifier = Modifier.testTag("toggle_music_button"),
            ) {
                Icon(
                    imageVector = if (musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                    contentDescription = stringResource(R.string.cd_toggle_music),
                    tint = if (musicEnabled) RoyalSapphire else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Surface(
            shape = CircleShape,
            color = if (sfxEnabled) WarmWhite else WarmWhite.copy(alpha = 0.6f),
            border = BorderStroke(1.5.dp, if (sfxEnabled) OliveMeadow.copy(alpha = 0.35f) else SoftBorder),
        ) {
            IconButton(
                onClick = onToggleSfx,
                modifier = Modifier.testTag("toggle_sfx_button"),
            ) {
                Icon(
                    imageVector = if (sfxEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    contentDescription = stringResource(R.string.cd_toggle_sfx),
                    tint = if (sfxEnabled) OliveMeadow else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
fun ScreenTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = WarmWhite,
            border = BorderStroke(1.5.dp, SoftBorder),
            shadowElevation = 2.dp,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = RoyalSapphire,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        trailing()
    }
}

@Composable
fun ConfettiBurstOverlay(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "confetti")
    val progress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "confetti_progress",
    )

    val particles = androidx.compose.runtime.remember {
        val rng = Random(77)
        val palette = listOf(SunlightGold, WarmCoral, OliveMeadow, RoyalSapphire, PlumSoft, StarGold)
        List(42) {
            ConfettiParticle(
                xRatio = rng.nextFloat(),
                speed = 0.7f + rng.nextFloat() * 0.8f,
                phase = rng.nextFloat(),
                sizeDp = 7f + rng.nextFloat() * 7f,
                color = palette[it % palette.size],
                wobbleFreq = 2f + rng.nextFloat() * 3f,
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        for (p in particles) {
            val t = (progress * p.speed + p.phase) % 1f
            val x = size.width * p.xRatio + sin(t * 2f * PI.toFloat() * p.wobbleFreq) * 26f
            val y = -30f + t * (size.height + 60f)
            val radius = p.sizeDp * (0.6f + 0.4f * cos(t * 10f))
            drawCircle(
                color = p.color.copy(alpha = (1f - t * 0.55f).coerceIn(0f, 1f)),
                radius = radius.coerceAtLeast(3f),
                center = Offset(x, y),
            )
        }
    }
}

private data class ConfettiParticle(
    val xRatio: Float,
    val speed: Float,
    val phase: Float,
    val sizeDp: Float,
    val color: Color,
    val wobbleFreq: Float,
)

fun badgeIconFor(key: String): ImageVector = when (key) {
    "wb_sunny" -> Icons.Rounded.WbSunny
    "menu_book" -> Icons.Rounded.MenuBook
    "auto_awesome" -> Icons.Rounded.AutoAwesome
    "military_tech" -> Icons.Rounded.MilitaryTech
    "extension" -> Icons.Rounded.Extension
    "workspace_premium" -> Icons.Rounded.MilitaryTech
    "palette" -> Icons.Rounded.Palette
    "emoji_events" -> Icons.Rounded.EmojiEvents
    else -> Icons.Rounded.Star
}

@Composable
fun StarRow(
    earned: Int,
    max: Int = 3,
    sizeDp: Int = 20,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(max) { index ->
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = if (index < earned) StarGold else SoftBorder,
                modifier = Modifier.size(sizeDp.dp),
            )
        }
    }
}

@Composable
fun BilingualText(
    en: String,
    ur: String,
    mode: com.example.data.LanguageMode,
    primaryStyle: androidx.compose.ui.text.TextStyle,
    secondaryStyle: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.bodyMedium,
    primaryColor: Color = MaterialTheme.colorScheme.onSurface,
    secondaryColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    textAlign: androidx.compose.ui.text.style.TextAlign = androidx.compose.ui.text.style.TextAlign.Start,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        when (mode) {
            com.example.data.LanguageMode.ENGLISH -> {
                Text(text = en, style = primaryStyle, color = primaryColor, textAlign = textAlign, modifier = Modifier.fillMaxWidth())
            }
            com.example.data.LanguageMode.ROMAN_URDU -> {
                Text(text = ur, style = primaryStyle, color = primaryColor, textAlign = textAlign, modifier = Modifier.fillMaxWidth())
            }
            com.example.data.LanguageMode.BILINGUAL -> {
                Text(text = en, style = primaryStyle, color = primaryColor, textAlign = textAlign, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(4.dp))
                Text(
                    text = ur,
                    style = secondaryStyle.copy(fontWeight = FontWeight.Medium),
                    color = secondaryColor,
                    textAlign = textAlign,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
