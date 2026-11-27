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
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val groupType: String // "GERAL", "FINANCEIRO"
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val objectiveTitle: String,
    val categoryName: String,
    val smartSummary: String,
    val manualProgress: Int = 0, // 0..100 se nao houver tarefas ligadas
    val xpReward: Int = 100,
    val completed: Boolean = false
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val categoryName: String,
    val status: String = "TODO", // TODO, DOING, DONE
    val priority: Int = 2, // 1=Alta, 2=Media, 3=Baixa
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
    val kind: String, // "AGENDA", "LEMBRETE"
    val epochDay: Long,
    val timeText: String,
    val isDone: Boolean = false
)

@Entity(tableName = "finance_accounts")
data class FinanceAccountEntity(
    @PrimaryKey val code: String, // CX1, CB1, CB2, CC1
    val name: String,
    val kind: String, // CAIXA, BANCO, CARTAO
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
    val month: Int, // 1..12
    val type: String, // RECEITA, DESPESA, OUTROS
    val accountCode: String,
    val situation: String, // PAGO, A_PAGAR, RECEBIDO, A_RECEBER
    val categoryGroup: String, // 601 recebimentos, 705 casa, etc.
    val itemName: String,
    val description: String,
    val amount: Double
)

@Entity(tableName = "user_stats")
data class UserStatsEntity(
    @PrimaryKey val id: Int = 1,
    val xpTotal: Int = 0,
    val budgetTargetPercent: Double = 50.0, // Regra 50% do Contas Pessoais v4
    val includeFutureInReport: Boolean = false, // Chave A2
    val includeOthersInBalance: Boolean = true  // Chave A3
)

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
        UserStatsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ecossistema_produtividade.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
