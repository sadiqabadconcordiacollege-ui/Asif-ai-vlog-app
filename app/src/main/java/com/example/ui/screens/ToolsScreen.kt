package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.CalcHistoryEntity
import com.example.data.LedgerEntryEntity
import com.example.data.NoteEntity
import com.example.data.ReminderEntity
import com.example.model.ToolsSubTab
import com.example.ui.components.SaathiCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SaathiBrass
import com.example.ui.theme.SaathiDanger
import com.example.ui.theme.SaathiEmerald
import com.example.ui.theme.SaathiEmeraldContainer
import com.example.ui.theme.SaathiOutline
import com.example.ui.theme.SaathiSurfaceHigh
import com.example.ui.theme.SaathiSurfaceVariant
import com.example.ui.theme.SaathiTextMuted
import com.example.ui.theme.SaathiTextPrimary
import com.example.ui.theme.SaathiTextSecondary
import com.example.util.MathEvaluator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ToolsScreen(
    calcHistory: List<CalcHistoryEntity>,
    ledgerEntries: List<LedgerEntryEntity>,
    notes: List<NoteEntity>,
    reminders: List<ReminderEntity>,
    onRecordCalc: (String, String) -> Unit,
    onClearCalcHistory: () -> Unit,
    onAddLedgerEntry: (String, String, Double, Boolean, String) -> Unit,
    onDeleteLedgerEntry: (Long) -> Unit,
    onSaveNote: (Long, String, String, String, Boolean) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onAddReminder: (String, String, Long) -> Unit,
    onToggleReminderDone: (ReminderEntity) -> Unit,
    onDeleteReminder: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeSubTab by remember { mutableStateOf(ToolsSubTab.CALCULATOR) }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
        ) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(ToolsSubTab.entries) { sub ->
                    val selected = sub == activeSubTab
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) SaathiEmeraldContainer else SaathiSurfaceVariant,
                        border = BorderStroke(1.dp, if (selected) SaathiEmerald else SaathiOutline),
                        modifier = Modifier
                            .testTag("tools_tab_${sub.name.lowercase()}")
                            .clickable { activeSubTab = sub },
                    ) {
                        Text(
                            text = sub.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (selected) SaathiEmerald else SaathiTextSecondary,
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }

            when (activeSubTab) {
                ToolsSubTab.CALCULATOR -> CalculatorSubTab(
                    history = calcHistory,
                    onRecordCalc = onRecordCalc,
                    onClearHistory = onClearCalcHistory,
                )
                ToolsSubTab.LEDGER -> LedgerAndBusinessSubTab(
                    entries = ledgerEntries,
                    onAddEntry = onAddLedgerEntry,
                    onDeleteEntry = onDeleteLedgerEntry,
                )
                ToolsSubTab.NOTES -> NotesAndRemindersSubTab(
                    notes = notes,
                    reminders = reminders,
                    onSaveNote = onSaveNote,
                    onDeleteNote = onDeleteNote,
                    onAddReminder = onAddReminder,
                    onToggleReminderDone = onToggleReminderDone,
                    onDeleteReminder = onDeleteReminder,
                )
            }
        }
    }
}

