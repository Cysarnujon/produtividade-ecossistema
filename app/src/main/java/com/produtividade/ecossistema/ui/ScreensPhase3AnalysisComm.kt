package com.produtividade.ecossistema.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.produtividade.ecossistema.data.*
import kotlin.math.roundToInt

@Composable
fun AnalysisHubScreen(vm: MainViewModel) {
    var tool by remember { mutableStateOf(0) }
    val tools = listOf("Pareto 80/20", "Ishikawa 6M", "SWOT", "PESTEL", "Canvas")

    Column(Modifier.fillMaxSize()) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(tools.indices.toList()) { idx ->
                FilterChip(selected = tool == idx, onClick = { tool = idx }, label = { Text(tools[idx]) })
            }
        }
        Spacer(Modifier.height(10.dp))
        when (tool) {
            0 -> ParetoSection(vm)
            1 -> IshikawaSection(vm)
            2 -> BoardEditorSection(vm, "SWOT", listOf("Forças (S)", "Fraquezas (W)", "Oportunidades (O)", "Ameaças (T)"))
            3 -> BoardEditorSection(vm, "PESTEL", listOf("Político", "Econômico", "Social", "Tecnológico", "Ambiental", "Legal"))
            else -> BoardEditorSection(
                vm,
                "CANVAS",
                listOf("Parcerias-chave", "Atividades-chave", "Recursos-chave", "Proposta de Valor", "Relacionamento", "Canais", "Segmentos", "Estrutura de Custos", "Fontes de Receita")
            )
        }
    }
}

@Composable
private fun ParetoSection(vm: MainViewModel) {
    val items by vm.paretoItems.collectAsState()
    var cause by remember { mutableStateOf("") }
    var freqStr by remember { mutableStateOf("10") }

    val total = items.sumOf { it.frequency }.coerceAtLeast(1.0)
    var running = 0.0
    val enriched = items.map {
        val pct = (it.frequency / total) * 100.0
        running += pct
        Triple(it, pct, running)
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "par_chart") {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("Gráfico de Pareto (80/20)", fontWeight = FontWeight.Bold)
                    Text("Causas até 80% acumulado são prioridade vital", style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(8.dp))
                    if (enriched.isNotEmpty()) {
                        val primary = MaterialTheme.colorScheme.primary
                        val maxFreq = enriched.maxOf { it.first.frequency }.coerceAtLeast(1.0)
                        Canvas(Modifier.fillMaxWidth().height(120.dp)) {
                            val barW = (size.width / enriched.size.coerceAtLeast(1)) * 0.65f
                            val stepX = size.width / enriched.size.coerceAtLeast(1)
                            enriched.forEachIndexed { idx, (item, _, cum) ->
                                val barH = ((item.frequency / maxFreq) * size.height * 0.85).toFloat()
                                val x = idx * stepX + (stepX - barW) / 2f
                                val color = if (cum <= 82.0) primary else Color.Gray
                                drawRect(color = color, topLeft = Offset(x, size.height - barH), size = Size(barW, barH))
                            }
                        }
                    }
                }
            }
        }
        item(key = "par_form") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = cause, onValueChange = { cause = it }, label = { Text("Causa") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = freqStr, onValueChange = { freqStr = it }, label = { Text("Qtd") }, modifier = Modifier.width(74.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                Button(onClick = { vm.addPareto(cause, freqStr.replace(",", ".").toDoubleOrNull() ?: 1.0); cause = "" }) { Text("+") }
            }
        }
        items(enriched, key = { "par_${it.first.id}" }) { (item, pct, cum) ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(item.cause, fontWeight = FontWeight.SemiBold)
                        Text("Freq: ${item.frequency} (${String.format("%.1f", pct)}%) • Acum: ${String.format("%.1f", cum)}%", style = MaterialTheme.typography.bodySmall)
                    }
                    if (cum <= 82.0) {
                        Badge(containerColor = MaterialTheme.colorScheme.primary) {
                            Text("80%", color = Color.White, modifier = Modifier.padding(horizontal = 5.dp))
                        }
                    }
                    IconButton(onClick = { vm.deletePareto(item) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                }
            }
        }
    }
}

