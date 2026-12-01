package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.ChatMessageEntity
import com.example.data.local.NoteEntity
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.OgAvatar
import com.example.ui.components.OgMediaImage
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.CloseFriendsGreen
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.IgBlue
import com.example.ui.theme.LikeRed
import com.example.ui.theme.LocalOgColors
import com.example.ui.viewmodel.OgViewModel

@Composable
fun ChatListScreen(
    viewModel: OgViewModel,
    onBack: () -> Unit,
    onOpenThread: (String) -> Unit,
    onOpenNotes: () -> Unit,
    onOpenMessageRequests: () -> Unit
) {
    val ogColors = LocalOgColors.current
    val me by viewModel.currentUser.collectAsStateWithLifecycle()
    val threads by viewModel.chatThreads.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val users by viewModel.allUsers.collectAsStateWithLifecycle()

    var search by remember { mutableStateOf("") }
    var tab by remember { mutableIntStateOf(0) }
    var showCreateGroup by remember { mutableStateOf(false) }

    val primaryThreads = remember(threads, search) {
        threads.filter { !it.isRequest && it.title.contains(search, true) }
    }
    val requestThreads = remember(threads) { threads.filter { it.isRequest } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text(me?.username ?: "Messages", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            IconButton(onClick = { showCreateGroup = true }, modifier = Modifier.testTag("create_group_button")) {
                Icon(Icons.Filled.GroupAdd, contentDescription = "Create group chat")
            }
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search chats...") },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        // OG Notes Tray inside Inbox (Instagram Notes style)
        if (prefs.notesEnabled) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("OG Notes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Manage", color = IgBlue, style = MaterialTheme.typography.labelLarge, modifier = Modifier.clickable(onClick = onOpenNotes))
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(notes, key = { it.id }) { note ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(78.dp).clickable(onClick = onOpenNotes)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(ogColors.cardSurface)
                                .border(1.dp, ogColors.border, RoundedCornerShape(12.dp))
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text("${note.moodEmoji} ${note.text}", style = MaterialTheme.typography.labelSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        Spacer(Modifier.height(4.dp))
                        OgAvatar("", note.authorAvatarRes, note.authorUsername, size = 50.dp)
                        Text(note.authorUsername, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        TabRow(selectedTabIndex = tab, modifier = Modifier.padding(top = 8.dp)) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Messages (${primaryThreads.size})") })
            Tab(selected = tab == 1, onClick = {
                tab = 1
                onOpenMessageRequests()
            }, text = { Text("Requests (${requestThreads.size})") })
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(primaryThreads, key = { it.id }) { thread ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenThread(thread.id) }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("chat_thread_${thread.id}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        OgAvatar("", thread.avatarResName, thread.title, size = 50.dp)
                        if (prefs.showActivityStatus) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(13.dp)
                                    .clip(CircleShape)
                                    .background(CloseFriendsGreen)
                                    .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(thread.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (thread.isGroup) {
                                Spacer(Modifier.width(6.dp))
                                Text("GROUP", style = MaterialTheme.typography.labelSmall, color = ElectricPurple)
                            }
                            if (thread.isPinned) {
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.Filled.PushPin, null, tint = ElectricBlue, modifier = Modifier.size(13.dp))
                            }
                            if (thread.isMuted) {
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.Filled.NotificationsOff, null, tint = ogColors.secondaryText, modifier = Modifier.size(13.dp))
                            }
                        }
                        Text(
                            thread.lastMessage,
                            color = if (thread.unreadCount > 0) MaterialTheme.colorScheme.onBackground else ogColors.secondaryText,
                            fontWeight = if (thread.unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(formatRelativeTime(thread.lastMessageAt), style = MaterialTheme.typography.labelSmall, color = ogColors.secondaryText)
                        if (thread.unreadCount > 0) {
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier.size(8.dp).clip(CircleShape).background(IgBlue)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateGroup) {
        var groupName by remember { mutableStateOf("") }
        val selectedMembers = remember { mutableStateListOf<String>() }
        val candidates = users.filter { it.id != me?.id && !it.isBlocked }

        AlertDialog(
            onDismissRequest = { showCreateGroup = false },
            title = { Text("New Group Chat") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = groupName, onValueChange = { groupName = it }, label = { Text("Group name") }, singleLine = true)
                    Text("Select members:", style = MaterialTheme.typography.labelLarge)
                    candidates.forEach { u ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().clickable {
                                if (u.username in selectedMembers) selectedMembers.remove(u.username) else selectedMembers.add(u.username)
                            }
                        ) {
                            Checkbox(checked = u.username in selectedMembers, onCheckedChange = {
                                if (it) selectedMembers.add(u.username) else selectedMembers.remove(u.username)
                            })
                            Text("@${u.username}")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (selectedMembers.isNotEmpty()) {
                        viewModel.createGroupChat(groupName, selectedMembers.toList()) { newId ->
                            showCreateGroup = false
                            onOpenThread(newId)
                        }
                    }
                }) {
                    Text("Create", color = IgBlue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateGroup = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatConversationScreen(
    viewModel: OgViewModel,
    threadId: String,
    onBack: () -> Unit
) {
    val ogColors = LocalOgColors.current
    val thread by viewModel.observeThread(threadId).collectAsStateWithLifecycle(null)
    val messages by viewModel.observeMessages(threadId).collectAsStateWithLifecycle(emptyList())
    val me by viewModel.currentUser.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val users by viewModel.allUsers.collectAsStateWithLifecycle()

    var input by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<ChatMessageEntity?>(null) }
    var selectedMsgForAction by remember { mutableStateOf<ChatMessageEntity?>(null) }
    var showChatSettings by remember { mutableStateOf(false) }
    var confirmDeleteThread by remember { mutableStateOf(false) }

    val mediaPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            viewModel.sendChatMessage(threadId, "Shared a media file", mediaUri = uri.toString(), mediaType = "IMAGE")
        }
    }

    val currentThread = thread ?: return
    val myName = me?.username ?: "alex.og"
    val bubbleBrush = when (currentThread.themeId) {
        "Neon Blue" -> Brush.horizontalGradient(listOf(ElectricBlue, IgBlue))
        "Midnight" -> Brush.horizontalGradient(listOf(Color(0xFF2B2B35), Color(0xFF3A3A48)))
        else -> Brush.horizontalGradient(listOf(ElectricPurple, ElectricBlue))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            OgAvatar("", currentThread.avatarResName, currentThread.title, size = 36.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(currentThread.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    if (currentThread.isGroup) "${currentThread.memberUsernamesCsv.split(",").size} members"
                    else if (prefs.showActivityStatus) "Active now" else "Direct Message",
                    style = MaterialTheme.typography.labelSmall,
                    color = ogColors.secondaryText
                )
            }
            IconButton(onClick = { showChatSettings = true }) {
                Icon(Icons.Filled.Info, contentDescription = "Chat info")
            }
        }
        HorizontalDivider(color = ogColors.border, thickness = 0.5.dp)

        // Messages
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val isMine = msg.senderUsername == myName
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
                ) {
                    if (currentThread.isGroup && !isMine) {
                        Text(msg.senderUsername, style = MaterialTheme.typography.labelSmall, color = ogColors.secondaryText)
                    }
                    if (msg.replyPreviewText.isNotBlank()) {
                        Text(
                            "Replied: ${msg.replyPreviewText}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ogColors.secondaryText,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .then(
                                if (isMine && !msg.isUnsent) Modifier.background(bubbleBrush)
                                else Modifier.background(ogColors.cardSurface)
                            )
                            .clickable { selectedMsgForAction = msg }
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                    ) {
                        Column {
                            if (msg.mediaUri.isNotBlank() && !msg.isUnsent) {
                                OgMediaImage(
                                    mediaUri = msg.mediaUri,
                                    fallbackResName = "img_feed_neon_city",
                                    contentDescription = "Shared photo",
                                    modifier = Modifier
                                        .size(180.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.height(6.dp))
                            }
                            Text(
                                text = msg.text,
                                color = if (isMine && !msg.isUnsent) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (msg.reactionEmoji.isNotBlank()) {
                            Text(msg.reactionEmoji)
                        }
                        Text(formatRelativeTime(msg.createdAt), style = MaterialTheme.typography.labelSmall, color = ogColors.secondaryText)
                        if (isMine && prefs.readReceipts && !msg.isUnsent) {
                            Text("Seen", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                        }
                    }
                }
            }
            if (input.isNotBlank()) {
                item {
                    Text("Typing...", style = MaterialTheme.typography.labelSmall, color = ogColors.secondaryText)
                }
            }
        }

        if (replyTarget != null) {
            Row(
                modifier = Modifier.fillMaxWidth().background(ogColors.cardSurface).padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Replying to ${replyTarget?.senderUsername}: ${replyTarget?.text?.take(36)}", style = MaterialTheme.typography.labelSmall)
                Icon(Icons.Filled.Close, null, modifier = Modifier.size(16.dp).clickable { replyTarget = null })
            }
        }

        // Composer Row
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)) }) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = "Send photo or video")
            }
            IconButton(onClick = {
                viewModel.sendChatMessage(threadId, "🎙️ Voice note (0:06)", mediaType = "VOICE")
            }) {
                Icon(Icons.Filled.Mic, contentDescription = "Send voice note")
            }
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Message...") },
                modifier = Modifier.weight(1f).testTag("chat_message_input"),
                singleLine = true,
                shape = RoundedCornerShape(22.dp)
            )
            IconButton(
                onClick = {
                    if (input.isNotBlank()) {
                        viewModel.sendChatMessage(
                            threadId = threadId,
                            text = input,
                            replyToId = replyTarget?.id.orEmpty(),
                            replyPreview = replyTarget?.text?.take(40).orEmpty()
                        )
                        input = ""
                        replyTarget = null
                    }
                },
                modifier = Modifier.testTag("chat_send_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = IgBlue)
            }
        }
    }

    selectedMsgForAction?.let { msg ->
        ModalBottomSheet(onDismissRequest = { selectedMsgForAction = null }, containerColor = ogColors.cardSurface) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                    listOf("💜", "🔥", "😂", "😍", "🙌").forEach { emoji ->
                        Text(
                            emoji,
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.clickable {
                                viewModel.reactToMessage(msg, emoji)
                                selectedMsgForAction = null
                            }
                        )
                    }
                }
                TextButton(onClick = {
                    replyTarget = msg
                    selectedMsgForAction = null
                }) { Text("Reply") }
                if (msg.senderUsername == myName && !msg.isUnsent) {
                    TextButton(onClick = {
                        viewModel.unsendMessage(msg)
                        selectedMsgForAction = null
                    }) { Text("Unsend Message", color = LikeRed) }
                }
            }
        }
    }

    if (showChatSettings) {
        ModalBottomSheet(onDismissRequest = { showChatSettings = false }, containerColor = ogColors.cardSurface) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (currentThread.isGroup) "Group Info & Admin Controls" else "Chat Details", style = MaterialTheme.typography.titleLarge)
                Text("Chat Theme", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("OG Violet", "Neon Blue", "Midnight").forEach { t ->
                        FilterChip(
                            selected = currentThread.themeId == t,
                            onClick = { viewModel.updateThread(currentThread.copy(themeId = t)) },
                            label = { Text(t) }
                        )
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Pin Conversation")
                    Switch(checked = currentThread.isPinned, onCheckedChange = { viewModel.updateThread(currentThread.copy(isPinned = it)) })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Mute Notifications")
                    Switch(checked = currentThread.isMuted, onCheckedChange = { viewModel.updateThread(currentThread.copy(isMuted = it)) })
                }
                if (currentThread.isGroup) {
                    val members = currentThread.memberUsernamesCsv.split(",").filter { it.isNotBlank() }
                    Text("Members (${members.size})", style = MaterialTheme.typography.titleMedium)
                    members.forEach { m ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("@$m ${if (m == currentThread.adminUsername) "(Admin)" else ""}")
                            if (currentThread.adminUsername == myName && m != myName) {
                                TextButton(onClick = {
                                    val updated = members.filter { it != m }.joinToString(",")
                                    viewModel.updateThread(currentThread.copy(memberUsernamesCsv = updated))
                                }) { Text("Remove", color = LikeRed) }
                            }
                        }
                    }
                    val addable = users.filter { it.username !in members && !it.isBlocked }
                    if (addable.isNotEmpty() && currentThread.adminUsername == myName) {
                        TextButton(onClick = {
                            val next = addable.first().username
                            viewModel.updateThread(currentThread.copy(memberUsernamesCsv = (members + next).joinToString(",")))
                        }) { Text("+ Add @${addable.first().username}") }
                    }
                }
                TextButton(onClick = {
                    viewModel.emitToast("Conversation reported to OG Safety")
                    showChatSettings = false
                }) { Text("Report Conversation", color = LikeRed) }
                TextButton(onClick = { confirmDeleteThread = true }) {
                    Icon(Icons.Filled.Delete, null, tint = LikeRed)
                    Spacer(Modifier.width(6.dp))
                    Text(if (currentThread.isGroup) "Leave & Delete Group" else "Delete Conversation", color = LikeRed)
                }
            }
        }
    }

    if (confirmDeleteThread) {
        ConfirmActionDialog(
            title = "Delete Conversation?",
            message = "All messages in this chat will be deleted from your device.",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = {
                confirmDeleteThread = false
                showChatSettings = false
                viewModel.deleteThread(threadId)
                onBack()
            },
            onDismiss = { confirmDeleteThread = false }
        )
    }
}

