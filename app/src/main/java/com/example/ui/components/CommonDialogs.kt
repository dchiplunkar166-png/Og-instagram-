package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Reply
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ChatThreadEntity
import com.example.data.local.CollectionEntity
import com.example.data.local.CommentEntity
import com.example.data.local.PostEntity
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.IgBlue
import com.example.ui.theme.LikeRed
import com.example.ui.theme.LocalOgColors
import com.example.ui.theme.ogPurpleBlueBrush

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    post: PostEntity,
    comments: List<CommentEntity>,
    currentUsername: String,
    isPostOwner: Boolean,
    onDismiss: () -> Unit,
    onAddComment: (text: String, parentId: String) -> Unit,
    onToggleLike: (CommentEntity) -> Unit,
    onTogglePin: (CommentEntity) -> Unit,
    onToggleHide: (CommentEntity) -> Unit,
    onDeleteComment: (CommentEntity) -> Unit,
    onReportComment: (CommentEntity) -> Unit
) {
    val ogColors = LocalOgColors.current
    var inputText by remember { mutableStateOf("") }
    var replyingTo by remember { mutableStateOf<CommentEntity?>(null) }
    var sortByTop by remember { mutableStateOf(true) }
    var translatedIds by remember { mutableStateOf(setOf<String>()) }

    val sortedComments = remember(comments, sortByTop) {
        val visible = comments.filter { !it.isHidden || isPostOwner }
        if (sortByTop) visible.sortedWith(compareByDescending<CommentEntity> { it.isPinned }.thenByDescending { it.likesCount })
        else visible.sortedWith(compareByDescending<CommentEntity> { it.isPinned }.thenByDescending { it.createdAt })
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ogColors.cardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Comments", style = MaterialTheme.typography.titleLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = sortByTop,
                        onClick = { sortByTop = true },
                        label = { Text("Top") }
                    )
                    FilterChip(
                        selected = !sortByTop,
                        onClick = { sortByTop = false },
                        label = { Text("Newest") }
                    )
                }
            }
            HorizontalDivider(color = ogColors.border, modifier = Modifier.padding(vertical = 8.dp))

            if (sortedComments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No comments yet. Start the conversation!", color = ogColors.secondaryText)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(sortedComments, key = { it.id }) { comment ->
                        val isReply = comment.parentCommentId.isNotBlank()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = if (isReply) 32.dp else 0.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            OgAvatar(
                                avatarUri = "",
                                avatarResName = comment.authorAvatarRes,
                                contentDescription = comment.authorUsername,
                                size = if (isReply) 26.dp else 32.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = comment.authorUsername,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = formatRelativeTime(comment.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ogColors.secondaryText
                                    )
                                    if (comment.isPinned) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Pinned",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ElectricPurple
                                        )
                                    }
                                    if (comment.isHidden) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Hidden", style = MaterialTheme.typography.labelSmall, color = LikeRed)
                                    }
                                }
                                Text(
                                    text = if (comment.id in translatedIds) "[Translated] ${comment.text}" else comment.text,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Text(
                                        text = "Reply",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ogColors.secondaryText,
                                        modifier = Modifier.clickable {
                                            replyingTo = comment
                                            inputText = "@${comment.authorUsername} "
                                        }
                                    )
                                    Text(
                                        text = if (comment.id in translatedIds) "Original" else "Translate",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ogColors.secondaryText,
                                        modifier = Modifier.clickable {
                                            translatedIds = if (comment.id in translatedIds) translatedIds - comment.id else translatedIds + comment.id
                                        }
                                    )
                                    if (isPostOwner) {
                                        Icon(
                                            imageVector = Icons.Filled.PushPin,
                                            contentDescription = "Pin comment",
                                            tint = if (comment.isPinned) ElectricPurple else ogColors.secondaryText,
                                            modifier = Modifier
                                                .size(15.dp)
                                                .clickable { onTogglePin(comment) }
                                        )
                                        Icon(
                                            imageVector = Icons.Filled.VisibilityOff,
                                            contentDescription = "Hide comment",
                                            tint = ogColors.secondaryText,
                                            modifier = Modifier
                                                .size(15.dp)
                                                .clickable { onToggleHide(comment) }
                                        )
                                    }
                                    if (comment.authorUsername == currentUsername || isPostOwner) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Delete comment",
                                            tint = ogColors.secondaryText,
                                            modifier = Modifier
                                                .size(15.dp)
                                                .clickable { onDeleteComment(comment) }
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.Flag,
                                            contentDescription = "Report comment",
                                            tint = ogColors.secondaryText,
                                            modifier = Modifier
                                                .size(15.dp)
                                                .clickable { onReportComment(comment) }
                                        )
                                    }
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                IconButton(onClick = { onToggleLike(comment) }, modifier = Modifier.size(32.dp)) {
                                    Icon(
                                        imageVector = if (comment.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Like comment",
                                        tint = if (comment.isLiked) LikeRed else ogColors.secondaryText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                if (comment.likesCount > 0) {
                                    Text("${comment.likesCount}", style = MaterialTheme.typography.labelSmall, color = ogColors.secondaryText)
                                }
                            }
                        }
                    }
                }
            }

            if (replyingTo != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Replying to @${replyingTo?.authorUsername}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricBlue
                    )
                    Text(
                        "Cancel",
                        style = MaterialTheme.typography.labelSmall,
                        color = LikeRed,
                        modifier = Modifier.clickable { replyingTo = null }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Add a comment as @$currentUsername...") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            onAddComment(inputText, replyingTo?.id.orEmpty())
                            inputText = ""
                            replyingTo = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IgBlue)
                ) {
                    Text("Post", color = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareAndCollectionsSheet(
    post: PostEntity,
    threads: List<ChatThreadEntity>,
    collections: List<CollectionEntity>,
    isOwnPost: Boolean,
    onDismiss: () -> Unit,
    onSendToThread: (ChatThreadEntity) -> Unit,
    onSaveToCollection: (String) -> Unit,
    onNotInterested: () -> Unit,
    onReportPost: () -> Unit,
    onDeleteOwnPost: () -> Unit
) {
    val ogColors = LocalOgColors.current
    var confirmDelete by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = ogColors.cardSurface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Share & Options", style = MaterialTheme.typography.titleLarge)
            Text("Send to Chat", style = MaterialTheme.typography.labelLarge, color = ogColors.secondaryText)
            threads.take(4).forEach { thread ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSendToThread(thread) }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OgAvatar("", thread.avatarResName, thread.title, size = 34.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(thread.title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    Text("Send", color = IgBlue, fontWeight = FontWeight.Bold)
                }
            }

            HorizontalDivider(color = ogColors.border)
            Text("Save to Collection", style = MaterialTheme.typography.labelLarge, color = ogColors.secondaryText)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                collections.take(3).forEach { col ->
                    FilterChip(
                        selected = post.isBookmarked && post.collectionName == col.name,
                        onClick = { onSaveToCollection(col.name) },
                        label = { Text(col.name) },
                        leadingIcon = { Icon(Icons.Filled.Bookmark, null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }

            HorizontalDivider(color = ogColors.border)
            if (isOwnPost) {
                TextButton(onClick = { confirmDelete = true }) {
                    Icon(Icons.Filled.Delete, null, tint = LikeRed)
                    Spacer(Modifier.width(8.dp))
                    Text("Delete Post", color = LikeRed)
                }
            } else {
                TextButton(onClick = onNotInterested) {
                    Icon(Icons.Filled.VisibilityOff, null, tint = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.width(8.dp))
                    Text("Not Interested")
                }
                TextButton(onClick = onReportPost) {
                    Icon(Icons.Filled.Flag, null, tint = LikeRed)
                    Spacer(Modifier.width(8.dp))
                    Text("Report Post", color = LikeRed)
                }
            }
        }
    }

    if (confirmDelete) {
        ConfirmActionDialog(
            title = "Delete Post?",
            message = "This post and its engagement stats will be permanently removed.",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = {
                confirmDelete = false
                onDeleteOwnPost()
            },
            onDismiss = { confirmDelete = false }
        )
    }
}

@Composable
fun ProfileQrDialog(username: String, displayName: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("OG Profile QR", fontWeight = FontWeight.Bold) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(ogPurpleBlueBrush())
                        .padding(16.dp)
                ) {
                    Canvas(modifier = Modifier.size(148.dp)) {
                        val step = size.width / 7f
                        val pattern = listOf(
                            1, 1, 1, 0, 1, 1, 1,
                            1, 0, 1, 1, 1, 0, 1,
                            1, 1, 1, 0, 1, 1, 1,
                            0, 1, 0, 1, 0, 1, 0,
                            1, 1, 1, 1, 1, 0, 1,
                            1, 0, 1, 0, 0, 1, 1,
                            1, 1, 1, 0, 1, 0, 1
                        )
                        pattern.forEachIndexed { i, v ->
                            if (v == 1) {
                                val r = i / 7
                                val c = i % 7
                                drawRect(
                                    color = Color.White,
                                    topLeft = Offset(c * step + 2f, r * step + 2f),
                                    size = Size(step - 4f, step - 4f)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("@$username", style = MaterialTheme.typography.titleLarge)
                Text(displayName, style = MaterialTheme.typography.bodyMedium, color = LocalOgColors.current.secondaryText)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}

@Composable
fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmLabel: String,
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = if (isDestructive) LikeRed else IgBlue, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
