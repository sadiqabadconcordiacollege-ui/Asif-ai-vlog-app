package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.CustomWordEntity
import com.example.data.LibraryFileEntity
import com.example.data.content.OfflineGuidesData
import com.example.media.DeviceSpecsInspector
import com.example.model.LibrarySubTab
import com.example.ui.components.DocumentViewerDialog
import com.example.ui.components.SaathiCard
import com.example.ui.components.copyToClipboard
import com.example.ui.components.shareText
import com.example.ui.theme.NotoNastaliqUrduFamily
import com.example.ui.theme.SaathiBrass
import com.example.ui.theme.SaathiEmerald
import com.example.ui.theme.SaathiEmeraldContainer
import com.example.ui.theme.SaathiOutline
import com.example.ui.theme.SaathiSurfaceHigh
import com.example.ui.theme.SaathiSurfaceVariant
import com.example.ui.theme.SaathiTextMuted
import com.example.ui.theme.SaathiTextPrimary
import com.example.ui.theme.SaathiTextSecondary

@Composable
fun LibraryScreen(
    libraryFiles: List<LibraryFileEntity>,
    customWords: List<CustomWordEntity>,
    onImportDocument: (Uri) -> Unit,
    onDeleteDocument: (LibraryFileEntity) -> Unit,
    onAddCustomWord: (String, String, String) -> Unit,
    onDeleteCustomWord: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeSubTab by remember { mutableStateOf(LibrarySubTab.BOOKS) }
    var viewingFile by remember { mutableStateOf<LibraryFileEntity?>(null) }

    val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImportDocument(uri)
    }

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
                items(LibrarySubTab.entries) { sub ->
                    val selected = sub == activeSubTab
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) SaathiEmeraldContainer else SaathiSurfaceVariant,
                        border = BorderStroke(1.dp, if (selected) SaathiEmerald else SaathiOutline),
                        modifier = Modifier
                            .testTag("library_tab_${sub.name.lowercase()}")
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
                LibrarySubTab.BOOKS -> BooksAndPdfsTab(
                    files = libraryFiles,
                    onImportClick = {
                        docPicker.launch(arrayOf("application/pdf", "text/plain"))
                    },
                    onOpenFile = { viewingFile = it },
                    onDeleteFile = onDeleteDocument,
                )
                LibrarySubTab.FARMING -> FarmingGuidesTab()
                LibrarySubTab.CV -> CvTemplatesTab()
                LibrarySubTab.DICTIONARY -> DictionaryTab(
                    customWords = customWords,
                    onAddWord = onAddCustomWord,
                    onDeleteWord = onDeleteCustomWord,
                )
            }
        }
    }

    viewingFile?.let { file ->
        DocumentViewerDialog(file = file, onDismiss = { viewingFile = null })
    }
}

