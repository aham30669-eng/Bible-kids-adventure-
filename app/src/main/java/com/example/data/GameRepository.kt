package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import org.json.JSONArray

class GameRepository(
    private val context: Context,
    private val dao: GameDao,
) {
    private var cachedQuestions: List<QuizQuestion>? = null

    val progressFlow: Flow<PlayerProgressSnapshot> = combine(
        dao.observeProgress(),
        dao.observeUnlockedPuzzles(),
        dao.observePuzzleBests(),
        dao.observeEarnedBadges(),
    ) { progress, unlocked, bests, badges ->
        val p = progress ?: PlayerProgressEntity()
        val lang = LanguageMode.entries.firstOrNull { it.name == p.languageMode }
            ?: LanguageMode.BILINGUAL
        val defaultUnlocked = GameCatalog.puzzleThemes
            .filter { it.unlockedByDefault }
            .map { it.id }
            .toSet()
        PlayerProgressSnapshot(
            coins = p.coins,
            stars = p.stars,
            totalQuizzesPlayed = p.totalQuizzesPlayed,
            totalCorrectAnswers = p.totalCorrectAnswers,
            bestQuizScore = p.bestQuizScore,
            puzzlesCompletedCount = p.puzzlesCompletedCount,
            musicEnabled = p.musicEnabled,
            sfxEnabled = p.sfxEnabled,
            languageMode = lang,
            unlockedPuzzleIds = defaultUnlocked + unlocked.map { it.puzzleId },
            puzzleBestStars = bests.associate { it.key to it.bestStars },
            earnedBadgeIds = badges.map { it.badgeId }.toSet(),
        )
    }

    suspend fun ensureInitialized() = withContext(Dispatchers.IO) {
        if (dao.getProgressOnce() == null) {
            dao.upsertProgress(PlayerProgressEntity())
        }
        GameCatalog.puzzleThemes
            .filter { it.unlockedByDefault }
            .forEach { dao.insertUnlockedPuzzle(UnlockedPuzzleEntity(it.id)) }
    }

    suspend fun loadQuizQuestions(): List<QuizQuestion> = withContext(Dispatchers.IO) {
        cachedQuestions?.let { return@withContext it }
        val jsonText = context.assets.open("bible_quiz_questions.json")
            .bufferedReader()
            .use { it.readText() }
        val array = JSONArray(jsonText)
        val result = mutableListOf<QuizQuestion>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val optEnArr = obj.getJSONArray("optionsEn")
            val optUrArr = obj.getJSONArray("optionsUr")
            val optionsEn = List(optEnArr.length()) { idx -> optEnArr.getString(idx) }
            val optionsUr = List(optUrArr.length()) { idx -> optUrArr.getString(idx) }
            result.add(
                QuizQuestion(
                    id = obj.getInt("id"),
                    testament = TestamentFilter.entries.firstOrNull {
                        it.name == obj.getString("testament")
                    } ?: TestamentFilter.NEW,
                    difficulty = QuizDifficulty.entries.firstOrNull {
                        it.name == obj.getString("difficulty")
                    } ?: QuizDifficulty.EASY,
                    questionEn = obj.getString("questionEn"),
                    questionUr = obj.getString("questionUr"),
                    optionsEn = optionsEn,
                    optionsUr = optionsUr,
                    correctIndex = obj.getInt("correctIndex"),
                    verseRef = obj.getString("verseRef"),
                    tipEn = obj.getString("tipEn"),
                    tipUr = obj.getString("tipUr"),
                )
            )
        }
        cachedQuestions = result
        result
    }

    suspend fun toggleMusic() = withContext(Dispatchers.IO) {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        dao.upsertProgress(current.copy(musicEnabled = !current.musicEnabled))
    }

    suspend fun toggleSfx() = withContext(Dispatchers.IO) {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        dao.upsertProgress(current.copy(sfxEnabled = !current.sfxEnabled))
    }

    suspend fun setLanguageMode(mode: LanguageMode) = withContext(Dispatchers.IO) {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        dao.upsertProgress(current.copy(languageMode = mode.name))
    }

    suspend fun unlockPuzzle(puzzle: PuzzleTheme): Boolean = withContext(Dispatchers.IO) {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        val alreadyUnlocked = dao.getUnlockedPuzzleIdsOnce().toSet()
        if (puzzle.id in alreadyUnlocked || puzzle.unlockedByDefault) return@withContext true
        if (current.coins < puzzle.unlockCostCoins) return@withContext false

        dao.upsertProgress(current.copy(coins = current.coins - puzzle.unlockCostCoins))
        dao.insertUnlockedPuzzle(UnlockedPuzzleEntity(puzzle.id))
        checkAndAwardBadges()
        true
    }

    suspend fun recordQuizResult(
        correctCount: Int,
        totalQuestions: Int,
        score: Int,
        coinsEarned: Int,
        starsEarned: Int,
    ): List<BadgeDefinition> = withContext(Dispatchers.IO) {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        val updated = current.copy(
            coins = current.coins + coinsEarned,
            stars = current.stars + starsEarned,
            totalQuizzesPlayed = current.totalQuizzesPlayed + 1,
            totalCorrectAnswers = current.totalCorrectAnswers + correctCount,
            bestQuizScore = maxOf(current.bestQuizScore, score),
        )
        dao.upsertProgress(updated)
        val perfect = totalQuestions > 0 && correctCount == totalQuestions
        checkAndAwardBadges(earnedPerfectRound = perfect)
    }

    suspend fun recordPuzzleCompletion(
        puzzleId: String,
        gridSize: PuzzleGridSize,
        moves: Int,
        starsEarned: Int,
        coinsEarned: Int,
    ): List<BadgeDefinition> = withContext(Dispatchers.IO) {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        val key = "${puzzleId}_${gridSize.dimension}"
        val existingBest = dao.getPuzzleBestOnce(key)
        val bestStars = maxOf(existingBest?.bestStars ?: 0, starsEarned)
        val bestMoves = if (existingBest == null) moves else minOf(existingBest.bestMoves, moves)

        dao.upsertPuzzleBest(
            PuzzleBestEntity(
                key = key,
                puzzleId = puzzleId,
                gridDimension = gridSize.dimension,
                bestStars = bestStars,
                bestMoves = bestMoves,
            )
        )
        dao.upsertProgress(
            current.copy(
                coins = current.coins + coinsEarned,
                stars = current.stars + starsEarned,
                puzzlesCompletedCount = current.puzzlesCompletedCount + 1,
            )
        )
        checkAndAwardBadges()
    }

    private suspend fun checkAndAwardBadges(earnedPerfectRound: Boolean = false): List<BadgeDefinition> {
        val progress = dao.getProgressOnce() ?: return emptyList()
        val unlockedCount = (
            GameCatalog.puzzleThemes.filter { it.unlockedByDefault }.map { it.id }.toSet() +
                dao.getUnlockedPuzzleIdsOnce()
            ).size
        val alreadyEarned = dao.getEarnedBadgeIdsOnce().toSet()

        val candidates = mutableListOf<String>()
        if (progress.totalQuizzesPlayed >= 1) candidates.add("first_quiz")
        if (progress.totalCorrectAnswers >= 20) candidates.add("quiz_scholar")
        if (earnedPerfectRound) candidates.add("perfect_round")
        if (progress.totalQuizzesPlayed >= 5) candidates.add("quiz_veteran")
        if (progress.puzzlesCompletedCount >= 1) candidates.add("puzzle_starter")
        if (progress.puzzlesCompletedCount >= 5) candidates.add("puzzle_hero")
        if (unlockedCount >= 4) candidates.add("collector")
        if (progress.stars >= 25) candidates.add("star_keeper")

        val newlyEarned = mutableListOf<BadgeDefinition>()
        for (id in candidates) {
            if (id !in alreadyEarned) {
                dao.insertEarnedBadge(EarnedBadgeEntity(id))
                GameCatalog.badges.firstOrNull { it.id == id }?.let { newlyEarned.add(it) }
            }
        }
        return newlyEarned
    }
}
