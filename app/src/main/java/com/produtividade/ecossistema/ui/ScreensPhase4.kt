package com.produtividade.ecossistema.ui

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.produtividade.ecossistema.data.*

@Composable
fun HomeProductHubScreen(vm: MainViewModel) {
    var tool by remember { mutableStateOf(0) }
    val tools = listOf("Minimalismo", "Ficha Técnica", "Backup / Exportar")

    Column(Modifier.fillMaxSize()) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(tools.indices.toList()) { idx ->
                FilterChip(selected = tool == idx, onClick = { tool = idx }, label = { Text(tools[idx]) })
            }
        }
        Spacer(Modifier.height(10.dp))
        when (tool) {
            0 -> MinimalismSection(vm)
            1 -> TechSheetSection(vm)
            else -> BackupExportSection(vm)
        }
    }
}

@Composable
private fun MinimalismSection(vm: MainViewModel) {
    val items by vm.minimalismItems.collectAsState()
    var filter by remember { mutableStateOf("Todos") }
    var showAdd by remember { mutableStateOf(false) }

    val sellTotal = items.filter { it.decision == "Vender" }.sumOf { it.estimatedValue }
    val filtered = if (filter == "Todos") items else items.filter { it.decision == filter }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "min_hdr") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Minimalismo (Inventário)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Potencial de venda: ${formatBrl(sellTotal)}", style = MaterialTheme.typography.bodySmall)
                }
                FilledTonalButton(onClick = { showAdd = true }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text("Item")
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("Todos", "Manter", "Doar", "Vender", "Descartar", "Vendido")) { d ->
                    FilterChip(selected = filter == d, onClick = { filter = d }, label = { Text(d) })
                }
            }
        }
        items(filtered, key = { "min_${it.id}" }) { m ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${m.itemName} (${m.decision})", fontWeight = FontWeight.Bold)
                            Text("${m.categoryName} • Est.: ${formatBrl(m.estimatedValue)}", style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { vm.deleteMinimalismItem(m) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                    }
                    if (m.decision == "Vender" && m.estimatedValue > 0.0) {
                        TextButton(onClick = { vm.sellMinimalismToFinance(m) }) {
                            Text("Vendido! Lançar receita no Contas v4 (+15 XP)")
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf("Casa") }
        var decision by remember { mutableStateOf("Vender") }
        var valStr by remember { mutableStateOf("0") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Novo Item (Minimalismo)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Item") }, singleLine = true)
                    OutlinedTextField(value = cat, onValueChange = { cat = it }, label = { Text("Categoria") }, singleLine = true)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Manter", "Doar", "Vender", "Descartar")) { d ->
                            FilterChip(selected = decision == d, onClick = { decision = d }, label = { Text(d) })
                        }
                    }
                    OutlinedTextField(
                        value = valStr,
                        onValueChange = { valStr = it },
                        label = { Text("Valor estimado R$") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.addMinimalismItem(name, cat, decision, valStr.replace(",", ".").toDoubleOrNull() ?: 0.0)
                    showAdd = false
                }) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun TechSheetSection(vm: MainViewModel) {
    val sheets by vm.techSheets.collectAsState()
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "ts_hdr") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Ficha Técnica (Custo & Preço)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                FilledTonalButton(onClick = { showAdd = true }) { Text("+ Ficha") }
            }
        }
        items(sheets, key = { "ts_${it.id}" }) { s ->
            val unitCost = if (s.portions > 0) s.totalCost / s.portions else s.totalCost
            val suggestedPrice = unitCost * (1.0 + (s.markupPercent / 100.0))
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(s.productName, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { vm.deleteTechSheet(s) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                    }
                    Text("Insumos: ${s.ingredientsSummary}", style = MaterialTheme.typography.bodySmall)
                    Text("Custo total: ${formatBrl(s.totalCost)} • Rendimento: ${s.portions} porções", style = MaterialTheme.typography.bodySmall)
                    Text(
                        "Custo/porção: ${formatBrl(unitCost)} ➔ Preço sugerido (+${s.markupPercent.toInt()}%): ${formatBrl(suggestedPrice)}",
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var portionsStr by remember { mutableStateOf("10") }
        var costStr by remember { mutableStateOf("50.00") }
        var markupStr by remember { mutableStateOf("100") }
        var ingredients by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Nova Ficha Técnica") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Produto / Receita") }, singleLine = true)
                    OutlinedTextField(value = ingredients, onValueChange = { ingredients = it }, label = { Text("Ingredientes / Insumos") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = portionsStr, onValueChange = { portionsStr = it }, label = { Text("Porções") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = costStr, onValueChange = { costStr = it }, label = { Text("Custo Total") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                    }
                    OutlinedTextField(value = markupStr, onValueChange = { markupStr = it }, label = { Text("Margem / Markup (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.addTechSheet(
                        name,
                        portionsStr.toIntOrNull() ?: 1,
                        costStr.replace(",", ".").toDoubleOrNull() ?: 0.0,
                        markupStr.replace(",", ".").toDoubleOrNull() ?: 100.0,
                        ingredients
                    )
                    showAdd = false
                }) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun BackupExportSection(vm: MainViewModel) {
    val context = LocalContext.current
    var preview by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Backup & Exportação do Ecossistema", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Gere um relatório completo com Contas Pessoais v4.0, Metas, Tarefas e Notas para salvar no Drive, WhatsApp ou E-mail.", style = MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { preview = vm.buildBackupReportText() }) { Text("Gerar Backup") }
            FilledTonalButton(onClick = {
                val text = preview.ifBlank { vm.buildBackupReportText() }
                preview = text
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Backup Ecossistema Produtividade")
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                context.startActivity(Intent.createChooser(intent, "Exportar Backup"))
            }) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Compartilhar")
            }
        }
        if (preview.isNotBlank()) {
            OutlinedCard(Modifier.fillMaxWidth().weight(1f)) {
                LazyColumn(Modifier.padding(12.dp)) {
                    item(key = "bk_txt") {
                        Text(preview, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun ListsAndCategoriesHubScreen(vm: MainViewModel) {
    var tool by remember { mutableStateOf(0) }
    val tools = listOf("Listas & Checklist", "Categorias & Tópicos", "Bullet Journal", "Roadmap")

    Column(Modifier.fillMaxSize()) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(tools.indices.toList()) { idx ->
                FilterChip(selected = tool == idx, onClick = { tool = idx }, label = { Text(tools[idx]) })
            }
        }
        Spacer(Modifier.height(10.dp))
        when (tool) {
            0 -> CustomListsSection(vm)
            1 -> CategoriesAndTopicsSection(vm)
            2 -> BulletJournalSection(vm)
            else -> RoadmapSection(vm)
        }
    }
}

@Composable
private fun CustomListsSection(vm: MainViewModel) {
    val items by vm.customListItems.collectAsState()
    var listName by remember { mutableStateOf("Checklist Viagem") }
    var itemText by remember { mutableStateOf("") }
    var isChecklist by remember { mutableStateOf(true) }

    val availableLists = (items.map { it.listName } + listOf("Checklist Viagem", "Compras", "Filmes", "Ideias")).distinct()
    val currentItems = items.filter { it.listName == listName }
    val doneCount = currentItems.count { it.isDone }
    val pct = if (currentItems.isNotEmpty()) (doneCount * 100) / currentItems.size else 0

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "cl_hdr") {
            Text("Listas & Checklist ($pct% concluído)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(availableLists) { name ->
                    FilterChip(selected = listName == name, onClick = { listName = name }, label = { Text(name) })
                }
            }
            LinearProgressIndicator(progress = { pct / 100f }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = isChecklist, onCheckedChange = { isChecklist = it })
                Text("Modo Checklist")
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = itemText, onValueChange = { itemText = it }, label = { Text("Novo item em $listName") }, modifier = Modifier.weight(1f), singleLine = true)
                Button(onClick = { vm.addCustomListItem(listName, itemText, isChecklist); itemText = "" }) { Text("+") }
            }
        }
        items(currentItems, key = { "cl_${it.id}" }) { item ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = item.isDone, onCheckedChange = { vm.toggleCustomListItem(item) })
                    Text(item.itemText, Modifier.weight(1f))
                    TextButton(onClick = { vm.convertListItemToTask(item) }) { Text("Virar Tarefa") }
                    IconButton(onClick = { vm.deleteCustomListItem(item) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                }
            }
        }
    }
}

