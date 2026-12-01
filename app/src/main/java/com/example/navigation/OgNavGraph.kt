package com.example.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.OgAvatar
import com.example.ui.screens.AccessibilitySettingsScreen
import com.example.ui.screens.AccountSecurityScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.ChatConversationScreen
import com.example.ui.screens.ChatListScreen
import com.example.ui.screens.CloseFriendsScreen
import com.example.ui.screens.CollectionsScreen
import com.example.ui.screens.CommentsScreen
import com.example.ui.screens.CreatePostScreen
import com.example.ui.screens.CreatorDashboardScreen
import com.example.ui.screens.DataSaverSettingsScreen
import com.example.ui.screens.DraftVaultScreen
import com.example.ui.screens.EditProfileScreen
import com.example.ui.screens.FollowersFollowingScreen
import com.example.ui.screens.HelpAndSupportScreen
import com.example.ui.screens.HomeFeedScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MessageRequestsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OgNotesScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PostDetailsScreen
import com.example.ui.screens.PrivacySettingsScreen
import com.example.ui.screens.ProfileStudioScreen
import com.example.ui.screens.ReelEditorScreen
import com.example.ui.screens.ReelsFeedScreen
import com.example.ui.screens.SafetyCenterScreen
import com.example.ui.screens.ScheduledPostsScreen
import com.example.ui.screens.SearchAndExploreScreen
import com.example.ui.screens.SettingsHubScreen
import com.example.ui.screens.SignupScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StoryStudioScreen
import com.example.ui.screens.StoryViewerScreen
import com.example.ui.screens.UserProfileScreen
import com.example.ui.theme.LocalOgColors
import com.example.ui.viewmodel.OgViewModel

object OgRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val CREATE_POST = "create_post"
    const val REELS = "reels"
    const val PROFILE = "profile"
    const val USER_PROFILE = "user_profile/{userId}"
    const val EDIT_PROFILE = "edit_profile"
    const val PROFILE_STUDIO = "profile_studio"
    const val FOLLOWERS = "followers/{isFollowers}"
    const val STORY_VIEWER = "story_viewer/{authorId}"
    const val STORY_STUDIO = "story_studio"
    const val REEL_EDITOR = "reel_editor"
    const val POST_DETAILS = "post_details/{postId}"
    const val COMMENTS = "comments/{postId}"
    const val CHAT_LIST = "chat_list"
    const val CHAT_THREAD = "chat_thread/{threadId}"
    const val OG_NOTES = "og_notes"
    const val MESSAGE_REQUESTS = "message_requests"
    const val NOTIFICATIONS = "notifications"
    const val CREATOR_DASHBOARD = "creator_dashboard"
    const val COLLECTIONS = "collections"
    const val DRAFT_VAULT = "draft_vault"
    const val SCHEDULED_POSTS = "scheduled_posts"
    const val CLOSE_FRIENDS = "close_friends"
    const val SAFETY_CENTER = "safety_center"
    const val SETTINGS = "settings"
    const val PRIVACY_SETTINGS = "privacy_settings"
    const val ACCOUNT_SECURITY = "account_security"
    const val ACCESSIBILITY_SETTINGS = "accessibility_settings"
    const val DATA_SAVER_SETTINGS = "data_saver_settings"
    const val AI_ASSISTANT = "ai_assistant"
    const val HELP_SUPPORT = "help_support"
}

