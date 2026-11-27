package com.produtividade.ecossistema.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.produtividade.ecossistema.data.*
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun OkrKpiSection(vm: MainViewModel) {
    val items by vm.keyResults.collectAsState()
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "okr_header") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("OKR & KPIs Pessoais", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Semáforo: >=80% Verde • >=50% Amarelo • <50% Vermelho", style = MaterialTheme.typography.labelSmall)
                }
                FilledTonalButton(onClick = { showAdd = true }) { Text("+ KR/KPI") }
            }
        }

        items(items, key = { "kr_${it.id}" }) { kr ->
            val pct = if (kr.targetValue > 0) ((kr.currentValue / kr.targetValue) * 100.0).coerceIn(0.0, 100.0) else 0.0
            val statusColor = when {
                pct >= 80.0 -> Color(0xFF1E6F5C)
                pct >= 50.0 -> Color(0xFFE6A100)
                else -> Color(0xFFB00020)
            }
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(kr.title, fontWeight = FontWeight.Bold)
                            Text("${if (kr.isKpi) "KPI" else "OKR"} • ${kr.objectiveTitle}", style = MaterialTheme.typography.bodySmall)
                        }
                        Badge(containerColor = statusColor) {
                            Text("${pct.roundToInt()}%", color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                        IconButton(onClick = { vm.deleteKeyResult(kr) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(progress = { (pct / 100.0).toFloat() }, modifier = Modifier.fillMaxWidth(), color = statusColor)
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Atual: ${kr.currentValue} / ${kr.targetValue} ${kr.unit}", style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val step = if (kr.targetValue <= 20) 1.0 else 5.0
                            OutlinedButton(onClick = { vm.updateKeyResultValue(kr, kr.currentValue - step) }) { Text("-$step") }
                            Button(onClick = { vm.updateKeyResultValue(kr, kr.currentValue + step) }) { Text("+$step") }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var obj by remember { mutableStateOf("") }
        var title by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("100") }
        var unit by remember { mutableStateOf("%") }
        var isKpi by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Novo OKR / KPI") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !isKpi, onClick = { isKpi = false }, label = { Text("Key Result (OKR)") })
                        FilterChip(selected = isKpi, onClick = { isKpi = true }, label = { Text("KPI Pessoal") })
                    }
                    OutlinedTextField(value = obj, onValueChange = { obj = it }, label = { Text("Objetivo") }, singleLine = true)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Indicador / Resultado-Chave") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = target,
                            onValueChange = { target = it },
                            label = { Text("Meta") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unidade") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val t = target.replace(",", ".").toDoubleOrNull() ?: 100.0
                    vm.addKeyResult(obj, title, t, unit, isKpi)
                    showAdd = false
                }) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
fun LifeWheelRadarSection(vm: MainViewModel) {
    val areas by vm.lifeWheel.collectAsState()
    val avg = if (areas.isNotEmpty()) areas.map { it.score }.average() else 0.0

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "radar_chart") {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Roda da Vida (Média: ${String.format("%.1f", avg)} / 10)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    if (areas.size >= 3) {
                        RadarChartCanvas(areas = areas, modifier = Modifier.size(250.dp))
                    }
                }
            }
        }

        items(areas, key = { "lw_${it.area}" }) { item ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(item.area, fontWeight = FontWeight.SemiBold)
                        Text("${item.score} / 10", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = item.score.toFloat(),
                        onValueChange = { vm.updateLifeWheelScore(item, it.roundToInt()) },
                        valueRange = 0f..10f,
                        steps = 9
                    )
                }
            }
        }
    }
}

