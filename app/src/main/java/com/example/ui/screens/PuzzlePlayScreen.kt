package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.LanguageMode
import com.example.ui.PuzzleSessionState
import com.example.ui.components.BilingualText
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StarRow
import com.example.ui.components.StorybookBackdrop
import com.example.ui.components.badgeIconFor
import com.example.ui.theme.AmberDeep
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.OliveMeadow
import com.example.ui.theme.RoyalSapphire
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SunlightGold
import com.example.ui.theme.SunlightGoldPale
import com.example.ui.theme.WarmWhite
import kotlin.math.roundToInt

@Composable
fun PuzzlePlayScreen(
    session: PuzzleSessionState,
    languageMode: LanguageMode,
    onSlotTapped: (Int) -> Unit,
    onSwapSlots: (Int, Int) -> Unit,
    onToggleGuide: () -> Unit,
    onShuffle: () -> Unit,
    onBack: () -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val dim = session.gridSize.dimension
    val totalPieces = dim * dim

    // Safely decode and slice the square Bible artwork bitmap into dim x dim jigsaw tiles
    val slicedPieces = remember(session.theme.imageRes, dim) {
        val opts = BitmapFactory.Options().apply { inSampleSize = 1 }
        val decoded = BitmapFactory.decodeResource(context.resources, session.theme.imageRes, opts)
        val scaledSize = 720
        val squareBitmap = if (decoded != null) {
            val minSide = minOf(decoded.width, decoded.height)
            val xOff = (decoded.width - minSide) / 2
            val yOff = (decoded.height - minSide) / 2
            val cropped = Bitmap.createBitmap(decoded, xOff, yOff, minSide, minSide)
            val scaled = Bitmap.createScaledBitmap(cropped, scaledSize, scaledSize, true)
            if (cropped !== decoded && cropped !== scaled) cropped.recycle()
            if (decoded !== scaled) decoded.recycle()
            scaled
        } else {
            Bitmap.createBitmap(scaledSize, scaledSize, Bitmap.Config.ARGB_8888)
        }
        val tilePx = squareBitmap.width / dim
        val pieces = mutableListOf<ImageBitmap>()
        for (row in 0 until dim) {
            for (col in 0 until dim) {
                val piece = Bitmap.createBitmap(squareBitmap, col * tilePx, row * tilePx, tilePx, tilePx)
                pieces.add(piece.asImageBitmap())
            }
        }
        squareBitmap.recycle()
        pieces
    }

    var draggingSlot by remember { mutableStateOf<Int?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var hoverSlot by remember { mutableStateOf<Int?>(null) }

    StorybookBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ScreenTopBar(
                title = session.theme.titleEn,
                subtitle = "${session.theme.titleUr} • ${session.gridSize.label}",
                onBack = onBack,
                trailing = {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = if (session.showGuide) SunlightGold else WarmWhite,
                            border = BorderStroke(1.5.dp, if (session.showGuide) AmberDeep else SoftBorder),
                        ) {
                            IconButton(
                                onClick = onToggleGuide,
                                modifier = Modifier.testTag("puzzle_guide_button"),
                            ) {
                                Icon(
                                    imageVector = if (session.showGuide) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                    contentDescription = stringResource(R.string.cd_puzzle_preview),
                                    tint = InkPrimary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = WarmWhite,
                            border = BorderStroke(1.5.dp, SoftBorder),
                        ) {
                            IconButton(
                                onClick = onShuffle,
                                modifier = Modifier.testTag("puzzle_shuffle_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = stringResource(R.string.cd_shuffle),
                                    tint = RoyalSapphire,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                },
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Status Pills: Placed, Moves, Timer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PuzzleStatPill(
                        label = "Placed",
                        value = "${session.correctPlacedCount}/$totalPieces",
                        color = OliveMeadow,
                        modifier = Modifier.weight(1f),
                    )
                    PuzzleStatPill(
                        label = "Moves",
                        value = "${session.moves}",
                        color = RoyalSapphire,
                        modifier = Modifier.weight(1f),
                    )
                    val mins = session.elapsedSeconds / 60
                    val secs = session.elapsedSeconds % 60
                    PuzzleStatPill(
                        label = "Time",
                        value = String.format("%d:%02d", mins, secs),
                        color = AmberDeep,
                        modifier = Modifier.weight(1f),
                    )
                }

                // Helpful kid-friendly instruction bar
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = WarmWhite.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, SoftBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = RoyalSapphire,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Drag & drop OR tap two pieces to swap!",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkSecondary,
                        )
                    }
                }

                // Interactive Jigsaw Board
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = WarmWhite,
                    border = BorderStroke(3.dp, RoyalSapphire.copy(alpha = 0.25f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f),
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                    ) {
                        val density = LocalDensity.current
                        val boardPx = with(density) { maxWidth.toPx() }
                        val cellPx = boardPx / dim
                        val cellDp = maxWidth / dim
                        val gap = 3.dp

                        // Optional ghost reference overlay underneath/behind
                        if (session.showGuide) {
                            Image(
                                painter = painterResource(id = session.theme.imageRes),
                                contentDescription = "Guide image",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .alpha(0.32f),
                            )
                        }

                        session.tiles.forEachIndexed { slotIndex, pieceIndex ->
                            val row = slotIndex / dim
                            val col = slotIndex % dim
                            val isSelected = session.selectedSlot == slotIndex
                            val isDragging = draggingSlot == slotIndex
                            val isHovered = hoverSlot == slotIndex && draggingSlot != null && draggingSlot != slotIndex
                            val isRightPlace = pieceIndex == slotIndex

                            val baseX = col * cellPx
                            val baseY = row * cellPx
                            val renderX = if (isDragging) baseX + dragOffset.x else baseX
                            val renderY = if (isDragging) baseY + dragOffset.y else baseY

                            Box(
                                modifier = Modifier
                                    .offset { IntOffset(renderX.roundToInt(), renderY.roundToInt()) }
                                    .size(cellDp)
                                    .zIndex(if (isDragging) 10f else if (isSelected) 5f else 1f)
                                    .padding(gap)
                                    .then(
                                        if (isDragging) {
                                            Modifier.shadow(12.dp, RoundedCornerShape(14.dp))
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = when {
                                            isDragging || isSelected -> 3.5.dp
                                            isHovered -> 3.dp
                                            isRightPlace && !session.isSolved -> 2.dp
                                            else -> 1.dp
                                        },
                                        color = when {
                                            isDragging || isSelected -> SunlightGold
                                            isHovered -> RoyalSapphire
                                            isRightPlace && !session.isSolved -> CorrectGreen.copy(alpha = 0.75f)
                                            else -> WarmWhite.copy(alpha = 0.8f)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    .clickable(enabled = !session.isSolved) {
                                        onSlotTapped(slotIndex)
                                    }
                                    .pointerInput(slotIndex, session.isSolved, dim) {
                                        if (session.isSolved) return@pointerInput
                                        detectDragGestures(
                                            onDragStart = {
                                                draggingSlot = slotIndex
                                                dragOffset = Offset.Zero
                                                hoverSlot = slotIndex
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragOffset += dragAmount
                                                val centerX = baseX + cellPx / 2f + dragOffset.x
                                                val centerY = baseY + cellPx / 2f + dragOffset.y
                                                val targetCol = (centerX / cellPx).toInt().coerceIn(0, dim - 1)
                                                val targetRow = (centerY / cellPx).toInt().coerceIn(0, dim - 1)
                                                hoverSlot = targetRow * dim + targetCol
                                            },
                                            onDragEnd = {
                                                val from = draggingSlot
                                                val to = hoverSlot
                                                draggingSlot = null
                                                dragOffset = Offset.Zero
                                                hoverSlot = null
                                                if (from != null && to != null && from != to) {
                                                    onSwapSlots(from, to)
                                                }
                                            },
                                            onDragCancel = {
                                                draggingSlot = null
                                                dragOffset = Offset.Zero
                                                hoverSlot = null
                                            },
                                        )
                                    }
                                    .testTag("puzzle_tile_$slotIndex"),
                            ) {
                                Image(
                                    bitmap = slicedPieces[pieceIndex],
                                    contentDescription = "Puzzle piece ${pieceIndex + 1}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .alpha(if (session.showGuide) 0.78f else 1f),
                                )
                                // Subtle piece number hint when guide is toggled ON (helps young kids!)
                                if (session.showGuide && !session.isSolved) {
                                    Surface(
                                        shape = CircleShape,
                                        color = RoyalSapphire.copy(alpha = 0.85f),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(4.dp),
                                    ) {
                                        Text(
                                            text = "${pieceIndex + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmWhite,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                // Cheerful check dot when piece snaps into correct home slot
                                if (isRightPlace && !session.isSolved) {
                                    Surface(
                                        shape = CircleShape,
                                        color = CorrectGreen,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(4.dp)
                                            .size(20.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Correct spot",
                                            tint = WarmWhite,
                                            modifier = Modifier.padding(3.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Miniature reference card at the bottom so kids can always glance at the story image
                if (!session.isSolved) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = WarmWhite,
                        border = BorderStroke(1.5.dp, SoftBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Image(
                                painter = painterResource(id = session.theme.imageRes),
                                contentDescription = "Target picture preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Target Picture • Asli Tasweer",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RoyalSapphire,
                                )
                                Text(
                                    text = session.theme.verseRef,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkSecondary,
                                )
                                Text(
                                    text = "Tap the eye button above to toggle the ghost guide.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }

        // Joyful Celebration Overlay on Completion
        AnimatedVisibility(
            visible = session.isSolved,
            enter = fadeIn() + scaleIn(initialScale = 0.88f),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center,
            ) {
                ConfettiBurstOverlay()
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = WarmWhite,
                    border = BorderStroke(2.5.dp, SunlightGold),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .padding(22.dp)
                        .widthIn(max = 460.dp)
                        .fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Hooray! Shabaash!",
                            style = MaterialTheme.typography.displayMedium,
                            color = OliveMeadow,
                        )
                        StarRow(earned = session.starsEarned, max = 3, sizeDp = 40)
                        Image(
                            painter = painterResource(id = session.theme.imageRes),
                            contentDescription = session.theme.titleEn,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(136.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .border(2.dp, SunlightGold, RoundedCornerShape(22.dp)),
                        )
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SunlightGoldPale,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = "+${session.coinsEarned} Coins Earned • ${session.moves} Moves",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = AmberDeep,
                                )
                                Spacer(Modifier.height(4.dp))
                                BilingualText(
                                    en = session.theme.storyLessonEn,
                                    ur = session.theme.storyLessonUr,
                                    mode = languageMode,
                                    primaryStyle = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    secondaryStyle = MaterialTheme.typography.bodySmall,
                                    primaryColor = InkPrimary,
                                    secondaryColor = InkSecondary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }

                        if (session.newBadges.isNotEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = badgeIconFor(session.newBadges.first().iconKey),
                                    contentDescription = null,
                                    tint = AmberDeep,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Badge Unlocked: ${session.newBadges.first().titleEn}!",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RoyalSapphire,
                                )
                            }
                        }

                        Button(
                            onClick = onShuffle,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = OliveMeadow),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("puzzle_replay_button"),
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Play Again")
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = onBack,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) {
                                Text("More Puzzles")
                            }
                            OutlinedButton(
                                onClick = onGoHome,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) {
                                Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Home")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PuzzleStatPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = WarmWhite,
        border = BorderStroke(1.5.dp, color.copy(alpha = 0.25f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = color)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
        }
    }
}