@Composable
private fun CalculatorSubTab(
    history: List<CalcHistoryEntity>,
    onRecordCalc: (String, String) -> Unit,
    onClearHistory: () -> Unit,
) {
    var expression by remember { mutableStateOf("") }
    var displayResult by remember { mutableStateOf("0") }
    var unitCategory by remember { mutableStateOf("Land (PK)") }
    var unitInput by remember { mutableStateOf("5") }

    val converted = remember(unitCategory, unitInput) {
        val v = unitInput.toDoubleOrNull() ?: 0.0
        MathEvaluator.convertUnits(unitCategory, v)
    }

    val keyRows = listOf(
        listOf("sin(", "cos(", "tan(", "√(", "^"),
        listOf("(", ")", "π", "log(", "÷"),
        listOf("7", "8", "9", "%", "×"),
        listOf("4", "5", "6", "ln(", "−"),
        listOf("1", "2", "3", "e", "+"),
        listOf("C", "0", ".", "=", ""),
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SaathiCard(containerColor = SaathiSurfaceHigh) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = expression.ifBlank { "Enter expression" },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                color = SaathiTextSecondary,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = { if (expression.isNotEmpty()) expression = expression.dropLast(1) },
                        ) {
                            Icon(Icons.Filled.Backspace, contentDescription = "Backspace", tint = SaathiTextSecondary)
                        }
                    }
                    Text(
                        text = displayResult,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = JetBrainsMonoFamily,
                            color = SaathiBrass,
                        ),
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                    keyRows.forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            row.forEach { key ->
                                if (key.isEmpty()) {
                                    Spacer(Modifier.weight(1f))
                                } else {
                                    val isEquals = key == "="
                                    val isClear = key == "C"
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = when {
                                            isEquals -> SaathiEmerald
                                            isClear -> MaterialTheme.colorScheme.errorContainer
                                            else -> SaathiSurfaceVariant
                                        },
                                        border = BorderStroke(1.dp, SaathiOutline),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("calc_key_$key")
                                            .clickable {
                                                when (key) {
                                                    "C" -> {
                                                        expression = ""
                                                        displayResult = "0"
                                                    }
                                                    "=" -> {
                                                        val res = MathEvaluator.evaluate(expression)
                                                        res.fold(
                                                            onSuccess = { v ->
                                                                val formatted = MathEvaluator.format(v)
                                                                displayResult = formatted
                                                                onRecordCalc(expression, formatted)
                                                            },
                                                            onFailure = { err ->
                                                                displayResult = err.message ?: "Error"
                                                            },
                                                        )
                                                    }
                                                    else -> expression += key
                                                }
                                            },
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                            modifier = Modifier.fillMaxSize(),
                                        ) {
                                            Text(
                                                text = key,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = JetBrainsMonoFamily,
                                                    color = when {
                                                        isEquals -> MaterialTheme.colorScheme.onPrimary
                                                        isClear -> MaterialTheme.colorScheme.error
                                                        else -> SaathiTextPrimary
                                                    },
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pakistan Unit Converter
        item {
            SaathiCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pakistan Unit Converter (Offline)", style = MaterialTheme.typography.titleMedium.copy(color = SaathiBrass))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Land (PK)", "Weight", "Distance", "Temp")) { cat ->
                            val sel = cat == unitCategory
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (sel) SaathiEmeraldContainer else SaathiSurfaceHigh,
                                border = BorderStroke(1.dp, if (sel) SaathiEmerald else SaathiOutline),
                                modifier = Modifier.clickable { unitCategory = cat },
                            ) {
                                Text(
                                    cat,
                                    style = MaterialTheme.typography.labelLarge.copy(color = if (sel) SaathiEmerald else SaathiTextSecondary),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = unitInput,
                        onValueChange = { unitInput = it },
                        label = {
                            Text(
                                when (unitCategory) {
                                    "Land (PK)" -> "Value in Marla (272.25 sq ft)"
                                    "Weight" -> "Value in Kilograms (kg)"
                                    "Distance" -> "Value in Kilometers (km)"
                                    else -> "Value in Celsius (°C)"
                                },
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    converted.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(item.label, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                item.value,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    color = SaathiEmerald,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            )
                        }
                    }
                }
            }
        }

        if (history.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Recent History", style = MaterialTheme.typography.titleSmall.copy(color = SaathiTextSecondary))
                    TextButton(onClick = onClearHistory) {
                        Text("Clear", color = SaathiTextMuted)
                    }
                }
            }
            items(history.take(10), key = { it.id }) { h ->
                SaathiCard(modifier = Modifier.clickable { expression = h.result }) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(h.expression, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Text(
                            "= ${h.result}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                color = SaathiBrass,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LedgerAndBusinessSubTab(
    entries: List<LedgerEntryEntity>,
    onAddEntry: (String, String, Double, Boolean, String) -> Unit,
    onDeleteEntry: (Long) -> Unit,
) {
    val totalIncome = remember(entries) { entries.filter { it.isIncome }.sumOf { it.amountPkr } }
    val totalExpense = remember(entries) { entries.filter { !it.isIncome }.sumOf { it.amountPkr } }
    val netBalance = totalIncome - totalExpense

    var showAddDialog by remember { mutableStateOf(false) }
    var zakatSavings by remember { mutableStateOf("") }
    var costPrice by remember { mutableStateOf("") }
    var sellPrice by remember { mutableStateOf("") }

    val fmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.US) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SaathiCard(containerColor = SaathiEmeraldContainer.copy(alpha = 0.6f)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Offline Roznamcha (PKR Ledger)", style = MaterialTheme.typography.labelLarge.copy(color = SaathiBrass))
                    Text(
                        "Rs. ${MathEvaluator.format(netBalance)}",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = JetBrainsMonoFamily,
                            color = if (netBalance >= 0) SaathiEmerald else SaathiDanger,
                        ),
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            "Cash In: Rs. ${MathEvaluator.format(totalIncome)}",
                            style = MaterialTheme.typography.labelMedium.copy(color = SaathiEmerald),
                        )
                        Text(
                            "Cash Out: Rs. ${MathEvaluator.format(totalExpense)}",
                            style = MaterialTheme.typography.labelMedium.copy(color = SaathiDanger),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { showAddDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = SaathiEmerald),
                        modifier = Modifier.testTag("add_ledger_button"),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Add Income / Expense")
                    }
                }
            }
        }

        // Zakat & Profit Margin Calculators
        item {
            SaathiCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Zakat Calculator (2.5%)", style = MaterialTheme.typography.titleSmall.copy(color = SaathiBrass))
                    OutlinedTextField(
                        value = zakatSavings,
                        onValueChange = { zakatSavings = it },
                        label = { Text("Total Zakatable Assets (PKR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    val zVal = (zakatSavings.toDoubleOrNull() ?: 0.0) * 0.025
                    Text(
                        "Annual Zakat Due: Rs. ${MathEvaluator.format(zVal)}",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily, color = SaathiEmerald),
                    )
                }
            }
        }

        item {
            SaathiCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Profit Margin Calculator", style = MaterialTheme.typography.titleSmall.copy(color = SaathiBrass))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = costPrice,
                            onValueChange = { costPrice = it },
                            label = { Text("Cost (PKR)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = sellPrice,
                            onValueChange = { sellPrice = it },
                            label = { Text("Sale (PKR)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    val cost = costPrice.toDoubleOrNull() ?: 0.0
                    val sale = sellPrice.toDoubleOrNull() ?: 0.0
                    val profit = sale - cost
                    val pct = if (cost > 0.0) (profit / cost) * 100.0 else 0.0
                    Text(
                        "Profit: Rs. ${MathEvaluator.format(profit)} (${String.format(Locale.US, "%.1f", pct)}% markup)",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = JetBrainsMonoFamily,
                            color = if (profit >= 0) SaathiEmerald else SaathiDanger,
                        ),
                    )
                }
            }
        }

        if (entries.isEmpty()) {
            item {
                Text(
                    "No Roznamcha entries recorded yet. Tap 'Add Income / Expense' to start tracking offline.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(8.dp),
                )
            }
        } else {
            items(entries, key = { it.id }) { entry ->
                SaathiCard {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${entry.category} · ${fmt.format(Date(entry.createdAt))}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        Text(
                            "${if (entry.isIncome) "+" else "−"} Rs. ${MathEvaluator.format(entry.amountPkr)}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                color = if (entry.isIncome) SaathiEmerald else SaathiDanger,
                            ),
                        )
                        IconButton(onClick = { onDeleteEntry(entry.id) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete entry", tint = SaathiTextMuted)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Sales") }
        var amount by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        var isIncome by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = SaathiSurfaceVariant,
            title = { Text("Add Ledger Entry") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isIncome) SaathiEmeraldContainer else SaathiSurfaceHigh,
                            border = BorderStroke(1.dp, if (isIncome) SaathiEmerald else SaathiOutline),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { isIncome = true },
                        ) {
                            Text(
                                "Cash In",
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelLarge.copy(color = if (isIncome) SaathiEmerald else SaathiTextSecondary),
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (!isIncome) MaterialTheme.colorScheme.errorContainer else SaathiSurfaceHigh,
                            border = BorderStroke(1.dp, if (!isIncome) SaathiDanger else SaathiOutline),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { isIncome = false },
                        ) {
                            Text(
                                "Cash Out",
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelLarge.copy(color = if (!isIncome) SaathiDanger else SaathiTextSecondary),
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Description") }, singleLine = true)
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Amount (PKR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                    )
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Optional Note") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val amt = amount.toDoubleOrNull() ?: 0.0
                    if (title.isNotBlank() && amt > 0.0) {
                        onAddEntry(title, category, amt, isIncome, note)
                        showAddDialog = false
                    }
                }) { Text("Save", color = SaathiEmerald) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel", color = SaathiTextSecondary) }
            },
        )
    }
}

