package com.saksham.inclusive

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.MediaController
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.os.LocaleListCompat
import java.util.Locale

private val StandardLightColors = lightColorScheme(
    primary = Color(0xFF0B4F6C),
    onPrimary = Color.White,
    background = Color(0xFFF7F9FB),
    onBackground = Color(0xFF102A43),
    surface = Color.White,
    onSurface = Color(0xFF102A43),
    surfaceVariant = Color(0xFFEEF3F7),
    onSurfaceVariant = Color(0xFF486581),
    outline = Color(0xFFCBD5E1)
)

private val HighContrastColors = darkColorScheme(
    primary = Color(0xFFFACC15),
    onPrimary = Color.Black,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color(0xFF0F0F0F),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1A1A1A),
    onSurfaceVariant = Color(0xFFFACC15),
    outline = Color.White
)

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var prefs: PrefsManager
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private val isReadingPageState = mutableStateOf(false)
    private val voiceQueryState = mutableStateOf("")

    private val voiceSearchLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull().orEmpty()
            if (spoken.isNotEmpty()) {
                voiceQueryState.value = spoken
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = PrefsManager(this)
        tts = TextToSpeech(this, this)

        setContent {
            var highContrast by remember { mutableStateOf(prefs.highContrast) }
            var simpleView by remember { mutableStateOf(prefs.simpleView) }
            var fontScale by remember { mutableFloatStateOf(prefs.fontScale) }
            var savedIds by remember { mutableStateOf(prefs.savedIds) }
            var isReadingPage by isReadingPageState
            var query by voiceQueryState

            val baseDensity = LocalDensity.current
            val scaledDensity = Density(
                density = baseDensity.density,
                fontScale = baseDensity.fontScale * fontScale
            )

            MaterialTheme(
                colorScheme = if (highContrast) HighContrastColors else StandardLightColors
            ) {
                CompositionLocalProvider(LocalDensity provides scaledDensity) {
                    SakshamScreen(
                        highContrast = highContrast,
                        simpleView = simpleView,
                        isReadingPage = isReadingPage,
                        savedIds = savedIds,
                        query = query,
                        onQueryChange = { query = it },
                        onToggleContrast = {
                            highContrast = !highContrast
                            prefs.highContrast = highContrast
                        },
                        onToggleSimple = {
                            simpleView = !simpleView
                            prefs.simpleView = simpleView
                        },
                        onFontDelta = { delta ->
                            fontScale = (fontScale + delta).coerceIn(0.85f, 1.5f)
                            prefs.fontScale = fontScale
                        },
                        onFontReset = {
                            fontScale = 1.0f
                            prefs.fontScale = 1.0f
                        },
                        onToggleReadPage = { visible ->
                            if (isReadingPage) {
                                tts?.stop()
                                isReadingPage = false
                            } else {
                                val speech = buildString {
                                    append(getString(R.string.showing_count, visible.size))
                                    append(". ")
                                    visible.take(5).forEach {
                                        append("${it.title}. ${it.summary}. ")
                                    }
                                }
                                isReadingPage = true
                                speak(speech)
                            }
                        },
                        onVoiceSearch = { launchVoiceSearch() },
                        onListenItem = { item ->
                            speak("${item.title}. ${item.organisation}. ${item.summary}")
                        },
                        onSpeakText = { text -> speak(text) },
                        onToggleSave = { item ->
                            savedIds = prefs.toggleSaved(item.id)
                        },
                        onCall = { phone ->
                            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                        },
                        onOpenUrl = { url ->
                            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        },
                        onChangeLanguage = { tag ->
                            val current = AppCompatDelegate.getApplicationLocales().toLanguageTags()
                            if (!current.startsWith(tag)) {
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

    private fun launchVoiceSearch() {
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
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    isReadingPageState.value = false
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    isReadingPageState.value = false
                }
            })
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

@Composable
private fun SakshamScreen(
    highContrast: Boolean,
    simpleView: Boolean,
    isReadingPage: Boolean,
    savedIds: Set<String>,
    query: String,
    onQueryChange: (String) -> Unit,
    onToggleContrast: () -> Unit,
    onToggleSimple: () -> Unit,
    onFontDelta: (Float) -> Unit,
    onFontReset: () -> Unit,
    onToggleReadPage: (List<ResourceItem>) -> Unit,
    onVoiceSearch: () -> Unit,
    onListenItem: (ResourceItem) -> Unit,
    onSpeakText: (String) -> Unit,
    onToggleSave: (ResourceItem) -> Unit,
    onCall: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onChangeLanguage: (String) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) }
    var activeVideo by remember { mutableStateOf<ShowcaseVideo?>(null) }
    var selectedCategory by remember { mutableStateOf(Category.ALL) }
    var selectedNeed by remember { mutableStateOf(SupportNeed.ALL) }
    var langMenuExpanded by remember { mutableStateOf(false) }
    var needMenuExpanded by remember { mutableStateOf(false) }

    val filtered = remember(selectedCategory, selectedNeed, query, savedIds) {
        ResourceRepository.filter(
            category = selectedCategory,
            need = selectedNeed,
            query = query,
            savedIds = savedIds
        )
    }

    val filteredVideos = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) ShowcaseRepository.videos
        else ShowcaseRepository.videos.filter {
            it.title.lowercase().contains(q) ||
                it.creator.lowercase().contains(q) ||
                it.tag.lowercase().contains(q) ||
                it.description.lowercase().contains(q)
        }
    }

    val colors = MaterialTheme.colorScheme

    activeVideo?.let { video ->
        VideoPlayerDialog(
            video = video,
            onDismiss = { activeVideo = null }
        )
    }

    Scaffold(
        containerColor = colors.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.primary)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        color = colors.onPrimary,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.semantics { heading() }
                    )
                    if (!simpleView) {
                        Text(
                            text = stringResource(R.string.app_subtitle),
                            color = colors.onPrimary.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Box {
                    val langLabel = stringResource(R.string.lang_label)
                    OutlinedButton(
                        onClick = { langMenuExpanded = true },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .semantics { contentDescription = langLabel },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = colors.surface,
                            contentColor = colors.onSurface
                        )
                    ) {
                        Text("EN / हिं / മ")
                    }
                    DropdownMenu(
                        expanded = langMenuExpanded,
                        onDismissRequest = { langMenuExpanded = false }
                    ) {
                        listOf("en" to "English", "hi" to "हिन्दी", "ml" to "മലയാളം").forEach { (tag, label) ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    langMenuExpanded = false
                                    onChangeLanguage(tag)
                                }
                            )
                        }
                    }
                }
            }

            // Accessibility Toolbar
            Surface(color = colors.surfaceVariant) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = isReadingPage,
                        onClick = { onToggleReadPage(filtered) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = {
                            Text(
                                stringResource(if (isReadingPage) R.string.stop_reading else R.string.read_page)
                            )
                        }
                    )
                    FilterChip(
                        selected = highContrast,
                        onClick = onToggleContrast,
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text(stringResource(R.string.high_contrast)) }
                    )
                    FilterChip(
                        selected = simpleView,
                        onClick = onToggleSimple,
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text(stringResource(R.string.simple_view)) }
                    )
                    val decLabel = stringResource(R.string.decrease_font)
                    OutlinedButton(
                        onClick = { onFontDelta(-0.1f) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .semantics { contentDescription = decLabel }
                    ) { Text("A-") }

                    val resetLabel = stringResource(R.string.reset_font)
                    OutlinedButton(
                        onClick = onFontReset,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .semantics { contentDescription = resetLabel }
                    ) { Text("A") }

                    val incLabel = stringResource(R.string.increase_font)
                    OutlinedButton(
                        onClick = { onFontDelta(0.1f) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .semantics { contentDescription = incLabel }
                    ) { Text("A+") }
                }
            }

            // Top Section Tabs: Resources vs Showcase Videos
            TabRow(
                selectedTabIndex = activeTab,
                containerColor = colors.surface,
                contentColor = colors.primary
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    modifier = Modifier.heightIn(min = 48.dp),
                    text = { Text(stringResource(R.string.tab_resources), fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    modifier = Modifier.heightIn(min = 48.dp),
                    text = { Text(stringResource(R.string.tab_showcase), fontWeight = FontWeight.Bold) }
                )
            }

            // Search + Voice
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.search_hint)) }
                )
                Button(
                    onClick = onVoiceSearch,
                    modifier = Modifier.heightIn(min = 56.dp)
                ) {
                    Text(stringResource(R.string.voice_search))
                }
            }

            if (activeTab == 0) {
                // Categories
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val categories = listOf(
                        Category.ALL to stringResource(R.string.cat_all),
                        Category.EMPLOYMENT to stringResource(R.string.cat_employment),
                        Category.EDUCATION to stringResource(R.string.cat_education),
                        Category.SKILLS to stringResource(R.string.cat_skills),
                        Category.SCHEMES to stringResource(R.string.cat_schemes),
                        Category.SUPPORT to stringResource(R.string.cat_support),
                        Category.SAVED to stringResource(R.string.cat_saved, savedIds.size)
                    )
                    categories.forEach { (cat, label) ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            modifier = Modifier.heightIn(min = 48.dp),
                            label = { Text(label) }
                        )
                    }
                }

                // Need Filter + Count
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        val needLabel = when (selectedNeed) {
                            SupportNeed.ALL -> stringResource(R.string.need_all)
                            SupportNeed.VISUAL -> stringResource(R.string.need_visual)
                            SupportNeed.HEARING -> stringResource(R.string.need_hearing)
                            SupportNeed.MOBILITY -> stringResource(R.string.need_mobility)
                            SupportNeed.COGNITIVE -> stringResource(R.string.need_cognitive)
                        }
                        OutlinedButton(
                            onClick = { needMenuExpanded = true },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(needLabel)
                        }
                        DropdownMenu(
                            expanded = needMenuExpanded,
                            onDismissRequest = { needMenuExpanded = false }
                        ) {
                            listOf(
                                SupportNeed.ALL to stringResource(R.string.need_all),
                                SupportNeed.VISUAL to stringResource(R.string.need_visual),
                                SupportNeed.HEARING to stringResource(R.string.need_hearing),
                                SupportNeed.MOBILITY to stringResource(R.string.need_mobility),
                                SupportNeed.COGNITIVE to stringResource(R.string.need_cognitive)
                            ).forEach { (need, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        needMenuExpanded = false
                                        selectedNeed = need
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        text = stringResource(R.string.showing_count, filtered.size),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                }

                // Resource List
                if (filtered.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.empty_results),
                            color = colors.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered, key = { it.id }) { item ->
                            ResourceCard(
                                item = item,
                                isSaved = item.id in savedIds,
                                simpleView = simpleView,
                                highContrast = highContrast,
                                onListen = { onListenItem(item) },
                                onToggleSave = { onToggleSave(item) },
                                onCall = { onCall(item.phone) },
                                onOpenUrl = { onOpenUrl(item.url) }
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.showcase_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )

                if (filteredVideos.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.empty_results),
                            color = colors.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredVideos, key = { it.id }) { video ->
                            ShowcaseVideoCard(
                                video = video,
                                simpleView = simpleView,
                                highContrast = highContrast,
                                onWatch = { activeVideo = video },
                                onListen = {
                                    onSpeakText("${video.title}. ${video.creator}. ${video.description}. ${video.audioDescription}")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResourceCard(
    item: ResourceItem,
    isSaved: Boolean,
    simpleView: Boolean,
    highContrast: Boolean,
    onListen: () -> Unit,
    onToggleSave: () -> Unit,
    onCall: () -> Unit,
    onOpenUrl: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(if (highContrast) 2.dp else 1.dp, colors.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.organisation,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface
            )

            if (!simpleView) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${stringResource(R.string.eligibility_label, item.eligibility)}\n${
                        stringResource(R.string.location_label, item.location)
                    }",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val listenCd = "${stringResource(R.string.listen_card)}: ${item.title}"
                OutlinedButton(
                    onClick = onListen,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = listenCd }
                ) {
                    Text(stringResource(R.string.listen_card))
                }

                OutlinedButton(
                    onClick = onToggleSave,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(if (isSaved) R.string.saved_card else R.string.save_card))
                }

                if (item.phone.isNotEmpty()) {
                    Button(
                        onClick = onCall,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(R.string.call_helpline))
                    }
                }

                if (item.url.isNotEmpty()) {
                    Button(
                        onClick = onOpenUrl,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(R.string.open_details))
                    }
                }
            }
        }
    }
}

