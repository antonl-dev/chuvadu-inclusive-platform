package com.saksham.inclusive

import android.content.Intent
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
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
            var activeChatCreatorId by remember { mutableStateOf<String?>(null) }
            var chatDraft by remember { mutableStateOf("") }
            var profileCreator by remember { mutableStateOf<CreatorProfile?>(null) }

            var langMenuOpen by remember { mutableStateOf(false) }
            var themeMenuOpen by remember { mutableStateOf(false) }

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

                    profileCreator?.let { creator ->
                        CreatorProfileDialog(
                            creator = creator,
                            highContrast = isHighContrast,
                            onDismiss = { profileCreator = null },
                            onMessageWithTopic = { topic -> openMessageFlow(creator, topic) },
                            onSpeak = { speak(it) }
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
                            // Top Brand + Controls Bar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(colors.surface)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.app_name),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = colors.primary,
                                        modifier = Modifier.semantics { heading() }
                                    )
                                    Text(
                                        text = stringResource(R.string.app_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }

                                Box {
                                    val langLabel = stringResource(R.string.lang_label)
                                    OutlinedButton(
                                        onClick = { langMenuOpen = true },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .semantics { contentDescription = langLabel }
                                    ) {
                                        Text("EN / हिं / മ")
                                    }
                                    DropdownMenu(
                                        expanded = langMenuOpen,
                                        onDismissRequest = { langMenuOpen = false }
                                    ) {
                                        listOf("en" to "English", "hi" to "हिन्दी", "ml" to "മലയാളം")
                                            .forEach { (tag, label) ->
                                                DropdownMenuItem(
                                                    text = { Text(label) },
                                                    onClick = {
                                                        langMenuOpen = false
                                                        val cur = AppCompatDelegate.getApplicationLocales().toLanguageTags()
                                                        if (!cur.startsWith(tag)) {
                                                            AppCompatDelegate.setApplicationLocales(
                                                                LocaleListCompat.forLanguageTags(tag)
                                                            )
                                                        }
                                                    }
                                                )
                                            }
                                    }
                                }
                            }

                            // Adaptive Experience + Theme Quick Strip
                            Surface(color = colors.surfaceVariant) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FilterChip(
                                        selected = experienceMode == ExperienceMode.ACCESSIBLE,
                                        onClick = {
                                            experienceMode = if (experienceMode == ExperienceMode.STANDARD) {
                                                ExperienceMode.ACCESSIBLE
                                            } else {
                                                ExperienceMode.STANDARD
                                            }
                                            prefs.experienceMode = experienceMode
                                        },
                                        modifier = Modifier.heightIn(min = 48.dp),
                                        label = {
                                            Text(
                                                stringResource(
                                                    if (experienceMode == ExperienceMode.ACCESSIBLE)
                                                        R.string.mode_accessible
                                                    else
                                                        R.string.mode_standard
                                                )
                                            )
                                        }
                                    )

                                    Box {
                                        val themeLabel = when (themeMode) {
                                            ThemeMode.DARK -> stringResource(R.string.theme_dark)
                                            ThemeMode.LIGHT -> stringResource(R.string.theme_light)
                                            ThemeMode.HIGH_CONTRAST -> stringResource(R.string.theme_hc)
                                        }
                                        OutlinedButton(
                                            onClick = { themeMenuOpen = true },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text(themeLabel)
                                        }
                                        DropdownMenu(
                                            expanded = themeMenuOpen,
                                            onDismissRequest = { themeMenuOpen = false }
                                        ) {
                                            listOf(
                                                ThemeMode.DARK to stringResource(R.string.theme_dark),
                                                ThemeMode.LIGHT to stringResource(R.string.theme_light),
                                                ThemeMode.HIGH_CONTRAST to stringResource(R.string.theme_hc)
                                            ).forEach { (mode, label) ->
                                                DropdownMenuItem(
                                                    text = { Text(label) },
                                                    onClick = {
                                                        themeMenuOpen = false
                                                        themeMode = mode
                                                        prefs.themeMode = mode
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    val decCd = stringResource(R.string.decrease_font)
                                    OutlinedButton(
                                        onClick = {
                                            fontScale = (fontScale - 0.1f).coerceIn(0.9f, 1.45f)
                                            prefs.fontScale = fontScale
                                        },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .semantics { contentDescription = decCd }
                                    ) { Text("A-") }

                                    val incCd = stringResource(R.string.increase_font)
                                    OutlinedButton(
                                        onClick = {
                                            fontScale = (fontScale + 0.1f).coerceIn(0.9f, 1.45f)
                                            prefs.fontScale = fontScale
                                        },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .semantics { contentDescription = incCd }
                                    ) { Text("A+") }

                                    OutlinedButton(
                                        onClick = {
                                            prefs.signOut()
                                            currentUser = prefs.currentUser
                                            hasCompletedOnboarding = false
                                        },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        val userLabel = if (currentUser.role == UserRole.GUEST) {
                                            stringResource(R.string.guest_label)
                                        } else {
                                            currentUser.name.substringBefore(" ")
                                        }
                                        Text("$userLabel • ${stringResource(R.string.sign_out)}")
                                    }
                                }
                            }

                            // Active Tab Body
                            Box(modifier = Modifier.weight(1f)) {
                                when (activeTab) {
                                    MainTab.SHOWCASE -> ShowcaseFeedScreen(
                                        posts = ChuvaduRepository.posts,
                                        creators = ChuvaduRepository.creators,
                                        experienceMode = experienceMode,
                                        likedPostIds = likedPostIds,
                                        savedPostIds = savedPostIds,
                                        highContrast = isHighContrast,
                                        onOpenProfile = { profileCreator = it },
                                        onMessageCreator = openMessageFlow,
                                        onToggleLike = { post -> likedPostIds = prefs.toggleLikedPost(post.id) },
                                        onToggleSave = { post -> savedPostIds = prefs.toggleSavedPost(post.id) },
                                        onSpeak = { speak(it) }
                                    )

                                    MainTab.WORKSHOPS -> WorkshopsScreen(
                                        workshops = ChuvaduRepository.workshops,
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

                                    MainTab.MESSAGES -> MessagesScreen(
                                        threads = threads,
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
                                        },
                                        onVoiceInput = {
                                            launchVoiceInput { spoken ->
                                                chatDraft = if (chatDraft.isBlank()) spoken else "$chatDraft $spoken"
                                            }
                                        },
                                        onSpeak = { speak(it) }
                                    )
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
