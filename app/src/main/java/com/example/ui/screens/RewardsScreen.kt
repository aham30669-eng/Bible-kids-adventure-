package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.data.PlayerProgressSnapshot
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StorybookBackdrop
import com.example.ui.components.badgeIconFor
import com.example.ui.theme.AmberDeep
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.OliveMeadow
import com.example.ui.theme.RoyalSapphire
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SoftSand
import com.example.ui.theme.StarGold
import com.example.ui.theme.SunlightGold
import com.example.ui.theme.SunlightGoldPale
import com.example.ui.theme.WarmCoral
import com.example.ui.theme.WarmWhite

@Composable
fun RewardsScreen(
    progress: PlayerProgressSnapshot,
    onOpenPuzzles: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StorybookBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ScreenTopBar(
                title = "Rewards & Badges",
                subtitle = "Inaamat aur Tamghay",
                onBack = onBack,
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Hero Balance Banner
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = RoyalSapphire,
                    shadowElevation = 5.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(listOf(RoyalSapphire, Color(0xFF2B6CB0)))
                            )
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = null,
                                tint = SunlightGold,
                                modifier = Modifier.size(34.dp),
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${progress.coins}",
                                style = MaterialTheme.typography.displayMedium,
                                color = WarmWhite,
                            )
                            Text(
                                text = "Coins • Sikkay",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmWhite.copy(alpha = 0.85f),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(64.dp)
                                .background(WarmWhite.copy(alpha = 0.25f))
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = StarGold,
                                modifier = Modifier.size(34.dp),
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${progress.stars}",
                                style = MaterialTheme.typography.displayMedium,
                                color = WarmWhite,
                            )
                            Text(
                                text = "Stars • Sitaray",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmWhite.copy(alpha = 0.85f),
                            )
                        }
                    }
                }

                // Player Journey Stats Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ProgressStatCard(
                        icon = Icons.Rounded.MenuBook,
                        label = "Quizzes",
                        value = "${progress.totalQuizzesPlayed}",
                        color = RoyalSapphire,
                        modifier = Modifier.weight(1f),
                    )
                    ProgressStatCard(
                        icon = Icons.Rounded.CheckCircle,
                        label = "Best Score",
                        value = "${progress.bestQuizScore}",
                        color = AmberDeep,
                        modifier = Modifier.weight(1f),
                    )
                    ProgressStatCard(
                        icon = Icons.Rounded.Extension,
                        label = "Puzzles",
                        value = "${progress.puzzlesCompletedCount}",
                        color = OliveMeadow,
                        modifier = Modifier.weight(1f),
                    )
                }

                // Unlock Puzzle Callout
                val lockedCount = GameCatalog.puzzleThemes.count {
                    !it.unlockedByDefault && it.id !in progress.unlockedPuzzleIds
                }
                if (lockedCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = SunlightGoldPale,
                        border = BorderStroke(1.5.dp, SunlightGold),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "$lockedCount New Bible Pictures Waiting!",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = InkPrimary,
                                )
                                Text(
                                    text = "Use your earned coins to unlock David & Goliath, Jesus & Children, or Good Shepherd.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Button(
                                onClick = onOpenPuzzles,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = OliveMeadow,
                                    contentColor = WarmWhite,
                                ),
                                modifier = Modifier.testTag("rewards_open_puzzles_button"),
                            ) {
                                Text("Unlock")
                            }
                        }
                    }
                }

                // Badges Collection
                Text(
                    text = "Quiz & Puzzle Badges (${progress.earnedBadgeIds.size}/${GameCatalog.badges.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GameCatalog.badges.forEach { badge ->
                        val earned = badge.id in progress.earnedBadgeIds
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (earned) WarmWhite else SoftSand.copy(alpha = 0.7f),
                            border = BorderStroke(
                                1.5.dp,
                                if (earned) SunlightGold else SoftBorder
                            ),
                            shadowElevation = if (earned) 3.dp else 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(if (earned) 1f else 0.78f),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (earned) {
                                                Brush.linearGradient(listOf(SunlightGold, WarmCoral))
                                            } else {
                                                Brush.linearGradient(listOf(SoftBorder, SoftBorder))
                                            }
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (earned) badgeIconFor(badge.iconKey) else Icons.Rounded.Lock,
                                        contentDescription = if (earned) badge.titleEn else "Locked badge",
                                        tint = if (earned) WarmWhite else InkSecondary,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${badge.titleEn} • ${badge.titleUr}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkPrimary,
                                    )
                                    Text(
                                        text = badge.descriptionEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary,
                                    )
                                }
                                if (earned) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Earned",
                                        tint = CorrectGreen,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun ProgressStatCard(
    icon: ImageVector,
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = WarmWhite,
        border = BorderStroke(1.5.dp, SoftBorder),
        shadowElevation = 2.dp,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(4.dp))
            Text(text = value, style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
        }
    }
}
