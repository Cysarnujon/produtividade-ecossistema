package com.produtividade.ecossistema.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

// ======================== FASE 1 ENTITIES ========================

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val groupType: String
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val objectiveTitle: String,
    val categoryName: String,
    val smartSummary: String,
    val manualProgress: Int = 0,
    val xpReward: Int = 100,
    val completed: Boolean = false
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val categoryName: String,
    val status: String = "TODO",
    val priority: Int = 2,
    val isTwoMinuteRule: Boolean = false,
    val isIvyLee: Boolean = false,
    val dueDateEpochDay: Long? = null,
    val goalId: Long? = null,
    val spentPomodoros: Int = 0
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val streak: Int = 0,
    val lastCompletedEpochDay: Long? = null
)

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val kind: String,
    val epochDay: Long,
    val timeText: String,
    val isDone: Boolean = false
)

@Entity(tableName = "finance_accounts")
data class FinanceAccountEntity(
    @PrimaryKey val code: String,
    val name: String,
    val kind: String,
    val initialBalance: Double,
    val currency: String = "BRL",
    val exchangeRate: Double = 1.0,
    val cardLimit: Double = 0.0,
    val billingDay: Int = 0
)

@Entity(tableName = "finance_transactions")
data class FinanceTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val epochDay: Long,
    val year: Int,
    val month: Int,
    val type: String,
    val accountCode: String,
    val situation: String,
    val categoryGroup: String,
    val itemName: String,
    val description: String,
    val amount: Double
)

@Entity(tableName = "user_stats")
data class UserStatsEntity(
    @PrimaryKey val id: Int = 1,
    val xpTotal: Int = 0,
    val budgetTargetPercent: Double = 50.0,
    val includeFutureInReport: Boolean = false,
    val includeOthersInBalance: Boolean = true
)

// ======================== FASE 2 ENTITIES ========================

@Entity(tableName = "key_results")
data class KeyResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val objectiveTitle: String,
    val title: String,
    val currentValue: Double = 0.0,
    val targetValue: Double = 100.0,
    val unit: String = "%",
    val isKpi: Boolean = false
)

@Entity(tableName = "life_wheel")
data class LifeWheelEntity(
    @PrimaryKey val area: String,
    val score: Int = 5,
    val sortOrder: Int = 0
)

@Entity(tableName = "self_profile")
data class SelfProfileEntity(
    @PrimaryKey val id: Int = 1,
    val ikigaiLove: String = "",
    val ikigaiGoodAt: String = "",
    val ikigaiWorldNeeds: String = "",
    val ikigaiPaidFor: String = "",
    val ikigaiPurpose: String = "",
    val maslowPhysio: Int = 7,
    val maslowSafety: Int = 7,
    val maslowSocial: Int = 6,
    val maslowEsteem: Int = 6,
    val maslowSelfAct: Int = 5
)

@Entity(tableName = "cha_skills")
data class ChaSkillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val skillName: String,
    val conhecimento: Int = 5,
    val habilidade: Int = 5,
    val atitude: Int = 5
)

@Entity(tableName = "personal_rules")
data class PersonalRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ruleText: String,
    val triggerText: String,
    val breaksCount: Int = 0
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val zettelCode: String,
    val title: String,
    val content: String,
    val categoryName: String,
    val tags: String,
    val linkedCodes: String,
    val isZettel: Boolean = true,
    val createdEpochDay: Long
)

@Entity(tableName = "flashcards")
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val front: String,
    val back: String,
    val categoryName: String,
    val intervalDays: Int = 1,
    val easeFactor: Double = 2.5,
    val repetitions: Int = 0,
    val nextReviewEpochDay: Long
)

@Entity(tableName = "countdowns")
data class CountdownEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetEpochDay: Long
)

@Entity(tableName = "gantt_items")
data class GanttItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectName: String,
    val startDay: Int,
    val durationDays: Int,
    val progressPercent: Int = 0
)

@Entity(tableName = "alpen_blocks")
data class AlpenBlockEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val plannedMinutes: Int,
    val isDone: Boolean = false
)

