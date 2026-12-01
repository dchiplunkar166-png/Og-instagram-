package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DataSaverOn
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.repository.AiTaskType
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.IgBlue
import com.example.ui.theme.LikeRed
import com.example.ui.theme.LocalOgColors
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.AiUiState
import com.example.ui.viewmodel.OgViewModel

@Composable
fun SettingsHubScreen(
    viewModel: OgViewModel,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
    onLoggedOut: () -> Unit
) {
    val ogColors = LocalOgColors.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    var confirmLogout by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Settings & Activity", style = MaterialTheme.typography.titleLarge)
        }

        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Palette, null)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Dark Mode", style = MaterialTheme.typography.titleMedium)
                            Text("Black default, toggle for Light mode", style = MaterialTheme.typography.labelSmall, color = ogColors.secondaryText)
                        }
                    }
                    Switch(checked = prefs.darkModeEnabled, onCheckedChange = { viewModel.updateBoolPref("darkMode", it) })
                }
            }
            item { SettingsRow(Icons.Filled.Lock, "Account Privacy") { onNavigate("privacy_settings") } }
            item { SettingsRow(Icons.Filled.Security, "Account Security") { onNavigate("account_security") } }
            item { SettingsRow(Icons.Filled.Shield, "OG Safety Center") { onNavigate("safety_center") } }
            item { SettingsRow(Icons.Filled.Notifications, "Notifications & Quiet Hours") { onNavigate("privacy_settings") } }
            item { SettingsRow(Icons.Filled.AccessibilityNew, "Accessibility") { onNavigate("accessibility_settings") } }
            item { SettingsRow(Icons.Filled.DataSaverOn, "Data Saver & Media Quality") { onNavigate("data_saver_settings") } }
            item { SettingsRow(Icons.Filled.AutoAwesome, "OG AI Assistant") { onNavigate("ai_assistant") } }
            item { SettingsRow(Icons.Filled.Help, "Help, Support & About OG") { onNavigate("help_support") } }

            item {
                HorizontalDivider(color = ogColors.border, modifier = Modifier.padding(vertical = 10.dp))
                TextButton(onClick = { confirmLogout = true }) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = IgBlue)
                    Spacer(Modifier.width(8.dp))
                    Text("Log out", color = IgBlue, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = { confirmDelete = true }) {
                    Icon(Icons.Filled.DeleteForever, null, tint = LikeRed)
                    Spacer(Modifier.width(8.dp))
                    Text("Delete account", color = LikeRed)
                }
            }
        }
    }

    if (confirmLogout) {
        ConfirmActionDialog(
            title = "Log out of OG Instagram?",
            message = "You can sign back in anytime with your handle.",
            confirmLabel = "Log out",
            onConfirm = {
                confirmLogout = false
                viewModel.logout()
                onLoggedOut()
            },
            onDismiss = { confirmLogout = false }
        )
    }
    if (confirmDelete) {
        ConfirmActionDialog(
            title = "Delete Account?",
            message = "This permanently removes your local OG Instagram account.",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = {
                confirmDelete = false
                viewModel.deleteAccount()
                onLoggedOut()
            },
            onDismiss = { confirmDelete = false }
        )
    }
}

