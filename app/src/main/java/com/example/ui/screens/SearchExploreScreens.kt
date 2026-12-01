package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.OgAvatar
import com.example.ui.components.OgMediaImage
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.IgBlue
import com.example.ui.theme.LocalOgColors
import com.example.ui.viewmodel.OgViewModel

@Composable
fun SearchAndExploreScreen(
    viewModel: OgViewModel,
    initialQuery: String = "",
    onOpenProfile: (String) -> Unit,
    onOpenPostDetails: (String) -> Unit,
    onOpenReels: () -> Unit
) {
    val ogColors = LocalOgColors.current
    var query by remember(initialQuery) { mutableStateOf(initialQuery) }
    var isSearchFocused by remember { mutableStateOf(initialQuery.isNotBlank()) }
    var selectedCategory by remember { mutableStateOf("For You") }
    var confirmClearHistory by remember { mutableStateOf(false) }

    val posts by viewModel.feedPosts.collectAsStateWithLifecycle()
    val users by viewModel.allUsers.collectAsStateWithLifecycle()
    val history by viewModel.searchHistory.collectAsStateWithLifecycle()
    val me by viewModel.currentUser.collectAsStateWithLifecycle()

    val categories = listOf("For You", "Photography", "Travel", "Design", "Tech")
    val trendingHashtags = listOf("#neon", "#alpine", "#ogstudio", "#reels", "#nightphotography", "#coffee")

    val filteredUsers = remember(query, users, me) {
        if (query.isBlank()) emptyList()
        else users.filter {
            it.id != me?.id && !it.isBlocked && (
                it.username.contains(query, ignoreCase = true) ||
                    it.displayName.contains(query, ignoreCase = true) ||
                    it.bioBadge.contains(query, ignoreCase = true)
                )
        }
    }

    val filteredPosts = remember(query, selectedCategory, posts) {
        posts.filter { post ->
            val matchesCat = selectedCategory == "For You" || post.category.equals(selectedCategory, ignoreCase = true)
            val matchesQuery = query.isBlank() ||
                post.caption.contains(query, ignoreCase = true) ||
                post.hashtagsCsv.contains(query, ignoreCase = true) ||
                post.authorUsername.contains(query, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Instagram-style Search Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    isSearchFocused = true
                },
                placeholder = { Text("Search users, #hashtags, captions...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear query")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("explore_search_input")
            )
            if (isSearchFocused) {
                TextButton(onClick = {
                    if (query.isNotBlank()) viewModel.recordSearch(query)
                    isSearchFocused = false
                }) {
                    Text("Done", color = IgBlue)
                }
            }
        }

        if (isSearchFocused && query.isBlank()) {
            // Search History + Trending Hashtags
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text("Trending Hashtags", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(trendingHashtags) { tag ->
                            AssistChip(
                                onClick = {
                                    query = tag
                                    viewModel.recordSearch(tag)
                                },
                                label = { Text(tag) },
                                leadingIcon = { Icon(Icons.Filled.Tag, null, modifier = Modifier.size(16.dp), tint = ElectricPurple) }
                            )
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recent Searches", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (history.isNotEmpty()) {
                            TextButton(onClick = { confirmClearHistory = true }) {
                                Text("Clear all", color = IgBlue)
                            }
                        }
                    }
                }
                if (history.isEmpty()) {
                    item {
                        Text("Your recent searches will appear here.", color = ogColors.secondaryText)
                    }
                } else {
                    items(history, key = { it.query }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { query = item.query }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Search, null, tint = ogColors.secondaryText, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(item.query, modifier = Modifier.weight(1f))
                            IconButton(onClick = { viewModel.deleteSearchQuery(item.query) }) {
                                Icon(Icons.Filled.Close, contentDescription = "Remove search item", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        } else {
            // Category Chips + Reset Recommendations
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                IconButton(onClick = { viewModel.resetRecommendations() }) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Reset recommendations", tint = ogColors.secondaryText)
                }
            }

            if (filteredUsers.isNotEmpty()) {
                LazyColumn(modifier = Modifier.height(150.dp).padding(horizontal = 12.dp)) {
                    items(filteredUsers, key = { it.id }) { creator ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.recordSearch(creator.username)
                                    onOpenProfile(creator.id)
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OgAvatar(creator.avatarUri, creator.avatarResName, creator.username, size = 42.dp, hasStoryRing = true)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(creator.username, fontWeight = FontWeight.Bold)
                                Text(creator.displayName, style = MaterialTheme.typography.bodyMedium, color = ogColors.secondaryText)
                            }
                            Button(
                                onClick = { viewModel.toggleFollow(creator.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = if (creator.isFollowing) ogColors.border else IgBlue),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                            ) {
                                Text(if (creator.isFollowing) "Following" else "Follow", color = Color.White)
                            }
                        }
                    }
                }
            }

            // 3-Column Instagram Explore Grid
            if (filteredPosts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No explore matches", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { query = ""; selectedCategory = "For You" }) {
                            Text("Reset filters", color = IgBlue)
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(filteredPosts, key = { it.id }) { post ->
                        val firstUri = post.mediaUrisCsv.split(",").firstOrNull().orEmpty()
                        val firstRes = post.mediaResCsv.split(",").firstOrNull().orEmpty()
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clickable {
                                    if (post.isVideo) onOpenReels() else onOpenPostDetails(post.id)
                                }
                                .testTag("explore_tile_${post.id}")
                        ) {
                            OgMediaImage(
                                mediaUri = firstUri,
                                fallbackResName = firstRes,
                                contentDescription = post.altText.ifBlank { post.caption },
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            if (post.isCarousel) {
                                Icon(
                                    Icons.Filled.Collections,
                                    contentDescription = "Carousel",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(16.dp)
                                )
                            } else if (post.isVideo) {
                                Icon(
                                    Icons.Filled.PlayArrow,
                                    contentDescription = "Reel",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { viewModel.markPostNotInterested(post.id) },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(28.dp)
                            ) {
                                Icon(
                                    Icons.Filled.VisibilityOff,
                                    contentDescription = "Not interested",
                                    tint = Color.White.copy(alpha = 0.78f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (confirmClearHistory) {
        ConfirmActionDialog(
            title = "Clear Search History?",
            message = "All recent searches will be removed.",
            confirmLabel = "Clear",
            isDestructive = true,
            onConfirm = {
                viewModel.clearSearchHistory()
                confirmClearHistory = false
            },
            onDismiss = { confirmClearHistory = false }
        )
    }
}
