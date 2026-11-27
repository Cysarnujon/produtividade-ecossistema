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

// ======================== FASE 3 ENTITIES ========================

@Entity(tableName = "five_w2h")
data class FiveW2HEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val what: String,
    val why: String,
    val whereText: String,
    val whenText: String,
    val who: String,
    val how: String,
    val costAmount: Double = 0.0,
    val isDone: Boolean = false
)

@Entity(tableName = "improvement_cycles")
data class ImprovementCycleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val framework: String,
    val title: String,
    val step1: String,
    val step2: String,
    val step3: String,
    val step4: String,
    val beforeVal: Double = 0.0,
    val afterVal: Double = 0.0,
    val isDone: Boolean = false
)

@Entity(tableName = "five_s")
data class FiveSEntity(
    @PrimaryKey val id: Int = 1,
    val seiri: Int = 7,
    val seiton: Int = 7,
    val seiso: Int = 7,
    val seiketsu: Int = 6,
    val shitsuke: Int = 6
)

@Entity(tableName = "scrum_items")
data class ScrumItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sprintName: String,
    val title: String,
    val points: Int = 3,
    val status: String = "BACKLOG"
)

@Entity(tableName = "raci_items")
data class RaciItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val activity: String,
    val responsible: String,
    val accountable: String,
    val consulted: String,
    val informed: String
)

@Entity(tableName = "process_items")
data class ProcessModelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: String,
    val title: String,
    val field1: String,
    val field2: String,
    val field3: String,
    val field4: String,
    val field5: String,
    val field6: String
)

@Entity(tableName = "pareto_items")
data class ParetoItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cause: String,
    val frequency: Double
)

@Entity(tableName = "ishikawa_items")
data class IshikawaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val problem: String,
    val category6M: String,
    val cause: String,
    val why1: String,
    val why2: String,
    val why3: String,
    val why4: String,
    val why5: String,
    val rootCause: String
)

@Entity(tableName = "strategy_boards")
data class StrategyBoardEntity(
    @PrimaryKey val boardType: String,
    val title: String,
    val b1: String = "",
    val b2: String = "",
    val b3: String = "",
    val b4: String = "",
    val b5: String = "",
    val b6: String = "",
    val b7: String = "",
    val b8: String = "",
    val b9: String = ""
)

@Entity(tableName = "comm_items")
data class CommItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: String,
    val title: String,
    val parentOrGroup: String,
    val detail: String,
    val minutes: Int = 2
)

// ======================== FASE 4 ENTITIES ========================

@Entity(tableName = "vision_cards")
data class VisionCardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val area: String,
    val visionText: String,
    val horizon: String
)

@Entity(tableName = "custom_lists")
data class CustomListItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val listName: String,
    val itemText: String,
    val isChecklist: Boolean = true,
    val isDone: Boolean = false
)

@Entity(tableName = "study_topics")
data class StudyTopicEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryName: String,
    val topic: String,
    val subtopic: String,
    val isDone: Boolean = false
)

@Entity(tableName = "bullet_entries")
data class BulletEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val symbol: String, // •, o, -, x, >
    val text: String,
    val epochDay: Long
)

@Entity(tableName = "roadmap_items")
data class RoadmapItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectTitle: String,
    val quarter: String, // T1, T2, T3, T4
    val monthLabel: String,
    val status: String // Planejado, Em andamento, Concluído
)

@Entity(tableName = "minimalism_items")
data class MinimalismItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemName: String,
    val categoryName: String,
    val decision: String, // Manter, Doar, Vender, Descartar
    val estimatedValue: Double = 0.0
)

@Entity(tableName = "tech_sheets")
data class TechSheetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productName: String,
    val portions: Int = 1,
    val totalCost: Double = 0.0,
    val markupPercent: Double = 100.0,
    val ingredientsSummary: String
)

// ======================== DAO ========================

@Dao
interface AppDao {
    // Fase 1
    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(item: CategoryEntity)

    @Delete
    suspend fun deleteCategory(item: CategoryEntity)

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

    // Fase 2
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

    // Fase 3
    @Query("SELECT * FROM five_w2h ORDER BY isDone ASC, id DESC")
    fun observeFiveW2H(): Flow<List<FiveW2HEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFiveW2H(item: FiveW2HEntity)

    @Update
    suspend fun updateFiveW2H(item: FiveW2HEntity)

    @Delete
    suspend fun deleteFiveW2H(item: FiveW2HEntity)