@Composable
fun OgNavHost(viewModel: OgViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val me by viewModel.currentUser.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val topLevelRoutes = setOf(OgRoutes.HOME, OgRoutes.EXPLORE, OgRoutes.REELS, OgRoutes.PROFILE)
    val showBottomBar = currentRoute in topLevelRoutes

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showBottomBar && !isWideScreen) {
                    InstagramBottomBar(
                        currentRoute = currentRoute.orEmpty(),
                        isReels = currentRoute == OgRoutes.REELS,
                        avatarUri = me?.avatarUri.orEmpty(),
                        avatarRes = me?.avatarResName ?: "img_creator_portrait",
                        onSelectTab = { route ->
                            if (route == OgRoutes.CREATE_POST) {
                                navController.navigate(OgRoutes.CREATE_POST)
                            } else {
                                navController.navigate(route) {
                                    popUpTo(OgRoutes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize()) {
                if (showBottomBar && isWideScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.background,
                        modifier = Modifier.fillMaxHeight().statusBarsPadding()
                    ) {
                        NavigationRailItem(
                            selected = currentRoute == OgRoutes.HOME,
                            onClick = { navController.navigate(OgRoutes.HOME) { launchSingleTop = true } },
                            icon = { Icon(Icons.Filled.Home, "Home") }
                        )
                        NavigationRailItem(
                            selected = currentRoute == OgRoutes.EXPLORE,
                            onClick = { navController.navigate(OgRoutes.EXPLORE) { launchSingleTop = true } },
                            icon = { Icon(Icons.Filled.Search, "Explore") }
                        )
                        NavigationRailItem(
                            selected = false,
                            onClick = { navController.navigate(OgRoutes.CREATE_POST) },
                            icon = { Icon(Icons.Filled.AddBox, "Create") }
                        )
                        NavigationRailItem(
                            selected = currentRoute == OgRoutes.REELS,
                            onClick = { navController.navigate(OgRoutes.REELS) { launchSingleTop = true } },
                            icon = { Icon(Icons.Filled.Movie, "Reels") }
                        )
                        NavigationRailItem(
                            selected = currentRoute == OgRoutes.PROFILE,
                            onClick = { navController.navigate(OgRoutes.PROFILE) { launchSingleTop = true } },
                            icon = { OgAvatar(me?.avatarUri.orEmpty(), me?.avatarResName ?: "img_creator_portrait", "Profile", size = 26.dp) }
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(
                            bottom = if (showBottomBar && !isWideScreen) innerPadding.calculateBottomPadding() else 0.dp
                        )
                        .then(if (currentRoute in setOf(OgRoutes.HOME, OgRoutes.EXPLORE, OgRoutes.PROFILE)) Modifier.statusBarsPadding() else Modifier)
                ) {
                    NavHost(navController = navController, startDestination = OgRoutes.SPLASH) {
                        composable(OgRoutes.SPLASH) {
                            SplashScreen(
                                onFinished = {
                                    val dest = when {
                                        !prefs.hasSeenOnboarding -> OgRoutes.ONBOARDING
                                        !prefs.isLoggedIn -> OgRoutes.LOGIN
                                        else -> OgRoutes.HOME
                                    }
                                    navController.navigate(dest) {
                                        popUpTo(OgRoutes.SPLASH) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(OgRoutes.ONBOARDING) {
                            OnboardingScreen(
                                onFinish = {
                                    viewModel.setOnboardingSeen()
                                    val dest = if (prefs.isLoggedIn) OgRoutes.HOME else OgRoutes.LOGIN
                                    navController.navigate(dest) {
                                        popUpTo(OgRoutes.ONBOARDING) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(OgRoutes.LOGIN) {
                            LoginScreen(
                                viewModel = viewModel,
                                onLoginSuccess = {
                                    navController.navigate(OgRoutes.HOME) {
                                        popUpTo(OgRoutes.LOGIN) { inclusive = true }
                                    }
                                },
                                onNavigateToSignup = { navController.navigate(OgRoutes.SIGNUP) }
                            )
                        }
                        composable(OgRoutes.SIGNUP) {
                            SignupScreen(
                                viewModel = viewModel,
                                onSignupSuccess = {
                                    navController.navigate(OgRoutes.HOME) {
                                        popUpTo(OgRoutes.LOGIN) { inclusive = true }
                                    }
                                },
                                onBackToLogin = { navController.popBackStack() }
                            )
                        }
                        composable(OgRoutes.HOME) {
                            HomeFeedScreen(
                                viewModel = viewModel,
                                onOpenNotifications = { navController.navigate(OgRoutes.NOTIFICATIONS) },
                                onOpenMessages = { navController.navigate(OgRoutes.CHAT_LIST) },
                                onOpenStoryViewer = { authorId -> navController.navigate("story_viewer/$authorId") },
                                onOpenStoryCreator = { navController.navigate(OgRoutes.STORY_STUDIO) },
                                onOpenProfile = { userId ->
                                    if (userId == me?.id) navController.navigate(OgRoutes.PROFILE)
                                    else navController.navigate("user_profile/$userId")
                                },
                                onOpenPostDetails = { postId -> navController.navigate("post_details/$postId") },
                                onSearchHashtag = { navController.navigate("${OgRoutes.EXPLORE}?q=${it.removePrefix("#")}") },
                                onOpenCreatePost = { navController.navigate(OgRoutes.CREATE_POST) }
                            )
                        }
                        composable(
                            route = "${OgRoutes.EXPLORE}?q={q}",
                            arguments = listOf(navArgument("q") { defaultValue = ""; type = NavType.StringType })
                        ) { entry ->
                            val initialQ = entry.arguments?.getString("q").orEmpty()
                            SearchAndExploreScreen(
                                viewModel = viewModel,
                                initialQuery = initialQ,
                                onOpenProfile = { userId -> navController.navigate("user_profile/$userId") },
                                onOpenPostDetails = { postId -> navController.navigate("post_details/$postId") },
                                onOpenReels = { navController.navigate(OgRoutes.REELS) }
                            )
                        }
                        composable(OgRoutes.EXPLORE) {
                            SearchAndExploreScreen(
                                viewModel = viewModel,
                                onOpenProfile = { userId -> navController.navigate("user_profile/$userId") },
                                onOpenPostDetails = { postId -> navController.navigate("post_details/$postId") },
                                onOpenReels = { navController.navigate(OgRoutes.REELS) }
                            )
                        }
                        composable(
                            route = "${OgRoutes.CREATE_POST}?draftId={draftId}",
                            arguments = listOf(navArgument("draftId") { nullable = true; defaultValue = null })
                        ) { entry ->
                            CreatePostScreen(
                                viewModel = viewModel,
                                draftPostId = entry.arguments?.getString("draftId"),
                                onClose = { navController.popBackStack() },
                                onOpenAiAssistant = { navController.navigate(OgRoutes.AI_ASSISTANT) },
                                onOpenStoryStudio = { navController.navigate(OgRoutes.STORY_STUDIO) },
                                onOpenReelEditor = { navController.navigate(OgRoutes.REEL_EDITOR) }
                            )
                        }
                        composable(OgRoutes.CREATE_POST) {
                            CreatePostScreen(
                                viewModel = viewModel,
                                onClose = { navController.popBackStack() },
                                onOpenAiAssistant = { navController.navigate(OgRoutes.AI_ASSISTANT) },
                                onOpenStoryStudio = { navController.navigate(OgRoutes.STORY_STUDIO) },
                                onOpenReelEditor = { navController.navigate(OgRoutes.REEL_EDITOR) }
                            )
                        }
                        composable(OgRoutes.REELS) {
                            ReelsFeedScreen(
                                viewModel = viewModel,
                                onOpenReelEditor = { navController.navigate(OgRoutes.REEL_EDITOR) },
                                onOpenProfile = { userId -> navController.navigate("user_profile/$userId") }
                            )
                        }
                        composable(OgRoutes.REEL_EDITOR) {
                            ReelEditorScreen(viewModel = viewModel, onClose = { navController.popBackStack() })
                        }
                        composable(OgRoutes.PROFILE) {
                            UserProfileScreen(
                                viewModel = viewModel,
                                targetUserId = null,
                                onOpenEditProfile = { navController.navigate(OgRoutes.EDIT_PROFILE) },
                                onOpenProfileStudio = { navController.navigate(OgRoutes.PROFILE_STUDIO) },
                                onOpenFollowers = { _, isFollowers -> navController.navigate("followers/$isFollowers") },
                                onOpenPostDetails = { postId -> navController.navigate("post_details/$postId") },
                                onOpenStoryViewer = { authorId -> navController.navigate("story_viewer/$authorId") },
                                onOpenCreatePost = { navController.navigate(OgRoutes.CREATE_POST) },
                                onOpenMenuRoute = { route -> navController.navigate(route) },
                                onOpenDirectChat = { threadId -> navController.navigate("chat_thread/$threadId") }
                            )
                        }
                        composable(
                            route = OgRoutes.USER_PROFILE,
                            arguments = listOf(navArgument("userId") { type = NavType.StringType })
                        ) { entry ->
                            UserProfileScreen(
                                viewModel = viewModel,
                                targetUserId = entry.arguments?.getString("userId"),
                                onOpenEditProfile = { navController.navigate(OgRoutes.EDIT_PROFILE) },
                                onOpenProfileStudio = { navController.navigate(OgRoutes.PROFILE_STUDIO) },
                                onOpenFollowers = { _, isFollowers -> navController.navigate("followers/$isFollowers") },
                                onOpenPostDetails = { postId -> navController.navigate("post_details/$postId") },
                                onOpenStoryViewer = { authorId -> navController.navigate("story_viewer/$authorId") },
                                onOpenCreatePost = { navController.navigate(OgRoutes.CREATE_POST) },
                                onOpenMenuRoute = { route -> navController.navigate(route) },
                                onOpenDirectChat = { threadId -> navController.navigate("chat_thread/$threadId") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(OgRoutes.EDIT_PROFILE) {
                            EditProfileScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable(OgRoutes.PROFILE_STUDIO) {
                            ProfileStudioScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable(
                            route = OgRoutes.FOLLOWERS,
                            arguments = listOf(navArgument("isFollowers") { type = NavType.BoolType })
                        ) { entry ->
                            FollowersFollowingScreen(
                                viewModel = viewModel,
                                initialFollowersTab = entry.arguments?.getBoolean("isFollowers") ?: true,
                                onOpenProfile = { userId -> navController.navigate("user_profile/$userId") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(
                            route = OgRoutes.STORY_VIEWER,
                            arguments = listOf(navArgument("authorId") { type = NavType.StringType })
                        ) { entry ->
                            StoryViewerScreen(
                                viewModel = viewModel,
                                initialAuthorId = entry.arguments?.getString("authorId").orEmpty(),
                                onClose = { navController.popBackStack() },
                                onOpenProfile = { userId -> navController.navigate("user_profile/$userId") }
                            )
                        }
                        composable(OgRoutes.STORY_STUDIO) {
                            StoryStudioScreen(viewModel = viewModel, onClose = { navController.popBackStack() })
                        }
                        composable(
                            route = OgRoutes.POST_DETAILS,
                            arguments = listOf(navArgument("postId") { type = NavType.StringType })
                        ) { entry ->
                            PostDetailsScreen(
                                viewModel = viewModel,
                                postId = entry.arguments?.getString("postId").orEmpty(),
                                onBack = { navController.popBackStack() },
                                onOpenProfile = { userId -> navController.navigate("user_profile/$userId") },
                                onOpenComments = { postId -> navController.navigate("comments/$postId") },
                                onSearchHashtag = { navController.navigate("${OgRoutes.EXPLORE}?q=${it.removePrefix("#")}") }
                            )
                        }
                        composable(
                            route = OgRoutes.COMMENTS,
                            arguments = listOf(navArgument("postId") { type = NavType.StringType })
                        ) { entry ->
                            CommentsScreen(
                                viewModel = viewModel,
                                postId = entry.arguments?.getString("postId").orEmpty(),
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(OgRoutes.CHAT_LIST) {
                            ChatListScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onOpenThread = { threadId -> navController.navigate("chat_thread/$threadId") },
                                onOpenNotes = { navController.navigate(OgRoutes.OG_NOTES) },
                                onOpenMessageRequests = { navController.navigate(OgRoutes.MESSAGE_REQUESTS) }
                            )
                        }
                        composable(
                            route = OgRoutes.CHAT_THREAD,
                            arguments = listOf(navArgument("threadId") { type = NavType.StringType })
                        ) { entry ->
                            ChatConversationScreen(
                                viewModel = viewModel,
                                threadId = entry.arguments?.getString("threadId").orEmpty(),
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(OgRoutes.OG_NOTES) {
                            OgNotesScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable(OgRoutes.MESSAGE_REQUESTS) {
                            MessageRequestsScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onOpenThread = { threadId -> navController.navigate("chat_thread/$threadId") }
                            )
                        }
                        composable(OgRoutes.NOTIFICATIONS) {
                            NotificationsScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onOpenSettings = { navController.navigate(OgRoutes.PRIVACY_SETTINGS) },
                                onOpenPost = { postId -> navController.navigate("post_details/$postId") }
                            )
                        }
                        composable(OgRoutes.CREATOR_DASHBOARD) {
                            CreatorDashboardScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable(OgRoutes.COLLECTIONS) {
                            CollectionsScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onOpenPost = { postId -> navController.navigate("post_details/$postId") }
                            )
                        }
                        composable(OgRoutes.DRAFT_VAULT) {
                            DraftVaultScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onResumePostDraft = { draftId -> navController.navigate("${OgRoutes.CREATE_POST}?draftId=$draftId") }
                            )
                        }
                        composable(OgRoutes.SCHEDULED_POSTS) {
                            ScheduledPostsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable(OgRoutes.CLOSE_FRIENDS) {
                            CloseFriendsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable(OgRoutes.SAFETY_CENTER) {
                            SafetyCenterScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable(OgRoutes.SETTINGS) {
                            SettingsHubScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onNavigate = { route -> navController.navigate(route) },
                                onLoggedOut = {
                                    navController.navigate(OgRoutes.LOGIN) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(OgRoutes.PRIVACY_SETTINGS) {
                            PrivacySettingsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable(OgRoutes.ACCOUNT_SECURITY) {
                            AccountSecurityScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable(OgRoutes.ACCESSIBILITY_SETTINGS) {
                            AccessibilitySettingsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable(OgRoutes.DATA_SAVER_SETTINGS) {
                            DataSaverSettingsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable(OgRoutes.AI_ASSISTANT) {
                            AiAssistantScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onUseInPostDraft = { navController.navigate(OgRoutes.CREATE_POST) }
                            )
                        }
                        composable(OgRoutes.HELP_SUPPORT) {
                            HelpAndSupportScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InstagramBottomBar(
    currentRoute: String,
    isReels: Boolean,
    avatarUri: String,
    avatarRes: String,
    onSelectTab: (String) -> Unit
) {
    val ogColors = LocalOgColors.current
    val bg = if (isReels) Color.Black else MaterialTheme.colorScheme.background
    val tint = if (isReels) Color.White else MaterialTheme.colorScheme.onBackground

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = if (isReels) Color.White.copy(0.15f) else ogColors.border, thickness = 0.5.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onSelectTab(OgRoutes.HOME) }
                    .testTag("nav_home"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (currentRoute == OgRoutes.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = "Home",
                    tint = tint,
                    modifier = Modifier.size(27.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onSelectTab(OgRoutes.EXPLORE) }
                    .testTag("nav_search"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (currentRoute == OgRoutes.EXPLORE) Icons.Filled.Search else Icons.Outlined.Search,
                    contentDescription = "Search and Explore",
                    tint = tint,
                    modifier = Modifier.size(27.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onSelectTab(OgRoutes.CREATE_POST) }
                    .testTag("nav_create"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.AddBox,
                    contentDescription = "Create",
                    tint = tint,
                    modifier = Modifier.size(27.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onSelectTab(OgRoutes.REELS) }
                    .testTag("nav_reels"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (currentRoute == OgRoutes.REELS) Icons.Filled.Movie else Icons.Outlined.Movie,
                    contentDescription = "Reels",
                    tint = tint,
                    modifier = Modifier.size(27.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onSelectTab(OgRoutes.PROFILE) }
                    .testTag("nav_profile"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .then(
                            if (currentRoute == OgRoutes.PROFILE) Modifier.background(tint).padding(2.dp)
                            else Modifier
                        )
                ) {
                    OgAvatar(
                        avatarUri = avatarUri,
                        avatarResName = avatarRes,
                        contentDescription = "Profile",
                        size = 26.dp
                    )
                }
            }
        }
    }
}