// ======================== DAO ========================

@Dao
interface AppDao {
    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(item: CategoryEntity)

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun countCategories(): Int

    @Query("SELECT * FROM goals ORDER BY completed ASC, id DESC")
    fun observeGoals(): Flow<List<GoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity): Long

    @Update
    suspend fun updateGoal(goal: GoalEntity)

    @Delete
    suspend fun deleteGoal(goal: GoalEntity)

    @Query("SELECT * FROM tasks ORDER BY CASE status WHEN 'DOING' THEN 0 WHEN 'TODO' THEN 1 ELSE 2 END, priority ASC, id DESC")
    fun observeTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("SELECT * FROM habits ORDER BY id ASC")
    fun observeHabits(): Flow<List<HabitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity)

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Delete
    suspend fun deleteHabit(habit: HabitEntity)

    @Query("SELECT * FROM events ORDER BY isDone ASC, epochDay ASC")
    fun observeEvents(): Flow<List<EventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: EventEntity)

    @Update
    suspend fun updateEvent(event: EventEntity)

    @Delete
    suspend fun deleteEvent(event: EventEntity)

    @Query("SELECT * FROM finance_accounts ORDER BY kind ASC, code ASC")
    fun observeAccounts(): Flow<List<FinanceAccountEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: FinanceAccountEntity)

    @Query("SELECT COUNT(*) FROM finance_accounts")
    suspend fun countAccounts(): Int

    @Query("SELECT * FROM finance_transactions ORDER BY epochDay DESC, id DESC")
    fun observeTransactions(): Flow<List<FinanceTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: FinanceTransactionEntity)

    @Delete
    suspend fun deleteTransaction(tx: FinanceTransactionEntity)

    @Query("SELECT * FROM user_stats WHERE id = 1")
    fun observeUserStats(): Flow<UserStatsEntity?>

    @Query("SELECT * FROM user_stats WHERE id = 1")
    suspend fun getUserStatsOnce(): UserStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserStats(stats: UserStatsEntity)

    @Query("SELECT * FROM key_results ORDER BY isKpi ASC, id DESC")
    fun observeKeyResults(): Flow<List<KeyResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKeyResult(item: KeyResultEntity)

    @Update
    suspend fun updateKeyResult(item: KeyResultEntity)

    @Delete
    suspend fun deleteKeyResult(item: KeyResultEntity)

    @Query("SELECT * FROM life_wheel ORDER BY sortOrder ASC")
    fun observeLifeWheel(): Flow<List<LifeWheelEntity>>

    @Query("SELECT COUNT(*) FROM life_wheel")
    suspend fun countLifeWheel(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLifeWheel(item: LifeWheelEntity)

    @Query("SELECT * FROM self_profile WHERE id = 1")
    fun observeSelfProfile(): Flow<SelfProfileEntity?>

    @Query("SELECT * FROM self_profile WHERE id = 1")
    suspend fun getSelfProfileOnce(): SelfProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSelfProfile(profile: SelfProfileEntity)

    @Query("SELECT * FROM cha_skills ORDER BY id DESC")
    fun observeChaSkills(): Flow<List<ChaSkillEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChaSkill(skill: ChaSkillEntity)

    @Update
    suspend fun updateChaSkill(skill: ChaSkillEntity)

    @Delete
    suspend fun deleteChaSkill(skill: ChaSkillEntity)

    @Query("SELECT * FROM personal_rules ORDER BY id DESC")
    fun observePersonalRules(): Flow<List<PersonalRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPersonalRule(rule: PersonalRuleEntity)

    @Update
    suspend fun updatePersonalRule(rule: PersonalRuleEntity)

    @Delete
    suspend fun deletePersonalRule(rule: PersonalRuleEntity)

    @Query("SELECT * FROM notes ORDER BY id DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    @Query("SELECT COUNT(*) FROM notes")
    suspend fun countNotes(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity)

    @Delete
    suspend fun deleteNote(note: NoteEntity)

    @Query("SELECT * FROM flashcards ORDER BY nextReviewEpochDay ASC, id DESC")
    fun observeFlashcards(): Flow<List<FlashcardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcard(card: FlashcardEntity)

    @Update
    suspend fun updateFlashcard(card: FlashcardEntity)

    @Delete
    suspend fun deleteFlashcard(card: FlashcardEntity)

    @Query("SELECT * FROM countdowns ORDER BY targetEpochDay ASC")
    fun observeCountdowns(): Flow<List<CountdownEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCountdown(item: CountdownEntity)

    @Delete
    suspend fun deleteCountdown(item: CountdownEntity)

    @Query("SELECT * FROM gantt_items ORDER BY startDay ASC, id ASC")
    fun observeGanttItems(): Flow<List<GanttItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGanttItem(item: GanttItemEntity)

    @Update
    suspend fun updateGanttItem(item: GanttItemEntity)

    @Delete
    suspend fun deleteGanttItem(item: GanttItemEntity)

    @Query("SELECT * FROM alpen_blocks ORDER BY isDone ASC, id ASC")
    fun observeAlpenBlocks(): Flow<List<AlpenBlockEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlpenBlock(block: AlpenBlockEntity)

    @Update
    suspend fun updateAlpenBlock(block: AlpenBlockEntity)

    @Delete
    suspend fun deleteAlpenBlock(block: AlpenBlockEntity)
}

@Database(
    entities = [
        CategoryEntity::class,
        GoalEntity::class,
        TaskEntity::class,
        HabitEntity::class,
        EventEntity::class,
        FinanceAccountEntity::class,
        FinanceTransactionEntity::class,
        UserStatsEntity::class,
        KeyResultEntity::class,
        LifeWheelEntity::class,
        SelfProfileEntity::class,
        ChaSkillEntity::class,
        PersonalRuleEntity::class,
        NoteEntity::class,
        FlashcardEntity::class,
        CountdownEntity::class,
        GanttItemEntity::class,
        AlpenBlockEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS key_results (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, objectiveTitle TEXT NOT NULL, title TEXT NOT NULL, currentValue REAL NOT NULL, targetValue REAL NOT NULL, unit TEXT NOT NULL, isKpi INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS life_wheel (area TEXT NOT NULL PRIMARY KEY, score INTEGER NOT NULL, sortOrder INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS self_profile (id INTEGER NOT NULL PRIMARY KEY, ikigaiLove TEXT NOT NULL, ikigaiGoodAt TEXT NOT NULL, ikigaiWorldNeeds TEXT NOT NULL, ikigaiPaidFor TEXT NOT NULL, ikigaiPurpose TEXT NOT NULL, maslowPhysio INTEGER NOT NULL, maslowSafety INTEGER NOT NULL, maslowSocial INTEGER NOT NULL, maslowEsteem INTEGER NOT NULL, maslowSelfAct INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS cha_skills (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, skillName TEXT NOT NULL, conhecimento INTEGER NOT NULL, habilidade INTEGER NOT NULL, atitude INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS personal_rules (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, ruleText TEXT NOT NULL, triggerText TEXT NOT NULL, breaksCount INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS notes (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, zettelCode TEXT NOT NULL, title TEXT NOT NULL, content TEXT NOT NULL, categoryName TEXT NOT NULL, tags TEXT NOT NULL, linkedCodes TEXT NOT NULL, isZettel INTEGER NOT NULL, createdEpochDay INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS flashcards (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, front TEXT NOT NULL, back TEXT NOT NULL, categoryName TEXT NOT NULL, intervalDays INTEGER NOT NULL, easeFactor REAL NOT NULL, repetitions INTEGER NOT NULL, nextReviewEpochDay INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS countdowns (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, targetEpochDay INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS gantt_items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, projectName TEXT NOT NULL, startDay INTEGER NOT NULL, durationDays INTEGER NOT NULL, progressPercent INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS alpen_blocks (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, plannedMinutes INTEGER NOT NULL, isDone INTEGER NOT NULL)")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ecossistema_produtividade.db"
                ).addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