@Composable
private fun IshikawaSection(vm: MainViewModel) {
    val items by vm.ishikawaItems.collectAsState()
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "ishi_hdr") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Ishikawa (6M) & 5 Porquês", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                FilledTonalButton(onClick = { showAdd = true }) { Text("+ Análise") }
            }
        }
        items(items, key = { "ishi_${it.id}" }) { i ->
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("[${i.category6M}] ${i.problem}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { vm.deleteIshikawa(i) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                    }
                    Text("Causa: ${i.cause}", style = MaterialTheme.typography.bodySmall)
                    Text("5 Porquês: ${listOf(i.why1, i.why2, i.why3, i.why4, i.why5).filter { it.isNotBlank() }.joinToString(" ➔ ")}", style = MaterialTheme.typography.bodySmall)
                    Text("Causa raiz: ${i.rootCause}", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    if (showAdd) {
        var problem by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf("Método") }
        var cause by remember { mutableStateOf("") }
        var w1 by remember { mutableStateOf("") }
        var w2 by remember { mutableStateOf("") }
        var w3 by remember { mutableStateOf("") }
        var w4 by remember { mutableStateOf("") }
        var w5 by remember { mutableStateOf("") }
        var root by remember { mutableStateOf("") }
        val cats6M = listOf("Método", "Máquina", "Mão de obra", "Material", "Medição", "Meio ambiente")

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Nova Análise 6M + 5 Porquês") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    OutlinedTextField(value = problem, onValueChange = { problem = it }, label = { Text("Problema") }, singleLine = true)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        items(cats6M) { m -> FilterChip(selected = cat == m, onClick = { cat = m }, label = { Text(m) }) }
                    }
                    OutlinedTextField(value = cause, onValueChange = { cause = it }, label = { Text("Causa aparente") }, singleLine = true)
                    OutlinedTextField(value = w1, onValueChange = { w1 = it }, label = { Text("1º Por quê?") }, singleLine = true)
                    OutlinedTextField(value = w2, onValueChange = { w2 = it }, label = { Text("2º Por quê?") }, singleLine = true)
                    OutlinedTextField(value = w3, onValueChange = { w3 = it }, label = { Text("3º Por quê?") }, singleLine = true)
                    OutlinedTextField(value = w4, onValueChange = { w4 = it }, label = { Text("4º Por quê?") }, singleLine = true)
                    OutlinedTextField(value = w5, onValueChange = { w5 = it }, label = { Text("5º Por quê?") }, singleLine = true)
                    OutlinedTextField(value = root, onValueChange = { root = it }, label = { Text("Causa Raiz") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = { vm.addIshikawa(problem, cat, cause, w1, w2, w3, w4, w5, root); showAdd = false }) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun BoardEditorSection(vm: MainViewModel, boardType: String, fieldLabels: List<String>) {
    val boards by vm.strategyBoards.collectAsState()
    val existing = boards.firstOrNull { it.boardType == boardType } ?: StrategyBoardEntity(boardType = boardType, title = boardType)

    var title by remember(existing) { mutableStateOf(existing.title) }
    val values = remember(existing) {
        mutableStateListOf(existing.b1, existing.b2, existing.b3, existing.b4, existing.b5, existing.b6, existing.b7, existing.b8, existing.b9)
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "brd_${boardType}_hdr") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(boardType, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Button(onClick = {
                    vm.saveStrategyBoard(
                        StrategyBoardEntity(
                            boardType = boardType, title = title,
                            b1 = values[0], b2 = values[1], b3 = values[2], b4 = values[3],
                            b5 = values[4], b6 = values[5], b7 = values[6], b8 = values[7], b9 = values[8]
                        )
                    )
                }) { Text("Salvar (+5 XP)") }
            }
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título / Contexto") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        items(fieldLabels.indices.toList(), key = { "brd_${boardType}_$it" }) { idx ->
            OutlinedTextField(
                value = values[idx],
                onValueChange = { values[idx] = it },
                label = { Text(fieldLabels[idx]) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
        }
    }
}

@Composable
fun CommunicationHubScreen(vm: MainViewModel) {
    var tool by remember { mutableStateOf(0) }
    val tools = listOf("PAS", "Storytelling", "Slides", "Infográfico", "Mapa Mental", "Outline", "Nuvem Palavras")

    Column(Modifier.fillMaxSize()) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(tools.indices.toList()) { idx ->
                FilterChip(selected = tool == idx, onClick = { tool = idx }, label = { Text(tools[idx]) })
            }
        }
        Spacer(Modifier.height(10.dp))
        when (tool) {
            0 -> BoardEditorSection(vm, "PAS", listOf("Problema (P)", "Agitação (A)", "Solução (S)"))
            1 -> BoardEditorSection(vm, "STORYTELLING", listOf("Ato 1 — Contexto / Chamado", "Ato 2 — Conflito / Jornada", "Ato 3 — Transformação / Fecho"))
            2 -> CommListSection(vm, "SLIDE", "Slides (com tempo total)", true)
            3 -> CommListSection(vm, "INFO", "Blocos de Infográfico", false)
            4 -> CommListSection(vm, "MINDMAP", "Mapa Mental (Ramos)", false)
            5 -> CommListSection(vm, "OUTLINE", "Outline (1, 1.1, 1.1.1)", false)
            else -> WordCloudSection(vm)
        }
    }
}

@Composable
private fun CommListSection(vm: MainViewModel, kind: String, heading: String, withMinutes: Boolean) {
    val all by vm.commItems.collectAsState()
    val filtered = all.filter { it.kind == kind }
    var title by remember { mutableStateOf("") }
    var group by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf("") }
    var mins by remember { mutableStateOf("2") }

    val totalMin = filtered.sumOf { it.minutes }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "comm_${kind}_hdr") {
            Text(if (withMinutes) "$heading • Total: $totalMin min" else heading, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título / Item") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = group, onValueChange = { group = it }, label = { Text(if (kind == "OUTLINE") "Nível (1.1)" else "Grupo/Ramo") }, modifier = Modifier.weight(1f), singleLine = true)
                if (withMinutes) {
                    OutlinedTextField(value = mins, onValueChange = { mins = it }, label = { Text("Min") }, modifier = Modifier.width(74.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = detail, onValueChange = { detail = it }, label = { Text("Conteúdo / Sub-ramos") }, modifier = Modifier.weight(1f), singleLine = true)
                Button(onClick = {
                    vm.addCommItem(kind, title, group, detail, mins.toIntOrNull() ?: 2)
                    title = ""; detail = ""
                }) { Text("+") }
            }
        }
        items(filtered, key = { "ci_${it.id}" }) { item ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(if (item.parentOrGroup.isNotBlank()) "[${item.parentOrGroup}] ${item.title}" else item.title, fontWeight = FontWeight.SemiBold)
                        if (item.detail.isNotBlank()) Text(item.detail, style = MaterialTheme.typography.bodySmall)
                        if (withMinutes) Text("Duração: ${item.minutes} min", style = MaterialTheme.typography.labelSmall)
                    }
                    IconButton(onClick = { vm.deleteCommItem(item) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                }
            }
        }
    }
}