@Composable
private fun RadarChartCanvas(areas: List<LifeWheelEntity>, modifier: Modifier = Modifier) {
    val textMeasurer = rememberTextMeasurer()
    val primaryColor = MaterialTheme.colorScheme.primary

    Canvas(modifier = modifier) {
        val count = areas.size
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = (size.minDimension / 2f) * 0.68f

        for (level in 1..5) {
            val r = radius * (level / 5f)
            val ringPath = Path()
            for (i in 0 until count) {
                val angle = -PI / 2 + (2 * PI * i / count)
                val px = center.x + (r * cos(angle)).toFloat()
                val py = center.y + (r * sin(angle)).toFloat()
                if (i == 0) ringPath.moveTo(px, py) else ringPath.lineTo(px, py)
            }
            ringPath.close()
            drawPath(ringPath, color = Color.LightGray.copy(alpha = 0.6f), style = Stroke(width = 1.5f))
        }

        for (i in 0 until count) {
            val angle = -PI / 2 + (2 * PI * i / count)
            val endX = center.x + (radius * cos(angle)).toFloat()
            val endY = center.y + (radius * sin(angle)).toFloat()
            drawLine(Color.LightGray, start = center, end = Offset(endX, endY), strokeWidth = 1.5f)

            val labelDist = radius + 24f
            val lx = center.x + (labelDist * cos(angle)).toFloat()
            val ly = center.y + (labelDist * sin(angle)).toFloat()
            val measured = textMeasurer.measure(areas[i].area, style = TextStyle(fontSize = 11.sp, color = Color.DarkGray))
            drawText(
                measured,
                topLeft = Offset(
                    (lx - measured.size.width / 2f).coerceIn(0f, size.width - measured.size.width),
                    (ly - measured.size.height / 2f).coerceIn(0f, size.height - measured.size.height)
                )
            )
        }

        val dataPath = Path()
        for (i in 0 until count) {
            val angle = -PI / 2 + (2 * PI * i / count)
            val ratio = (areas[i].score.coerceIn(0, 10) / 10f)
            val px = center.x + (radius * ratio * cos(angle)).toFloat()
            val py = center.y + (radius * ratio * sin(angle)).toFloat()
            if (i == 0) dataPath.moveTo(px, py) else dataPath.lineTo(px, py)
        }
        dataPath.close()
        drawPath(dataPath, color = primaryColor.copy(alpha = 0.25f))
        drawPath(dataPath, color = primaryColor, style = Stroke(width = 3f))
    }
}

@Composable
fun SelfKnowledgeSection(vm: MainViewModel) {
    val profile by vm.selfProfile.collectAsState()
    val chaList by vm.chaSkills.collectAsState()
    val rules by vm.personalRules.collectAsState()

    var love by remember(profile) { mutableStateOf(profile.ikigaiLove) }
    var goodAt by remember(profile) { mutableStateOf(profile.ikigaiGoodAt) }
    var needs by remember(profile) { mutableStateOf(profile.ikigaiWorldNeeds) }
    var paid by remember(profile) { mutableStateOf(profile.ikigaiPaidFor) }
    var purpose by remember(profile) { mutableStateOf(profile.ikigaiPurpose) }

    var newSkill by remember { mutableStateOf("") }
    var newRule by remember { mutableStateOf("") }
    var newTrigger by remember { mutableStateOf("") }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "ikigai_card") {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Ikigai", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = love, onValueChange = { love = it }, label = { Text("O que você ama") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = goodAt, onValueChange = { goodAt = it }, label = { Text("O que faz bem") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = needs, onValueChange = { needs = it }, label = { Text("O que o mundo precisa") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = paid, onValueChange = { paid = it }, label = { Text("Pelo que podem te pagar") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = purpose, onValueChange = { purpose = it }, label = { Text("Síntese do seu Ikigai") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        vm.saveSelfProfile(profile.copy(ikigaiLove = love, ikigaiGoodAt = goodAt, ikigaiWorldNeeds = needs, ikigaiPaidFor = paid, ikigaiPurpose = purpose))
                    }, modifier = Modifier.align(Alignment.End)) { Text("Salvar Ikigai") }
                }
            }
        }

        item(key = "maslow_card") {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    val maslowAvg = (profile.maslowPhysio + profile.maslowSafety + profile.maslowSocial + profile.maslowEsteem + profile.maslowSelfAct) / 5.0
                    Text("Pirâmide de Maslow (Média: ${String.format("%.1f", maslowAvg)}/10)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    MaslowSlider("5. Autorrealização", profile.maslowSelfAct) { vm.saveSelfProfile(profile.copy(maslowSelfAct = it)) }
                    MaslowSlider("4. Estima", profile.maslowEsteem) { vm.saveSelfProfile(profile.copy(maslowEsteem = it)) }
                    MaslowSlider("3. Sociais / Pertencimento", profile.maslowSocial) { vm.saveSelfProfile(profile.copy(maslowSocial = it)) }
                    MaslowSlider("2. Segurança", profile.maslowSafety) { vm.saveSelfProfile(profile.copy(maslowSafety = it)) }
                    MaslowSlider("1. Fisiológicas", profile.maslowPhysio) { vm.saveSelfProfile(profile.copy(maslowPhysio = it)) }
                }
            }
        }

        item(key = "cha_header") {
            Text("CHA — Conhecimento, Habilidade e Atitude", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = newSkill, onValueChange = { newSkill = it }, label = { Text("Competência") }, modifier = Modifier.weight(1f), singleLine = true)
                Button(onClick = { vm.addChaSkill(newSkill); newSkill = "" }) { Text("+") }
            }
        }

        items(chaList, key = { "cha_${it.id}" }) { skill ->
            val avg = (skill.conhecimento + skill.habilidade + skill.atitude) / 3.0
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${skill.skillName} (Média ${String.format("%.1f", avg)})", fontWeight = FontWeight.Bold)
                        IconButton(onClick = { vm.deleteChaSkill(skill) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                    }
                    MaslowSlider("C (Conhecimento)", skill.conhecimento) { vm.updateChaSkill(skill.copy(conhecimento = it)) }
                    MaslowSlider("H (Habilidade)", skill.habilidade) { vm.updateChaSkill(skill.copy(habilidade = it)) }
                    MaslowSlider("A (Atitude)", skill.atitude) { vm.updateChaSkill(skill.copy(atitude = it)) }
                }
            }
        }

        item(key = "rules_header") {
            Text("Regras Pessoais & Gatilhos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = newRule, onValueChange = { newRule = it }, label = { Text("Regra pessoal") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = newTrigger, onValueChange = { newTrigger = it }, label = { Text("Gatilho") }, modifier = Modifier.weight(1f), singleLine = true)
                    Button(onClick = { vm.addPersonalRule(newRule, newTrigger); newRule = ""; newTrigger = "" }) { Text("+") }
                }
            }
        }

        items(rules, key = { "rule_${it.id}" }) { r ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(r.ruleText, fontWeight = FontWeight.SemiBold)
                            Text("Gatilho: ${r.triggerText} • Quebras no mês: ${r.breaksCount}", style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { vm.deletePersonalRule(r) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { vm.registerRuleBreak(r) }) { Text("+1 Quebra") }
                        FilledTonalButton(onClick = { vm.resetRuleBreaks(r) }) { Text("Zerar mês (+10 XP)") }
                    }
                }
            }
        }
    }
}

