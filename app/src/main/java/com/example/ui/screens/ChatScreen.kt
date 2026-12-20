package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChatMessageEntity
import com.example.data.ChatSessionEntity
import com.example.model.ActiveEngine
import com.example.model.AiMode
import com.example.ui.components.EngineBadgePill
import com.example.ui.components.SaathiCard
import com.example.ui.components.copyToClipboard
import com.example.ui.components.shareText
import com.example.ui.theme.NotoNastaliqUrduFamily
import com.example.ui.theme.SaathiBrass
import com.example.ui.theme.SaathiEmerald
import com.example.ui.theme.SaathiEmeraldContainer
import com.example.ui.theme.SaathiOutline
import com.example.ui.theme.SaathiSurface
import com.example.ui.theme.SaathiSurfaceHigh
import com.example.ui.theme.SaathiSurfaceVariant
import com.example.ui.theme.SaathiTextMuted
import com.example.ui.theme.SaathiTextPrimary
import com.example.ui.theme.SaathiTextSecondary
import com.example.ui.theme.StatusOfflineBg
import com.example.ui.theme.StatusOfflineFg

private fun containsArabicUrdu(text: String): Boolean =
    text.any { ch -> ch.code in 0x0600..0x06FF || ch.code in 0x0750..0x077F }