@Composable
fun OgNotesScreen(
    viewModel: OgViewModel,
    onBack: () -> Unit
) {
    val ogColors = LocalOgColors.current
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val me by viewModel.currentUser.collectAsStateWithLifecycle()

    var noteText by remember { mutableStateOf("") }
    var moodEmoji by remember { mutableStateOf("✨") }
    var musicTitle by remember { mutableStateOf("") }
    var audience by remember { mutableStateOf("Followers") }
    var replyTarget by remember { mutableStateOf<NoteEntity?>(null) }
    var replyText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("OG Notes", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Enabled", style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.width(6.dp))
                Switch(checked = prefs.notesEnabled, onCheckedChange = { viewModel.updateBoolPref("notesEnabled", it) })
            }
        }

        if (!prefs.notesEnabled) {
            Text("OG Notes are disabled in your privacy preferences.", color = ogColors.secondaryText)
        } else {
            OutlinedTextField(
                value = noteText,
                onValueChange = { if (it.length <= 60) noteText = it },
                label = { Text("Share a thought (max 60 chars)...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = musicTitle,
                onValueChange = { musicTitle = it },
                label = { Text("Optional music status") },
                leadingIcon = { Icon(Icons.Filled.MusicNote, null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("✨", "📸", "☕", "🎬", "🔥").forEach { e ->
                    FilterChip(selected = moodEmoji == e, onClick = { moodEmoji = e }, label = { Text(e) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Followers", "Close Friends").forEach { aud ->
                    FilterChip(selected = audience == aud, onClick = { audience = aud }, label = { Text(aud) })
                }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        viewModel.saveNote(noteText, moodEmoji, musicTitle, audience)
                        noteText = ""
                        musicTitle = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IgBlue)
                ) {
                    Text("Share Note", color = Color.White)
                }
            }
            HorizontalDivider(color = ogColors.border)

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(notes, key = { it.id }) { note ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ogColors.cardSurface)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OgAvatar("", note.authorAvatarRes, note.authorUsername, size = 44.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("@${note.authorUsername} • ${note.audience}", fontWeight = FontWeight.Bold)
                            Text("${note.moodEmoji} ${note.text}")
                            if (note.musicTitle.isNotBlank()) {
                                Text("🎵 ${note.musicTitle}", style = MaterialTheme.typography.labelSmall, color = ElectricPurple)
                            }
                        }
                        if (note.authorId == me?.id) {
                            IconButton(onClick = { viewModel.deleteMyNote() }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete note", tint = LikeRed)
                            }
                        } else {
                            TextButton(onClick = { replyTarget = note }) { Text("Reply", color = IgBlue) }
                        }
                    }
                }
            }
        }
    }

    replyTarget?.let { note ->
        AlertDialog(
            onDismissRequest = { replyTarget = null },
            title = { Text("Reply to @${note.authorUsername}'s Note") },
            text = {
                OutlinedTextField(value = replyText, onValueChange = { replyText = it }, label = { Text("Reply message") })
            },
            confirmButton = {
                TextButton(onClick = {
                    if (replyText.isNotBlank()) {
                        viewModel.emitToast("Replied to @${note.authorUsername}: $replyText")
                        replyText = ""
                    }
                    replyTarget = null
                }) { Text("Send", color = IgBlue) }
            },
            dismissButton = { TextButton(onClick = { replyTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun MessageRequestsScreen(
    viewModel: OgViewModel,
    onBack: () -> Unit,
    onOpenThread: (String) -> Unit
) {
    val ogColors = LocalOgColors.current
    val threads by viewModel.chatThreads.collectAsStateWithLifecycle()
    val requests = remember(threads) { threads.filter { it.isRequest } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Message Requests", style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.height(10.dp))
        if (requests.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No pending message requests", color = ogColors.secondaryText)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(requests, key = { it.id }) { req ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ogColors.cardSurface)
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OgAvatar("", req.avatarResName, req.title, size = 44.dp)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(req.title, fontWeight = FontWeight.Bold)
                                Text(req.lastMessage, color = ogColors.secondaryText)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    viewModel.updateThread(req.copy(isRequest = false, unreadCount = 0))
                                    onOpenThread(req.id)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = IgBlue),
                                modifier = Modifier.weight(1f)
                            ) { Text("Accept", color = Color.White) }
                            OutlinedButton(
                                onClick = { viewModel.deleteThread(req.id) },
                                modifier = Modifier.weight(1f)
                            ) { Text("Delete", color = LikeRed) }
                        }
                    }
                }
            }
        }
    }
}