    @Query("SELECT * FROM improvement_cycles ORDER BY isDone ASC, id DESC")
    fun observeCycles(): Flow<List<ImprovementCycleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCycle(item: ImprovementCycleEntity)

    @Update
    suspend fun updateCycle(item: ImprovementCycleEntity)

    @Delete
    suspend fun deleteCycle(item: ImprovementCycleEntity)

    @Query("SELECT * FROM five_s WHERE id = 1")
    fun observeFiveS(): Flow<FiveSEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFiveS(item: FiveSEntity)

    @Query("SELECT * FROM scrum_items ORDER BY CASE status WHEN 'SPRINT' THEN 0 WHEN 'BACKLOG' THEN 1 ELSE 2 END, id DESC")
    fun observeScrum(): Flow<List<ScrumItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScrum(item: ScrumItemEntity)

    @Update
    suspend fun updateScrum(item: ScrumItemEntity)

    @Delete
    suspend fun deleteScrum(item: ScrumItemEntity)

    @Query("SELECT * FROM raci_items ORDER BY id DESC")
    fun observeRaci(): Flow<List<RaciItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRaci(item: RaciItemEntity)

    @Delete
    suspend fun deleteRaci(item: RaciItemEntity)

    @Query("SELECT * FROM process_items ORDER BY id ASC")
    fun observeProcesses(): Flow<List<ProcessModelEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProcess(item: ProcessModelEntity)

    @Delete
    suspend fun deleteProcess(item: ProcessModelEntity)

    @Query("SELECT * FROM pareto_items ORDER BY frequency DESC")
    fun observePareto(): Flow<List<ParetoItemEntity>>