@Composable
private fun BooksAndPdfsTab(
    files: List<LibraryFileEntity>,
    onImportClick: () -> Unit,
    onOpenFile: (LibraryFileEntity) -> Unit,
    onDeleteFile: (LibraryFileEntity) -> Unit,
) {
    var expandedBookId by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            SaathiCard(containerColor = SaathiEmeraldContainer.copy(alpha = 0.55f)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Your Offline PDFs & Documents", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Import any PDF or TXT book from your phone. Zero storage permission required; saved locally for offline reading.",
                        style = MaterialTheme.typography.bodySmall.copy(color = SaathiTextSecondary),
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onImportClick,
                        colors = ButtonDefaults.buttonColors(containerColor = SaathiEmerald),
                        modifier = Modifier.testTag("import_pdf_button"),
                    ) {
                        Icon(Icons.Filled.UploadFile, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Import PDF / TXT File")
                    }
                }
            }
        }

        if (files.isNotEmpty()) {
            items(files, key = { it.id }) { file ->
                val isPdf = file.displayName.endsWith(".pdf", true)
                SaathiCard(modifier = Modifier.clickable { onOpenFile(file) }) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            if (isPdf) Icons.Filled.PictureAsPdf else Icons.Filled.Description,
                            contentDescription = null,
                            tint = if (isPdf) SaathiBrass else SaathiEmerald,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(file.displayName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${DeviceSpecsInspector.formatBytes(file.sizeBytes)} · Tap to read offline",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        IconButton(onClick = { onDeleteFile(file) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete file", tint = SaathiTextMuted)
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text(
                "Preloaded Study Books (100% Offline)",
                style = MaterialTheme.typography.titleSmall.copy(color = SaathiBrass),
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }

        items(OfflineGuidesData.educationBooks, key = { it.id }) { book ->
            val expanded = expandedBookId == book.id
            SaathiCard(modifier = Modifier.clickable { expandedBookId = if (expanded) null else book.id }) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(book.title, style = MaterialTheme.typography.titleMedium)
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    book.urduTitle,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = NotoNastaliqUrduFamily,
                                        color = SaathiBrass,
                                    ),
                                )
                            }
                            Text("${book.subject} · ${book.level}", style = MaterialTheme.typography.labelSmall)
                        }
                        Icon(
                            if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (expanded) "Collapse" else "Expand",
                            tint = SaathiTextSecondary,
                        )
                    }
                    if (expanded) {
                        Spacer(Modifier.height(10.dp))
                        book.sections.forEach { (heading, body) ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SaathiSurfaceHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(heading, style = MaterialTheme.typography.titleSmall.copy(color = SaathiEmerald))
                                    Spacer(Modifier.height(4.dp))
                                    Text(body, style = MaterialTheme.typography.bodyMedium.copy(color = SaathiTextPrimary))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FarmingGuidesTab() {
    var expandedId by remember { mutableStateOf<String?>("wheat") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                "Pakistan Crop & Orchard Guides (Offline)",
                style = MaterialTheme.typography.titleMedium.copy(color = SaathiBrass),
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
        items(OfflineGuidesData.farmingGuides, key = { it.id }) { guide ->
            val expanded = expandedId == guide.id
            SaathiCard(modifier = Modifier.clickable { expandedId = if (expanded) null else guide.id }) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(guide.cropName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${guide.urduName} · ${guide.season}",
                                style = MaterialTheme.typography.bodySmall.copy(color = SaathiEmerald),
                            )
                        }
                        Icon(
                            if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "Toggle guide",
                            tint = SaathiTextSecondary,
                        )
                    }
                    if (expanded) {
                        Spacer(Modifier.height(10.dp))
                        GuideRow("Soil", guide.soilType)
                        GuideRow("Sowing Window", guide.sowingWindow)
                        GuideRow("Irrigation", guide.irrigationPlan)
                        GuideRow("Fertilizer", guide.fertilizerPlan)
                        GuideRow("Pest & Disease", guide.pestControl)
                        GuideRow("Harvest", guide.harvestTips)
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideRow(label: String, detail: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge.copy(color = SaathiBrass))
        Text(detail, style = MaterialTheme.typography.bodyMedium.copy(color = SaathiTextPrimary))
    }
}

@Composable
private fun CvTemplatesTab() {
    val context = LocalContext.current
    var selectedTemplateId by remember { mutableStateOf(OfflineGuidesData.cvTemplates.first().id) }
    val template = OfflineGuidesData.cvTemplates.first { it.id == selectedTemplateId }
    val fieldValues = remember(selectedTemplateId) { mutableStateMapOf<String, String>() }

    val previewText = remember(template, fieldValues.toMap()) {
        var out = template.bodyTemplate
        template.fields.forEach { field ->
            val v = fieldValues[field].orEmpty().ifBlank { "[$field]" }
            out = out.replace("{$field}", v)
        }
        out
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(OfflineGuidesData.cvTemplates, key = { it.id }) { tpl ->
                    val selected = tpl.id == selectedTemplateId
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) SaathiEmeraldContainer else SaathiSurfaceVariant,
                        border = BorderStroke(1.dp, if (selected) SaathiEmerald else SaathiOutline),
                        modifier = Modifier.clickable { selectedTemplateId = tpl.id },
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Text(tpl.category, style = MaterialTheme.typography.labelSmall.copy(color = SaathiBrass))
                            Text(
                                tpl.title,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (selected) SaathiEmerald else SaathiTextPrimary,
                                ),
                            )
                        }
                    }
                }
            }
        }

        item {
            SaathiCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Fill Details (${template.title})", style = MaterialTheme.typography.titleMedium)
                    template.fields.forEach { field ->
                        OutlinedTextField(
                            value = fieldValues[field].orEmpty(),
                            onValueChange = { fieldValues[field] = it },
                            label = { Text(field) },
                            singleLine = field != "Experience" && field != "Issue Description",
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        item {
            SaathiCard(containerColor = SaathiSurfaceHigh) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Live Preview", style = MaterialTheme.typography.titleSmall.copy(color = SaathiBrass))
                        Row {
                            IconButton(onClick = { copyToClipboard(context, template.title, previewText) }) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy template", tint = SaathiEmerald)
                            }
                            IconButton(onClick = { shareText(context, template.title, previewText) }) {
                                Icon(Icons.Filled.Share, contentDescription = "Share template", tint = SaathiBrass)
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(previewText, style = MaterialTheme.typography.bodyMedium.copy(color = SaathiTextPrimary))
                }
            }
        }
    }
}