@Composable
private fun ShowcaseVideoCard(
    video: ShowcaseVideo,
    simpleView: Boolean,
    highContrast: Boolean,
    onWatch: () -> Unit,
    onListen: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(if (highContrast) 2.dp else 1.dp, colors.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = video.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${video.creator} • ${video.tag}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = video.description,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface
            )
            if (!simpleView) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = video.audioDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onWatch,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.watch_video))
                }
                val listenCd = "${stringResource(R.string.listen_card)}: ${video.title}"
                OutlinedButton(
                    onClick = onListen,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = listenCd }
                ) {
                    Text(stringResource(R.string.listen_card))
                }
            }
        }
    }
}

@Composable
private fun VideoPlayerDialog(
    video: ShowcaseVideo,
    onDismiss: () -> Unit
) {
    var isLoading by remember { mutableStateOf(true) }
    var hasError by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.surface
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    if (!hasError) {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    val controller = MediaController(ctx)
                                    controller.setAnchorView(this)
                                    setMediaController(controller)
                                    setVideoURI(Uri.parse(video.videoUrl))
                                    setOnPreparedListener { mp ->
                                        isLoading = false
                                        mp.isLooping = true
                                        start()
                                    }
                                    setOnErrorListener { _, _, _ ->
                                        isLoading = false
                                        hasError = true
                                        true
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    if (isLoading && !hasError) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Color.White)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.loading_video),
                                color = Color.White
                            )
                        }
                    }

                    if (hasError) {
                        Text(
                            text = stringResource(R.string.video_error),
                            color = Color.White,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.close_video))
                }
            }
        }
    }
}