    @Query("SELECT COUNT(*) FROM pareto_items")
    suspend fun countPareto(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPareto(item: ParetoItemEntity)

    @Delete
    suspend fun deletePareto(item: ParetoItemEntity)

    @Query("SELECT * FROM ishikawa_items ORDER BY id DESC")
    fun observeIshikawa(): Flow<List<IshikawaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIshikawa(item: IshikawaEntity)

    @Delete
    suspend fun deleteIshikawa(item: IshikawaEntity)

    @Query("SELECT * FROM strategy_boards")
    fun observeBoards(): Flow<List<StrategyBoardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBoard(item: StrategyBoardEntity)

    @Query("SELECT * FROM comm_items ORDER BY id ASC")
    fun observeCommItems(): Flow<List<CommItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommItem(item: CommItemEntity)

    @Delete
    suspend fun deleteCommItem(item: CommItemEntity)

    // Fase 4
    @Query("SELECT * FROM vision_cards ORDER BY id DESC")
    fun observeVisionCards(): Flow<List<VisionCardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVisionCard(card: VisionCardEntity)

    @Delete
    suspend fun deleteVisionCard(card: VisionCardEntity)

    @Query("SELECT * FROM custom_lists ORDER BY listName ASC, isDone ASC, id DESC")
    fun observeCustomLists(): Flow<List<CustomListItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomListItem(item: CustomListItemEntity)

    @Update
    suspend fun updateCustomListItem(item: CustomListItemEntity)

    @Delete
    suspend fun deleteCustomListItem(item: CustomListItemEntity)

    @Query("SELECT * FROM study_topics ORDER BY categoryName ASC, id DESC")
    fun observeStudyTopics(): Flow<List<StudyTopicEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyTopic(item: StudyTopicEntity)

    @Update
    suspend fun updateStudyTopic(item: StudyTopicEntity)

    @Delete
    suspend fun deleteStudyTopic(item: StudyTopicEntity)

    @Query("SELECT * FROM bullet_entries ORDER BY epochDay DESC, id DESC")
    fun observeBullets(): Flow<List<BulletEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBullet(item: BulletEntryEntity)

    @Update
    suspend fun updateBullet(item: BulletEntryEntity)

    @Delete
    suspend fun deleteBullet(item: BulletEntryEntity)

    @Query("SELECT * FROM roadmap_items ORDER BY quarter ASC, id ASC")
    fun observeRoadmap(): Flow<List<RoadmapItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoadmap(item: RoadmapItemEntity)

    @Update
    suspend fun updateRoadmap(item: RoadmapItemEntity)

    @Delete
    suspend fun deleteRoadmap(item: RoadmapItemEntity)

    @Query("SELECT * FROM minimalism_items ORDER BY id DESC")
    fun observeMinimalism(): Flow<List<MinimalismItemEntity>>

    @Query("SELECT COUNT(*) FROM minimalism_items")
    suspend fun countMinimalism(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMinimalism(item: MinimalismItemEntity)

    @Update
    suspend fun updateMinimalism(item: MinimalismItemEntity)

    @Delete
    suspend fun deleteMinimalism(item: MinimalismItemEntity)

    @Query("SELECT * FROM tech_sheets ORDER BY id DESC")
    fun observeTechSheets(): Flow<List<TechSheetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTechSheet(item: TechSheetEntity)

    @Delete
    suspend fun deleteTechSheet(item: TechSheetEntity)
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
        AlpenBlockEntity::class,
        FiveW2HEntity::class,
        ImprovementCycleEntity::class,
        FiveSEntity::class,
        ScrumItemEntity::class,
        RaciItemEntity::class,
        ProcessModelEntity::class,
        ParetoItemEntity::class,
        IshikawaEntity::class,
        StrategyBoardEntity::class,
        CommItemEntity::class,
        VisionCardEntity::class,
        CustomListItemEntity::class,
        StudyTopicEntity::class,
        BulletEntryEntity::class,
        RoadmapItemEntity::class,
        MinimalismItemEntity::class,
        TechSheetEntity::class
    ],
    version = 4,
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

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS five_w2h (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, what TEXT NOT NULL, why TEXT NOT NULL, whereText TEXT NOT NULL, whenText TEXT NOT NULL, who TEXT NOT NULL, how TEXT NOT NULL, costAmount REAL NOT NULL, isDone INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS improvement_cycles (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, framework TEXT NOT NULL, title TEXT NOT NULL, step1 TEXT NOT NULL, step2 TEXT NOT NULL, step3 TEXT NOT NULL, step4 TEXT NOT NULL, beforeVal REAL NOT NULL, afterVal REAL NOT NULL, isDone INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS five_s (id INTEGER NOT NULL PRIMARY KEY, seiri INTEGER NOT NULL, seiton INTEGER NOT NULL, seiso INTEGER NOT NULL, seiketsu INTEGER NOT NULL, shitsuke INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS scrum_items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, sprintName TEXT NOT NULL, title TEXT NOT NULL, points INTEGER NOT NULL, status TEXT NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS raci_items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, activity TEXT NOT NULL, responsible TEXT NOT NULL, accountable TEXT NOT NULL, consulted TEXT NOT NULL, informed TEXT NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS process_items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, kind TEXT NOT NULL, title TEXT NOT NULL, field1 TEXT NOT NULL, field2 TEXT NOT NULL, field3 TEXT NOT NULL, field4 TEXT NOT NULL, field5 TEXT NOT NULL, field6 TEXT NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS pareto_items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, cause TEXT NOT NULL, frequency REAL NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS ishikawa_items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, problem TEXT NOT NULL, category6M TEXT NOT NULL, cause TEXT NOT NULL, why1 TEXT NOT NULL, why2 TEXT NOT NULL, why3 TEXT NOT NULL, why4 TEXT NOT NULL, why5 TEXT NOT NULL, rootCause TEXT NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS strategy_boards (boardType TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, b1 TEXT NOT NULL, b2 TEXT NOT NULL, b3 TEXT NOT NULL, b4 TEXT NOT NULL, b5 TEXT NOT NULL, b6 TEXT NOT NULL, b7 TEXT NOT NULL, b8 TEXT NOT NULL, b9 TEXT NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS comm_items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, kind TEXT NOT NULL, title TEXT NOT NULL, parentOrGroup TEXT NOT NULL, detail TEXT NOT NULL, minutes INTEGER NOT NULL)")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS vision_cards (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, area TEXT NOT NULL, visionText TEXT NOT NULL, horizon TEXT NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS custom_lists (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, listName TEXT NOT NULL, itemText TEXT NOT NULL, isChecklist INTEGER NOT NULL, isDone INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS study_topics (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, categoryName TEXT NOT NULL, topic TEXT NOT NULL, subtopic TEXT NOT NULL, isDone INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS bullet_entries (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, symbol TEXT NOT NULL, text TEXT NOT NULL, epochDay INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS roadmap_items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, projectTitle TEXT NOT NULL, quarter TEXT NOT NULL, monthLabel TEXT NOT NULL, status TEXT NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS minimalism_items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, itemName TEXT NOT NULL, categoryName TEXT NOT NULL, decision TEXT NOT NULL, estimatedValue REAL NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS tech_sheets (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, productName TEXT NOT NULL, portions INTEGER NOT NULL, totalCost REAL NOT NULL, markupPercent REAL NOT NULL, ingredientsSummary TEXT NOT NULL)")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ecossistema_produtividade.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
