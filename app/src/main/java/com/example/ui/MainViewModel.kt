package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundManager
import com.example.data.AppScreen
import com.example.data.BadgeDefinition
import com.example.data.GameCatalog
import com.example.data.GameRepository
import com.example.data.LanguageMode
import com.example.data.PlayerProgressSnapshot
import com.example.data.PuzzleGridSize
import com.example.data.PuzzleTheme
import com.example.data.QuizDifficulty
import com.example.data.QuizQuestion
import com.example.data.TestamentFilter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizSessionState(
    val testament: TestamentFilter = TestamentFilter.ALL,
    val difficulty: QuizDifficulty = QuizDifficulty.EASY,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val timeRemaining: Int = 25,
    val score: Int = 0,
    val correctCount: Int = 0,
    val skippedCount: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val selectedOption: Int? = null,
    val timedOut: Boolean = false,
    val eliminatedOptions: Set<Int> = emptySet(),
    val fiftyFiftyLeft: Int = 2,
    val skipLeft: Int = 2,
    val coinsEarned: Int = 0,
    val starsEarned: Int = 0,
    val newBadges: List<BadgeDefinition> = emptyList(),
) {
    val currentQuestion: QuizQuestion?
        get() = questions.getOrNull(currentIndex)

    val isAnswered: Boolean
        get() = selectedOption != null || timedOut

    val isLastQuestion: Boolean
        get() = currentIndex >= questions.lastIndex
}

data class PuzzleSessionState(
    val theme: PuzzleTheme = GameCatalog.puzzleThemes.first(),
    val gridSize: PuzzleGridSize = PuzzleGridSize.EASY_2X2,
    val tiles: List<Int> = emptyList(), // slotIndex -> originalPieceIndex
    val selectedSlot: Int? = null,
    val moves: Int = 0,
    val elapsedSeconds: Int = 0,
    val showGuide: Boolean = false,
    val isSolved: Boolean = false,
    val starsEarned: Int = 0,
    val coinsEarned: Int = 0,
    val newBadges: List<BadgeDefinition> = emptyList(),
) {
    val correctPlacedCount: Int
        get() = tiles.indices.count { slot -> tiles[slot] == slot }
}

data class MainUiState(
    val currentScreen: AppScreen = AppScreen.Home,
    val progress: PlayerProgressSnapshot = PlayerProgressSnapshot(),
    val selectedTestament: TestamentFilter = TestamentFilter.ALL,
    val selectedQuizDifficulty: QuizDifficulty = QuizDifficulty.EASY,
    val quizSession: QuizSessionState = QuizSessionState(),
    val puzzleSession: PuzzleSessionState = PuzzleSessionState(),
    val toastMessage: String? = null,
    val isLoadingQuestions: Boolean = false,
)

