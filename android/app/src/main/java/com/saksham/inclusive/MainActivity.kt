package com.saksham.inclusive

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.accessibility.AccessibilityManager
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var prefs: PrefsManager
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private val voiceTargetCallback = mutableStateOf<((String) -> Unit)?>(null)
    private val pickedVideoUriState = mutableStateOf<Uri?>(null)
    private val pickedAvatarUriState = mutableStateOf<Uri?>(null)

    private val videoPickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            pickedVideoUriState.value = uri
        }
    }

    private val avatarPickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            pickedAvatarUriState.value = uri
        }
    }

    private val voiceSearchLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull().orEmpty()
            if (spoken.isNotEmpty()) {
                voiceTargetCallback.value?.invoke(spoken)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = PrefsManager(this)
        tts = TextToSpeech(this, this)

        val am = getSystemService(ACCESSIBILITY_SERVICE) as? AccessibilityManager
        if (am?.isTouchExplorationEnabled == true && prefs.experienceMode == ExperienceMode.STANDARD) {
            prefs.experienceMode = ExperienceMode.ACCESSIBLE
        }

        setContent {
            var themeMode by remember { mutableStateOf(prefs.themeMode) }
            var experienceMode by remember { mutableStateOf(prefs.experienceMode) }
            var fontScale by remember { mutableFloatStateOf(prefs.fontScale) }
            var hasCompletedOnboarding by remember { mutableStateOf(prefs.hasCompletedOnboarding) }
            var currentUser by remember { mutableStateOf(prefs.currentUser) }

            var activeTab by remember { mutableStateOf(MainTab.SHOWCASE) }
            var searchQuery by remember { mutableStateOf("") }
            var likedPostIds by remember { mutableStateOf(prefs.likedPostIds) }
            var savedPostIds by remember { mutableStateOf(prefs.savedPostIds) }
            var registeredWorkshopIds by remember { mutableStateOf(prefs.registeredWorkshopIds) }

            var threads by remember { mutableStateOf(ChuvaduRepository.initialThreads) }
            var orders by remember { mutableStateOf<List<OrderRequest>>(emptyList()) }
            var activeChatCreatorId by remember { mutableStateOf<String?>(null) }
            var chatDraft by remember { mutableStateOf("") }
            var profileCreator by remember { mutableStateOf<CreatorProfile?>(null) }
            var showSettings by remember { mutableStateOf(false) }
            var showCreatePost by remember { mutableStateOf(false) }
            var showEditProfile by remember { mutableStateOf(false) }
            var commentsPost by remember { mutableStateOf<ShowcasePost?>(null) }
            var pickedVideoUri by pickedVideoUriState
            var pickedAvatarUri by pickedAvatarUriState

            var creators by remember { mutableStateOf(ChuvaduRepository.creators) }
            var posts by remember { mutableStateOf(ChuvaduRepository.posts) }
            var workshops by remember { mutableStateOf(ChuvaduRepository.workshops) }
            var isRefreshing by remember { mutableStateOf(false) }
            val scope = rememberCoroutineScope()

            suspend fun refreshFromSupabase() {
                SupabaseClient.fetchPlatformData()?.let { remote ->
                    ChuvaduRepository.updateFromRemote(remote)
                    creators = remote.creators
                    if (remote.posts.isNotEmpty()) posts = remote.posts
                    if (remote.workshops.isNotEmpty()) workshops = remote.workshops
                }
            }

            LaunchedEffect(Unit) {
                refreshFromSupabase()
            }

            // Sync live messages & orders from Supabase when signed in
            LaunchedEffect(currentUser.id, activeTab) {
                if (currentUser.id.isNotBlank()) {
                    suspend fun syncMessages() {
                        val remoteThreads = SupabaseClient.fetchMessages(currentUser.id)
                        if (remoteThreads.isNotEmpty()) {
                            val merged = remoteThreads.toMutableList()
                            for (local in threads) {
                                if (merged.none { it.creatorId == local.creatorId }) {
                                    merged.add(local)
                                }
                            }
                            threads = merged
                        }
                        orders = SupabaseClient.fetchOrdersForUser(currentUser.id)
                    }
                    syncMessages()
                    while (activeTab == MainTab.MESSAGES) {
                        delay(4000)
                        syncMessages()
                    }
                }
            }

            val baseDensity = LocalDensity.current
            val scaledDensity = Density(
                density = baseDensity.density,
                fontScale = baseDensity.fontScale * fontScale
            )

            val openMessageFlow: (CreatorProfile, String?) -> Unit = { creator, prefill ->
                profileCreator = null
                if (threads.none { it.creatorId == creator.id }) {
                    threads = listOf(ChatThread(creator.id, emptyList())) + threads
                }
                activeChatCreatorId = creator.id
                if (!prefill.isNullOrBlank()) {
                    chatDraft = prefill
                }
                activeTab = MainTab.MESSAGES
            }

            MaterialTheme(colorScheme = colorSchemeFor(themeMode)) {
                CompositionLocalProvider(LocalDensity provides scaledDensity) {
                    val colors = MaterialTheme.colorScheme
                    val isHighContrast = themeMode == ThemeMode.HIGH_CONTRAST

                    if (!hasCompletedOnboarding) {
                        AuthScreen(
                            highContrast = isHighContrast,
                            onSignIn = { account ->
                                prefs.currentUser = account
                                prefs.hasCompletedOnboarding = true
                                currentUser = account
                                hasCompletedOnboarding = true
                            },
                            onContinueGuest = {
                                val guest = UserAccount("Guest", "", UserRole.GUEST)
                                prefs.currentUser = guest
                                prefs.hasCompletedOnboarding = true
                                currentUser = guest
                                hasCompletedOnboarding = true
                            },
                            onVoiceNameInput = { callback -> launchVoiceInput(callback) },
                            onSpeak = { speak(it) }
                        )
                        return@CompositionLocalProvider
                    }

                    if (showSettings) {
                        AccessibilitySettingsDialog(
                            themeMode = themeMode,
                            experienceMode = experienceMode,
                            currentUser = currentUser,
                            onSelectTheme = { mode ->
                                themeMode = mode
                                prefs.themeMode = mode
                            },
                            onToggleExperience = { mode ->
                                experienceMode = mode
                                prefs.experienceMode = mode
                            },
                            onFontDelta = { delta ->
                                fontScale = (fontScale + delta).coerceIn(0.9f, 1.45f)
                                prefs.fontScale = fontScale
                            },
                            onFontReset = {
                                fontScale = 1.0f
                                prefs.fontScale = 1.0f
                            },
                            onSelectLanguage = { tag ->
                                val cur = AppCompatDelegate.getApplicationLocales().toLanguageTags()
                                if (!cur.startsWith(tag)) {
                                    AppCompatDelegate.setApplicationLocales(
                                        LocaleListCompat.forLanguageTags(tag)
                                    )
                                }
                            },
                            onOpenEditProfile = {
                                showSettings = false
                                showEditProfile = true
                            },
                            onSignOut = {
                                showSettings = false
                                prefs.signOut()
                                currentUser = prefs.currentUser
                                hasCompletedOnboarding = false
                            },
                            onDismiss = { showSettings = false }
                        )
                    }

                    profileCreator?.let { creator ->
                        CreatorProfileDialog(
                            creator = creator,
                            highContrast = isHighContrast,
                            onDismiss = { profileCreator = null },
                            onMessageWithTopic = { topic -> openMessageFlow(creator, topic) },
                            onBookOffering = { offering ->
                                val inquiry = "Hi ${creator.name}, I'm interested in: ${offering.title} (${offering.priceLabel})."
                                if (currentUser.id.isNotBlank()) {
                                    scope.launch {
                                        SupabaseClient.createOrder(
                                            buyerId = currentUser.id,
                                            sellerId = creator.id,
                                            offeringTitle = offering.title,
                                            priceLabel = offering.priceLabel
                                        )?.let { created ->
                                            orders = listOf(created) + orders
                                        }
                                    }
                                }
                                openMessageFlow(creator, inquiry)
                            },
                            onSpeak = { speak(it) }
                        )
                    }

                    if (showEditProfile) {
                        EditProfileDialog(
                            currentUser = currentUser,
                            existingProfile = creators.find { it.id == currentUser.id },
                            selectedAvatarUri = pickedAvatarUri,
                            onPickAvatar = { avatarPickerLauncher.launch("image/*") },
                            onSaved = { updated ->
                                val idx = creators.indexOfFirst { it.id == updated.id }
                                creators = if (idx >= 0) {
                                    creators.toMutableList().apply { set(idx, updated) }
                                } else {
                                    listOf(updated) + creators
                                }
                                ChuvaduRepository.creators = creators
                                val updatedAccount = currentUser.copy(name = updated.name)
                                currentUser = updatedAccount
                                prefs.currentUser = updatedAccount
                                pickedAvatarUri = null
                                showEditProfile = false
                            },
                            onDismiss = {
                                pickedAvatarUri = null
                                showEditProfile = false
                            }
                        )
                    }

                    commentsPost?.let { targetPost ->
                        CommentsDialog(
                            post = targetPost,
                            authorName = if (currentUser.role == UserRole.GUEST) "Guest" else currentUser.name,
                            onSpeak = { speak(it) },
                            onDismiss = { commentsPost = null }
                        )
                    }

                    if (showCreatePost) {
                        CreatePostDialog(
                            currentUser = currentUser,
                            selectedVideoUri = pickedVideoUri,
                            onPickVideo = { videoPickerLauncher.launch("video/*") },
                            onVoiceInput = { callback -> launchVoiceInput(callback) },
                            onPublished = { creator, newPost ->
                                if (creators.none { it.id == creator.id }) {
                                    creators = listOf(creator) + creators
                                }
                                posts = listOf(newPost) + posts
                                ChuvaduRepository.creators = creators
                                ChuvaduRepository.posts = posts
                                pickedVideoUri = null
                                showCreatePost = false
                                activeTab = MainTab.SHOWCASE
                            },
                            onDismiss = {
                                pickedVideoUri = null
                                showCreatePost = false
                            }
                        )
                    }

                    Scaffold(
                        containerColor = colors.background,
                        bottomBar = {
                            NavigationBar(containerColor = colors.surface) {
                                NavigationBarItem(
                                    selected = activeTab == MainTab.SHOWCASE,
                                    onClick = { activeTab = MainTab.SHOWCASE },
                                    icon = { Icon(Icons.Default.PlayArrow, contentDescription = null) },
                                    label = { Text(stringResource(R.string.nav_showcase)) }
                                )
                                NavigationBarItem(
                                    selected = activeTab == MainTab.WORKSHOPS,
                                    onClick = { activeTab = MainTab.WORKSHOPS },
                                    icon = { Icon(Icons.Default.Build, contentDescription = null) },
                                    label = { Text(stringResource(R.string.nav_workshops)) }
                                )
                                NavigationBarItem(
                                    selected = activeTab == MainTab.SEARCH,
                                    onClick = { activeTab = MainTab.SEARCH },
                                    icon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    label = { Text(stringResource(R.string.nav_search)) }
                                )
                                NavigationBarItem(
                                    selected = activeTab == MainTab.MESSAGES,
                                    onClick = { activeTab = MainTab.MESSAGES },
                                    icon = { Icon(Icons.Default.Email, contentDescription = null) },
                                    label = { Text(stringResource(R.string.nav_messages)) }
                                )
                            }
                        }
                    ) { innerPadding ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            // Minimal, Clean Top Bar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(colors.background)
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.onBackground,
                                    modifier = Modifier.semantics { heading() }
                                )

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (experienceMode == ExperienceMode.ACCESSIBLE) {
                                        Surface(
                                            color = colors.primary.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(999.dp)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.mode_accessible),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.primary,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }

                                    IconButton(
                                        onClick = {
                                            if (currentUser.role == UserRole.CREATOR) {
                                                showCreatePost = true
                                            } else {
                                                Toast.makeText(
                                                    this@MainActivity,
                                                    "Sign in as a Creator (anton@chuvadu.com) to add posts.",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = stringResource(R.string.create_post),
                                            tint = colors.primary
                                        )
                                    }

                                    IconButton(
                                        onClick = { showSettings = true },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Settings,
                                            contentDescription = "Display & Accessibility Settings",
                                            tint = colors.onBackground
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))

                            Box(modifier = Modifier.weight(1f)) {
                                if (activeTab == MainTab.MESSAGES) {
                                    MessagesScreen(
                                        threads = threads,
                                        orders = orders,
                                        currentUserId = currentUser.id,
                                        activeCreatorId = activeChatCreatorId,
                                        draftText = chatDraft,
                                        highContrast = isHighContrast,
                                        onSelectThread = { activeChatCreatorId = it },
                                        onDraftChange = { chatDraft = it },
                                        onSendMessage = { creatorId, text ->
                                            val newMsg = ChatMessage(
                                                id = "m-${System.currentTimeMillis()}",
                                                fromMe = true,
                                                text = text,
                                                timeLabel = "Now"
                                            )
                                            threads = threads.map { t ->
                                                if (t.creatorId == creatorId) {
                                                    t.copy(messages = t.messages + newMsg)
                                                } else {
                                                    t
                                                }
                                            }
                                            chatDraft = ""
                                            if (currentUser.id.isNotBlank()) {
                                                scope.launch {
                                                    SupabaseClient.sendDirectMessage(currentUser.id, creatorId, text)
                                                }
                                            }
                                        },
                                        onUpdateOrderStatus = { targetOrder, nextStatus ->
                                            orders = orders.map {
                                                if (it.id == targetOrder.id) it.copy(status = nextStatus) else it
                                            }
                                            scope.launch {
                                                SupabaseClient.updateOrderStatus(targetOrder.id, nextStatus)
                                            }
                                        },
                                        onVoiceInput = {
                                            launchVoiceInput { spoken ->
                                                chatDraft = if (chatDraft.isBlank()) spoken else "$chatDraft $spoken"
                                            }
                                        },
                                        onSpeak = { speak(it) }
                                    )
                                } else {
                                    @OptIn(ExperimentalMaterial3Api::class)
                                    PullToRefreshBox(
                                        isRefreshing = isRefreshing,
                                        onRefresh = {
                                            scope.launch {
                                                isRefreshing = true
                                                refreshFromSupabase()
                                                isRefreshing = false
                                            }
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        when (activeTab) {
                                            MainTab.SHOWCASE -> ShowcaseFeedScreen(
                                                posts = posts,
                                                creators = creators,
                                                currentUserId = currentUser.id,
                                                experienceMode = experienceMode,
                                                likedPostIds = likedPostIds,
                                                savedPostIds = savedPostIds,
                                                highContrast = isHighContrast,
                                                onOpenProfile = { profileCreator = it },
                                                onMessageCreator = openMessageFlow,
                                                onToggleLike = { post ->
                                                    val wasLiked = post.id in likedPostIds
                                                    likedPostIds = prefs.toggleLikedPost(post.id)
                                                    val newCount = (post.likesCount + if (wasLiked) -1 else 1).coerceAtLeast(0)
                                                    posts = posts.map { if (it.id == post.id) it.copy(likesCount = newCount) else it }
                                                    ChuvaduRepository.posts = posts
                                                    scope.launch {
                                                        SupabaseClient.updatePostLikes(post.id, newCount)
                                                    }
                                                },
                                                onToggleSave = { post -> savedPostIds = prefs.toggleSavedPost(post.id) },
                                                onOpenComments = { post -> commentsPost = post },
                                                onDeletePost = { target ->
                                                    posts = posts.filterNot { it.id == target.id }
                                                    ChuvaduRepository.posts = posts
                                                    scope.launch {
                                                        SupabaseClient.deleteShowcasePost(target.id)
                                                    }
                                                },
                                                onSpeak = { speak(it) }
                                            )

                                            MainTab.WORKSHOPS -> WorkshopsScreen(
                                                workshops = workshops,
                                                schemes = ChuvaduRepository.schemes,
                                                registeredIds = registeredWorkshopIds,
                                                highContrast = isHighContrast,
                                                onToggleRegister = { ws ->
                                                    registeredWorkshopIds = prefs.toggleWorkshopRegistration(ws.id)
                                                },
                                                onOpenHostProfile = { profileCreator = it },
                                                onSpeak = { speak(it) }
                                            )

                                            MainTab.SEARCH -> SearchCreatorsScreen(
                                                query = searchQuery,
                                                onQueryChange = { searchQuery = it },
                                                onVoiceSearch = {
                                                    launchVoiceInput { spoken -> searchQuery = spoken }
                                                },
                                                highContrast = isHighContrast,
                                                onOpenProfile = { profileCreator = it },
                                                onMessageCreator = openMessageFlow,
                                                onSpeak = { speak(it) }
                                            )

                                            MainTab.MESSAGES -> Unit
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

    private fun launchVoiceInput(onResult: (String) -> Unit) {
        voiceTargetCallback.value = onResult
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_prompt))
        }
        if (intent.resolveActivity(packageManager) != null) {
            voiceSearchLauncher.launch(intent)
        } else {
            Toast.makeText(this, R.string.voice_unavailable, Toast.LENGTH_LONG).show()
        }
    }

    private fun speak(text: String) {
        if (!ttsReady) return
        val localeTag = AppCompatDelegate.getApplicationLocales().toLanguageTags().ifEmpty { "en" }
        val locale = when {
            localeTag.startsWith("hi") -> Locale.forLanguageTag("hi-IN")
            localeTag.startsWith("ml") -> Locale.forLanguageTag("ml-IN")
            else -> Locale.forLanguageTag("en-IN")
        }
        tts?.language = locale
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "chuvadu_tts")
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = true
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
