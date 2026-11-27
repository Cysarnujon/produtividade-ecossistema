package com.produtividade.ecossistema.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.produtividade.ecossistema.data.*
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun ProjectsHubScreen(vm: MainViewModel) {
    var tool by remember { mutableStateOf(0) }
    val tools = listOf("5W2H", "PDCA/OODA/Kaizen", "5S", "Scrum", "RACI", "Tartaruga & Fluxo")

    Column(Modifier.fillMaxSize()) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(tools.indices.toList()) { idx ->
                FilterChip(selected = tool == idx, onClick = { tool = idx }, label = { Text(tools[idx]) })
            }
        }
        Spacer(Modifier.height(10.dp))
        when (tool) {
            0 -> FiveW2HSection(vm)
            1 -> CyclesSection(vm)
            2 -> FiveSSection(vm)
            3 -> ScrumSection(vm)
            4 -> RaciSection(vm)
            else -> ProcessModelsSection(vm)
        }
    }
}

@Composable
private fun FiveW2HSection(vm: MainViewModel) {
    val items by vm.fiveW2HItems.collectAsState()
    var showAdd by remember { mutableStateOf(false) }
    val totalCost = items.sumOf { it.costAmount }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "5w2h_hdr") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Plano de Ação 5W2H", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Custo total planejado: ${formatBrl(totalCost)}", style = MaterialTheme.typography.bodySmall)
                }
                FilledTonalButton(onClick = { showAdd = true }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text("5W2H")
                }
            }
        }
        items(items, key = { "5w_${it.id}" }) { item ->
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = item.isDone, onCheckedChange = { vm.toggleFiveW2HDone(item) })
                        Text(item.what, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { vm.deleteFiveW2H(item) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                    }
                    Text("Por quê: ${item.why} • Onde: ${item.whereText}", style = MaterialTheme.typography.bodySmall)
                    Text("Quando: ${item.whenText} • Quem: ${item.who}", style = MaterialTheme.typography.bodySmall)
                    Text("Como: ${item.how} • Quanto: ${formatBrl(item.costAmount)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                    TextButton(onClick = { vm.sendFiveW2HToEcosystem(item) }) {
                        Text("Enviar para Tarefas + Contas v4 (+10 XP)")
                    }
                }
            }
        }
    }

    if (showAdd) {
        var what by remember { mutableStateOf("") }
        var why by remember { mutableStateOf("") }
        var where by remember { mutableStateOf("") }
        var whenTxt by remember { mutableStateOf("") }
        var who by remember { mutableStateOf("Eu") }
        var how by remember { mutableStateOf("") }
        var cost by remember { mutableStateOf("0") }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Novo Plano 5W2H") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = what, onValueChange = { what = it }, label = { Text("O quê (What)") }, singleLine = true)
                    OutlinedTextField(value = why, onValueChange = { why = it }, label = { Text("Por quê (Why)") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = where, onValueChange = { where = it }, label = { Text("Onde") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = whenTxt, onValueChange = { whenTxt = it }, label = { Text("Quando") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = who, onValueChange = { who = it }, label = { Text("Quem") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = cost, onValueChange = { cost = it }, label = { Text("Quanto R$") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                    }
                    OutlinedTextField(value = how, onValueChange = { how = it }, label = { Text("Como (How)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.addFiveW2H(what, why, where, whenTxt, who, how, cost.replace(",", ".").toDoubleOrNull() ?: 0.0)
                    showAdd = false
                }) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun CyclesSection(vm: MainViewModel) {
    val cycles by vm.improvementCycles.collectAsState()
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "cycles_hdr") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("PDCA • OODA • Kaizen", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                FilledTonalButton(onClick = { showAdd = true }) { Text("+ Ciclo") }
            }
        }
        items(cycles, key = { "cyc_${it.id}" }) { c ->
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = c.isDone, onCheckedChange = { vm.toggleCycleDone(c) })
                        Column(Modifier.weight(1f)) {
                            Text("[${c.framework}] ${c.title}", fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { vm.deleteCycle(c) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                    }
                    if (c.framework == "KAIZEN") {
                        val gain = if (c.beforeVal > 0.0) (abs(c.beforeVal - c.afterVal) / c.beforeVal) * 100.0 else 0.0
                        Text("Melhoria: ${c.step1}", style = MaterialTheme.typography.bodySmall)
                        Text("Antes: ${c.beforeVal} ➔ Depois: ${c.afterVal} (Ganho: ${String.format("%.1f", gain)}%)", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    } else {
                        val labels = if (c.framework == "PDCA") listOf("P", "D", "C", "A") else listOf("Obs", "Ori", "Dec", "Agir")
                        Text("${labels[0]}: ${c.step1} | ${labels[1]}: ${c.step2}", style = MaterialTheme.typography.bodySmall)
                        Text("${labels[2]}: ${c.step3} | ${labels[3]}: ${c.step4}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }

    if (showAdd) {
        var fw by remember { mutableStateOf("PDCA") }
        var title by remember { mutableStateOf("") }
        var s1 by remember { mutableStateOf("") }
        var s2 by remember { mutableStateOf("") }
        var s3 by remember { mutableStateOf("") }
        var s4 by remember { mutableStateOf("") }
        var beforeStr by remember { mutableStateOf("60") }
        var afterStr by remember { mutableStateOf("20") }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Novo Ciclo") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("PDCA", "OODA", "KAIZEN").forEach { f ->
                            FilterChip(selected = fw == f, onClick = { fw = f }, label = { Text(f) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título") }, singleLine = true)
                    if (fw == "KAIZEN") {
                        OutlinedTextField(value = s1, onValueChange = { s1 = it }, label = { Text("Ação de melhoria") }, singleLine = true)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(value = beforeStr, onValueChange = { beforeStr = it }, label = { Text("Antes") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                            OutlinedTextField(value = afterStr, onValueChange = { afterStr = it }, label = { Text("Depois") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                        }
                    } else {
                        val l = if (fw == "PDCA") listOf("Plan", "Do", "Check", "Act") else listOf("Observar", "Orientar", "Decidir", "Agir")
                        OutlinedTextField(value = s1, onValueChange = { s1 = it }, label = { Text(l[0]) }, singleLine = true)
                        OutlinedTextField(value = s2, onValueChange = { s2 = it }, label = { Text(l[1]) }, singleLine = true)
                        OutlinedTextField(value = s3, onValueChange = { s3 = it }, label = { Text(l[2]) }, singleLine = true)
                        OutlinedTextField(value = s4, onValueChange = { s4 = it }, label = { Text(l[3]) }, singleLine = true)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.addCycle(fw, title, s1, s2, s3, s4, beforeStr.replace(",", ".").toDoubleOrNull() ?: 0.0, afterStr.replace(",", ".").toDoubleOrNull() ?: 0.0)
                    showAdd = false
                }) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun FiveSSection(vm: MainViewModel) {
    val s by vm.fiveS.collectAsState()
    val avg = (s.seiri + s.seiton + s.seiso + s.seiketsu + s.shitsuke) / 5.0
    val items = listOf(
        Triple("1. Seiri (Utilização)", s.seiri) { v: Int -> vm.updateFiveS(s.copy(seiri = v)) },
        Triple("2. Seiton (Organização)", s.seiton) { v: Int -> vm.updateFiveS(s.copy(seiton = v)) },
        Triple("3. Seiso (Limpeza)", s.seiso) { v: Int -> vm.updateFiveS(s.copy(seiso = v)) },
        Triple("4. Seiketsu (Padronização)", s.seiketsu) { v: Int -> vm.updateFiveS(s.copy(seiketsu = v)) },
        Triple("5. Shitsuke (Disciplina)", s.shitsuke) { v: Int -> vm.updateFiveS(s.copy(shitsuke = v)) }
    )

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "5s_hdr") {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text("Avaliação 5S", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Nota média geral: ${String.format("%.1f", avg)} / 10", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(progress = { (avg / 10.0).toFloat() }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
        items(items, key = { "5s_${it.first}" }) { (label, score, onUpdate) ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(label, fontWeight = FontWeight.SemiBold)
                        Text("$score/10", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(value = score.toFloat(), onValueChange = { onUpdate(it.roundToInt()) }, valueRange = 0f..10f, steps = 9)
                }
            }
        }
    }
}

@Composable
private fun ScrumSection(vm: MainViewModel) {
    val items by vm.scrumItems.collectAsState()
    var title by remember { mutableStateOf("") }
    var ptsStr by remember { mutableStateOf("3") }
    val velocity = items.filter { it.status == "DONE" }.sumOf { it.points }
    val sprintTotal = items.filter { it.status != "BACKLOG" }.sumOf { it.points }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "scrum_hdr") {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text("Scrum — Backlog & Sprint", fontWeight = FontWeight.Bold)
                    Text("Velocidade concluída: $velocity pts (de $sprintTotal pts na Sprint)", style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("História / Item") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = ptsStr, onValueChange = { ptsStr = it }, label = { Text("Pts") }, modifier = Modifier.width(68.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                Button(onClick = { vm.addScrum("Sprint 1", title, ptsStr.toIntOrNull() ?: 3); title = "" }) { Text("+") }
            }
        }
        items(items, key = { "sc_${it.id}" }) { s ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(10.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("${s.title} (${s.points} pts) • ${s.status}", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { vm.deleteScrum(s) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("BACKLOG", "SPRINT", "DONE").forEach { st ->
                            FilterChip(selected = s.status == st, onClick = { vm.moveScrumStatus(s, st) }, label = { Text(st) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RaciSection(vm: MainViewModel) {
    val items by vm.raciItems.collectAsState()
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "raci_hdr") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Matriz RACI", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                FilledTonalButton(onClick = { showAdd = true }) { Text("+ Atividade") }
            }
        }
        items(items, key = { "raci_${it.id}" }) { r ->
            val valid = r.responsible.isNotBlank() && r.accountable.isNotBlank()
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(r.activity, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Badge(containerColor = if (valid) Color(0xFF1E6F5C) else Color(0xFFB00020)) {
                            Text(if (valid) "OK" else "Falta R/A", color = Color.White, modifier = Modifier.padding(horizontal = 6.dp))
                        }
                        IconButton(onClick = { vm.deleteRaci(r) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                    }
                    Text("R: ${r.responsible} | A: ${r.accountable} | C: ${r.consulted} | I: ${r.informed}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    if (showAdd) {
        var act by remember { mutableStateOf("") }
        var r by remember { mutableStateOf("Eu") }
        var a by remember { mutableStateOf("Eu") }
        var c by remember { mutableStateOf("") }
        var i by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Nova Linha RACI") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = act, onValueChange = { act = it }, label = { Text("Atividade") }, singleLine = true)
                    OutlinedTextField(value = r, onValueChange = { r = it }, label = { Text("R - Responsável") }, singleLine = true)
                    OutlinedTextField(value = a, onValueChange = { a = it }, label = { Text("A - Aprovador") }, singleLine = true)
                    OutlinedTextField(value = c, onValueChange = { c = it }, label = { Text("C - Consultado") }, singleLine = true)
                    OutlinedTextField(value = i, onValueChange = { i = it }, label = { Text("I - Informado") }, singleLine = true)
                }
            },
            confirmButton = { Button(onClick = { vm.addRaci(act, r, a, c, i); showAdd = false }) { Text("Salvar") } },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun ProcessModelsSection(vm: MainViewModel) {
    val items by vm.processModels.collectAsState()
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "proc_hdr") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Diagrama Tartaruga & Fluxograma", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                FilledTonalButton(onClick = { showAdd = true }) { Text("+ Passo/Proc.") }
            }
        }
        items(items, key = { "proc_${it.id}" }) { p ->
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("[${p.kind}] ${p.title}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { vm.deleteProcessModel(p) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                    }
                    if (p.kind == "TARTARUGA") {
                        Text("Entradas: ${p.field1} ➔ Saídas: ${p.field2}", style = MaterialTheme.typography.bodySmall)
                        Text("Recursos: ${p.field3} | Métodos: ${p.field4}", style = MaterialTheme.typography.bodySmall)
                        Text("Indicadores: ${p.field5} | Riscos: ${p.field6}", style = MaterialTheme.typography.bodySmall)
                    } else {
                        Text("Etapa: ${p.field1} | Decisão: ${p.field2}", style = MaterialTheme.typography.bodySmall)
                        Text("Sim: ${p.field3} | Não: ${p.field4}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }

    if (showAdd) {
        var kind by remember { mutableStateOf("TARTARUGA") }
        var title by remember { mutableStateOf("") }
        var f1 by remember { mutableStateOf("") }
        var f2 by remember { mutableStateOf("") }
        var f3 by remember { mutableStateOf("") }
        var f4 by remember { mutableStateOf("") }
        var f5 by remember { mutableStateOf("") }
        var f6 by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Novo Processo / Fluxo") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = kind == "TARTARUGA", onClick = { kind = "TARTARUGA" }, label = { Text("Tartaruga") })
                        FilterChip(selected = kind == "FLUXOGRAMA", onClick = { kind = "FLUXOGRAMA" }, label = { Text("Fluxograma") })
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Nome do processo / passo") }, singleLine = true)
                    if (kind == "TARTARUGA") {
                        OutlinedTextField(value = f1, onValueChange = { f1 = it }, label = { Text("Entradas") }, singleLine = true)
                        OutlinedTextField(value = f2, onValueChange = { f2 = it }, label = { Text("Saídas") }, singleLine = true)
                        OutlinedTextField(value = f3, onValueChange = { f3 = it }, label = { Text("Recursos") }, singleLine = true)
                        OutlinedTextField(value = f4, onValueChange = { f4 = it }, label = { Text("Métodos") }, singleLine = true)
                        OutlinedTextField(value = f5, onValueChange = { f5 = it }, label = { Text("Indicadores") }, singleLine = true)
                        OutlinedTextField(value = f6, onValueChange = { f6 = it }, label = { Text("Riscos") }, singleLine = true)
                    } else {
                        OutlinedTextField(value = f1, onValueChange = { f1 = it }, label = { Text("Tipo (Início/Ação/Decisão)") }, singleLine = true)
                        OutlinedTextField(value = f2, onValueChange = { f2 = it }, label = { Text("Condição / Descrição") }, singleLine = true)
                        OutlinedTextField(value = f3, onValueChange = { f3 = it }, label = { Text("Próximo (ou Sim)") }, singleLine = true)
                        OutlinedTextField(value = f4, onValueChange = { f4 = it }, label = { Text("Se Não") }, singleLine = true)
                    }
                }
            },
            confirmButton = { Button(onClick = { vm.addProcessModel(kind, title, f1, f2, f3, f4, f5, f6); showAdd = false }) { Text("Salvar") } },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancelar") } }
        )
    }
}
