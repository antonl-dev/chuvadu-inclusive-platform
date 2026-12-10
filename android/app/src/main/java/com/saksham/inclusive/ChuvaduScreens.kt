package com.saksham.inclusive

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun CreatorAvatar(
    creator: CreatorProfile,
    size: Dp = 44.dp,
    showStoryRing: Boolean = false
) {
    val ringModifier = if (showStoryRing) {
        Modifier
            .border(
                width = 2.5.dp,
                brush = Brush.linearGradient(
                    listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                ),
                shape = CircleShape
            )
            .padding(4.dp)
    } else {
        Modifier
    }

    Box(
        modifier = ringModifier
            .size(size)
            .clip(CircleShape)
            .background(Color(creator.avatarColorHex)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = creator.initials,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleSmall
        )
    }
}

@Composable
fun ShowcaseFeedScreen(
    posts: List<ShowcasePost>,
    creators: List<CreatorProfile>,
    experienceMode: ExperienceMode,
    likedPostIds: Set<String>,
    savedPostIds: Set<String>,
    highContrast: Boolean,
    onOpenProfile: (CreatorProfile) -> Unit,
    onMessageCreator: (CreatorProfile, String?) -> Unit,
    onToggleLike: (ShowcasePost) -> Unit,
    onToggleSave: (ShowcasePost) -> Unit,
    onSpeak: (String) -> Unit
) {
    val listState = rememberLazyListState()
    val activePostIndex by remember {
        derivedStateOf {
            // Index 0 is the Stories strip; posts start at index 1
            (listState.firstVisibleItemIndex - 1).coerceAtLeast(0)
        }
    }
    val colors = MaterialTheme.colorScheme
    val isAccessible = experienceMode == ExperienceMode.ACCESSIBLE

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Stories / Featured Creators strip
        item(key = "stories-strip") {
            Column(modifier = Modifier.padding(top = 10.dp)) {
                Text(
                    text = stringResource(R.string.stories_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .semantics { heading() }
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(creators, key = { it.id }) { creator ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(72.dp)
                                .clickable { onOpenProfile(creator) }
                        ) {
                            CreatorAvatar(creator = creator, size = 58.dp, showStoryRing = true)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = creator.name.substringBefore(" "),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Video Feed Cards
        items(posts.size, key = { posts[it].id }) { index ->
            val post = posts[index]
            val creator = ChuvaduRepository.creatorById(post.creatorId) ?: return@items
            val isLiked = post.id in likedPostIds
            val isSaved = post.id in savedPostIds
            val shouldAutoPlay = !isAccessible && index == activePostIndex

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = BorderStroke(if (highContrast) 2.dp else 1.dp, colors.outline)
            ) {
                Column {
                    // Creator Header (tap to open Profile)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenProfile(creator) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CreatorAvatar(creator = creator, size = 42.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = creator.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface
                            )
                            Text(
                                text = "${creator.role} • ${creator.location}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            color = colors.surfaceVariant,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = post.categoryTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Video Player (Autoplays muted in Standard Mode; paused until tapped in Voice-First Mode)
                    FeedVideoPlayer(
                        videoUrl = post.videoUrl,
                        shouldAutoPlay = shouldAutoPlay,
                        durationLabel = post.durationLabel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isAccessible) 200.dp else 260.dp)
                    )

                    // Caption + Actions
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = post.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                            modifier = Modifier.semantics { heading() }
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = post.caption,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurface
                        )
                        if (isAccessible) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Audio description: ${post.audioDescription}",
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
                            val likeCount = post.likesCount + if (isLiked) 1 else 0
                            OutlinedButton(
                                onClick = { onToggleLike(post) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(if (isLiked) "♥ $likeCount" else "♡ $likeCount")
                            }

                            val listenCd = "${stringResource(R.string.listen_card)}: ${post.title}"
                            OutlinedButton(
                                onClick = {
                                    onSpeak("${post.title} by ${creator.name}. ${post.caption}. ${post.audioDescription}")
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .semantics { contentDescription = listenCd }
                            ) {
                                Text(stringResource(R.string.listen_card))
                            }

                            OutlinedButton(
                                onClick = { onToggleSave(post) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(stringResource(if (isSaved) R.string.saved_card else R.string.save_card))
                            }

                            Button(
                                onClick = { onOpenProfile(creator) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(stringResource(R.string.view_profile))
                            }

                            OutlinedButton(
                                onClick = { onMessageCreator(creator, null) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(stringResource(R.string.message_creator))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WorkshopsScreen(
    workshops: List<WorkshopItem>,
    registeredIds: Set<String>,
    highContrast: Boolean,
    onToggleRegister: (WorkshopItem) -> Unit,
    onOpenHostProfile: (CreatorProfile) -> Unit,
    onSpeak: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(workshops, key = { it.id }) { ws ->
            val isRegistered = ws.id in registeredIds
            val host = ChuvaduRepository.creatorById(ws.creatorId)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = BorderStroke(if (highContrast) 2.dp else 1.dp, colors.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = colors.surfaceVariant,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = ws.dateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (ws.isFree) {
                            Text(
                                text = "FREE",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.secondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = ws.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        modifier = Modifier.semantics { heading() }
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${ws.hostName} • ${ws.format}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = ws.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onToggleRegister(ws) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(
                                stringResource(
                                    if (isRegistered) R.string.registered_workshop else R.string.register_workshop
                                )
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                onSpeak("${ws.title}. Hosted by ${ws.hostName}. ${ws.dateLabel}. ${ws.summary}")
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(stringResource(R.string.listen_card))
                        }
                        if (host != null) {
                            OutlinedButton(
                                onClick = { onOpenHostProfile(host) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(stringResource(R.string.view_profile))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchCreatorsScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    onVoiceSearch: () -> Unit,
    highContrast: Boolean,
    onOpenProfile: (CreatorProfile) -> Unit,
    onMessageCreator: (CreatorProfile, String?) -> Unit,
    onSpeak: (String) -> Unit
) {
    var filterTag by remember { mutableStateOf("All") }
    val results = remember(query, filterTag) {
        ChuvaduRepository.searchCreators(query, filterTag)
    }
    val colors = MaterialTheme.colorScheme

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text(stringResource(R.string.search_creators_hint)) }
            )
            Button(
                onClick = onVoiceSearch,
                modifier = Modifier.heightIn(min = 54.dp)
            ) {
                Text(stringResource(R.string.voice_search))
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All", "Services", "Products").forEach { tag ->
                FilterChip(
                    selected = filterTag == tag,
                    onClick = { filterTag = tag },
                    modifier = Modifier.heightIn(min = 48.dp),
                    label = { Text(tag) }
                )
            }
        }

        if (results.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.empty_results),
                    color = colors.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(results, key = { it.id }) { creator ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenProfile(creator) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        border = BorderStroke(if (highContrast) 2.dp else 1.dp, colors.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CreatorAvatar(creator = creator, size = 48.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = creator.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.onSurface
                                    )
                                    Text(
                                        text = "${creator.role} • ${creator.location}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            creator.offerings.forEach { off ->
                                Text(
                                    text = "• ${off.title} (${off.priceLabel})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onOpenProfile(creator) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(stringResource(R.string.view_profile))
                                }
                                OutlinedButton(
                                    onClick = { onMessageCreator(creator, null) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(stringResource(R.string.message_creator))
                                }
                                OutlinedButton(
                                    onClick = {
                                        val offers = creator.offerings.joinToString { "${it.title} ${it.priceLabel}" }
                                        onSpeak("${creator.name}, ${creator.role}. Offers: $offers")
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(stringResource(R.string.listen_card))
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
fun MessagesScreen(
    threads: List<ChatThread>,
    activeCreatorId: String?,
    draftText: String,
    highContrast: Boolean,
    onSelectThread: (String?) -> Unit,
    onDraftChange: (String) -> Unit,
    onSendMessage: (String, String) -> Unit,
    onVoiceInput: () -> Unit,
    onSpeak: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme

    if (activeCreatorId != null) {
        val creator = ChuvaduRepository.creatorById(activeCreatorId)
        val thread = threads.find { it.creatorId == activeCreatorId }
        val messages = thread?.messages ?: emptyList()

        Column(modifier = Modifier.fillMaxSize()) {
            // Chat Header
            Surface(color = colors.surfaceVariant) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { onSelectThread(null) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("← Back", fontWeight = FontWeight.Bold)
                    }
                    if (creator != null) {
                        CreatorAvatar(creator = creator, size = 38.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = creator.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface
                            )
                            Text(
                                text = creator.role,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Messages List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.fromMe) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (msg.fromMe) colors.primary else colors.surface,
                            shape = RoundedCornerShape(14.dp),
                            border = if (msg.fromMe) null else BorderStroke(1.dp, colors.outline),
                            modifier = Modifier
                                .fillMaxWidth(0.82f)
                                .clickable { onSpeak(msg.text) }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = msg.text,
                                    color = if (msg.fromMe) colors.onPrimary else colors.onSurface,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${msg.timeLabel} • Tap to listen",
                                    color = if (msg.fromMe) colors.onPrimary.copy(alpha = 0.75f) else colors.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }

            // Compose Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surface)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draftText,
                    onValueChange = onDraftChange,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(stringResource(R.string.type_message_hint)) }
                )
                OutlinedButton(
                    onClick = onVoiceInput,
                    modifier = Modifier.heightIn(min = 52.dp)
                ) {
                    Text(stringResource(R.string.voice_search))
                }
                Button(
                    onClick = {
                        if (draftText.isNotBlank()) {
                            onSendMessage(activeCreatorId, draftText.trim())
                        }
                    },
                    modifier = Modifier.heightIn(min = 52.dp)
                ) {
                    Text(stringResource(R.string.send_message))
                }
            }
        }
    } else {
        // Inbox List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(threads, key = { it.creatorId }) { thread ->
                val creator = ChuvaduRepository.creatorById(thread.creatorId) ?: return@items
                val lastMsg = thread.messages.lastOrNull()

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectThread(creator.id) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    border = BorderStroke(if (highContrast) 2.dp else 1.dp, colors.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CreatorAvatar(creator = creator, size = 48.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = creator.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = lastMsg?.timeLabel.orEmpty(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                            Text(
                                text = lastMsg?.text ?: creator.role,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CreatorProfileDialog(
    creator: CreatorProfile,
    highContrast: Boolean,
    onDismiss: () -> Unit,
    onMessageWithTopic: (String?) -> Unit,
    onSpeak: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val creatorPosts = remember(creator.id) { ChuvaduRepository.postsForCreator(creator.id) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            shape = RoundedCornerShape(18.dp),
            color = colors.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        CreatorAvatar(creator = creator, size = 56.dp, showStoryRing = true)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = creator.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.onBackground
                            )
                            Text(
                                text = "${creator.handle} • ${creator.location}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(R.string.close_label))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = creator.role,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = creator.bio,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onBackground
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (creator.skills + creator.accessibilityTags).forEach { tag ->
                        Surface(
                            color = colors.surfaceVariant,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onMessageWithTopic(null) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(R.string.message_creator))
                    }
                    OutlinedButton(
                        onClick = {
                            val offers = creator.offerings.joinToString { "${it.title} for ${it.priceLabel}" }
                            onSpeak("${creator.name}, ${creator.role} from ${creator.location}. ${creator.bio}. Offerings: $offers")
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(R.string.listen_card))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = colors.outline)
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.offerings_heading),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground,
                    modifier = Modifier.semantics { heading() }
                )
                Spacer(modifier = Modifier.height(8.dp))

                creator.offerings.forEach { offering ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        border = BorderStroke(if (highContrast) 2.dp else 1.dp, colors.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = offering.type.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = offering.priceLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = offering.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = offering.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    onMessageWithTopic("Hi ${creator.name}, I'm interested in: ${offering.title} (${offering.priceLabel}).")
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(stringResource(R.string.inquire_order))
                            }
                        }
                    }
                }

                if (creatorPosts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.videos_heading),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    creatorPosts.forEach { post ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.surface),
                            border = BorderStroke(1.dp, colors.outline)
                        ) {
                            Column {
                                FeedVideoPlayer(
                                    videoUrl = post.videoUrl,
                                    shouldAutoPlay = false,
                                    durationLabel = post.durationLabel,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                )
                                Text(
                                    text = post.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSurface,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AuthScreen(
    highContrast: Boolean,
    onSignIn: (UserAccount) -> Unit,
    onContinueGuest: () -> Unit,
    onVoiceNameInput: ((String) -> Unit) -> Unit,
    onSpeak: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var name by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(UserRole.CUSTOMER) }
    var showError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            border = BorderStroke(if (highContrast) 2.dp else 1.dp, colors.outline)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = stringResource(R.string.auth_welcome),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.primary,
                    modifier = Modifier.semantics { heading() }
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.auth_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        onSpeak("Welcome to Chuvadu. Choose Customer or Creator, enter your name, or tap Browse as Guest.")
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.listen_card))
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = role == UserRole.CUSTOMER,
                        onClick = { role = UserRole.CUSTOMER },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        label = { Text(stringResource(R.string.auth_role_customer)) }
                    )
                    FilterChip(
                        selected = role == UserRole.CREATOR,
                        onClick = { role = UserRole.CREATOR },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        label = { Text(stringResource(R.string.auth_role_creator)) }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            showError = false
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        placeholder = { Text(stringResource(R.string.auth_name_hint)) }
                    )
                    OutlinedButton(
                        onClick = {
                            onVoiceNameInput { spoken ->
                                name = spoken
                                showError = false
                            }
                        },
                        modifier = Modifier.heightIn(min = 54.dp)
                    ) {
                        Text(stringResource(R.string.voice_search))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = contact,
                    onValueChange = { contact = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.auth_contact_hint)) }
                )

                if (showError) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.auth_name_required),
                        color = colors.secondary,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (name.isBlank()) {
                            showError = true
                        } else {
                            onSignIn(
                                UserAccount(
                                    name = name.trim(),
                                    contact = contact.trim(),
                                    role = role
                                )
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                ) {
                    Text(stringResource(R.string.auth_sign_in), fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onContinueGuest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.auth_guest))
                }
            }
        }
    }
}