@Composable
private fun SettingsRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null)
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun SafetyCenterScreen(
    viewModel: OgViewModel,
    onBack: () -> Unit
) {
    val ogColors = LocalOgColors.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val users by viewModel.allUsers.collectAsStateWithLifecycle()
    var hiddenWords by remember(prefs.hiddenWordsCsv) { mutableStateOf(prefs.hiddenWordsCsv) }
    var showExportDialog by remember { mutableStateOf(false) }

    val blockedUsers = users.filter { it.isBlocked }
    val restrictedUsers = users.filter { it.isRestricted }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("OG Safety Center", style = MaterialTheme.typography.titleLarge)
        }
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                ToggleRow("Comment Keyword Filtering", prefs.commentFilterEnabled) { viewModel.updateBoolPref("commentFilter", it) }
                ToggleRow("Spam Detection & Protection", prefs.spamProtectionEnabled) { viewModel.updateBoolPref("spamProtection", it) }
                ToggleRow("Quiet Mode", prefs.quietModeEnabled) { viewModel.updateBoolPref("quietMode", it) }
            }
            item {
                OutlinedTextField(
                    value = hiddenWords,
                    onValueChange = { hiddenWords = it },
                    label = { Text("Hidden words (comma-separated)") },
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(onClick = {
                    viewModel.updateStringPref("hiddenWords", hiddenWords)
                    viewModel.emitToast("Hidden words updated")
                }) { Text("Save Hidden Words", color = IgBlue) }
            }
            item {
                Text("Sensitive Content Control", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Less", "Standard", "More").forEach { lvl ->
                        FilterChip(selected = prefs.sensitiveContentLevel == lvl, onClick = { viewModel.updateStringPref("sensitiveContent", lvl) }, label = { Text(lvl) })
                    }
                }
            }
            item {
                Text("Screen-Time Reminder (${prefs.screenTimeReminderMinutes} min)", style = MaterialTheme.typography.titleMedium)
                Slider(
                    value = prefs.screenTimeReminderMinutes.toFloat(),
                    onValueChange = { viewModel.updateScreenTime(it.toInt()) },
                    valueRange = 15f..180f
                )
            }
            item {
                Text("Blocked Accounts (${blockedUsers.size})", style = MaterialTheme.typography.titleMedium)
                if (blockedUsers.isEmpty()) Text("No blocked accounts", color = ogColors.secondaryText)
                blockedUsers.forEach { u ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("@${u.username}")
                        TextButton(onClick = { viewModel.toggleBlockUser(u.id) }) { Text("Unblock", color = IgBlue) }
                    }
                }
                Text("Restricted Accounts (${restrictedUsers.size})", style = MaterialTheme.typography.titleMedium)
                restrictedUsers.forEach { u ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("@${u.username}")
                        TextButton(onClick = { viewModel.toggleRestrictUser(u.id) }) { Text("Unrestrict", color = IgBlue) }
                    }
                }
            }
            item {
                OutlinedButton(onClick = { showExportDialog = true }, modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                    Text("Download Personal Data Summary")
                }
            }
        }
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Personal Data Archive") },
            text = { Text("Your local OG Instagram profile, posts, comments, saved collections, and privacy logs are stored securely in on-device storage.") },
            confirmButton = { TextButton(onClick = { showExportDialog = false }) { Text("OK") } }
        )
    }
}