@Composable
private fun WordCloudSection(vm: MainViewModel) {
    val notes by vm.notes.collectAsState()
    val tasks by vm.tasks.collectAsState()
    var customText by remember { mutableStateOf("") }
    var useEcosystemData by remember { mutableStateOf(true) }

    val sourceText = if (useEcosystemData) {
        (notes.map { "${it.title} ${it.content} ${it.tags}" } + tasks.map { it.title }).joinToString(" ")
    } else {
        customText
    }

    val stopWords = setOf("para", "como", "mais", "com", "que", "das", "dos", "uma", "por", "sem", "nos", "nas", "pelo", "pela", "sobre")
    val freqMap = remember(sourceText) {
        sourceText.lowercase()
            .replace(Regex("[^a-zà-ú0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 4 && it !in stopWords }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(15)
    }
    val maxCount = freqMap.maxOfOrNull { it.value }?.coerceAtLeast(1) ?: 1

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "wc_hdr") {
            Text("Nuvem de Palavras (Peso & Barras)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = useEcosystemData, onClick = { useEcosystemData = true }, label = { Text("Das Notas & Tarefas") })
                FilterChip(selected = !useEcosystemData, onClick = { useEcosystemData = false }, label = { Text("Texto livre") })
            }
            if (!useEcosystemData) {
                OutlinedTextField(value = customText, onValueChange = { customText = it }, label = { Text("Cole ou digite um texto") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            }
        }
        items(freqMap, key = { "wc_${it.key}" }) { (word, count) ->
            val ratio = count.toFloat() / maxCount.toFloat()
            val suggestedPt = (12 + (ratio * 18)).roundToInt()
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(word, fontWeight = FontWeight.Bold)
                        Text("${count}x • tam. ${suggestedPt}pt", style = MaterialTheme.typography.labelSmall)
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(progress = { ratio }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}