@Composable
private fun CategoriesAndTopicsSection(vm: MainViewModel) {
    val cats by vm.categories.collectAsState()
    val tasks by vm.tasks.collectAsState()
    val topics by vm.studyTopics.collectAsState()
    var newCat by remember { mutableStateOf("") }
    var topicTxt by remember { mutableStateOf("") }
    var subtopicTxt by remember { mutableStateOf("") }
    var topicCat by remember { mutableStateOf("Estudo") }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "cat_hdr") {
            Text("Categorias Globais (com contagem)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = newCat, onValueChange = { newCat = it }, label = { Text("Nova categoria") }, modifier = Modifier.weight(1f), singleLine = true)
                Button(onClick = { vm.addCategory(newCat); newCat = "" }) { Text("+") }
            }
        }
        items(cats, key = { "cat_${it.id}" }) { c ->
            val count = tasks.count { it.categoryName == c.name }
            OutlinedCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${c.name} ($count tarefas)", Modifier.weight(1f), fontWeight = FontWeight.Medium)
                    IconButton(onClick = { vm.deleteCategory(c) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                }
            }
        }
        item(key = "top_hdr") {
            HorizontalDivider(Modifier.padding(vertical = 4.dp))
            Text("Tópicos & Subcategorias", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = topicCat, onValueChange = { topicCat = it }, label = { Text("Categoria") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = topicTxt, onValueChange = { topicTxt = it }, label = { Text("Tópico") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = subtopicTxt, onValueChange = { subtopicTxt = it }, label = { Text("Subtópico / Subcategoria") }, modifier = Modifier.weight(1f), singleLine = true)
                Button(onClick = { vm.addStudyTopic(topicCat, topicTxt, subtopicTxt); topicTxt = ""; subtopicTxt = "" }) { Text("+") }
            }
        }
        items(topics, key = { "top_${it.id}" }) { t ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = t.isDone, onCheckedChange = { vm.toggleStudyTopic(t) })
                    Column(Modifier.weight(1f)) {
                        Text("${t.categoryName}: ${t.topic}", fontWeight = FontWeight.SemiBold)
                        if (t.subtopic.isNotBlank()) Text("Subtópico: ${t.subtopic}", style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { vm.deleteStudyTopic(t) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                }
            }
        }
    }
}