@Composable
fun PrivacySettingsScreen(viewModel: OgViewModel, onBack: () -> Unit) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Privacy & Notifications", style = MaterialTheme.typography.titleLarge)
        }
        ToggleRow("Private Account", prefs.isPrivateAccount) { viewModel.updateBoolPref("isPrivateAccount", it) }
        ToggleRow("Show Activity Status (Online)", prefs.showActivityStatus) { viewModel.updateBoolPref("showActivityStatus", it) }
        ToggleRow("Read Receipts in Chats", prefs.readReceipts) { viewModel.updateBoolPref("readReceipts", it) }
        ToggleRow("Push Notifications", prefs.pushNotificationsEnabled) { viewModel.updateBoolPref("pushNotifs", it) }
        ToggleRow("Mute Likes Notifications", prefs.muteLikesNotifs) { viewModel.updateBoolPref("muteLikes", it) }
        ToggleRow("Mute Comments Notifications", prefs.muteCommentsNotifs) { viewModel.updateBoolPref("muteComments", it) }
        Text("Quiet Hours: ${prefs.quietHoursRange}", style = MaterialTheme.typography.bodyMedium)
        Text("Message Requests: ${prefs.messageRequestControl}", style = MaterialTheme.typography.bodyMedium)
        Text("Mentions & Tags: ${prefs.mentionPermission}", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun AccountSecurityScreen(viewModel: OgViewModel, onBack: () -> Unit) {
    var twoFactor by remember { mutableStateOf(true) }
    var recoveryEmail by remember { mutableStateOf("alex@oginstagram.social") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Account Security", style = MaterialTheme.typography.titleLarge)
        }
        ToggleRow("Two-Factor Authentication", twoFactor) { twoFactor = it }
        OutlinedTextField(value = recoveryEmail, onValueChange = { recoveryEmail = it }, label = { Text("Recovery email") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Button(
            onClick = { viewModel.emitToast("Security preferences updated") },
            colors = ButtonDefaults.buttonColors(containerColor = IgBlue)
        ) { Text("Save Security Settings", color = Color.White) }
        Text("Active Session: Android Device (Current)", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun AccessibilitySettingsScreen(viewModel: OgViewModel, onBack: () -> Unit) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Accessibility", style = MaterialTheme.typography.titleLarge)
        }
        Text("Adjustable Text Size (${String.format("%.2fx", prefs.textScale)})", style = MaterialTheme.typography.titleMedium)
        Slider(value = prefs.textScale, onValueChange = { viewModel.updateTextScale(it) }, valueRange = 0.85f..1.35f)
        ToggleRow("Reduced Motion Mode", prefs.reducedMotion) { viewModel.updateBoolPref("reducedMotion", it) }
        ToggleRow("Auto Video Captions", prefs.autoVideoCaptions) { viewModel.updateBoolPref("autoVideoCaptions", it) }
    }
}

@Composable
fun DataSaverSettingsScreen(viewModel: OgViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    var cacheLabel by remember { mutableStateOf("Calculate & Clear Cache") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Data Saver & Media", style = MaterialTheme.typography.titleLarge)
        }
        ToggleRow("Data Saver Mode (Lower-res media)", prefs.dataSaverEnabled) { viewModel.updateBoolPref("dataSaver", it) }
        ToggleRow("Autoplay Videos", prefs.autoplayVideos) { viewModel.updateBoolPref("autoplayVideos", it) }
        ToggleRow("Wi-Fi Only Uploads", prefs.wifiOnlyUploads) { viewModel.updateBoolPref("wifiOnlyUploads", it) }
        Text("Video Streaming Quality", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Auto", "High", "Data Saver").forEach { q ->
                FilterChip(selected = prefs.videoQuality == q, onClick = { viewModel.updateStringPref("videoQuality", q) }, label = { Text(q) })
            }
        }
        OutlinedButton(
            onClick = {
                context.cacheDir.deleteRecursively()
                cacheLabel = "Cache cleared (0 KB)"
                viewModel.emitToast("Media cache cleared")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(cacheLabel)
        }
    }
}

@Composable
fun AiAssistantScreen(
    viewModel: OgViewModel,
    onBack: () -> Unit,
    onUseInPostDraft: () -> Unit
) {
    val ogColors = LocalOgColors.current
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current

    var selectedTask by remember { mutableStateOf(AiTaskType.CAPTION_GENERATOR) }
    var inputPrompt by remember { mutableStateOf("") }
    var tone by remember { mutableStateOf(prefs.aiTonePreference) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("OG AI Assistant", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            Switch(checked = prefs.aiAssistantEnabled, onCheckedChange = { viewModel.updateBoolPref("aiEnabled", it) })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Mandatory Firebase AI notice when Firebase setup was declined
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = WarningAmber.copy(alpha = 0.16f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Info, null, tint = WarningAmber)
                        Spacer(Modifier.width(8.dp))
                        Text(viewModel.aiRepository.requiresFirebaseSetupNotice, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AiTaskType.entries) { task ->
                        FilterChip(
                            selected = selectedTask == task,
                            onClick = { selectedTask = task },
                            label = { Text(task.label) }
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Creative", "Witty", "Minimal", "Poetic").forEach { t ->
                        FilterChip(selected = tone == t, onClick = { tone = t }, label = { Text(t) })
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = inputPrompt,
                    onValueChange = { inputPrompt = it },
                    label = { Text(selectedTask.label) },
                    placeholder = { Text(selectedTask.hint) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("ai_prompt_input")
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    enabled = prefs.aiAssistantEnabled && aiState !is AiUiState.Loading,
                    onClick = { viewModel.runAiTask(selectedTask, inputPrompt, tone) },
                    modifier = Modifier.fillMaxWidth().testTag("ai_generate_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                ) {
                    Icon(Icons.Filled.AutoAwesome, null, tint = Color.White)
                    Spacer(Modifier.width(6.dp))
                    Text("Generate Preview", color = Color.White)
                }
            }

            item {
                when (val s = aiState) {
                    is AiUiState.Idle -> {}
                    is AiUiState.Loading -> {
                        Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    is AiUiState.Error -> {
                        Text(s.message, color = LikeRed)
                    }
                    is AiUiState.Success -> {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ogColors.cardSurface),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Review Before Using (Never Auto-Published)", style = MaterialTheme.typography.labelSmall, color = ElectricPurple)
                                Text(s.result, style = MaterialTheme.typography.bodyLarge)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = {
                                        clipboard.setText(AnnotatedString(s.result))
                                        viewModel.emitToast("Copied to clipboard")
                                    }) {
                                        Icon(Icons.Filled.ContentCopy, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Copy")
                                    }
                                    Button(
                                        onClick = {
                                            viewModel.setPendingAiCaption(s.result)
                                            onUseInPostDraft()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = IgBlue)
                                    ) {
                                        Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Use in New Post", color = Color.White)
                                    }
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
fun HelpAndSupportScreen(viewModel: OgViewModel, onBack: () -> Unit) {
    val ogColors = LocalOgColors.current
    var reportText by remember { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Help, Support & About", style = MaterialTheme.typography.titleLarge)
        }
        Text("About OG Instagram", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("OG Instagram v1.0 • Pure social photo & short-video sharing with local Room persistence, Story Studio, Reels, Profile Studio, Notes, and Safety Center.", color = ogColors.secondaryText)
        HorizontalDivider(color = ogColors.border)
        Text("Privacy Policy & Terms", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Your media stays private unless shared. Close Friends lists are never exposed publicly. Block and restrict controls take effect immediately.", color = ogColors.secondaryText)
        HorizontalDivider(color = ogColors.border)
        OutlinedTextField(
            value = reportText,
            onValueChange = { reportText = it },
            label = { Text("Report a problem or feedback") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                if (reportText.isNotBlank()) {
                    viewModel.emitToast("Feedback logged. Thank you!")
                    reportText = ""
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = IgBlue)
        ) { Text("Submit", color = Color.White) }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
