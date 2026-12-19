package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.data.PlayerProgressSnapshot
import com.example.data.PuzzleGridSize
import com.example.data.PuzzleTheme
import com.example.ui.components.CurrencyPill
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StarRow
import com.example.ui.components.StorybookBackdrop
import com.example.ui.theme.AmberDeep
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.OliveMeadow
import com.example.ui.theme.RoyalSapphire
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SunlightGold
import com.example.ui.theme.SunlightGoldPale
import com.example.ui.theme.WarmCoral
import com.example.ui.theme.WarmWhite

@Composable
fun PuzzleGalleryScreen(
    progress: PlayerProgressSnapshot,
    onStartPuzzle: (PuzzleTheme, PuzzleGridSize) -> Unit,
    onUnlockPuzzle: (PuzzleTheme) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StorybookBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ScreenTopBar(
                title = "Kids Jesus Puzzles",
                subtitle = "Bacho ke Liye Puzzles",
                onBack = onBack,
                trailing = { CurrencyPill(coins = progress.coins, stars = progress.stars) },
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 620.dp)
                    .fillMaxWidth(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 18.dp,
                    vertical = 8.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SunlightGoldPale,
                        border = BorderStroke(1.5.dp, SunlightGold.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Pick a Bible story picture and choose 2×2 (4 pcs), 3×3 (9 pcs), or 4×4 (16 pcs)!",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = InkPrimary,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }

                items(GameCatalog.puzzleThemes, key = { it.id }) { theme ->
                    val unlocked = theme.id in progress.unlockedPuzzleIds || theme.unlockedByDefault
                    val canAfford = progress.coins >= theme.unlockCostCoins
                    PuzzleThemeCard(
                        theme = theme,
                        unlocked = unlocked,
                        canAfford = canAfford,
                        bestStarsByGrid = { grid ->
                            progress.puzzleBestStars["${theme.id}_${grid.dimension}"] ?: 0
                        },
                        onStartPuzzle = { grid -> onStartPuzzle(theme, grid) },
                        onUnlock = { onUnlockPuzzle(theme) },
                    )
                }

                item { Spacer(Modifier.height(14.dp)) }
            }
        }
    }
}

@Composable
private fun PuzzleThemeCard(
    theme: PuzzleTheme,
    unlocked: Boolean,
    canAfford: Boolean,
    bestStarsByGrid: (PuzzleGridSize) -> Int,
    onStartPuzzle: (PuzzleGridSize) -> Unit,
    onUnlock: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = WarmWhite,
        border = BorderStroke(1.5.dp, if (unlocked) SoftBorder else SunlightGold.copy(alpha = 0.6f)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("puzzle_card_${theme.id}"),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = theme.imageRes),
                        contentDescription = theme.titleEn,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(if (unlocked) 1f else 0.45f),
                    )
                    if (!unlocked) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(InkPrimary.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(shape = RoundedCornerShape(50), color = SunlightGold) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Locked",
                                    tint = InkPrimary,
                                    modifier = Modifier.padding(10.dp).size(24.dp),
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = theme.titleEn,
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary,
                    )
                    Text(
                        text = theme.titleUr,
                        style = MaterialTheme.typography.labelLarge,
                        color = OliveMeadow,
                    )
                    Text(
                        text = theme.subtitleEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                    Text(
                        text = theme.verseRef,
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalSapphire,
                    )
                }
            }

            if (unlocked) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PuzzleGridSize.entries.forEach { grid ->
                        val bestStars = bestStarsByGrid(grid)
                        val btnColor = when (grid) {
                            PuzzleGridSize.EASY_2X2 -> OliveMeadow
                            PuzzleGridSize.MEDIUM_3X3 -> RoyalSapphire
                            PuzzleGridSize.HARD_4X4 -> WarmCoral
                        }
                        Surface(
                            onClick = { onStartPuzzle(grid) },
                            shape = RoundedCornerShape(16.dp),
                            color = btnColor.copy(alpha = 0.1f),
                            border = BorderStroke(1.5.dp, btnColor.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("play_${theme.id}_${grid.dimension}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = btnColor,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = grid.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = btnColor,
                                    )
                                }
                                StarRow(earned = bestStars, max = 3, sizeDp = 13)
                            }
                        }
                    }
                }
            } else {
                Button(
                    onClick = onUnlock,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canAfford) SunlightGold else SoftBorder,
                        contentColor = InkPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("unlock_${theme.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MonetizationOn,
                        contentDescription = null,
                        tint = if (canAfford) AmberDeep else InkSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (canAfford) {
                            "Unlock for ${theme.unlockCostCoins} Coins"
                        } else {
                            "Need ${theme.unlockCostCoins} Coins (Play Quiz to earn!)"
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
