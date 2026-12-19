package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.SoundManager
import com.example.data.AppScreen
import com.example.data.GameDatabase
import com.example.data.GameRepository
import com.example.ui.MainViewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PuzzleGalleryScreen
import com.example.ui.screens.PuzzlePlayScreen
import com.example.ui.screens.QuizPlayScreen
import com.example.ui.screens.QuizResultScreen
import com.example.ui.screens.QuizSetupScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.theme.BibleKidsTheme

class MainActivity : ComponentActivity() {

    private lateinit var soundManager: SoundManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        soundManager = SoundManager()
        val database = GameDatabase.getInstance(applicationContext)
        val repository = GameRepository(applicationContext, database.gameDao())

        setContent {
            BibleKidsTheme {
                val vm: MainViewModel = viewModel(
                    factory = MainViewModel.Factory(repository, soundManager)
                )
                BibleKidsApp(viewModel = vm)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::soundManager.isInitialized) {
            soundManager.onResume()
        }
    }

    override fun onPause() {
        if (::soundManager.isInitialized) {
            soundManager.onPause()
        }
        super.onPause()
    }

    override fun onDestroy() {
        if (::soundManager.isInitialized) {
            soundManager.release()
        }
        super.onDestroy()
    }
}

@Composable
private fun BibleKidsApp(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    // Ensure hardware/gesture Back returns cleanly to previous screen from any sub-screen
    BackHandler(enabled = uiState.currentScreen != AppScreen.Home) {
        viewModel.navigateBack()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
    ) {
        com.example.ui.components.StorybookBackdrop()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            AnimatedContent(
            targetState = uiState.currentScreen,
            transitionSpec = {
                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
            },
            label = "screen_transition",
        ) { screen ->
            when (screen) {
                AppScreen.Home -> HomeScreen(
                    progress = uiState.progress,
                    onOpenQuiz = { viewModel.navigateTo(AppScreen.QuizSetup) },
                    onOpenPuzzles = { viewModel.navigateTo(AppScreen.PuzzleGallery) },
                    onOpenRewards = { viewModel.navigateTo(AppScreen.Rewards) },
                    onToggleMusic = { viewModel.toggleMusic() },
                    onToggleSfx = { viewModel.toggleSfx() },
                    onCycleLanguage = { viewModel.cycleLanguage() },
                )

                AppScreen.QuizSetup -> QuizSetupScreen(
                    progress = uiState.progress,
                    selectedTestament = uiState.selectedTestament,
                    selectedDifficulty = uiState.selectedQuizDifficulty,
                    onSelectTestament = { viewModel.selectTestament(it) },
                    onSelectDifficulty = { viewModel.selectQuizDifficulty(it) },
                    onSelectLanguage = { viewModel.setLanguage(it) },
                    onStartQuiz = { viewModel.startQuiz() },
                    onBack = { viewModel.navigateBack() },
                )

                AppScreen.QuizPlay -> QuizPlayScreen(
                    session = uiState.quizSession,
                    languageMode = uiState.progress.languageMode,
                    onSelectAnswer = { viewModel.selectAnswer(it) },
                    onUseFiftyFifty = { viewModel.useFiftyFifty() },
                    onUseSkip = { viewModel.useSkipLifeline() },
                    onNextQuestion = { viewModel.nextQuizQuestion() },
                    onQuit = { viewModel.navigateBack() },
                )

                AppScreen.QuizResult -> QuizResultScreen(
                    session = uiState.quizSession,
                    onPlayAgain = { viewModel.startQuiz() },
                    onGoHome = { viewModel.goHome() },
                    onOpenRewards = { viewModel.navigateTo(AppScreen.Rewards) },
                )

                AppScreen.PuzzleGallery -> PuzzleGalleryScreen(
                    progress = uiState.progress,
                    onStartPuzzle = { theme, grid -> viewModel.startPuzzle(theme, grid) },
                    onUnlockPuzzle = { theme -> viewModel.unlockPuzzle(theme) },
                    onBack = { viewModel.navigateBack() },
                )

                is AppScreen.PuzzlePlay -> PuzzlePlayScreen(
                    session = uiState.puzzleSession,
                    languageMode = uiState.progress.languageMode,
                    onSlotTapped = { viewModel.onPuzzleSlotTapped(it) },
                    onSwapSlots = { from, to -> viewModel.swapPuzzleSlots(from, to) },
                    onToggleGuide = { viewModel.togglePuzzleGuide() },
                    onShuffle = { viewModel.shuffleCurrentPuzzle() },
                    onBack = { viewModel.navigateBack() },
                    onGoHome = { viewModel.goHome() },
                )

                AppScreen.Rewards -> RewardsScreen(
                    progress = uiState.progress,
                    onOpenPuzzles = { viewModel.navigateTo(AppScreen.PuzzleGallery) },
                    onBack = { viewModel.navigateBack() },
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
        }
    }
}
