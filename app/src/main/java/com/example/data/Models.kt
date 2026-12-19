package com.example.data

import androidx.annotation.DrawableRes

enum class LanguageMode(val shortLabel: String) {
    ENGLISH("EN"),
    ROMAN_URDU("UR"),
    BILINGUAL("EN+UR"),
}

enum class QuizDifficulty(
    val labelEn: String,
    val labelUr: String,
    val secondsPerQuestion: Int,
    val coinPerCorrect: Int,
) {
    EASY("Easy", "Asaan", 25, 10),
    MEDIUM("Medium", "Darmiyana", 20, 15),
    HARD("Hard", "Mushkil", 16, 20),
}

enum class TestamentFilter(val labelEn: String, val labelUr: String) {
    ALL("All Bible", "Poori Bible"),
    OLD("Old Testament", "Purana Ahd-nama"),
    NEW("New Testament", "Naya Ahd-nama"),
}

enum class PuzzleGridSize(val dimension: Int, val label: String, val coinReward: Int) {
    EASY_2X2(2, "2×2", 20),
    MEDIUM_3X3(3, "3×3", 35),
    HARD_4X4(4, "4×4", 55),
}

data class QuizQuestion(
    val id: Int,
    val testament: TestamentFilter,
    val difficulty: QuizDifficulty,
    val questionEn: String,
    val questionUr: String,
    val optionsEn: List<String>,
    val optionsUr: List<String>,
    val correctIndex: Int,
    val verseRef: String,
    val tipEn: String,
    val tipUr: String,
)

data class PuzzleTheme(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val subtitleEn: String,
    val verseRef: String,
    val storyLessonEn: String,
    val storyLessonUr: String,
    @DrawableRes val imageRes: Int,
    val unlockCostCoins: Int,
    val unlockedByDefault: Boolean,
)

data class BadgeDefinition(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val descriptionEn: String,
    val iconKey: String,
)

data class PlayerProgressSnapshot(
    val coins: Int = 30,
    val stars: Int = 0,
    val totalQuizzesPlayed: Int = 0,
    val totalCorrectAnswers: Int = 0,
    val bestQuizScore: Int = 0,
    val puzzlesCompletedCount: Int = 0,
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val languageMode: LanguageMode = LanguageMode.BILINGUAL,
    val unlockedPuzzleIds: Set<String> = setOf("nativity", "noahs_ark"),
    val puzzleBestStars: Map<String, Int> = emptyMap(), // key: "${puzzleId}_${dim}"
    val earnedBadgeIds: Set<String> = emptySet(),
)

sealed interface AppScreen {
    data object Home : AppScreen
    data object QuizSetup : AppScreen
    data object QuizPlay : AppScreen
    data object QuizResult : AppScreen
    data object PuzzleGallery : AppScreen
    data class PuzzlePlay(val puzzleId: String, val gridSize: PuzzleGridSize) : AppScreen
    data object Rewards : AppScreen
}