class MainViewModel(
    private val repository: GameRepository,
    val soundManager: SoundManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val backStack = ArrayDeque<AppScreen>()
    private var quizTimerJob: Job? = null
    private var puzzleTimerJob: Job? = null
    private var allQuestions: List<QuizQuestion> = emptyList()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            allQuestions = repository.loadQuizQuestions()
        }
        viewModelScope.launch {
            repository.progressFlow.collect { snapshot ->
                soundManager.updateSettings(snapshot.musicEnabled, snapshot.sfxEnabled)
                _uiState.update { it.copy(progress = snapshot) }
            }
        }
    }

    fun navigateTo(screen: AppScreen, pushBackStack: Boolean = true) {
        soundManager.playTap()
        val current = _uiState.value.currentScreen
        if (pushBackStack && current != screen) {
            backStack.addLast(current)
        }
        _uiState.update { it.copy(currentScreen = screen) }
        if (screen !is AppScreen.QuizPlay) stopQuizTimer()
        if (screen !is AppScreen.PuzzlePlay) stopPuzzleTimer()
    }

    fun navigateBack(): Boolean {
        stopQuizTimer()
        stopPuzzleTimer()
        soundManager.playTap()
        return if (backStack.isNotEmpty()) {
            val prev = backStack.removeLast()
            _uiState.update { it.copy(currentScreen = prev) }
            true
        } else if (_uiState.value.currentScreen != AppScreen.Home) {
            _uiState.update { it.copy(currentScreen = AppScreen.Home) }
            true
        } else {
            false
        }
    }

    fun goHome() {
        stopQuizTimer()
        stopPuzzleTimer()
        soundManager.playTap()
        backStack.clear()
        _uiState.update { it.copy(currentScreen = AppScreen.Home) }
    }

    fun toggleMusic() {
        viewModelScope.launch {
            repository.toggleMusic()
        }
    }

    fun toggleSfx() {
        viewModelScope.launch {
            repository.toggleSfx()
        }
    }

    fun cycleLanguage() {
        soundManager.playTap()
        val modes = LanguageMode.entries
        val next = modes[(modes.indexOf(_uiState.value.progress.languageMode) + 1) % modes.size]
        viewModelScope.launch { repository.setLanguageMode(next) }
    }

    fun setLanguage(mode: LanguageMode) {
        soundManager.playTap()
        viewModelScope.launch { repository.setLanguageMode(mode) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    // ---- QUIZ LOGIC ----

    fun selectTestament(filter: TestamentFilter) {
        soundManager.playTap()
        _uiState.update { it.copy(selectedTestament = filter) }
    }

    fun selectQuizDifficulty(difficulty: QuizDifficulty) {
        soundManager.playTap()
        _uiState.update { it.copy(selectedQuizDifficulty = difficulty) }
    }

    fun startQuiz() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingQuestions = true) }
            if (allQuestions.isEmpty()) {
                allQuestions = repository.loadQuizQuestions()
            }
            val filter = _uiState.value.selectedTestament
            val difficulty = _uiState.value.selectedQuizDifficulty

            val filteredPrimary = allQuestions.filter { q ->
                val testamentMatch = filter == TestamentFilter.ALL || q.testament == filter
                testamentMatch && q.difficulty == difficulty
            }
            val pool = if (filteredPrimary.size >= 8) {
                filteredPrimary.shuffled().take(8)
            } else {
                // Supplement smoothly with same testament from other difficulties so round is always rich
                val secondary = allQuestions.filter { q ->
                    (filter == TestamentFilter.ALL || q.testament == filter) && q !in filteredPrimary
                }.shuffled()
                (filteredPrimary.shuffled() + secondary).take(minOf(8, allQuestions.size))
            }

            val session = QuizSessionState(
                testament = filter,
                difficulty = difficulty,
                questions = pool,
                currentIndex = 0,
                timeRemaining = difficulty.secondsPerQuestion,
            )
            backStack.addLast(AppScreen.QuizSetup)
            _uiState.update {
                it.copy(
                    isLoadingQuestions = false,
                    quizSession = session,
                    currentScreen = AppScreen.QuizPlay,
                )
            }
            startQuizTimer()
        }
    }

    private fun startQuizTimer() {
        stopQuizTimer()
        quizTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val state = _uiState.value.quizSession
                if (state.isAnswered || _uiState.value.currentScreen != AppScreen.QuizPlay) break
                val nextTime = (state.timeRemaining - 1).coerceAtLeast(0)
                if (nextTime == 0) {
                    soundManager.playWrong()
                    _uiState.update {
                        it.copy(
                            quizSession = it.quizSession.copy(
                                timeRemaining = 0,
                                timedOut = true,
                                streak = 0,
                            )
                        )
                    }
                    break
                } else {
                    _uiState.update {
                        it.copy(quizSession = it.quizSession.copy(timeRemaining = nextTime))
                    }
                }
            }
        }
    }

    private fun stopQuizTimer() {
        quizTimerJob?.cancel()
        quizTimerJob = null
    }

    fun selectAnswer(optionIndex: Int) {
        val session = _uiState.value.quizSession
        val question = session.currentQuestion ?: return
        if (session.isAnswered || optionIndex in session.eliminatedOptions) return

        stopQuizTimer()
        val isCorrect = optionIndex == question.correctIndex
        val newStreak = if (isCorrect) session.streak + 1 else 0
        val speedBonus = if (isCorrect) (session.timeRemaining / 2) * 5 else 0
        val streakBonus = if (isCorrect && newStreak >= 2) 20 else 0
        val pointsAdded = if (isCorrect) 100 + speedBonus + streakBonus else 0

        if (isCorrect) {
            soundManager.playCorrect()
        } else {
            soundManager.playWrong()
        }

        _uiState.update {
            it.copy(
                quizSession = session.copy(
                    selectedOption = optionIndex,
                    score = session.score + pointsAdded,
                    correctCount = session.correctCount + if (isCorrect) 1 else 0,
                    streak = newStreak,
                    bestStreak = maxOf(session.bestStreak, newStreak),
                )
            )
        }
    }

    fun useFiftyFifty() {
        val session = _uiState.value.quizSession
        val question = session.currentQuestion ?: return
        if (session.isAnswered || session.fiftyFiftyLeft <= 0 || session.eliminatedOptions.isNotEmpty()) return

        soundManager.playTap()
        val wrongIndices = (0..3).filter { it != question.correctIndex }.shuffled().take(2).toSet()
        _uiState.update {
            it.copy(
                quizSession = session.copy(
                    eliminatedOptions = wrongIndices,
                    fiftyFiftyLeft = session.fiftyFiftyLeft - 1,
                )
            )
        }
    }

    fun useSkipLifeline() {
        val session = _uiState.value.quizSession
        if (session.isAnswered || session.skipLeft <= 0) return

        stopQuizTimer()
        soundManager.playTap()
        val updated = session.copy(
            skipLeft = session.skipLeft - 1,
            skippedCount = session.skippedCount + 1,
        )
        _uiState.update { it.copy(quizSession = updated) }
        advanceOrFinishQuiz(updated)
    }

    fun nextQuizQuestion() {
        soundManager.playTap()
        advanceOrFinishQuiz(_uiState.value.quizSession)
    }

    private fun advanceOrFinishQuiz(session: QuizSessionState) {
        if (session.isLastQuestion) {
            val totalQ = session.questions.size
            val coins = (session.correctCount * session.difficulty.coinPerCorrect) +
                (if (session.correctCount == totalQ && totalQ > 0) 25 else 0)
            val ratio = if (totalQ > 0) session.correctCount.toFloat() / totalQ else 0f
            val stars = when {
                ratio >= 0.9f -> 3
                ratio >= 0.6f -> 2
                ratio >= 0.3f -> 1
                else -> 0
            }
            soundManager.playCelebration()
            viewModelScope.launch {
                val earned = repository.recordQuizResult(
                    correctCount = session.correctCount,
                    totalQuestions = totalQ,
                    score = session.score,
                    coinsEarned = coins,
                    starsEarned = stars,
                )
                _uiState.update {
                    it.copy(
                        quizSession = session.copy(
                            coinsEarned = coins,
                            starsEarned = stars,
                            newBadges = earned,
                        ),
                        currentScreen = AppScreen.QuizResult,
                    )
                }
            }
        } else {
            val nextIdx = session.currentIndex + 1
            _uiState.update {
                it.copy(
                    quizSession = session.copy(
                        currentIndex = nextIdx,
                        timeRemaining = session.difficulty.secondsPerQuestion,
                        selectedOption = null,
                        timedOut = false,
                        eliminatedOptions = emptySet(),
                    )
                )
            }
            startQuizTimer()
        }
    }

    // ---- PUZZLE LOGIC ----

    fun unlockPuzzle(theme: PuzzleTheme) {
        viewModelScope.launch {
            val ok = repository.unlockPuzzle(theme)
            if (ok) {
                soundManager.playCelebration()
                _uiState.update {
                    it.copy(toastMessage = "Unlocked ${theme.titleEn}!")
                }
            } else {
                soundManager.playWrong()
                val needed = theme.unlockCostCoins - _uiState.value.progress.coins
                _uiState.update {
                    it.copy(toastMessage = "Need $needed more coins to unlock ${theme.titleEn}.")
                }
            }
        }
    }

    fun startPuzzle(theme: PuzzleTheme, gridSize: PuzzleGridSize) {
        soundManager.playTap()
        val count = gridSize.dimension * gridSize.dimension
        val shuffled = generateNonSolvedShuffle(count)
        backStack.addLast(AppScreen.PuzzleGallery)
        _uiState.update {
            it.copy(
                puzzleSession = PuzzleSessionState(
                    theme = theme,
                    gridSize = gridSize,
                    tiles = shuffled,
                ),
                currentScreen = AppScreen.PuzzlePlay(theme.id, gridSize),
            )
        }
        startPuzzleTimer()
    }

    fun shuffleCurrentPuzzle() {
        soundManager.playTap()
        val current = _uiState.value.puzzleSession
        val shuffled = generateNonSolvedShuffle(current.gridSize.dimension * current.gridSize.dimension)
        _uiState.update {
            it.copy(
                puzzleSession = current.copy(
                    tiles = shuffled,
                    selectedSlot = null,
                    moves = 0,
                    elapsedSeconds = 0,
                    isSolved = false,
                    newBadges = emptyList(),
                )
            )
        }
        startPuzzleTimer()
    }

    fun togglePuzzleGuide() {
        soundManager.playTap()
        _uiState.update {
            it.copy(
                puzzleSession = it.puzzleSession.copy(showGuide = !it.puzzleSession.showGuide)
            )
        }
    }

    fun onPuzzleSlotTapped(slot: Int) {
        val current = _uiState.value.puzzleSession
        if (current.isSolved || slot !in current.tiles.indices) return
        val selected = current.selectedSlot
        if (selected == null) {
            soundManager.playTap()
            _uiState.update {
                it.copy(puzzleSession = current.copy(selectedSlot = slot))
            }
        } else if (selected == slot) {
            soundManager.playTap()
            _uiState.update {
                it.copy(puzzleSession = current.copy(selectedSlot = null))
            }
        } else {
            swapPuzzleSlots(selected, slot)
        }
    }

    fun swapPuzzleSlots(fromSlot: Int, toSlot: Int) {
        val current = _uiState.value.puzzleSession
        if (current.isSolved || fromSlot == toSlot) return
        if (fromSlot !in current.tiles.indices || toSlot !in current.tiles.indices) return

        val mutable = current.tiles.toMutableList()
        val temp = mutable[fromSlot]
        mutable[fromSlot] = mutable[toSlot]
        mutable[toSlot] = temp

        val snappedCorrect = (mutable[toSlot] == toSlot) || (mutable[fromSlot] == fromSlot)
        val moves = current.moves + 1
        val solved = mutable.indices.all { idx -> mutable[idx] == idx }

        if (solved) {
            stopPuzzleTimer()
            soundManager.playCelebration()
            val idealMoves = current.tiles.size
            val stars = when {
                moves <= idealMoves * 1.4f -> 3
                moves <= idealMoves * 2.4f -> 2
                else -> 1
            }
            val coins = current.gridSize.coinReward + (stars * 5)
            val updated = current.copy(
                tiles = mutable,
                selectedSlot = null,
                moves = moves,
                isSolved = true,
                starsEarned = stars,
                coinsEarned = coins,
            )
            _uiState.update { it.copy(puzzleSession = updated) }
            viewModelScope.launch {
                val badges = repository.recordPuzzleCompletion(
                    puzzleId = current.theme.id,
                    gridSize = current.gridSize,
                    moves = moves,
                    starsEarned = stars,
                    coinsEarned = coins,
                )
                _uiState.update {
                    it.copy(puzzleSession = it.puzzleSession.copy(newBadges = badges))
                }
            }
        } else {
            if (snappedCorrect) soundManager.playPieceSnap() else soundManager.playTap()
            _uiState.update {
                it.copy(
                    puzzleSession = current.copy(
                        tiles = mutable,
                        selectedSlot = null,
                        moves = moves,
                    )
                )
            }
        }
    }

    private fun startPuzzleTimer() {
        stopPuzzleTimer()
        puzzleTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val p = _uiState.value.puzzleSession
                if (p.isSolved || _uiState.value.currentScreen !is AppScreen.PuzzlePlay) break
                _uiState.update {
                    it.copy(puzzleSession = it.puzzleSession.copy(elapsedSeconds = p.elapsedSeconds + 1))
                }
            }
        }
    }

    private fun stopPuzzleTimer() {
        puzzleTimerJob?.cancel()
        puzzleTimerJob = null
    }

    private fun generateNonSolvedShuffle(count: Int): List<Int> {
        val base = (0 until count).toList()
        var candidate = base.shuffled()
        var attempts = 0
        while (candidate == base && attempts < 10) {
            candidate = base.shuffled()
            attempts++
        }
        return candidate
    }

    override fun onCleared() {
        stopQuizTimer()
        stopPuzzleTimer()
        super.onCleared()
    }

    class Factory(
        private val repository: GameRepository,
        private val soundManager: SoundManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository, soundManager) as T
        }
    }
}
