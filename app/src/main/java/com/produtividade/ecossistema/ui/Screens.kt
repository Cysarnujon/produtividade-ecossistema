package com.produtividade.ecossistema.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.produtividade.ecossistema.data.*
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt

private val ptBrFormatter: NumberFormat = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
fun formatBrl(value: Double): String = ptBrFormatter.format(value)

@Composable
fun TodayScreen(vm: MainViewModel) {
    val tasks by vm.tasks.collectAsState()
    val habits by vm.habits.collectAsState()
    val events by vm.events.collectAsState()
    val stats by vm.userStats.collectAsState()
    val finance by vm.monthlyFinanceSummary.collectAsState()
    val flashcards by vm.flashcards.collectAsState()
    val countdowns by vm.countdowns.collectAsState()

    val today = LocalDate.now().toEpochDay()
    val openTasks = tasks.filter { it.status != "DONE" }
    val overdueTasks = openTasks.filter { (it.dueDateEpochDay ?: today) < today }
    val ivyLeeTasks = openTasks.filter { it.isIvyLee }.take(6)
    val todayReminders = events.filter { !it.isDone && it.epochDay <= today }
    val dueFlashcardsCount = flashcards.count { it.nextReviewEpochDay <= today }
    val nextCountdown = countdowns.firstOrNull { it.targetEpochDay >= today }

    val level = (stats.xpTotal / 100) + 1
    val xpInLevel = stats.xpTotal % 100

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "today_header") {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Painel de Hoje", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Nível $level • ${stats.xpTotal} XP (Missões)", style = MaterialTheme.typography.bodyMedium)
                        }
                        Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(progress = { xpInLevel / 100f }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MetricPill("Abertas", "${openTasks.size}")
                        MetricPill("Atrasadas", "${overdueTasks.size}")
                        MetricPill("Cards hoje", "$dueFlashcardsCount")
                        MetricPill("Saldo mês", formatBrl(finance.saldoMes))
                    }
                    if (nextCountdown != null) {
                        Spacer(Modifier.height(6.dp))
                        val daysLeft = nextCountdown.targetEpochDay - today
                        Text("Próximo marco: ${nextCountdown.title} (em $daysLeft dias)", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        item(key = "today_ivy_header") { Text("Ivy Lee — Top 6 do Dia", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        if (ivyLeeTasks.isEmpty()) {
            item(key = "today_ivy_empty") { Text("Nenhuma tarefa marcada para o Ivy Lee hoje.", style = MaterialTheme.typography.bodySmall) }
        } else {
            items(ivyLeeTasks, key = { "task_${it.id}" }) { task ->
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = false, onCheckedChange = { vm.setTaskStatus(task, "DONE") })
                        Column(Modifier.weight(1f)) {
                            Text(task.title, fontWeight = FontWeight.SemiBold)
                            Text("${task.categoryName} • P${task.priority}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        item(key = "today_habits_header") { Text("Hábitos Diários", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(habits, key = { "habit_${it.id}" }) { habit ->
            val doneToday = habit.lastCompletedEpochDay == today
            OutlinedCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = doneToday, onCheckedChange = { vm.toggleHabitToday(habit) })
                    Column(Modifier.weight(1f)) {
                        Text(habit.name, fontWeight = FontWeight.Medium)
                        Text("Sequência: ${habit.streak} dias (+10 XP)", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        item(key = "today_events_header") { Text("Agenda e Lembretes de Hoje (${todayReminders.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(todayReminders, key = { "event_${it.id}" }) { ev ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = ev.isDone, onCheckedChange = { vm.toggleEventDone(ev) })
                    Column(Modifier.weight(1f)) {
                        Text(ev.title, fontWeight = FontWeight.Medium)
                        Text("${ev.kind} • ${ev.timeText}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun ActionScreen(vm: MainViewModel) {
    val tasks by vm.tasks.collectAsState()
    val goals by vm.goalsWithProgress.collectAsState()
    val categories by vm.categories.collectAsState()
    val pomodoro by vm.pomodoro.collectAsState()

    var mode by remember { mutableStateOf(0) }
    var listFilter by remember { mutableStateOf("Todas") }
    var showAddDialog by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Motor de Ação", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            FilledTonalButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Tarefa")
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val modes = listOf("Lista/GTD", "Kanban", "Pomodoro", "ALPEN 60/40", "Gantt")
            items(modes.indices.toList()) { idx ->
                FilterChip(selected = mode == idx, onClick = { mode = idx }, label = { Text(modes[idx]) })
            }
        }
        Spacer(Modifier.height(10.dp))

        when (mode) {
            0 -> {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Todas", "Abertas", "P1 Alta", "2 min", "Concluídas")) { f ->
                        FilterChip(selected = listFilter == f, onClick = { listFilter = f }, label = { Text(f) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                val filtered = tasks.filter { t ->
                    when (listFilter) {
                        "Abertas" -> t.status != "DONE"
                        "P1 Alta" -> t.priority == 1 && t.status != "DONE"
                        "2 min" -> t.isTwoMinuteRule && t.status != "DONE"
                        "Concluídas" -> t.status == "DONE"
                        else -> true
                    }
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filtered, key = { "list_${it.id}" }) { task ->
                        ElevatedCard(Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = task.status == "DONE",
                                    onCheckedChange = { checked -> vm.setTaskStatus(task, if (checked) "DONE" else "TODO") }
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        task.title,
                                        fontWeight = FontWeight.SemiBold,
                                        textDecoration = if (task.status == "DONE") TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    val tags = buildList {
                                        add(task.categoryName)
                                        add("P${task.priority}")
                                        if (task.isTwoMinuteRule) add("2 min")
                                        if (task.isIvyLee) add("Ivy Lee")
                                        if (task.spentPomodoros > 0) add("${task.spentPomodoros} pom.")
                                    }.joinToString(" • ")
                                    Text(tags, style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { vm.toggleIvyLee(task) }) {
                                    Icon(
                                        Icons.Default.Star,
                                        contentDescription = "Ivy Lee",
                                        tint = if (task.isIvyLee) Color(0xFFFFB300) else MaterialTheme.colorScheme.outline
                                    )
                                }
                                IconButton(onClick = {
                                    vm.selectTaskForPomodoro(task)
                                    mode = 2
                                }) {
                                    Icon(Icons.Default.Schedule, contentDescription = "Focar")
                                }
                                IconButton(onClick = { vm.deleteTask(task) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Excluir")
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                val doingCount = tasks.count { it.status == "DOING" }
                Text("Limite WIP Fazendo: $doingCount / 3", style = MaterialTheme.typography.labelLarge, color = if (doingCount > 3) Color.Red else MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf("TODO" to "A Fazer", "DOING" to "Fazendo", "DONE" to "Feito").forEach { (statusCode, title) ->
                        val colTasks = tasks.filter { it.status == statusCode }
                        item(key = "header_$statusCode") {
                            Text("$title (${colTasks.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        items(colTasks, key = { "${statusCode}_${it.id}" }) { task ->
                            OutlinedCard(Modifier.fillMaxWidth()) {
                                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(task.title, Modifier.weight(1f))
                                    if (statusCode != "TODO") {
                                        TextButton(onClick = { vm.setTaskStatus(task, "TODO") }) { Text("A fazer") }
                                    }
                                    if (statusCode != "DOING") {
                                        TextButton(onClick = { vm.setTaskStatus(task, "DOING") }) { Text("Fazendo") }
                                    }
                                    if (statusCode != "DONE") {
                                        TextButton(onClick = { vm.setTaskStatus(task, "DONE") }) { Text("Feito") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                val mins = pomodoro.remainingSeconds / 60
                val secs = pomodoro.remainingSeconds % 60
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(pomodoro.activeTaskTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Text(String.format("%02d:%02d", mins, secs), style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(onClick = { vm.togglePomodoro() }) {
                                Icon(if (pomodoro.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(if (pomodoro.isRunning) "Pausar" else "Iniciar")
                            }
                            OutlinedButton(onClick = { vm.resetPomodoro() }) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Resetar")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Ao finalizar 25 min, você ganha +15 XP nas Missões.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            3 -> AlpenSection(vm)
            else -> GanttSection(vm)
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf(categories.firstOrNull()?.name ?: "Trabalho") }
        var priority by remember { mutableStateOf(1) }
        var twoMin by remember { mutableStateOf(false) }
        var ivy by remember { mutableStateOf(false) }
        var selectedGoalId by remember { mutableStateOf<Long?>(goals.firstOrNull()?.goal?.id) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Nova Tarefa") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título da ação") }, singleLine = true)
                    Text("Prioridade", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1 to "Alta", 2 to "Média", 3 to "Baixa").forEach { (p, lbl) ->
                            FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(lbl) })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { c ->
                            FilterChip(selected = cat == c.name, onClick = { cat = c.name }, label = { Text(c.name) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = twoMin, onCheckedChange = { twoMin = it })
                        Text("Regra dos 2 min")
                        Spacer(Modifier.width(8.dp))
                        Checkbox(checked = ivy, onCheckedChange = { ivy = it })
                        Text("Ivy Lee")
                    }
                    if (goals.isNotEmpty()) {
                        Text("Vincular à Meta:", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(selected = selectedGoalId == null, onClick = { selectedGoalId = null }, label = { Text("Nenhuma") })
                            }
                            items(goals) { g ->
                                FilterChip(
                                    selected = selectedGoalId == g.goal.id,
                                    onClick = { selectedGoalId = g.goal.id },
                                    label = { Text(g.goal.title.take(18)) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.addTask(title, cat, priority, twoMin, ivy, selectedGoalId)
                    showAddDialog = false
                }) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
fun GoalsScreen(vm: MainViewModel) {
    val goals by vm.goalsWithProgress.collectAsState()
    val habits by vm.habits.collectAsState()
    val stats by vm.userStats.collectAsState()

    var subTab by remember { mutableStateOf(0) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var newHabitText by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Estratégia & Propósito", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Nível ${(stats.xpTotal / 100) + 1} • ${stats.xpTotal} XP acumulado", style = MaterialTheme.typography.bodySmall)
            }
            if (subTab == 0) {
                FilledTonalButton(onClick = { showGoalDialog = true }) { Text("+ Meta") }
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val labels = listOf("Metas & Hábitos", "Mapa & Visão", "OKR & KPI", "Roda da Vida", "Ikigai / Maslow / CHA")
            items(labels.indices.toList()) { idx ->
                FilterChip(selected = subTab == idx, onClick = { subTab = idx }, label = { Text(labels[idx]) })
            }
        }
        Spacer(Modifier.height(10.dp))

        when (subTab) {
            0 -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
                    items(goals, key = { "goal_${it.goal.id}" }) { item ->
                        ElevatedCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = item.goal.completed, onCheckedChange = { vm.toggleGoalCompleted(item.goal) })
                                    Column(Modifier.weight(1f)) {
                                        Text(item.goal.title, fontWeight = FontWeight.Bold)
                                        Text("Objetivo: ${item.goal.objectiveTitle} • ${item.goal.categoryName}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { vm.deleteGoal(item.goal) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                                }
                                Text("SMART: ${item.goal.smartSummary}", style = MaterialTheme.typography.bodySmall)
                                Spacer(Modifier.height(6.dp))
                                LinearProgressIndicator(progress = { item.progressPercent / 100f }, modifier = Modifier.fillMaxWidth())
                                Text("${item.progressPercent}% concluído (${item.doneTasksCount}/${item.linkedTasksCount} tarefas)", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    item(key = "goals_habits_header") {
                        HorizontalDivider(Modifier.padding(vertical = 4.dp))
                        Text("Hábitos e Rotina", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = newHabitText,
                                onValueChange = { newHabitText = it },
                                label = { Text("Novo hábito") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            Button(onClick = { vm.addHabit(newHabitText); newHabitText = "" }) { Text("Add") }
                        }
                    }

                    items(habits, key = { "habit_${it.id}" }) { habit ->
                        val doneToday = habit.lastCompletedEpochDay == LocalDate.now().toEpochDay()
                        OutlinedCard(Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = doneToday, onCheckedChange = { vm.toggleHabitToday(habit) })
                                Text(habit.name, Modifier.weight(1f))
                                Text("${habit.streak}d", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            1 -> VisionAndGoalMapSection(vm)
            2 -> OkrKpiSection(vm)
            3 -> LifeWheelRadarSection(vm)
            else -> SelfKnowledgeSection(vm)
        }
    }

    if (showGoalDialog) {
        var title by remember { mutableStateOf("") }
        var obj by remember { mutableStateOf("") }
        var smart by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            title = { Text("Nova Meta SMART") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Meta") })
                    OutlinedTextField(value = obj, onValueChange = { obj = it }, label = { Text("Objetivo Maior") })
                    OutlinedTextField(value = smart, onValueChange = { smart = it }, label = { Text("Critérios SMART / Prazo") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.addGoal(title, obj, "Trabalho", smart)
                    showGoalDialog = false
                }) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { showGoalDialog = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
fun FinanceV4Screen(vm: MainViewModel) {
    val accounts by vm.accountBalances.collectAsState()
    val summary by vm.monthlyFinanceSummary.collectAsState()
    val txs by vm.transactions.collectAsState()
    val stats by vm.userStats.collectAsState()
    val year by vm.selectedYear.collectAsState()
    val month by vm.selectedMonth.collectAsState()

    var showAddTx by remember { mutableStateOf(false) }
    var showAddAccount by remember { mutableStateOf(false) }

    val monthTxs = txs.filter { it.year == year && it.month == month }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "fin_header") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Contas Pessoais v4.0", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Mês ${String.format("%02d", month)}/$year", style = MaterialTheme.typography.bodyMedium)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = { showAddAccount = true }) { Text("+ Conta") }
                    FilledTonalButton(onClick = { showAddTx = true }) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Text("Lançar")
                    }
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items((1..12).toList()) { m ->
                    FilterChip(
                        selected = m == month,
                        onClick = { vm.setMonthYear(year, m) },
                        label = { Text(String.format("%02d", m)) }
                    )
                }
            }
        }

        item(key = "fin_accounts") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(accounts, key = { it.account.code }) { acc ->
                    ElevatedCard(Modifier.width(145.dp)) {
                        Column(Modifier.padding(12.dp)) {
                            Text("${acc.account.code} • ${acc.account.name}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(formatBrl(acc.currentBalance), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            if (acc.account.kind == "CARTAO") {
                                Text("Limite: ${formatBrl(acc.account.cardLimit)}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        item(key = "fin_summary") {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Relatório Mensal & Orçamento (${summary.budgetTargetPercent.toInt()}%)", fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("(+) Receitas:"); Text(formatBrl(summary.receitas), fontWeight = FontWeight.SemiBold)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("(-) Despesas:"); Text(formatBrl(summary.despesas), fontWeight = FontWeight.SemiBold)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Outros (501-503):"); Text(formatBrl(summary.outros))
                    }
                    HorizontalDivider()
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("(=) Saldo do Mês:", fontWeight = FontWeight.Bold)
                        Text(formatBrl(summary.saldoMes), fontWeight = FontWeight.Bold)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Acumulado:")
                        Text(formatBrl(summary.saldoAcumulado), fontWeight = FontWeight.SemiBold)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Saldo para despesas (${summary.budgetTargetPercent.toInt()}%):")
                        Text(
                            formatBrl(summary.saldoParaDespesas),
                            fontWeight = FontWeight.Bold,
                            color = if (summary.saldoParaDespesas < 0) Color.Red else MaterialTheme.colorScheme.primary
                        )
                    }
                    val ratio = if (summary.receitas > 0) (summary.despesas / (summary.receitas * (summary.budgetTargetPercent / 100.0))).toFloat().coerceIn(0f, 1f) else 0f
                    LinearProgressIndicator(progress = { ratio }, modifier = Modifier.fillMaxWidth())
                    Text("Comprometido: ${String.format("%.1f", summary.percentGasto)}% da receita • Meta: ${stats.budgetTargetPercent.toInt()}%", style = MaterialTheme.typography.labelSmall)
                    Slider(
                        value = stats.budgetTargetPercent.toFloat(),
                        onValueChange = { vm.updateBudgetTarget((it / 5f).roundToInt() * 5.0) },
                        valueRange = 20f..90f
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = stats.includeFutureInReport, onCheckedChange = { vm.toggleIncludeFuture(it) })
                        Spacer(Modifier.width(6.dp))
                        Text("Incluir futuros (A2)", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = stats.includeOthersInBalance, onCheckedChange = { vm.toggleIncludeOthers(it) })
                        Spacer(Modifier.width(6.dp))
                        Text("Incluir Outros no saldo (A3)", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        item(key = "fin_tx_header") { Text("Lançamentos do mês (${monthTxs.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(monthTxs, key = { "tx_${it.id}" }) { tx ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${tx.categoryGroup} • ${tx.itemName}", fontWeight = FontWeight.SemiBold)
                        Text("${tx.accountCode} • ${tx.situation} • ${tx.description}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        formatBrl(tx.amount),
                        fontWeight = FontWeight.Bold,
                        color = if (tx.type == "RECEITA") Color(0xFF1E6F5C) else Color(0xFFB00020)
                    )
                    IconButton(onClick = { vm.deleteTransaction(tx) }) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                    }
                }
            }
        }
    }

    if (showAddTx) {
        var type by remember { mutableStateOf("DESPESA") }
        var accountCode by remember { mutableStateOf("CB1") }
        var situation by remember { mutableStateOf("PAGO") }
        var categoryGroup by remember { mutableStateOf("705 casa") }
        var itemName by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var amountStr by remember { mutableStateOf("") }

        val categoriesForType = when (type) {
            "RECEITA" -> listOf("601 recebimentos")
            "OUTROS" -> listOf("501 transferências", "502 investimentos", "503 aquisições")
            else -> listOf("701 financeiro", "702 saúde", "703 tecnologia", "704 transporte", "705 casa", "706 lazer", "707 viagem", "708 trabalho", "709 estudo")
        }

        AlertDialog(
            onDismissRequest = { showAddTx = false },
            title = { Text("Novo Lançamento") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("RECEITA", "DESPESA", "OUTROS").forEach { t ->
                            FilterChip(selected = type == t, onClick = {
                                type = t
                                situation = if (t == "RECEITA") "RECEBIDO" else "PAGO"
                                categoryGroup = when (t) {
                                    "RECEITA" -> "601 recebimentos"
                                    "OUTROS" -> "501 transferências"
                                    else -> "705 casa"
                                }
                            }, label = { Text(t) })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(accounts) { a ->
                            FilterChip(selected = accountCode == a.account.code, onClick = { accountCode = a.account.code }, label = { Text(a.account.code) })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val sits = if (type == "RECEITA") listOf("RECEBIDO", "A_RECEBER") else listOf("PAGO", "A_PAGAR", "RECEBIDO")
                        items(sits) { s ->
                            FilterChip(selected = situation == s, onClick = { situation = s }, label = { Text(s) })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categoriesForType) { c ->
                            FilterChip(selected = categoryGroup == c, onClick = { categoryGroup = c }, label = { Text(c) })
                        }
                    }
                    OutlinedTextField(value = itemName, onValueChange = { itemName = it }, label = { Text("Item (ex.: supermercado, trabalho)") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Descrição") }, singleLine = true)
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("Valor (ex.: 150.00)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val value = amountStr.replace(",", ".").toDoubleOrNull() ?: 0.0
                    vm.addTransaction(type, accountCode, situation, categoryGroup, itemName, desc, value)
                    showAddTx = false
                }) { Text("Lançar") }
            },
            dismissButton = { TextButton(onClick = { showAddTx = false }) { Text("Cancelar") } }
        )
    }

    if (showAddAccount) {
        var code by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        var kind by remember { mutableStateOf("BANCO") }
        var balStr by remember { mutableStateOf("0") }
        var limStr by remember { mutableStateOf("0") }
        AlertDialog(
            onDismissRequest = { showAddAccount = false },
            title = { Text("Nova Conta / Cartão") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("CAIXA", "BANCO", "CARTAO").forEach { k ->
                            FilterChip(selected = kind == k, onClick = { kind = k }, label = { Text(k) })
                        }
                    }
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Código (ex.: CB3, CC2)") }, singleLine = true)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome (ex.: Inter, C6)") }, singleLine = true)
                    OutlinedTextField(value = balStr, onValueChange = { balStr = it }, label = { Text("Saldo inicial R$") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                    if (kind == "CARTAO") {
                        OutlinedTextField(value = limStr, onValueChange = { limStr = it }, label = { Text("Limite cartão R$") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.addFinanceAccount(
                        code = code,
                        name = name,
                        kind = kind,
                        initialBalance = balStr.replace(",", ".").toDoubleOrNull() ?: 0.0,
                        cardLimit = limStr.replace(",", ".").toDoubleOrNull() ?: 0.0,
                        billingDay = 15
                    )
                    showAddAccount = false
                }) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { showAddAccount = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
fun EcosystemHubScreen(vm: MainViewModel) {
    val events by vm.events.collectAsState()
    var subMode by remember { mutableStateOf(0) }
    var newEventTitle by remember { mutableStateOf("") }
    var newEventTime by remember { mutableStateOf("14:00") }
    var newEventKind by remember { mutableStateOf("AGENDA") }

    val roadmapGroups = listOf(
        "Metas e propósito (100% Ativo)" to "Objetivos, Metas SMART, Missões/XP, OKR, KPI, Roda da Vida (Radar), Ikigai, Maslow, CHA, Regras, Mapa dos Objetivos, Quadro de Visão",
        "Tarefas, listas e tempo (100% Ativo)" to "Hoje, GTD, Regra 2 min, Tarefas com filtros, Kanban, Pomodoro, Ivy Lee, Hábitos, ALPEN 60/40, Gantt, Roadmap, Bullet Journal, Listas/Checklist, Categorias/Tópicos, Agenda, Lembretes, Contagem Regressiva",
        "Projetos e processos (100% Ativo)" to "5W2H (ligado a Tarefas + Contas v4), PDCA, OODA, Kaizen, 5S, Scrum, RACI, Tartaruga, Fluxograma",
        "Análise de problemas (100% Ativo)" to "Pareto 80/20 (gráfico), Ishikawa (6M + 5 Porquês), SWOT, PESTEL, Business Model Canvas",
        "Conhecimento & Comunicação (100% Ativo)" to "Anotações, Zettelkasten, Flashcards (SM-2), PAS, Storytelling, Slides, Infográfico, Mapa Mental, Outline, Nuvem de Palavras",
        "Casa, finanças & Backup (100% Ativo)" to "Contas Pessoais v4.0 (contas, cartões, orçamento personalizável), Minimalismo (ligado a receitas), Ficha Técnica, Backup/Compartilhamento"
    )

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Ecossistema Completo", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val labels = listOf(
                "Zettelkasten & Cards",
                "Listas / Bullet / Roadmap",
                "Casa / Ficha / Backup",
                "Projetos & Processos",
                "Análise (Pareto/SWOT)",
                "Comunicação",
                "Agenda/Lembretes",
                "Contagem Regressiva",
                "Mapa 100% Ativo"
            )
            items(labels.indices.toList()) { idx ->
                FilterChip(selected = subMode == idx, onClick = { subMode = idx }, label = { Text(labels[idx]) })
            }
        }
        Spacer(Modifier.height(10.dp))

        when (subMode) {
            0 -> KnowledgeScreen(vm)
            1 -> ListsAndCategoriesHubScreen(vm)
            2 -> HomeProductHubScreen(vm)
            3 -> ProjectsHubScreen(vm)
            4 -> AnalysisHubScreen(vm)
            5 -> CommunicationHubScreen(vm)
            6 -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                    item(key = "agenda_form") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = newEventKind == "AGENDA", onClick = { newEventKind = "AGENDA" }, label = { Text("Agenda") })
                            FilterChip(selected = newEventKind == "LEMBRETE", onClick = { newEventKind = "LEMBRETE" }, label = { Text("Lembrete") })
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(value = newEventTitle, onValueChange = { newEventTitle = it }, label = { Text("Compromisso / Lembrete") }, modifier = Modifier.weight(1f), singleLine = true)
                            OutlinedTextField(value = newEventTime, onValueChange = { newEventTime = it }, label = { Text("Hora") }, modifier = Modifier.width(90.dp), singleLine = true)
                            Button(onClick = { vm.addEvent(newEventTitle, newEventKind, newEventTime); newEventTitle = "" }) { Text("+") }
                        }
                    }
                    items(events, key = { "ev_${it.id}" }) { ev ->
                        OutlinedCard(Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = ev.isDone, onCheckedChange = { vm.toggleEventDone(ev) })
                                Text("${ev.title} (${ev.kind} • ${ev.timeText})")
                            }
                        }
                    }
                }
            }
            7 -> CountdownSection(vm)
            else -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                    items(roadmapGroups, key = { "group_${it.first}" }) { (group, desc) ->
                        ElevatedCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text(group, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text(desc, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