@Composable
private fun BulletJournalSection(vm: MainViewModel) {
    val entries by vm.bulletEntries.collectAsState()
    var symbol by remember { mutableStateOf("•") }
    var text by remember { mutableStateOf("") }
    val counts = entries.groupingBy { it.symbol }.eachCount()

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "bj_hdr") {
            Text("Bullet Journal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("• Tarefa (${counts["•"] ?: 0})  o Evento (${counts["o"] ?: 0})  - Nota (${counts["-"] ?: 0})  x Feito (${counts["x"] ?: 0})  > Migrado (${counts[">"] ?: 0})", style = MaterialTheme.typography.labelSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("•", "o", "-", "x", ">").forEach { s ->
                    FilterChip(selected = symbol == s, onClick = { symbol = s }, label = { Text(s) })
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Registro rápido") }, modifier = Modifier.weight(1f), singleLine = true)
                Button(onClick = { vm.addBullet(symbol, text); text = "" }) { Text("+") }
            }
        }
        items(entries, key = { "bj_${it.id}" }) { b ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalButton(onClick = { vm.cycleBulletSymbol(b) }, modifier = Modifier.width(52.dp)) { Text(b.symbol) }
                    Spacer(Modifier.width(10.dp))
                    Text(b.text, Modifier.weight(1f))
                    IconButton(onClick = { vm.deleteBullet(b) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                }
            }
        }
    }
}

@Composable
private fun RoadmapSection(vm: MainViewModel) {
    val items by vm.roadmapItems.collectAsState()
    var title by remember { mutableStateOf("") }
    var quarter by remember { mutableStateOf("T1") }
    var monthLabel by remember { mutableStateOf("") }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "rm_hdr") {
            Text("Roadmap & Cronograma por Trimestre", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("T1", "T2", "T3", "T4").forEach { q ->
                    FilterChip(selected = quarter == q, onClick = { quarter = q }, label = { Text(q) })
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Projeto / Marco") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = monthLabel, onValueChange = { monthLabel = it }, label = { Text("Mês") }, modifier = Modifier.width(86.dp), singleLine = true)
                Button(onClick = { vm.addRoadmapItem(title, quarter, monthLabel); title = ""; monthLabel = "" }) { Text("+") }
            }
        }
        items(items, key = { "rm_${it.id}" }) { r ->
            ElevatedCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("[${r.quarter} • ${r.monthLabel}] ${r.projectTitle}", fontWeight = FontWeight.SemiBold)
                        Text("Situação: ${r.status} (toque para alternar)", style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { vm.cycleRoadmapStatus(r) }) { Text(r.status) }
                    IconButton(onClick = { vm.deleteRoadmapItem(r) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                }
            }
        }
    }
}

@Composable
fun VisionAndGoalMapSection(vm: MainViewModel) {
    val profile by vm.selfProfile.collectAsState()
    val goals by vm.goalsWithProgress.collectAsState()
    val tasks by vm.tasks.collectAsState()
    val cards by vm.visionCards.collectAsState()

    var area by remember { mutableStateOf("") }
    var vision by remember { mutableStateOf("") }
    var horizon by remember { mutableStateOf("12 meses") }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "gm_tree") {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Mapa dos Objetivos (Encadeamento)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Propósito (Ikigai): ${profile.ikigaiPurpose.ifBlank { "Defina no Ikigai" }}", fontWeight = FontWeight.SemiBold)
                    goals.take(5).forEach { g ->
                        val nextTask = tasks.firstOrNull { it.goalId == g.goal.id && it.status != "DONE" }?.title ?: "Sem ação pendente"
                        Text("➔ Objetivo: ${g.goal.objectiveTitle} | Meta: ${g.goal.title} (${g.progressPercent}%) ➔ Próxima ação: $nextTask", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        item(key = "vb_hdr") {
            Text("Quadro de Visão (Vision Board)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Área") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = horizon, onValueChange = { horizon = it }, label = { Text("Prazo") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = vision, onValueChange = { vision = it }, label = { Text("Visão desejada") }, modifier = Modifier.weight(1f), singleLine = true)
                Button(onClick = { vm.addVisionCard(area, vision, horizon); area = ""; vision = "" }) { Text("+") }
            }
        }
        items(cards, key = { "vc_${it.id}" }) { c ->
            ElevatedCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${c.area} • ${c.horizon}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(c.visionText, style = MaterialTheme.typography.bodyMedium)
                    }
                    IconButton(onClick = { vm.deleteVisionCard(c) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                }
            }
        }
    }
}
