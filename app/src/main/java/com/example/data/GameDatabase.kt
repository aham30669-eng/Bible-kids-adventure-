package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "player_progress")
data class PlayerProgressEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Int = 30,
    val stars: Int = 0,
    val totalQuizzesPlayed: Int = 0,
    val totalCorrectAnswers: Int = 0,
    val bestQuizScore: Int = 0,
    val puzzlesCompletedCount: Int = 0,
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val languageMode: String = LanguageMode.BILINGUAL.name,
)

@Entity(tableName = "unlocked_puzzles")
data class UnlockedPuzzleEntity(
    @PrimaryKey val puzzleId: String,
    val unlockedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "puzzle_bests")
data class PuzzleBestEntity(
    @PrimaryKey val key: String, // "${puzzleId}_${dim}"
    val puzzleId: String,
    val gridDimension: Int,
    val bestStars: Int,
    val bestMoves: Int,
)

@Entity(tableName = "earned_badges")
data class EarnedBadgeEntity(
    @PrimaryKey val badgeId: String,
    val earnedAt: Long = System.currentTimeMillis(),
)

@Dao
interface GameDao {
    @Query("SELECT * FROM player_progress WHERE id = 1")
    fun observeProgress(): Flow<PlayerProgressEntity?>

    @Query("SELECT * FROM player_progress WHERE id = 1")
    suspend fun getProgressOnce(): PlayerProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: PlayerProgressEntity)

    @Query("SELECT * FROM unlocked_puzzles")
    fun observeUnlockedPuzzles(): Flow<List<UnlockedPuzzleEntity>>

    @Query("SELECT puzzleId FROM unlocked_puzzles")
    suspend fun getUnlockedPuzzleIdsOnce(): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlockedPuzzle(entity: UnlockedPuzzleEntity)

    @Query("SELECT * FROM puzzle_bests")
    fun observePuzzleBests(): Flow<List<PuzzleBestEntity>>

    @Query("SELECT * FROM puzzle_bests WHERE `key` = :key")
    suspend fun getPuzzleBestOnce(key: String): PuzzleBestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPuzzleBest(entity: PuzzleBestEntity)

    @Query("SELECT * FROM earned_badges")
    fun observeEarnedBadges(): Flow<List<EarnedBadgeEntity>>

    @Query("SELECT badgeId FROM earned_badges")
    suspend fun getEarnedBadgeIdsOnce(): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertEarnedBadge(entity: EarnedBadgeEntity)
}

@Database(
    entities = [
        PlayerProgressEntity::class,
        UnlockedPuzzleEntity::class,
        PuzzleBestEntity::class,
        EarnedBadgeEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class GameDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: GameDatabase? = null

        fun getInstance(context: Context): GameDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GameDatabase::class.java,
                    "bible_kids_adventure.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