@Composable
private fun DictionaryTab(
    customWords: List<CustomWordEntity>,
    onAddWord: (String, String, String) -> Unit,
    onDeleteWord: (Long) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filteredBuiltIn = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) OfflineGuidesData.dictionaryEntries
        else OfflineGuidesData.dictionaryEntries.filter {
            it.english.lowercase().contains(q) ||
                it.urdu.contains(q) ||
                it.pronunciation.lowercase().contains(q) ||
                it.category.lowercase().contains(q)
        }
    }

    val filteredCustom = remember(query, customWords) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) customWords
        else customWords.filter {
            it.english.lowercase().contains(q) || it.urdu.contains(q)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search English or اردو word...") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.height(52.dp),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add custom word")
                Spacer(Modifier.width(4.dp))
                Text("Add")
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (filteredCustom.isNotEmpty()) {
                item {
                    Text("Your Saved Words", style = MaterialTheme.typography.labelLarge.copy(color = SaathiBrass))
                }
                items(filteredCustom, key = { "custom_${it.id}" }) { word ->
                    SaathiCard(containerColor = SaathiEmeraldContainer.copy(alpha = 0.5f)) {
                        Row(
                            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(word.english, style = MaterialTheme.typography.titleMedium)
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        word.urdu,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = NotoNastaliqUrduFamily,
                                            color = SaathiBrass,
                                        ),
                                    )
                                }
                                if (word.note.isNotBlank()) {
                                    Text(word.note, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            IconButton(onClick = { onDeleteWord(word.id) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete word", tint = SaathiTextMuted)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Built-in English ⇄ Urdu (${filteredBuiltIn.size} words)",
                    style = MaterialTheme.typography.labelLarge.copy(color = SaathiTextSecondary),
                )
            }

            items(filteredBuiltIn, key = { it.english }) { entry ->
                SaathiCard {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.english, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                                Text("${entry.pronunciation} · ${entry.category}", style = MaterialTheme.typography.labelSmall)
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    entry.urdu,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = NotoNastaliqUrduFamily,
                                        color = SaathiBrass,
                                    ),
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(entry.exampleEn, style = MaterialTheme.typography.bodySmall.copy(color = SaathiTextSecondary))
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var eng by remember { mutableStateOf("") }
        var urd by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = SaathiSurfaceVariant,
            title = { Text("Save Custom Word") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(value = eng, onValueChange = { eng = it }, label = { Text("English Word") }, singleLine = true)
                    OutlinedTextField(value = urd, onValueChange = { urd = it }, label = { Text("Urdu Meaning (اردو)") }, singleLine = true)
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Optional Note") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onAddWord(eng, urd, note)
                    showAddDialog = false
                }) { Text("Save", color = SaathiEmerald) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel", color = SaathiTextSecondary) }
            },
        )
    }
}