@Composable
private fun MaslowSlider(label: String, value: Int, onChange: (Int) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text("$value/10", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        }
        Slider(value = value.toFloat(), onValueChange = { onChange(it.roundToInt()) }, valueRange = 0f..10f, steps = 9)
    }
}

@Composable
fun KnowledgeScreen(vm: MainViewModel) {
    val notes by vm.notes.collectAsState()
    val flashcards by vm.flashcards.collectAsState()
    var subMode by remember { mutableStateOf(0) }
    var search by remember { mutableStateOf("") }
    var showAddNote by remember { mutableStateOf(false) }
    var showAddCard by remember { mutableStateOf(false) }

    val today = LocalDate.now().toEpochDay()
    val dueCards = flashcards.filter { it.nextReviewEpochDay <= today }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            SingleChoiceSegmentedButtonRow(Modifier.weight(1f)) {
                SegmentedButton(selected = subMode == 0, onClick = { subMode = 0 }, shape = SegmentedButtonDefaults.itemShape(0, 2)) {
                    Text("Zettelkasten (${notes.size})")
                }
                SegmentedButton(selected = subMode == 1, onClick = { subMode = 1 }, shape = SegmentedButtonDefaults.itemShape(1, 2)) {
                    Text("Flashcards (${dueCards.size} hoje)")
                }
            }
            Spacer(Modifier.width(8.dp))
            FilledTonalButton(onClick = { if (subMode == 0) showAddNote = true else showAddCard = true }) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        }
        Spacer(Modifier.height(10.dp))

        if (subMode == 0) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Filtrar por ID (Z-001), título ou tag") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            val filtered = notes.filter {
                search.isBlank() ||
                    it.zettelCode.contains(search, ignoreCase = true) ||
                    it.title.contains(search, ignoreCase = true) ||
                    it.tags.contains(search, ignoreCase = true)
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtered, key = { "note_${it.id}" }) { n ->
                    ElevatedCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("${n.zettelCode} • ${n.title}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                IconButton(onClick = { vm.deleteNote(n) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                            }
                            Text(n.content, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(6.dp))
                            Text("${n.categoryName} • Tags: ${n.tags.ifBlank { "-" }}", style = MaterialTheme.typography.labelSmall)
                            if (n.linkedCodes.isNotBlank()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(n.linkedCodes.split(",").map { it.trim() }.filter { it.isNotBlank() }) { linkId ->
                                        AssistChip(onClick = { search = linkId }, label = { Text("Link: $linkId") })
                                    }
                                }
                            }
                            TextButton(onClick = {
                                vm.addFlashcard(front = n.title, back = n.content, category = n.categoryName)
                                subMode = 1
                            }) { Text("Criar Flashcard desta nota") }
                        }
                    }
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item(key = "fc_due_header") {
                    Text("Para revisar hoje (${dueCards.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                if (dueCards.isEmpty()) {
                    item(key = "fc_empty") { Text("Tudo revisado por hoje! Total de cartões: ${flashcards.size}", style = MaterialTheme.typography.bodySmall) }
                } else {
                    items(dueCards, key = { "fc_due_${it.id}" }) { card ->
                        var revealed by remember(card.id) { mutableStateOf(false) }
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(card.categoryName, style = MaterialTheme.typography.labelSmall)
                                Text(card.front, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (!revealed) {
                                    Button(onClick = { revealed = true }) { Text("Mostrar resposta") }
                                } else {
                                    HorizontalDivider()
                                    Text(card.back, style = MaterialTheme.typography.bodyMedium)
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        OutlinedButton(onClick = { vm.reviewFlashcard(card, 1); revealed = false }) { Text("Errei") }
                                        OutlinedButton(onClick = { vm.reviewFlashcard(card, 2); revealed = false }) { Text("Difícil") }
                                        Button(onClick = { vm.reviewFlashcard(card, 3); revealed = false }) { Text("Bom") }
                                        Button(onClick = { vm.reviewFlashcard(card, 4); revealed = false }) { Text("Fácil") }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "fc_all_header") {
                    HorizontalDivider(Modifier.padding(vertical = 4.dp))
                    Text("Todos os Flashcards (${flashcards.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(flashcards, key = { "fc_all_${it.id}" }) { c ->
                    val daysLeft = (c.nextReviewEpochDay - today).coerceAtLeast(0)
                    OutlinedCard(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(c.front, fontWeight = FontWeight.SemiBold)
                                Text("Próx. revisão em ${daysLeft}d • Intervalo ${c.intervalDays}d", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { vm.deleteFlashcard(c) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                        }
                    }
                }
            }
        }
    }

    if (showAddNote) {
        var title by remember { mutableStateOf("") }
        var content by remember { mutableStateOf("") }
        var tags by remember { mutableStateOf("") }
        var links by remember { mutableStateOf("") }
        var isZettel by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showAddNote = false },
            title = { Text("Nova Nota / Zettelkasten") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isZettel, onCheckedChange = { isZettel = it })
                        Text("Nota Atômica (gera ID Z-xxx)")
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título") }, singleLine = true)
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Ideia central") }, minLines = 3)
                    OutlinedTextField(value = tags, onValueChange = { tags = it }, label = { Text("Tags (ex.: foco,estudo)") }, singleLine = true)
                    OutlinedTextField(value = links, onValueChange = { links = it }, label = { Text("IDs ligados (ex.: Z-001,Z-002)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.addNote(title, content, "Estudo", tags, links, isZettel)
                    showAddNote = false
                }) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { showAddNote = false }) { Text("Cancelar") } }
        )
    }

    if (showAddCard) {
        var front by remember { mutableStateOf("") }
        var back by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddCard = false },
            title = { Text("Novo Flashcard") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = front, onValueChange = { front = it }, label = { Text("Frente (Pergunta)") })
                    OutlinedTextField(value = back, onValueChange = { back = it }, label = { Text("Verso (Resposta)") }, minLines = 2)
                }
            },
            confirmButton = {
                Button(onClick = { vm.addFlashcard(front, back, "Estudo"); showAddCard = false }) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { showAddCard = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
fun AlpenSection(vm: MainViewModel) {
    val blocks by vm.alpenBlocks.collectAsState()
    var title by remember { mutableStateOf("") }
    var minsStr by remember { mutableStateOf("45") }

    val totalPlanned = blocks.sumOf { it.plannedMinutes }
    val buffer40 = (totalPlanned * 0.40).roundToInt()
    val totalWithBuffer = totalPlanned + buffer40

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "alpen_summary") {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text("Planejamento ALPEN (Regra 60/40)", fontWeight = FontWeight.Bold)
                    Text("Planejado (60%): $totalPlanned min | Reserva imprevistos (+40%): $buffer40 min", style = MaterialTheme.typography.bodySmall)
                    Text("Carga total estimada no dia: $totalWithBuffer min (${String.format("%.1f", totalWithBuffer / 60.0)}h)", fontWeight = FontWeight.SemiBold)
                }
            }
        }
        item(key = "alpen_input") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Atividade ALPEN") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = minsStr, onValueChange = { minsStr = it }, label = { Text("Min") }, modifier = Modifier.width(78.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                Button(onClick = {
                    vm.addAlpenBlock(title, minsStr.toIntOrNull() ?: 30)
                    title = ""
                }) { Text("+") }
            }
        }
        items(blocks, key = { "alpen_${it.id}" }) { b ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = b.isDone, onCheckedChange = { vm.toggleAlpenDone(b) })
                    Column(Modifier.weight(1f)) {
                        Text(b.title, fontWeight = FontWeight.Medium)
                        Text("${b.plannedMinutes} min (+${(b.plannedMinutes * 0.4).roundToInt()} min reserva)", style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { vm.deleteAlpenBlock(b) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                }
            }
        }
    }
}

