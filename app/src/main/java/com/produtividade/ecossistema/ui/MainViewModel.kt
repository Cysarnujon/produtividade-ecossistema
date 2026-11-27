package com.produtividade.ecossistema.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.produtividade.ecossistema.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

data class GoalWithProgress(
    val goal: GoalEntity,
    val progressPercent: Int,
    val linkedTasksCount: Int,
    val doneTasksCount: Int
)

data class AccountBalanceUi(
    val account: FinanceAccountEntity,
    val currentBalance: Double
)

data class MonthlyFinanceSummary(
    val year: Int,
    val month: Int,
    val receitas: Double,
    val despesas: Double,
    val outros: Double,
    val saldoMes: Double,
    val saldoAcumulado: Double,
    val percentGasto: Double,
    val budgetTargetPercent: Double,
    val saldoParaDespesas: Double
)

data class PomodoroState(
    val activeTaskId: Long? = null,
    val activeTaskTitle: String = "Foco Livre",
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).dao()

    private val todayEpochDay: Long
        get() = LocalDate.now().toEpochDay()

    private val _selectedYear = MutableStateFlow(LocalDate.now().year)
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    private val _selectedMonth = MutableStateFlow(LocalDate.now().monthValue)
    val selectedMonth: StateFlow<Int> = _selectedMonth.asStateFlow()

    private val _pomodoro = MutableStateFlow(PomodoroState())
    val pomodoro: StateFlow<PomodoroState> = _pomodoro.asStateFlow()
    private var timerJob: Job? = null

    val categories = dao.observeCategories().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val tasks = dao.observeTasks().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val habits = dao.observeHabits().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val events = dao.observeEvents().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val accounts = dao.observeAccounts().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val transactions = dao.observeTransactions().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userStats: StateFlow<UserStatsEntity> = dao.observeUserStats()
        .map { it ?: UserStatsEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserStatsEntity())

    val goalsWithProgress: StateFlow<List<GoalWithProgress>> = combine(
        dao.observeGoals(),
        tasks
    ) { goals, taskList ->
        goals.map { goal ->
            val linked = taskList.filter { it.goalId == goal.id }
            val done = linked.count { it.status == "DONE" }
            val pct = when {
                goal.completed -> 100
                linked.isNotEmpty() -> (done * 100) / linked.size
                else -> goal.manualProgress.coerceIn(0, 100)
            }
            GoalWithProgress(goal, pct, linked.size, done)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val accountBalances: StateFlow<List<AccountBalanceUi>> = combine(
        accounts,
        transactions
    ) { accs, txs ->
        accs.map { acc ->
            val entradas = txs.filter {
                it.accountCode == acc.code && it.situation == "RECEBIDO"
            }.sumOf { it.amount }
            val saidas = txs.filter {
                it.accountCode == acc.code && it.situation == "PAGO"
            }.sumOf { it.amount }
            AccountBalanceUi(acc, acc.initialBalance + entradas - saidas)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val monthlyFinanceSummary: StateFlow<MonthlyFinanceSummary> = combine(
        transactions,
        userStats,
        selectedYear,
        selectedMonth
    ) { txs, stats, year, month ->
        fun matchesSituation(tx: FinanceTransactionEntity): Boolean {
            return if (stats.includeFutureInReport) {
                tx.situation in listOf("PAGO", "A_PAGAR", "RECEBIDO", "A_RECEBER")
            } else {
                tx.situation in listOf("PAGO", "RECEBIDO")
            }
        }

        val monthTxs = txs.filter { it.year == year && it.month == month && matchesSituation(it) }
        val receitas = monthTxs.filter { it.type == "RECEITA" }.sumOf { it.amount }
        val despesas = monthTxs.filter { it.type == "DESPESA" }.sumOf { it.amount }
        val outrosNet = monthTxs.filter { it.type == "OUTROS" }.sumOf {
            if (it.situation.startsWith("RECEB")) it.amount else -it.amount
        }

        val saldoMes = receitas - despesas + if (stats.includeOthersInBalance) outrosNet else 0.0

        val upToMonthTxs = txs.filter {
            (it.year < year || (it.year == year && it.month <= month)) && matchesSituation(it)
        }
        val accReceitas = upToMonthTxs.filter { it.type == "RECEITA" }.sumOf { it.amount }
        val accDespesas = upToMonthTxs.filter { it.type == "DESPESA" }.sumOf { it.amount }
        val accOutros = upToMonthTxs.filter { it.type == "OUTROS" }.sumOf {
            if (it.situation.startsWith("RECEB")) it.amount else -it.amount
        }
        val saldoAcumulado = accReceitas - accDespesas + if (stats.includeOthersInBalance) accOutros else 0.0

        val pctGasto = if (receitas > 0.0) ((despesas / receitas) * 100.0) else 0.0
        val limiteDespesas = receitas * (stats.budgetTargetPercent / 100.0)
        val saldoParaDespesas = limiteDespesas - despesas

        MonthlyFinanceSummary(
            year = year,
            month = month,
            receitas = receitas,
            despesas = despesas,
            outros = outrosNet,
            saldoMes = saldoMes,
            saldoAcumulado = saldoAcumulado,
            percentGasto = pctGasto,
            budgetTargetPercent = stats.budgetTargetPercent,
            saldoParaDespesas = saldoParaDespesas
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        MonthlyFinanceSummary(LocalDate.now().year, LocalDate.now().monthValue, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 50.0, 0.0)
    )

    init {
        seedInitialData()
    }

    private fun seedInitialData() {
        viewModelScope.launch(Dispatchers.IO) {
            if (dao.getUserStatsOnce() == null) {
                dao.upsertUserStats(UserStatsEntity(id = 1, xpTotal = 40, budgetTargetPercent = 50.0))
            }
            if (dao.countCategories() == 0) {
                listOf("Trabalho", "Saúde", "Estudo", "Casa", "Tecnologia", "Lazer", "Financeiro")
                    .forEach { dao.insertCategory(CategoryEntity(name = it, groupType = "GERAL")) }
            }
            if (dao.countAccounts() == 0) {
                dao.insertAccount(FinanceAccountEntity("CX1", "Carteira", "CAIXA", 0.0))
                dao.insertAccount(FinanceAccountEntity("CB1", "Itaú", "BANCO", 0.0))
                dao.insertAccount(FinanceAccountEntity("CB2", "Bradesco", "BANCO", 0.0))
                dao.insertAccount(FinanceAccountEntity("CC1", "Nubank", "CARTAO", 0.0, cardLimit = 2000.0, billingDay = 15))

                val goalId = dao.insertGoal(
                    GoalEntity(
                        title = "Organizar Rotina e Finanças",
                        objectiveTitle = "Equilíbrio e Clareza Pessoal",
                        categoryName = "Trabalho",
                        smartSummary = "Específica, Mensurável (3 tarefas), Prazo mensal",
                        xpReward = 150
                    )
                )
                val today = LocalDate.now().toEpochDay()
                dao.insertTask(TaskEntity(title = "Revisar orçamento mensal (regra 50%)", categoryName = "Financeiro", status = "TODO", priority = 1, isIvyLee = true, dueDateEpochDay = today, goalId = goalId))
                dao.insertTask(TaskEntity(title = "Capturar pendências no GTD", categoryName = "Trabalho", status = "DOING", priority = 1, isTwoMinuteRule = true, isIvyLee = true, dueDateEpochDay = today, goalId = goalId))
                dao.insertHabit(HabitEntity(name = "Planejamento diário (5 min)", streak = 2))
                dao.insertHabit(HabitEntity(name = "Revisar hábitos e água", streak = 4))
                dao.insertEvent(EventEntity(title = "Revisão semanal GTD", kind = "LEMBRETE", epochDay = today, timeText = "18:00"))
            }
        }
    }

    private suspend fun addXp(points: Int) {
        val current = dao.getUserStatsOnce() ?: UserStatsEntity()
        dao.upsertUserStats(current.copy(xpTotal = (current.xpTotal + points).coerceAtLeast(0)))
    }

    fun addGoal(title: String, objectiveTitle: String, categoryName: String, smartSummary: String) {
        if (title.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertGoal(
                GoalEntity(
                    title = title.trim(),
                    objectiveTitle = objectiveTitle.ifBlank { "Propósito Pessoal" }.trim(),
                    categoryName = categoryName,
                    smartSummary = smartSummary.ifBlank { "SMART em andamento" }.trim()
                )
            )
        }
    }

    fun toggleGoalCompleted(goal: GoalEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val newState = !goal.completed
            dao.updateGoal(goal.copy(completed = newState))
            if (newState) addXp(goal.xpReward)
        }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch(Dispatchers.IO) { dao.deleteGoal(goal) }
    }

    fun addTask(title: String, categoryName: String, priority: Int, twoMinute: Boolean, ivyLee: Boolean, goalId: Long?) {
        if (title.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertTask(
                TaskEntity(
                    title = title.trim(),
                    categoryName = categoryName,
                    priority = priority,
                    isTwoMinuteRule = twoMinute,
                    isIvyLee = ivyLee,
                    dueDateEpochDay = todayEpochDay,
                    goalId = goalId
                )
            )
        }
    }

    fun setTaskStatus(task: TaskEntity, newStatus: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val wasDone = task.status == "DONE"
            dao.updateTask(task.copy(status = newStatus))
            if (!wasDone && newStatus == "DONE") {
                addXp(if (task.isTwoMinuteRule) 10 else 20)
            }
        }
    }

    fun toggleIvyLee(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateTask(task.copy(isIvyLee = !task.isIvyLee))
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) { dao.deleteTask(task) }
    }

    fun toggleHabitToday(habit: HabitEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val today = todayEpochDay
            if (habit.lastCompletedEpochDay == today) {
                dao.updateHabit(habit.copy(streak = (habit.streak - 1).coerceAtLeast(0), lastCompletedEpochDay = null))
            } else {
                dao.updateHabit(habit.copy(streak = habit.streak + 1, lastCompletedEpochDay = today))
                addXp(10)
            }
        }
    }

    fun addHabit(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) { dao.insertHabit(HabitEntity(name = name.trim())) }
    }

    fun addEvent(title: String, kind: String, timeText: String) {
        if (title.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertEvent(EventEntity(title = title.trim(), kind = kind, epochDay = todayEpochDay, timeText = timeText.ifBlank { "09:00" }))
        }
    }

    fun toggleEventDone(event: EventEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateEvent(event.copy(isDone = !event.isDone))
            if (!event.isDone) addXp(10)
        }
    }

    fun setMonthYear(year: Int, month: Int) {
        _selectedYear.value = year
        _selectedMonth.value = month.coerceIn(1, 12)
    }

    fun toggleIncludeFuture(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val cur = dao.getUserStatsOnce() ?: UserStatsEntity()
            dao.upsertUserStats(cur.copy(includeFutureInReport = enabled))
        }
    }

    fun toggleIncludeOthers(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val cur = dao.getUserStatsOnce() ?: UserStatsEntity()
            dao.upsertUserStats(cur.copy(includeOthersInBalance = enabled))
        }
    }

    fun updateBudgetPercent(percent: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val cur = dao.getUserStatsOnce() ?: UserStatsEntity()
            dao.upsertUserStats(cur.copy(budgetTargetPercent = percent.coerceIn(5.0, 100.0)))
        }
    }

    fun addTransaction(
        type: String,
        accountCode: String,
        situation: String,
        categoryGroup: String,
        itemName: String,
        description: String,
        amount: Double
    ) {
        if (amount <= 0.0) return
        viewModelScope.launch(Dispatchers.IO) {
            val now = LocalDate.now()
            dao.insertTransaction(
                FinanceTransactionEntity(
                    epochDay = now.toEpochDay(),
                    year = _selectedYear.value,
                    month = _selectedMonth.value,
                    type = type,
                    accountCode = accountCode,
                    situation = situation,
                    categoryGroup = categoryGroup,
                    itemName = itemName.ifBlank { categoryGroup },
                    description = description.ifBlank { itemName },
                    amount = amount
                )
            )
        }
    }

    fun deleteTransaction(tx: FinanceTransactionEntity) {
        viewModelScope.launch(Dispatchers.IO) { dao.deleteTransaction(tx) }
    }

    fun selectTaskForPomodoro(task: TaskEntity?) {
        timerJob?.cancel()
        _pomodoro.value = PomodoroState(
            activeTaskId = task?.id,
            activeTaskTitle = task?.title ?: "Foco Livre",
            remainingSeconds = 25 * 60,
            isRunning = false
        )
    }

    fun togglePomodoro() {
        val current = _pomodoro.value
        if (current.isRunning) {
            timerJob?.cancel()
            _pomodoro.value = current.copy(isRunning = false)
        } else {
            _pomodoro.value = current.copy(isRunning = true)
            timerJob = viewModelScope.launch {
                while (_pomodoro.value.remainingSeconds > 0 && _pomodoro.value.isRunning) {
                    delay(1000L)
                    _pomodoro.update { it.copy(remainingSeconds = (it.remainingSeconds - 1).coerceAtLeast(0)) }
                }
                if (_pomodoro.value.remainingSeconds == 0) {
                    completePomodoroSession()
                }
            }
        }
    }

    fun resetPomodoro() {
        timerJob?.cancel()
        _pomodoro.update { it.copy(remainingSeconds = 25 * 60, isRunning = false) }
    }

    private fun completePomodoroSession() {
        val taskId = _pomodoro.value.activeTaskId
        _pomodoro.update { it.copy(isRunning = false, remainingSeconds = 25 * 60) }
        viewModelScope.launch(Dispatchers.IO) {
            addXp(15)
            if (taskId != null) {
                val found = tasks.value.firstOrNull { it.id == taskId }
                if (found != null) {
                    dao.updateTask(found.copy(spentPomodoros = found.spentPomodoros + 1))
                }
            }
        }
    }
}