@Composable
private fun NotesAndRemindersSubTab(
    notes: List<NoteEntity>,
    reminders: List<ReminderEntity>,
    onSaveNote: (Long, String, String, String, Boolean) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onAddReminder: (String, String, Long) -> Unit,
    onToggleReminderDone: (ReminderEntity) -> Unit,
    onDeleteReminder: (Long) -> Unit,
) {
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* Graceful regardless of granted/denied */ }

    val fmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.US) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        editingNote = null
                        showNoteDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SaathiEmerald),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_note_button"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("New Note")
                }
                OutlinedButton(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        showReminderDialog = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_reminder_button"),
                ) {
                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = SaathiBrass)
                    Spacer(Modifier.width(4.dp))
                    Text("Reminder", color = SaathiBrass)
                }
            }
        }

        if (reminders.isNotEmpty()) {
            item {
                Text("Offline Reminders", style = MaterialTheme.typography.titleSmall.copy(color = SaathiBrass))
            }
            items(reminders, key = { "rem_${it.id}" }) { rem ->
                SaathiCard {
                    Row(
                        modifier = Modifier.padding(start = 6.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = { onToggleReminderDone(rem) }) {
                            Icon(
                                if (rem.isDone) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                                contentDescription = "Toggle done",
                                tint = if (rem.isDone) SaathiEmerald else SaathiTextSecondary,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                rem.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    textDecoration = if (rem.isDone) TextDecoration.LineThrough else TextDecoration.None,
                                ),
                            )
                            Text(fmt.format(Date(rem.triggerAtMillis)), style = MaterialTheme.typography.labelSmall)
                        }
                        IconButton(onClick = { onDeleteReminder(rem.id) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete reminder", tint = SaathiTextMuted)
                        }
                    }
                }
            }
        }

        item {
            Text("Personal Notes (${notes.size})", style = MaterialTheme.typography.titleSmall.copy(color = SaathiEmerald))
        }

        if (notes.isEmpty()) {
            item {
                Text("No notes saved yet. Your notes stay 100% private in the local database.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            items(notes, key = { "note_${it.id}" }) { note ->
                SaathiCard(
                    modifier = Modifier.clickable {
                        editingNote = note
                        showNoteDialog = true
                    },
                ) {
                    Column(modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                note.title,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = { onSaveNote(note.id, note.title, note.body, note.tag, !note.isPinned) },
                            ) {
                                Icon(
                                    if (note.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                    contentDescription = "Pin note",
                                    tint = if (note.isPinned) SaathiBrass else SaathiTextMuted,
                                )
                            }
                            IconButton(onClick = { onDeleteNote(note.id) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete note", tint = SaathiTextMuted)
                            }
                        }
                        Text(note.body, style = MaterialTheme.typography.bodyMedium.copy(color = SaathiTextSecondary))
                    }
                }
            }
        }
    }

    if (showNoteDialog) {
        var title by remember(editingNote) { mutableStateOf(editingNote?.title.orEmpty()) }
        var body by remember(editingNote) { mutableStateOf(editingNote?.body.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            containerColor = SaathiSurfaceVariant,
            title = { Text(if (editingNote == null) "New Note" else "Edit Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Note (English or اردو)") }, minLines = 3)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSaveNote(editingNote?.id ?: 0L, title, body, editingNote?.tag ?: "General", editingNote?.isPinned ?: false)
                    showNoteDialog = false
                }) { Text("Save", color = SaathiEmerald) }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) { Text("Cancel", color = SaathiTextSecondary) }
            },
        )
    }

    if (showReminderDialog) {
        var title by remember { mutableStateOf("") }
        var details by remember { mutableStateOf("") }
        var delayMinutes by remember { mutableLongStateOf(60L) }

        AlertDialog(
            onDismissRequest = { showReminderDialog = false },
            containerColor = SaathiSurfaceVariant,
            title = { Text("Set Offline Reminder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Reminder Title") }, singleLine = true)
                    OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("Details (Optional)") })
                    Text("Notify in:", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(15L to "15m", 60L to "1h", 180L to "3h", 1440L to "1d").forEach { (mins, label) ->
                            val sel = delayMinutes == mins
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (sel) SaathiEmeraldContainer else SaathiSurfaceHigh,
                                border = BorderStroke(1.dp, if (sel) SaathiEmerald else SaathiOutline),
                                modifier = Modifier.clickable { delayMinutes = mins },
                            ) {
                                Text(
                                    label,
                                    style = MaterialTheme.typography.labelLarge.copy(color = if (sel) SaathiEmerald else SaathiTextSecondary),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank()) {
                        onAddReminder(title, details, System.currentTimeMillis() + delayMinutes * 60_000L)
                        showReminderDialog = false
                    }
                }) { Text("Schedule", color = SaathiEmerald) }
            },
            dismissButton = {
                TextButton(onClick = { showReminderDialog = false }) { Text("Cancel", color = SaathiTextSecondary) }
            },
        )
    }
}