@Composable
fun GanttSection(vm: MainViewModel) {
    val items by vm.ganttItems.collectAsState()
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "gantt_header") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Diagrama de Gantt (Dias 1 a 30)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Barras proporcionais de prazo e progresso", style = MaterialTheme.typography.labelSmall)
                }
                FilledTonalButton(onClick = { showAdd = true }) { Text("+ Etapa") }
            }
        }

        items(items, key = { "gantt_${it.id}" }) { g ->
            val startFrac = ((g.startDay - 1).coerceIn(0, 29)) / 30f
            val widthFrac = (g.durationDays.coerceIn(1, 31 - g.startDay)) / 30f
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${g.projectName} (D${g.startDay}–D${(g.startDay + g.durationDays - 1).coerceAtMost(30)})", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text("${g.progressPercent}%", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        IconButton(onClick = { vm.deleteGanttItem(g) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                    }
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                            .background(Color.LightGray.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                    ) {
                        Row(Modifier.fillMaxSize()) {
                            if (startFrac > 0f) Spacer(Modifier.weight(startFrac))
                            Box(
                                Modifier
                                    .weight(widthFrac.coerceAtLeast(0.04f))
                                    .fillMaxHeight()
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                            ) {
                                val doneFrac = (g.progressPercent / 100f).coerceIn(0f, 1f)
                                if (doneFrac > 0f) {
                                    Box(
                                        Modifier
                                            .fillMaxWidth(doneFrac)
                                            .fillMaxHeight()
                                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(6.dp))
                                    )
                                }
                            }
                            val rem = (1f - startFrac - widthFrac).coerceAtLeast(0f)
                            if (rem > 0f) Spacer(Modifier.weight(rem))
                        }
                    }
                    Slider(
                        value = g.progressPercent.toFloat(),
                        onValueChange = { vm.updateGanttProgress(g, it.roundToInt()) },
                        valueRange = 0f..100f
                    )
                }
            }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var startStr by remember { mutableStateOf("1") }
        var durStr by remember { mutableStateOf("7") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Nova Etapa no Gantt") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Etapa / Projeto") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = startStr, onValueChange = { startStr = it }, label = { Text("Dia início (1-30)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = durStr, onValueChange = { durStr = it }, label = { Text("Duração (dias)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.addGanttItem(name, startStr.toIntOrNull() ?: 1, durStr.toIntOrNull() ?: 7)
                    showAdd = false
                }) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
