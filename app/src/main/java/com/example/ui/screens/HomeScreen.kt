package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameCatalog
import com.example.data.LanguageMode
import com.example.data.PlayerProgressSnapshot
import com.example.ui.components.AudioToggleButtons
import com.example.ui.components.CurrencyPill
import com.example.ui.components.StorybookBackdrop
import com.example.ui.theme.AmberDeep
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.OliveMeadow
import com.example.ui.theme.OliveMeadowLight
import com.example.ui.theme.PlumSoft
import com.example.ui.theme.RoyalSapphire
import com.example.ui.theme.RoyalSapphireDark
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.StarGold
import com.example.ui.theme.SunlightGold
import com.example.ui.theme.SunlightGoldLight
import com.example.ui.theme.SunlightGoldPale
import com.example.ui.theme.WarmCoral
import com.example.ui.theme.WarmWhite

@Composable
fun HomeScreen(
    progress: PlayerProgressSnapshot,
    onOpenQuiz: () -> Unit,
    onOpenPuzzles: () -> Unit,
    onOpenRewards: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit,
    onCycleLanguage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StorybookBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Top Header Bar: Coin/Star Pill + Language + Music/SFX toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    CurrencyPill(
                        coins = progress.coins,
                        stars = progress.stars,
                        onClick = onOpenRewards,
                        modifier = Modifier.testTag("home_currency_pill"),
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            onClick = onCycleLanguage,
                            shape = RoundedCornerShape(50),
                            color = WarmWhite,
                            border = BorderStroke(1.5.dp, SunlightGold.copy(alpha = 0.6f)),
                            modifier = Modifier.testTag("language_toggle_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = "Language mode",
                                    tint = AmberDeep,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = progress.languageMode.shortLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkPrimary,
                                )
                            }
                        }
                        AudioToggleButtons(
                            musicEnabled = progress.musicEnabled,
                            sfxEnabled = progress.sfxEnabled,
                            onToggleMusic = onToggleMusic,
                            onToggleSfx = onToggleSfx,
                        )
                    }
                }

                // Hero Welcome Banner with Storybook Illustration Montage
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = RoyalSapphire,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_puzzle_jesus_children),
                            contentDescription = "Jesus blessing happy children in a sunlit meadow",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            RoyalSapphireDark.copy(alpha = 0.15f),
                                            RoyalSapphireDark.copy(alpha = 0.72f),
                                            RoyalSapphireDark.copy(alpha = 0.90f),
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(20.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SunlightGold,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = InkPrimary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.app_subtitle),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = InkPrimary,
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.displayMedium,
                                color = WarmWhite,
                            )
                            Text(
                                text = when (progress.languageMode) {
                                    LanguageMode.ENGLISH -> "Play, learn Scripture & solve colorful Bible stories"
                                    LanguageMode.ROMAN_URDU -> "Khelein, Kalam seekhein aur khoobsurat puzzles banayein"
                                    LanguageMode.BILINGUAL -> "Khelein aur seekhein • Bible stories for the whole family"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmWhite.copy(alpha = 0.92f),
                            )
                        }
                    }
                }

                // Primary Mode Card 1: Bible Quiz
                ModeActionCard(
                    title = stringResource(R.string.mode_quiz_title),
                    subtitle = stringResource(R.string.mode_quiz_subtitle),
                    description = when (progress.languageMode) {
                        LanguageMode.ENGLISH -> "Old & New Testament trivia • Timer, 50/50 & verse tips"
                        LanguageMode.ROMAN_URDU -> "Purana aur Naya Ahd-nama sawalat • Ayat aur lifelines ke sath"
                        LanguageMode.BILINGUAL -> stringResource(R.string.mode_quiz_desc)
                    },
                    badgeText = "Youth & Adults • 30 Qs",
                    gradientColors = listOf(RoyalSapphire, Color(0xFF2B6CB0)),
                    accentColor = SunlightGold,
                    icon = Icons.Rounded.MenuBook,
                    thumbnailRes = R.drawable.img_puzzle_david_goliath,
                    testTag = "home_quiz_button",
                    onClick = onOpenQuiz,
                )

                // Primary Mode Card 2: Kids Jesus Puzzles
                ModeActionCard(
                    title = stringResource(R.string.mode_puzzle_title),
                    subtitle = stringResource(R.string.mode_puzzle_subtitle),
                    description = when (progress.languageMode) {
                        LanguageMode.ENGLISH -> "5 storybook pictures • 2×2, 3×3 & 4×4 jigsaw grids"
                        LanguageMode.ROMAN_URDU -> "5 pyari tasweerein • Asaan 2×2, 3×3 aur 4×4 puzzles"
                        LanguageMode.BILINGUAL -> stringResource(R.string.mode_puzzle_desc)
                    },
                    badgeText = "Ages 4–10 • ${progress.unlockedPuzzleIds.size}/${GameCatalog.puzzleThemes.size} Unlocked",
                    gradientColors = listOf(OliveMeadow, Color(0xFF3E9C72)),
                    accentColor = SunlightGoldLight,
                    icon = Icons.Rounded.Extension,
                    thumbnailRes = R.drawable.img_puzzle_noahs_ark,
                    testTag = "home_puzzles_button",
                    onClick = onOpenPuzzles,
                )

                // Secondary Row: Rewards & Progress Trophy Card
                Surface(
                    onClick = onOpenRewards,
                    shape = RoundedCornerShape(24.dp),
                    color = WarmWhite,
                    border = BorderStroke(1.5.dp, SoftBorder),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_rewards_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.linearGradient(listOf(SunlightGold, WarmCoral))
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = WarmWhite,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.rewards_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = InkPrimary,
                            )
                            Text(
                                text = "${progress.earnedBadgeIds.size}/${GameCatalog.badges.size} Badges • ${progress.puzzlesCompletedCount} Puzzles Done",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = SunlightGoldPale,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = AmberDeep,
                                modifier = Modifier.padding(10.dp).size(20.dp),
                            )
                        }
                    }
                }

                // Daily Verse Inspiration Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SunlightGoldPale,
                    border = BorderStroke(1.5.dp, SunlightGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = StarGold,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.home_daily_verse_label),
                                style = MaterialTheme.typography.labelLarge,
                                color = AmberDeep,
                            )
                        }
                        if (progress.languageMode != LanguageMode.ROMAN_URDU) {
                            Text(
                                text = stringResource(R.string.home_daily_verse_en),
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary,
                            )
                        }
                        if (progress.languageMode != LanguageMode.ENGLISH) {
                            Text(
                                text = stringResource(R.string.home_daily_verse_ur),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = stringResource(R.string.home_daily_verse_ref),
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalSapphire,
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun ModeActionCard(
    title: String,
    subtitle: String,
    description: String,
    badgeText: String,
    gradientColors: List<Color>,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    thumbnailRes: Int,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(26.dp),
        color = Color.Transparent,
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(gradientColors))
                .padding(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accentColor,
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = InkPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = WarmWhite,
                            modifier = Modifier.size(26.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = WarmWhite,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmWhite.copy(alpha = 0.9f),
                        maxLines = 2,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Box(
                    contentAlignment = Alignment.BottomEnd,
                ) {
                    Image(
                        painter = painterResource(id = thumbnailRes),
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(92.dp)
                            .clip(RoundedCornerShape(20.dp)),
                    )
                    Surface(
                        shape = CircleShape,
                        color = accentColor,
                        shadowElevation = 2.dp,
                        modifier = Modifier.padding(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = InkPrimary,
                            modifier = Modifier.padding(6.dp).size(16.dp),
                        )
                    }
                }
            }
        }
    }
}