@Composable
fun ChatScreen(
    messages: List<ChatMessageEntity>,
    sessions: List<ChatSessionEntity>,
    activeSessionId: Long?,
    aiMode: AiMode,
    effectiveOnline: Boolean,
    hasLocalModel: Boolean,
    localModelName: String?,
    isGenerating: Boolean,
    streamingText: String,
    streamingEngine: ActiveEngine,
    onSelectAiMode: (AiMode) -> Unit,
    onSendPrompt: (String) -> Unit,
    onStopGeneration: () -> Unit,
    onNewSession: () -> Unit,
    onSelectSession: (Long) -> Unit,
    onDeleteSession: (Long) -> Unit,
    onSaveToNote: (String, String) -> Unit,
    onOpenOfflineTab: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var promptText by remember { mutableStateOf("") }
    var showSessionsDialog by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, streamingText.length) {
        val totalItems = messages.size + (if (isGenerating) 1 else 0)
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
        ) {
            // Compact Mode + History Toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(AiMode.entries) { mode ->
                        val selected = mode == aiMode
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) SaathiEmeraldContainer else SaathiSurfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (selected) SaathiEmerald else SaathiOutline,
                            ),
                            modifier = Modifier
                                .testTag("ai_mode_${mode.name.lowercase()}")
                                .clickable { onSelectAiMode(mode) },
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (selected) SaathiEmerald else SaathiTextSecondary,
                                ),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.width(4.dp))
                IconButton(
                    onClick = { showSessionsDialog = true },
                    modifier = Modifier.testTag("chat_history_button"),
                ) {
                    Icon(Icons.Filled.History, contentDescription = "Chat history", tint = SaathiTextSecondary)
                }
                IconButton(
                    onClick = onNewSession,
                    modifier = Modifier.testTag("new_chat_button"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "New chat", tint = SaathiEmerald)
                }
            }

            // Offline model prompt banner when offline and no local model is present
            if (!effectiveOnline && !hasLocalModel) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .clickable(onClick = onOpenOfflineTab),
                    shape = RoundedCornerShape(14.dp),
                    color = StatusOfflineBg,
                    border = BorderStroke(1.dp, StatusOfflineFg.copy(alpha = 0.45f)),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, tint = StatusOfflineFg)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Offline Mode — Download Local AI Model",
                                style = MaterialTheme.typography.titleSmall.copy(color = StatusOfflineFg),
                            )
                            Text(
                                text = "No .litertlm model downloaded yet. Tap to install in Offline tab; Quran, Library & Tools work now.",
                                style = MaterialTheme.typography.bodySmall.copy(color = SaathiTextPrimary.copy(alpha = 0.85f)),
                            )
                        }
                    }
                }
            }

            // Messages area
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(key = "hero_or_spacer") {
                    if (messages.isEmpty()) {
                        WelcomeHeroCard(
                            effectiveOnline = effectiveOnline,
                            localModelName = localModelName,
                            onPromptPick = { onSendPrompt(it) },
                        )
                    }
                }

                items(messages, key = { it.id }) { msg ->
                    MessageBubble(
                        message = msg,
                        onCopy = { copyToClipboard(context, "AI Saathi", msg.content) },
                        onShare = { shareText(context, "Pakistan AI Saathi", msg.content) },
                        onSaveNote = { onSaveToNote("AI Saathi Note", msg.content) },
                    )
                }

                if (isGenerating) {
                    item(key = "streaming_bubble") {
                        StreamingBubble(
                            text = streamingText,
                            engine = streamingEngine,
                        )
                    }
                }
            }

            // Input bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SaathiSurface,
                border = BorderStroke(1.dp, SaathiOutline),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = promptText,
                        onValueChange = { promptText = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_prompt_input"),
                        placeholder = {
                            Text(
                                text = if (effectiveOnline && aiMode != AiMode.OFFLINE) {
                                    "Ask in English or اردو (Online AI)..."
                                } else {
                                    "Ask in English or اردو (Offline AI)..."
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(color = SaathiTextMuted),
                            )
                        },
                        maxLines = 4,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SaathiEmerald,
                            unfocusedBorderColor = SaathiOutline,
                            focusedContainerColor = SaathiSurfaceVariant,
                            unfocusedContainerColor = SaathiSurfaceVariant,
                            focusedTextColor = SaathiTextPrimary,
                            unfocusedTextColor = SaathiTextPrimary,
                        ),
                    )

                    if (isGenerating) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("stop_generation_button")
                                .clickable(onClick = onStopGeneration),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    } else {
                        Button(
                            onClick = {
                                val toSend = promptText
                                promptText = ""
                                onSendPrompt(toSend)
                            },
                            enabled = promptText.isNotBlank(),
                            shape = CircleShape,
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SaathiEmerald,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("send_prompt_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send prompt")
                        }
                    }
                }
            }
        }
    }

    if (showSessionsDialog) {
        AlertDialog(
            onDismissRequest = { showSessionsDialog = false },
            containerColor = SaathiSurfaceVariant,
            title = { Text("Saved Chat History", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (sessions.isEmpty()) {
                        Text("No conversations saved yet.", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        sessions.take(15).forEach { session ->
                            val selected = session.id == activeSessionId
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) SaathiEmeraldContainer else SaathiSurfaceHigh,
                                border = BorderStroke(1.dp, if (selected) SaathiEmerald else SaathiOutline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelectSession(session.id)
                                        showSessionsDialog = false
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = session.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (selected) SaathiEmerald else SaathiTextPrimary,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    IconButton(onClick = { onDeleteSession(session.id) }) {
                                        Icon(
                                            Icons.Filled.DeleteOutline,
                                            contentDescription = "Delete chat",
                                            tint = SaathiTextMuted,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showSessionsDialog = false
                    onNewSession()
                }) {
                    Text("New Chat", color = SaathiEmerald)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSessionsDialog = false }) {
                    Text("Close", color = SaathiTextSecondary)
                }
            },
        )
    }
}

@Composable
private fun WelcomeHeroCard(
    effectiveOnline: Boolean,
    localModelName: String?,
    onPromptPick: (String) -> Unit,
) {
    val starters = listOf(
        "Explain Newton's laws in simple English and Urdu",
        "Write a formal job application for an office assistant",
        "گندم کی کاشت اور کھاد کے بہترین اوقات بتائیں",
        "How do I calculate Zakat (2.5%) on savings?",
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(22.dp)),
        ) {
            Image(
                painter = painterResource(R.drawable.img_saathi_hero_1797735590296),
                contentDescription = "Northern Pakistan valley sunrise",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.2f),
                                Color(0xFF06110D).copy(alpha = 0.88f),
                            ),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
            ) {
                Text(
                    text = "Assalam-o-Alaikum!",
                    style = MaterialTheme.typography.headlineMedium.copy(color = SaathiBrass),
                )
                Text(
                    text = "Your Personal AI Assistant — Offline + Online",
                    style = MaterialTheme.typography.titleSmall.copy(color = SaathiTextPrimary),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = when {
                        effectiveOnline -> "Connected · Ready for Online Gemini AI (switches to local AI if offline)"
                        localModelName != null -> "Offline · Local model ready: $localModelName"
                        else -> "Offline · All built-in Quran, Library & Tools ready"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(color = SaathiTextSecondary),
                )
            }
        }

        Text(
            text = "Try asking:",
            style = MaterialTheme.typography.labelLarge.copy(color = SaathiTextSecondary),
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        starters.forEach { sample ->
            val isRtl = containsArabicUrdu(sample)
            SaathiCard(
                modifier = Modifier.clickable { onPromptPick(sample) },
                containerColor = SaathiSurfaceVariant,
            ) {
                CompositionLocalProvider(
                    LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
                ) {
                    Text(
                        text = sample,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = SaathiTextPrimary,
                            fontFamily = if (isRtl) NotoNastaliqUrduFamily else MaterialTheme.typography.bodyMedium.fontFamily,
                        ),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: ChatMessageEntity,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onSaveNote: () -> Unit,
) {
    val isUser = message.role == "user"
    val isRtl = containsArabicUrdu(message.content)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp,
            ),
            color = if (isUser) SaathiEmeraldContainer else SaathiSurfaceVariant,
            border = BorderStroke(
                1.dp,
                if (isUser) SaathiEmerald.copy(alpha = 0.55f) else SaathiOutline,
            ),
            modifier = Modifier.widthIn(max = 560.dp),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (!isUser && message.engineBadge.isNotBlank()) {
                    EngineBadgePill(
                        badge = message.engineBadge,
                        modelLabel = message.modelLabel,
                    )
                    Spacer(Modifier.height(8.dp))
                }
                CompositionLocalProvider(
                    LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
                ) {
                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = SaathiTextPrimary,
                            fontFamily = if (isRtl) NotoNastaliqUrduFamily else MaterialTheme.typography.bodyLarge.fontFamily,
                        ),
                    )
                }
                if (!isUser) {
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        IconButton(onClick = onCopy) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy reply", tint = SaathiTextMuted, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = onShare) {
                            Icon(Icons.Filled.Share, contentDescription = "Share reply", tint = SaathiTextMuted, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = onSaveNote) {
                            Icon(Icons.Filled.BookmarkAdd, contentDescription = "Save to Notes", tint = SaathiBrass, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StreamingBubble(
    text: String,
    engine: ActiveEngine,
) {
    Surface(
        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 4.dp),
        color = SaathiSurfaceVariant,
        border = BorderStroke(1.dp, SaathiEmerald.copy(alpha = 0.5f)),
        modifier = Modifier.widthIn(max = 560.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                EngineBadgePill(badge = engine.badge)
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp,
                    color = SaathiEmerald,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = text.ifBlank { "Thinking..." },
                style = MaterialTheme.typography.bodyLarge.copy(color = SaathiTextPrimary),
            )
        }
    }
}
