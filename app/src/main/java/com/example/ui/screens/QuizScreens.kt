package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Filter2
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.LanguageMode
import com.example.data.PlayerProgressSnapshot
import com.example.data.QuizDifficulty
import com.example.data.TestamentFilter
import com.example.ui.QuizSessionState
import com.example.ui.components.BilingualText
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.CurrencyPill
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StarRow
import com.example.ui.components.StorybookBackdrop
import com.example.ui.components.badgeIconFor
import com.example.ui.theme.AmberDeep
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBg
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.OliveMeadow
import com.example.ui.theme.RoyalSapphire
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SoftSand
import com.example.ui.theme.StarGold
import com.example.ui.theme.SunlightGold
import com.example.ui.theme.SunlightGoldPale
import com.example.ui.theme.WarmCoral
import com.example.ui.theme.WarmWhite
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedBg

@Composable
fun QuizSetupScreen(
    progress: PlayerProgressSnapshot,
    selectedTestament: TestamentFilter,
    selectedDifficulty: QuizDifficulty,
    onSelectTestament: (TestamentFilter) -> Unit,
    onSelectDifficulty: (QuizDifficulty) -> Unit,
    onSelectLanguage: (LanguageMode) -> Unit,
    onStartQuiz: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StorybookBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ScreenTopBar(
                title = "Bible Quiz",
                subtitle = "Kalam-e-Muqaddas Quiz",
                onBack = onBack,
                trailing = { CurrencyPill(coins = progress.coins, stars = progress.stars) },
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // Hero card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = RoyalSapphire,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(listOf(RoyalSapphire, Color(0xFF2E6CB5)))
                            )
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(SunlightGold),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
                                contentDescription = null,
                                tint = InkPrimary,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Test Your Knowledge",
                                style = MaterialTheme.typography.headlineMedium,
                                color = WarmWhite,
                            )
                            Text(
                                text = "Best Score: ${progress.bestQuizScore} pts • 8 Questions / Round",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmWhite.copy(alpha = 0.9f),
                            )
                        }
                    }
                }

                // Testament selector
                Text(
                    text = "Select Testament • Ahd-nama",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TestamentFilter.entries.forEach { filter ->
                        val active = filter == selectedTestament
                        Surface(
                            onClick = { onSelectTestament(filter) },
                            shape = RoundedCornerShape(18.dp),
                            color = if (active) RoyalSapphire else WarmWhite,
                            border = BorderStroke(
                                1.5.dp,
                                if (active) RoyalSapphire else SoftBorder
                            ),
                            shadowElevation = if (active) 4.dp else 1.dp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("testament_${filter.name.lowercase()}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = filter.labelEn,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) WarmWhite else InkPrimary,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = filter.labelUr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) WarmWhite.copy(alpha = 0.85f) else InkSecondary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }

                // Difficulty selector
                Text(
                    text = "Select Difficulty • Darja",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuizDifficulty.entries.forEach { diff ->
                        val active = diff == selectedDifficulty
                        val accent = when (diff) {
                            QuizDifficulty.EASY -> OliveMeadow
                            QuizDifficulty.MEDIUM -> AmberDeep
                            QuizDifficulty.HARD -> WarmCoral
                        }
                        Surface(
                            onClick = { onSelectDifficulty(diff) },
                            shape = RoundedCornerShape(20.dp),
                            color = if (active) accent.copy(alpha = 0.12f) else WarmWhite,
                            border = BorderStroke(
                                2.dp,
                                if (active) accent else SoftBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("difficulty_${diff.name.lowercase()}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column {
                                    Text(
                                        text = "${diff.labelEn} • ${diff.labelUr}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (active) accent else InkPrimary,
                                    )
                                    Text(
                                        text = "${diff.secondsPerQuestion}s timer • +${diff.coinPerCorrect} coins per correct answer",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary,
                                    )
                                }
                                if (active) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = accent,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Language selector
                Text(
                    text = "Language • Zuban",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LanguageMode.entries.forEach { mode ->
                        val active = mode == progress.languageMode
                        val label = when (mode) {
                            LanguageMode.ENGLISH -> "English"
                            LanguageMode.ROMAN_URDU -> "Roman Urdu"
                            LanguageMode.BILINGUAL -> "Both (EN+UR)"
                        }
                        Surface(
                            onClick = { onSelectLanguage(mode) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) SunlightGold else WarmWhite,
                            border = BorderStroke(1.5.dp, if (active) AmberDeep else SoftBorder),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quiz_lang_${mode.name.lowercase()}"),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = InkPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 14.dp, horizontal = 4.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = onStartQuiz,
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OliveMeadow,
                        contentColor = WarmWhite,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .testTag("start_quiz_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Start Quiz • Shuru Karein",
                        style = MaterialTheme.typography.titleLarge,
                    )
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun QuizPlayScreen(
    session: QuizSessionState,
    languageMode: LanguageMode,
    onSelectAnswer: (Int) -> Unit,
    onUseFiftyFifty: () -> Unit,
    onUseSkip: () -> Unit,
    onNextQuestion: () -> Unit,
    onQuit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val question = session.currentQuestion ?: return
    val maxTime = session.difficulty.secondsPerQuestion.coerceAtLeast(1)
    val timerFraction by animateFloatAsState(
        targetValue = session.timeRemaining.toFloat() / maxTime.toFloat(),
        animationSpec = tween(400),
        label = "timer_arc",
    )
    val timerColor = when {
        session.timeRemaining <= 5 -> WrongRed
        session.timeRemaining <= 10 -> WarmCoral
        else -> OliveMeadow
    }

    StorybookBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ScreenTopBar(
                title = "Question ${session.currentIndex + 1} / ${session.questions.size}",
                subtitle = "${question.testament.labelEn} • ${question.difficulty.labelEn}",
                onBack = onQuit,
                trailing = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SunlightGoldPale,
                        border = BorderStroke(1.5.dp, SunlightGold),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = StarGold,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${session.score}",
                                style = MaterialTheme.typography.labelLarge,
                                color = InkPrimary,
                            )
                        }
                    }
                },
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Progress Bar + Timer + Streak
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LinearProgressIndicator(
                        progress = { (session.currentIndex + 1).toFloat() / session.questions.size.coerceAtLeast(1) },
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        color = RoyalSapphire,
                        trackColor = SoftBorder,
                        strokeCap = StrokeCap.Round,
                    )
                    if (session.streak >= 2) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = WarmCoral.copy(alpha = 0.15f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = "Streak",
                                    tint = WarmCoral,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "${session.streak}x",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WarmCoral,
                                )
                            }
                        }
                    }
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(48.dp)) {
                        CircularProgressIndicator(
                            progress = { timerFraction },
                            color = timerColor,
                            trackColor = SoftBorder,
                            strokeWidth = 5.dp,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Text(
                            text = "${session.timeRemaining}",
                            style = MaterialTheme.typography.titleSmall,
                            color = timerColor,
                        )
                    }
                }

                // Question Card
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = WarmWhite,
                    border = BorderStroke(1.5.dp, SoftBorder),
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        BilingualText(
                            en = question.questionEn,
                            ur = question.questionUr,
                            mode = languageMode,
                            primaryStyle = MaterialTheme.typography.headlineMedium,
                            secondaryStyle = MaterialTheme.typography.bodyLarge,
                            primaryColor = InkPrimary,
                            secondaryColor = InkSecondary,
                        )
                    }
                }

                // Lifelines Row (50/50 & Skip)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    val canUse50 = !session.isAnswered && session.fiftyFiftyLeft > 0 && session.eliminatedOptions.isEmpty()
                    OutlinedButton(
                        onClick = onUseFiftyFifty,
                        enabled = canUse50,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, if (canUse50) RoyalSapphire else SoftBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("lifeline_5050_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Filter2,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "50/50 (${session.fiftyFiftyLeft})",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    val canSkip = !session.isAnswered && session.skipLeft > 0
                    OutlinedButton(
                        onClick = onUseSkip,
                        enabled = canSkip,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, if (canSkip) AmberDeep else SoftBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("lifeline_skip_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = null,
                            tint = if (canSkip) AmberDeep else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Skip (${session.skipLeft})",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (canSkip) AmberDeep else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // 4 Option Cards
                val optionLetters = listOf("A", "B", "C", "D")
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    question.optionsEn.indices.forEach { idx ->
                        val eliminated = idx in session.eliminatedOptions
                        val isCorrect = idx == question.correctIndex
                        val isSelected = idx == session.selectedOption

                        val bgColor by animateColorAsState(
                            targetValue = when {
                                eliminated -> SoftSand.copy(alpha = 0.4f)
                                session.isAnswered && isCorrect -> CorrectGreenBg
                                session.isAnswered && isSelected && !isCorrect -> WrongRedBg
                                else -> WarmWhite
                            },
                            label = "opt_bg",
                        )
                        val borderColor by animateColorAsState(
                            targetValue = when {
                                eliminated -> SoftBorder.copy(alpha = 0.4f)
                                session.isAnswered && isCorrect -> CorrectGreen
                                session.isAnswered && isSelected && !isCorrect -> WrongRed
                                else -> SoftBorder
                            },
                            label = "opt_border",
                        )
                        val badgeColor = when {
                            session.isAnswered && isCorrect -> CorrectGreen
                            session.isAnswered && isSelected && !isCorrect -> WrongRed
                            eliminated -> SoftBorder
                            else -> SkyBlueLight
                        }
                        val badgeTextColor = when {
                            session.isAnswered && (isCorrect || isSelected) -> WarmWhite
                            else -> RoyalSapphire
                        }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = bgColor,
                            border = BorderStroke(if (session.isAnswered && (isCorrect || isSelected)) 2.dp else 1.5.dp, borderColor),
                            shadowElevation = if (eliminated) 0.dp else 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !session.isAnswered && !eliminated) {
                                    onSelectAnswer(idx)
                                }
                                .testTag("quiz_option_$idx"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(badgeColor),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = optionLetters[idx],
                                        style = MaterialTheme.typography.titleSmall,
                                        color = badgeTextColor,
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                BilingualText(
                                    en = question.optionsEn[idx],
                                    ur = question.optionsUr[idx],
                                    mode = languageMode,
                                    primaryStyle = MaterialTheme.typography.titleMedium,
                                    secondaryStyle = MaterialTheme.typography.bodySmall,
                                    primaryColor = if (eliminated) InkSecondary.copy(alpha = 0.4f) else InkPrimary,
                                    secondaryColor = if (eliminated) InkSecondary.copy(alpha = 0.3f) else InkSecondary,
                                    modifier = Modifier.weight(1f),
                                )
                                if (session.isAnswered && isCorrect) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Correct answer",
                                        tint = CorrectGreen,
                                        modifier = Modifier.size(24.dp),
                                    )
                                } else if (session.isAnswered && isSelected && !isCorrect) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Wrong answer",
                                        tint = WrongRed,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Bible Verse Reference & Learning Tip Reveal Card
                AnimatedVisibility(
                    visible = session.isAnswered,
                    enter = fadeIn() + expandVertically(),
                ) {
                    val wasCorrect = session.selectedOption == question.correctIndex
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (wasCorrect) CorrectGreenBg else SunlightGoldPale,
                        border = BorderStroke(1.5.dp, if (wasCorrect) CorrectGreen else SunlightGold),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = if (wasCorrect) Icons.Rounded.AutoAwesome else Icons.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = if (wasCorrect) CorrectGreen else AmberDeep,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = when {
                                        wasCorrect -> "Shabaash! Well Done!"
                                        session.timedOut -> "Time's Up! Learning Tip:"
                                        else -> "Keep Learning! Bible Tip:"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (wasCorrect) CorrectGreen else AmberDeep,
                                )
                            }
                            Text(
                                text = "Verse: ${question.verseRef}",
                                style = MaterialTheme.typography.labelLarge,
                                color = RoyalSapphire,
                            )
                            BilingualText(
                                en = question.tipEn,
                                ur = question.tipUr,
                                mode = languageMode,
                                primaryStyle = MaterialTheme.typography.bodyMedium,
                                secondaryStyle = MaterialTheme.typography.bodySmall,
                                primaryColor = InkPrimary,
                                secondaryColor = InkSecondary,
                            )
                            Spacer(Modifier.height(6.dp))
                            Button(
                                onClick = onNextQuestion,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RoyalSapphire,
                                    contentColor = WarmWhite,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("next_question_button"),
                            ) {
                                Text(
                                    text = if (session.isLastQuestion) "See Rewards & Score" else "Next Question",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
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
fun QuizResultScreen(
    session: QuizSessionState,
    onPlayAgain: () -> Unit,
    onGoHome: () -> Unit,
    onOpenRewards: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StorybookBackdrop(modifier = modifier) {
        if (session.starsEarned >= 2) {
            ConfettiBurstOverlay()
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = WarmWhite,
                border = BorderStroke(2.dp, SunlightGold.copy(alpha = 0.6f)),
                shadowElevation = 8.dp,
                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = if (session.starsEarned == 3) "Amazing Blessings!" else "Great Effort!",
                        style = MaterialTheme.typography.displayMedium,
                        color = RoyalSapphire,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Quiz Complete • Shabaash!",
                        style = MaterialTheme.typography.titleMedium,
                        color = OliveMeadow,
                    )
                    StarRow(earned = session.starsEarned, max = 3, sizeDp = 42)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ResultStatBox(
                            label = "Score",
                            value = "${session.score}",
                            color = RoyalSapphire,
                            modifier = Modifier.weight(1f),
                        )
                        ResultStatBox(
                            label = "Correct",
                            value = "${session.correctCount}/${session.questions.size}",
                            color = OliveMeadow,
                            modifier = Modifier.weight(1f),
                        )
                        ResultStatBox(
                            label = "Coins",
                            value = "+${session.coinsEarned}",
                            color = AmberDeep,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    if (session.newBadges.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = SunlightGoldPale,
                            border = BorderStroke(1.5.dp, SunlightGold),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "New Badges Unlocked!",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AmberDeep,
                                )
                                session.newBadges.forEach { badge ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = badgeIconFor(badge.iconKey),
                                            contentDescription = null,
                                            tint = AmberDeep,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "${badge.titleEn} (${badge.titleUr})",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = InkPrimary,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = onPlayAgain,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OliveMeadow),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("quiz_play_again_button"),
                    ) {
                        Icon(Icons.Rounded.Replay, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Play Again", style = MaterialTheme.typography.titleMedium)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onOpenRewards,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                        ) {
                            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Badges")
                        }
                        OutlinedButton(
                            onClick = onGoHome,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quiz_home_button"),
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

@Composable
private fun ResultStatBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = color.copy(alpha = 0.09f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = value, style = MaterialTheme.typography.headlineMedium, color = color)
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = InkSecondary)
        }
    }
}