fun CountdownSection(vm: MainViewModel) {
    val countdowns by vm.countdowns.collectAsState()
    var title by remember { mutableStateOf("") }
    var dateStr by remember { mutableStateOf(LocalDate.now().plusDays(30).toString()) }
    val today = LocalDate.now().toEpochDay()

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        item(key = "cd_input") {
            Text("Contagem Regressiva", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Evento / Marco importante") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = dateStr, onValueChange = { dateStr = it }, label = { Text("Data (AAAA-MM-DD)") }, modifier = Modifier.weight(1f), singleLine = true)
                Button(onClick = { vm.addCountdown(title, dateStr); title = "" }) { Text("+") }
            }
        }
        items(countdowns, key = { "cd_${it.id}" }) { c ->
            val diff = c.targetEpochDay - today
            val label = when {
                diff > 0 -> "Faltam $diff dias"
                diff == 0L -> "É hoje!"
                else -> "Passou há ${-diff} dias"
            }
            ElevatedCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(c.title, fontWeight = FontWeight.Bold)
                        Text(LocalDate.ofEpochDay(c.targetEpochDay).toString(), style = MaterialTheme.typography.bodySmall)
                    }
                    Text(label, fontWeight = FontWeight.Bold, color = if (diff in 0..7) Color(0xFFB00020) else MaterialTheme.colorScheme.primary)
                    IconButton(onClick = { vm.deleteCountdown(c) }) { Icon(Icons.Default.Delete, contentDescription = null) }
                }
            }
        }
    }
}
