package com.saksham.inclusive

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.PasswordVisualTransformation
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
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
                    listOf(
                        Color(0xFFF58529),
                        Color(0xFFDD2A7B),
                        Color(0xFF8134AF),
                        Color(0xFF515BD4)
                    )
                ),
                shape = CircleShape
            )
            .padding(3.dp)
            .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
            .padding(2.dp)
    } else {
        Modifier
    }

    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = creator.avatarUrl) {
        if (creator.avatarUrl.isNotBlank()) {
            value = SupabaseClient.loadAvatar(creator.avatarUrl)
        }
    }

    Box(
        modifier = ringModifier
            .size(size)
            .clip(CircleShape)
            .background(Color(creator.avatarColorHex)),
        contentAlignment = Alignment.Center
    ) {
        val loaded = bitmap
        if (loaded != null) {
            Image(
                bitmap = loaded,
                contentDescription = creator.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = creator.initials,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}

@Composable
fun ShowcaseFeedScreen(
    posts: List<ShowcasePost>,
    creators: List<CreatorProfile>,
    currentUserId: String,
    experienceMode: ExperienceMode,
    likedPostIds: Set<String>,
    savedPostIds: Set<String>,
    highContrast: Boolean,
    onOpenProfile: (CreatorProfile) -> Unit,
    onMessageCreator: (CreatorProfile, String?) -> Unit,
    onToggleLike: (ShowcasePost) -> Unit,
    onToggleSave: (ShowcasePost) -> Unit,
    onOpenComments: (ShowcasePost) -> Unit,
    onDeletePost: (ShowcasePost) -> Unit,
    onSpeak: (String) -> Unit
) {
    val listState = rememberLazyListState()
    val activePostIndex by remember {
        derivedStateOf { (listState.firstVisibleItemIndex - 1).coerceAtLeast(0) }
    }
    var pendingDelete by remember { mutableStateOf<ShowcasePost?>(null) }
    val colors = MaterialTheme.colorScheme
    val isAccessible = experienceMode == ExperienceMode.ACCESSIBLE

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.delete_confirm_title)) },
            text = { Text(stringResource(R.string.delete_confirm_msg)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDelete = null
                        onDeletePost(target)
                    }
                ) {
                    Text(stringResource(R.string.delete_post), color = colors.secondary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(stringResource(R.string.cancel_label))
                }
            }
        )
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        // Stories Strip (Instagram-style)
        item(key = "stories-strip") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background)
                    .padding(top = 8.dp, bottom = 10.dp)
            ) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(creators, key = { it.id }) { creator ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(72.dp)
                                .clickable { onOpenProfile(creator) }
                        ) {
                            CreatorAvatar(creator = creator, size = 62.dp, showStoryRing = true)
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
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = colors.outline.copy(alpha = 0.6f))
            }
        }

        // Edge-to-edge Instagram-style Video Posts
        items(posts.size, key = { posts[it].id }) { index ->
            val post = posts[index]
            val creator = ChuvaduRepository.creatorById(post.creatorId) ?: return@items
            val isLiked = post.id in likedPostIds
            val isSaved = post.id in savedPostIds
            val shouldAutoPlay = !isAccessible && index == activePostIndex

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background)
            ) {
                // Creator Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenProfile(creator) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CreatorAvatar(creator = creator, size = 38.dp, showStoryRing = true)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = creator.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onBackground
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

                // Rounded Media Surface (Burger / Prototyping Kit style)
                FeedVideoPlayer(
                    videoUrl = post.videoUrl,
                    shouldAutoPlay = shouldAutoPlay,
                    durationLabel = post.durationLabel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .height(if (isAccessible) 210.dp else 290.dp)
                )

                // Clean Icon Action Bar (Instagram-style)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val likeCd = if (isLiked) "Unlike" else "Like"
                    IconButton(
                        onClick = { onToggleLike(post) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = likeCd,
                            tint = if (isLiked) colors.secondary else colors.onBackground
                        )
                    }
                    Text(
                        text = "${post.likesCount}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.onBackground
                    )

                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = { onMessageCreator(creator, null) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = stringResource(R.string.message_creator),
                            tint = colors.onBackground
                        )
                    }

                    IconButton(
                        onClick = {
                            onSpeak("${post.title} by ${creator.name}. ${post.caption}. ${post.audioDescription}")
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = stringResource(R.string.listen_card),
                            tint = colors.primary
                        )
                    }

                    TextButton(
                        onClick = { onOpenComments(post) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Comments", fontWeight = FontWeight.SemiBold, color = colors.onSurfaceVariant)
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    TextButton(
                        onClick = { onOpenProfile(creator) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.view_profile),
                            fontWeight = FontWeight.Bold,
                            color = colors.primary
                        )
                    }

                    IconButton(
                        onClick = { onToggleSave(post) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = stringResource(if (isSaved) R.string.saved_card else R.string.save_card),
                            tint = if (isSaved) colors.primary else colors.onSurfaceVariant
                        )
                    }

                    if (currentUserId.isNotBlank() && post.creatorId == currentUserId) {
                        IconButton(
                            onClick = { pendingDelete = post },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.delete_post),
                                tint = colors.secondary
                            )
                        }
                    }
                }

                // Caption Block
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .padding(bottom = 14.dp)
                ) {
                    Text(
                        text = post.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onBackground,
                        modifier = Modifier.semantics { heading() }
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = post.caption,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onBackground.copy(alpha = 0.9f)
                    )
                    if (isAccessible) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Audio description: ${post.audioDescription}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(
                    thickness = if (highContrast) 2.dp else 1.dp,
                    color = colors.outline.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
fun WorkshopsScreen(
    workshops: List<WorkshopItem>,
    schemes: List<WelfareScheme>,
    registeredIds: Set<String>,
    highContrast: Boolean,
    onToggleRegister: (WorkshopItem) -> Unit,
    onOpenHostProfile: (CreatorProfile) -> Unit,
    onSpeak: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val context = androidx.compose.ui.platform.LocalContext.current
    var showSchemes by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !showSchemes,
                onClick = { showSchemes = false },
                modifier = Modifier.heightIn(min = 48.dp),
                label = { Text("Workshops") }
            )
            FilterChip(
                selected = showSchemes,
                onClick = { showSchemes = true },
                modifier = Modifier.heightIn(min = 48.dp),
                label = { Text("Schemes & Helplines") }
            )
        }

        if (!showSchemes) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(workshops, key = { it.id }) { ws ->
                    val isRegistered = ws.id in registeredIds
                    val host = ChuvaduRepository.creatorById(ws.creatorId)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        border = if (highContrast) BorderStroke(2.dp, colors.outline) else null
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (host != null) {
                                    Box(modifier = Modifier.clickable { onOpenHostProfile(host) }) {
                                        CreatorAvatar(creator = host, size = 40.dp)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ws.hostName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.onSurface
                                    )
                                    Text(
                                        text = "${ws.dateLabel} • ${ws.format}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                                if (ws.isFree) {
                                    Surface(
                                        color = colors.tertiary.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            text = "FREE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.tertiary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = ws.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface,
                                modifier = Modifier.semantics { heading() }
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = ws.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurface.copy(alpha = 0.88f)
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { onToggleRegister(ws) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = if (isRegistered) {
                                        ButtonDefaults.buttonColors(
                                            containerColor = colors.tertiary,
                                            contentColor = Color.Black
                                        )
                                    } else {
                                        ButtonDefaults.buttonColors()
                                    }
                                ) {
                                    if (isRegistered) {
                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = stringResource(
                                            if (isRegistered) R.string.registered_workshop else R.string.register_workshop
                                        ),
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        onSpeak("${ws.title}. Hosted by ${ws.hostName}. ${ws.dateLabel}. ${ws.summary}")
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.surfaceVariant)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = stringResource(R.string.listen_card),
                                        tint = colors.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(schemes, key = { it.id }) { scheme ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        border = if (highContrast) BorderStroke(2.dp, colors.outline) else null
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = scheme.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface,
                                modifier = Modifier.semantics { heading() }
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = scheme.organisation,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = scheme.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Eligibility: ${scheme.eligibility}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (scheme.phone.isNotEmpty()) {
                                    Button(
                                        onClick = {
                                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${scheme.phone}")))
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("Call ${scheme.phone}")
                                    }
                                }
                                if (scheme.url.isNotEmpty()) {
                                    OutlinedButton(
                                        onClick = {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(scheme.url)))
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("Open / Apply")
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        onSpeak("${scheme.title}. ${scheme.organisation}. ${scheme.summary}. Eligibility: ${scheme.eligibility}")
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.surfaceVariant)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = stringResource(R.string.listen_card),
                                        tint = colors.primary
                                    )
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
        // Modern Pill Search Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text(stringResource(R.string.search_creators_hint), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.surface,
                    unfocusedContainerColor = colors.surface
                )
            )
            Button(
                onClick = onVoiceSearch,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.heightIn(min = 54.dp)
            ) {
                Text(stringResource(R.string.voice_search))
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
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
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.empty_results), color = colors.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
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
                                CreatorAvatar(creator = creator, size = 50.dp, showStoryRing = true)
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
                                IconButton(
                                    onClick = {
                                        val offers = creator.offerings.joinToString { "${it.title} ${it.priceLabel}" }
                                        onSpeak("${creator.name}, ${creator.role}. Offers: $offers")
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = stringResource(R.string.listen_card),
                                        tint = colors.primary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            creator.offerings.forEach { off ->
                                Surface(
                                    color = colors.surfaceVariant,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = off.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.onSurface,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = off.priceLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onOpenProfile(creator) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text(stringResource(R.string.view_profile))
                                }
                                OutlinedButton(
                                    onClick = { onMessageCreator(creator, null) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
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
}

@Composable
fun MessagesScreen(
    threads: List<ChatThread>,
    orders: List<OrderRequest>,
    currentUserId: String,
    activeCreatorId: String?,
    draftText: String,
    highContrast: Boolean,
    onSelectThread: (String?) -> Unit,
    onDraftChange: (String) -> Unit,
    onSendMessage: (String, String) -> Unit,
    onUpdateOrderStatus: (OrderRequest, String) -> Unit,
    onVoiceInput: () -> Unit,
    onSpeak: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme

    if (activeCreatorId != null) {
        val creator = ChuvaduRepository.creatorById(activeCreatorId)
        val thread = threads.find { it.creatorId == activeCreatorId }
        val messages = thread?.messages ?: emptyList()
        val threadOrders = orders.filter {
            (it.buyerId == currentUserId && it.sellerId == activeCreatorId) ||
                (it.sellerId == currentUserId && it.buyerId == activeCreatorId)
        }

        Column(modifier = Modifier.fillMaxSize()) {
            Surface(color = colors.surface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onSelectThread(null) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.onSurface
                        )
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
            HorizontalDivider(color = colors.outline)

            if (threadOrders.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    threadOrders.take(2).forEach { order ->
                        val isSeller = currentUserId.isNotBlank() && order.sellerId == currentUserId
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.surfaceVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSpeak("Order for ${order.offeringTitle}, ${order.priceLabel}. Status: ${order.status}")
                                }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${order.offeringTitle} • ${order.priceLabel}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        color = when (order.status) {
                                            "Completed" -> colors.tertiary.copy(alpha = 0.2f)
                                            "Accepted" -> colors.primary.copy(alpha = 0.2f)
                                            else -> colors.secondary.copy(alpha = 0.2f)
                                        },
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            text = order.status,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.onSurface,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                if (isSeller && order.status != "Completed") {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    val nextStatus = if (order.status == "Pending") "Accepted" else "Completed"
                                    val actionLabel = if (order.status == "Pending") "Accept Order" else "Mark Completed"
                                    Button(
                                        onClick = { onUpdateOrderStatus(order, nextStatus) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.heightIn(min = 44.dp)
                                    ) {
                                        Text(actionLabel, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.fromMe) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (msg.fromMe) colors.primary else colors.surface,
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = if (msg.fromMe) 18.dp else 4.dp,
                                bottomEnd = if (msg.fromMe) 4.dp else 18.dp
                            ),
                            border = if (msg.fromMe) null else BorderStroke(1.dp, colors.outline),
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .clickable { onSpeak(msg.text) }
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(
                                    text = msg.text,
                                    color = if (msg.fromMe) colors.onPrimary else colors.onSurface,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = msg.timeLabel,
                                    color = if (msg.fromMe) colors.onPrimary.copy(alpha = 0.7f) else colors.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }

            // Sleek Pill Chat Input
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surface)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draftText,
                    onValueChange = onDraftChange,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(26.dp),
                    placeholder = { Text(stringResource(R.string.type_message_hint), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                OutlinedButton(
                    onClick = onVoiceInput,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.heightIn(min = 50.dp)
                ) {
                    Text(stringResource(R.string.voice_search))
                }
                IconButton(
                    onClick = {
                        if (draftText.isNotBlank()) {
                            onSendMessage(activeCreatorId, draftText.trim())
                        }
                    },
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(colors.primary)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.send_message),
                        tint = colors.onPrimary
                    )
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(threads, key = { it.creatorId }) { thread ->
                val creator = ChuvaduRepository.creatorById(thread.creatorId) ?: return@items
                val lastMsg = thread.messages.lastOrNull()

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectThread(creator.id) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    border = BorderStroke(if (highContrast) 2.dp else 1.dp, colors.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CreatorAvatar(creator = creator, size = 50.dp, showStoryRing = true)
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
                            Spacer(modifier = Modifier.height(2.dp))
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
    onBookOffering: (Offering) -> Unit,
    onSpeak: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val creatorPosts = remember(creator.id) { ChuvaduRepository.postsForCreator(creator.id) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = colors.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Hero Gradient Banner + Overlapping Avatar
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(creator.avatarColorHex),
                                        colors.primary
                                    )
                                )
                            )
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.close_label),
                            tint = Color.White
                        )
                    }

                    Box(
                        modifier = Modifier
                            .padding(start = 18.dp, top = 68.dp)
                    ) {
                        CreatorAvatar(creator = creator, size = 76.dp, showStoryRing = true)
                    }
                }

                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                    Text(
                        text = creator.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.onBackground
                    )
                    Text(
                        text = "${creator.handle} • ${creator.location}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = creator.role,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = creator.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onBackground
                    )

                    Spacer(modifier = Modifier.height(12.dp))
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
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onMessageWithTopic(null) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text(stringResource(R.string.message_creator), fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                val offers = creator.offerings.joinToString { "${it.title} for ${it.priceLabel}" }
                                onSpeak("${creator.name}, ${creator.role} from ${creator.location}. ${creator.bio}. Offerings: $offers")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(stringResource(R.string.listen_card))
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    HorizontalDivider(color = colors.outline)
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = stringResource(R.string.offerings_heading),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onBackground,
                        modifier = Modifier.semantics { heading() }
                    )
                    Spacer(modifier = Modifier.height(10.dp))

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
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = colors.secondary.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            text = offering.type.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.secondary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(
                                        text = offering.priceLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.primary,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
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
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { onBookOffering(offering) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(stringResource(R.string.inquire_order), fontWeight = FontWeight.Bold)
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
                                    .padding(bottom = 12.dp),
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
                                            .height(190.dp)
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
}

@Composable
fun AccessibilitySettingsDialog(
    themeMode: ThemeMode,
    experienceMode: ExperienceMode,
    currentUser: UserAccount,
    onSelectTheme: (ThemeMode) -> Unit,
    onToggleExperience: (ExperienceMode) -> Unit,
    onFontDelta: (Float) -> Unit,
    onFontReset: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onOpenEditProfile: () -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.outline)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Display & Accessibility",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.close_label))
                    }
                }

                // Experience Mode
                Text("Experience Mode", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = experienceMode == ExperienceMode.STANDARD,
                        onClick = { onToggleExperience(ExperienceMode.STANDARD) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text(stringResource(R.string.mode_standard)) }
                    )
                    FilterChip(
                        selected = experienceMode == ExperienceMode.ACCESSIBLE,
                        onClick = { onToggleExperience(ExperienceMode.ACCESSIBLE) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text(stringResource(R.string.mode_accessible)) }
                    )
                }

                // Theme
                Text("Theme", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = themeMode == ThemeMode.WARM_ORANGE,
                        onClick = { onSelectTheme(ThemeMode.WARM_ORANGE) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text("Warm Orange") }
                    )
                    FilterChip(
                        selected = themeMode == ThemeMode.ROYAL_BLUE,
                        onClick = { onSelectTheme(ThemeMode.ROYAL_BLUE) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text("Royal Blue") }
                    )
                    FilterChip(
                        selected = themeMode == ThemeMode.DARK,
                        onClick = { onSelectTheme(ThemeMode.DARK) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text(stringResource(R.string.theme_dark)) }
                    )
                    FilterChip(
                        selected = themeMode == ThemeMode.HIGH_CONTRAST,
                        onClick = { onSelectTheme(ThemeMode.HIGH_CONTRAST) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text(stringResource(R.string.theme_hc)) }
                    )
                }

                // Font size
                Text("Text Size", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onFontDelta(-0.1f) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("A-") }
                    OutlinedButton(onClick = onFontReset, modifier = Modifier.heightIn(min = 48.dp)) { Text("A") }
                    OutlinedButton(onClick = { onFontDelta(0.1f) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("A+") }
                }

                // Language
                Text(stringResource(R.string.lang_label), style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("en" to "English", "hi" to "हिन्दी", "ml" to "മലയാളം").forEach { (tag, label) ->
                        OutlinedButton(
                            onClick = { onSelectLanguage(tag) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text(label) }
                    }
                }

                HorizontalDivider(color = colors.outline)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (currentUser.role == UserRole.GUEST) stringResource(R.string.guest_label) else currentUser.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                        Text(
                            text = currentUser.role.name.lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(R.string.sign_out))
                    }
                }

                if (currentUser.role != UserRole.GUEST) {
                    Button(
                        onClick = onOpenEditProfile,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Edit Profile & Add Product/Service", fontWeight = FontWeight.Bold)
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
    val scope = rememberCoroutineScope()
    var isSignUp by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(UserRole.CUSTOMER) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.ExtraBold,
            color = colors.primary,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.auth_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !isSignUp,
                onClick = { isSignUp = false; errorMessage = null },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                label = { Text("Sign In") }
            )
            FilterChip(
                selected = isSignUp,
                onClick = { isSignUp = true; errorMessage = null },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                label = { Text("Create Account") }
            )
        }

        if (isSignUp) {
            Spacer(modifier = Modifier.height(12.dp))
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
                    onValueChange = { name = it; errorMessage = null },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = { Text(stringResource(R.string.auth_name_hint)) }
                )
                OutlinedButton(
                    onClick = { onVoiceNameInput { spoken -> name = spoken; errorMessage = null } },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.heightIn(min = 56.dp)
                ) {
                    Text(stringResource(R.string.voice_search))
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it; errorMessage = null },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            placeholder = { Text("Email (e.g. jiyanna@chuvadu.com)") }
        )

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; errorMessage = null },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            visualTransformation = PasswordVisualTransformation(),
            placeholder = { Text("Password") }
        )

        errorMessage?.let { msg ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = msg,
                color = colors.secondary,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(18.dp))
        Button(
            enabled = !isLoading,
            onClick = {
                if (email.isBlank() || password.isBlank() || (isSignUp && name.isBlank())) {
                    errorMessage = "Please fill in all required fields."
                    return@Button
                }
                isLoading = true
                errorMessage = null
                scope.launch {
                    val res = if (isSignUp) {
                        SupabaseClient.signUpWithEmail(name, email, password, role)
                    } else {
                        SupabaseClient.signInWithEmail(email, password)
                    }
                    isLoading = false
                    when (res) {
                        is AuthResult.Success -> onSignIn(res.account)
                        is AuthResult.Error -> errorMessage = res.message
                    }
                }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = colors.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = if (isSignUp) "Create Account" else stringResource(R.string.auth_sign_in),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                onClick = onContinueGuest,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(stringResource(R.string.auth_guest))
            }
            TextButton(
                onClick = {
                    onSpeak("Welcome to Chuvadu. Sign in with your email and password, create an account, or tap Browse as Guest.")
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(stringResource(R.string.listen_card))
            }
        }
    }
}

@Composable
fun CreatePostDialog(
    currentUser: UserAccount,
    selectedVideoUri: Uri?,
    onPickVideo: () -> Unit,
    onVoiceInput: ((String) -> Unit) -> Unit,
    onPublished: (CreatorProfile, ShowcasePost) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf("") }
    var caption by remember { mutableStateOf("") }
    var audioDesc by remember { mutableStateOf("") }
    var videoUrl by remember { mutableStateOf("") }
    var categoryTag by remember { mutableStateOf("Crafts & Business") }
    var isPublishing by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = { if (!isPublishing) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            shape = RoundedCornerShape(20.dp),
            color = colors.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.create_post),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.onBackground
                    )
                    IconButton(
                        onClick = { if (!isPublishing) onDismiss() },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.close_label))
                    }
                }

                // Category chips
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Crafts & Business", "Teaching & Services", "Virtual Talent", "Skill Showcase").forEach { tag ->
                        FilterChip(
                            selected = categoryTag == tag,
                            onClick = { categoryTag = tag },
                            modifier = Modifier.heightIn(min = 48.dp),
                            label = { Text(tag) }
                        )
                    }
                }

                // Video Picker + URL fallback
                OutlinedButton(
                    onClick = onPickVideo,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                ) {
                    Text(
                        text = if (selectedVideoUri != null) {
                            "✓ ${stringResource(R.string.video_selected)}"
                        } else {
                            stringResource(R.string.pick_video)
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (selectedVideoUri == null) {
                    OutlinedTextField(
                        value = videoUrl,
                        onValueChange = { videoUrl = it; errorMsg = null },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        placeholder = { Text(stringResource(R.string.video_url_hint)) }
                    )
                }

                // Title + Voice
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; errorMsg = null },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        placeholder = { Text(stringResource(R.string.post_title_hint)) }
                    )
                    OutlinedButton(
                        onClick = { onVoiceInput { spoken -> title = spoken } },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.heightIn(min = 54.dp)
                    ) {
                        Text(stringResource(R.string.voice_search))
                    }
                }

                // Caption + Voice
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = caption,
                        onValueChange = { caption = it; errorMsg = null },
                        modifier = Modifier.weight(1f),
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        placeholder = { Text(stringResource(R.string.post_caption_hint)) }
                    )
                    OutlinedButton(
                        onClick = {
                            onVoiceInput { spoken ->
                                caption = if (caption.isBlank()) spoken else "$caption $spoken"
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.heightIn(min = 54.dp)
                    ) {
                        Text(stringResource(R.string.voice_search))
                    }
                }

                OutlinedTextField(
                    value = audioDesc,
                    onValueChange = { audioDesc = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = { Text(stringResource(R.string.post_audio_desc_hint)) }
                )

                errorMsg?.let { msg ->
                    Text(
                        text = msg,
                        color = colors.secondary,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    enabled = !isPublishing,
                    onClick = {
                        if (title.isBlank() || caption.isBlank()) {
                            errorMsg = "Please enter a title and caption."
                            return@Button
                        }
                        if (selectedVideoUri == null && videoUrl.isBlank()) {
                            errorMsg = "Pick a video from your phone or paste an .mp4 URL."
                            return@Button
                        }
                        isPublishing = true
                        errorMsg = null
                        scope.launch {
                            val finalUrl = if (selectedVideoUri != null) {
                                SupabaseClient.uploadShowcaseVideo(context, selectedVideoUri)
                            } else {
                                videoUrl.trim()
                            }
                            if (finalUrl.isNullOrBlank()) {
                                isPublishing = false
                                errorMsg = "Video upload failed. Check your connection or try a smaller clip."
                                return@launch
                            }
                            val result = SupabaseClient.createShowcasePost(
                                user = currentUser,
                                title = title,
                                caption = caption,
                                categoryTag = categoryTag,
                                audioDescription = audioDesc,
                                videoUrl = finalUrl
                            )
                            isPublishing = false
                            result.onSuccess { (creator, post) ->
                                onPublished(creator, post)
                            }.onFailure { err ->
                                errorMsg = err.message ?: "Could not publish post."
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                ) {
                    if (isPublishing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = colors.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(stringResource(R.string.publish_post), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CommentsDialog(
    post: ShowcasePost,
    authorName: String,
    onSpeak: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var comments by remember { mutableStateOf<List<PostComment>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var draft by remember { mutableStateOf("") }

    androidx.compose.runtime.LaunchedEffect(post.id) {
        comments = SupabaseClient.fetchComments(post.id)
        isLoading = false
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            shape = RoundedCornerShape(20.dp),
            color = colors.background
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Comments • ${post.title}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.close_label))
                    }
                }

                HorizontalDivider(color = colors.outline)

                if (isLoading) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (comments.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("No comments yet. Be the first to reply!", color = colors.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(comments, key = { it.id }) { c ->
                            Surface(
                                color = colors.surface,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSpeak("${c.authorName} says: ${c.body}") }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "${c.authorName} • ${c.timeLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(text = c.body, color = colors.onSurface)
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true,
                        placeholder = { Text("Add a comment…") }
                    )
                    Button(
                        onClick = {
                            val text = draft.trim()
                            if (text.isNotEmpty()) {
                                draft = ""
                                scope.launch {
                                    SupabaseClient.addComment(post.id, authorName, text)?.let { added ->
                                        comments = comments + added
                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.heightIn(min = 50.dp)
                    ) {
                        Text(stringResource(R.string.send_message))
                    }
                }
            }
        }
    }
}

@Composable
fun EditProfileDialog(
    currentUser: UserAccount,
    existingProfile: CreatorProfile?,
    selectedAvatarUri: Uri?,
    onPickAvatar: () -> Unit,
    onSaved: (CreatorProfile) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(existingProfile?.name ?: currentUser.name) }
    var role by remember { mutableStateOf(existingProfile?.role ?: "Creator on Chuvadu") }
    var location by remember { mutableStateOf(existingProfile?.location ?: "Kerala, India") }
    var bio by remember { mutableStateOf(existingProfile?.bio ?: "") }

    var offerTitle by remember { mutableStateOf("") }
    var offerType by remember { mutableStateOf("Service") }
    var offerPrice by remember { mutableStateOf("") }
    var offerDesc by remember { mutableStateOf("") }

    var isSaving by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            shape = RoundedCornerShape(20.dp),
            color = colors.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Edit Profile & Offerings",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.onBackground
                    )
                    IconButton(onClick = { if (!isSaving) onDismiss() }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.close_label))
                    }
                }

                OutlinedButton(
                    onClick = onPickAvatar,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(if (selectedAvatarUri != null) "✓ New Profile Photo Selected" else "Upload Profile Photo")
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = { Text("Display Name") }
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = { Text("Role (e.g. Math Teacher, Craft Artist)") }
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = { Text("City / State") }
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = { Text("Short bio about your skills or business") }
                )

                HorizontalDivider(color = colors.outline)
                Text(
                    text = "Add a Product or Service (Optional)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = offerType == "Service",
                        onClick = { offerType = "Service" },
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text("Service") }
                    )
                    FilterChip(
                        selected = offerType == "Product",
                        onClick = { offerType = "Product" },
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text("Product") }
                    )
                }

                OutlinedTextField(
                    value = offerTitle,
                    onValueChange = { offerTitle = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = { Text("Title (e.g. Online Math Tuition)") }
                )
                OutlinedTextField(
                    value = offerPrice,
                    onValueChange = { offerPrice = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = { Text("Price (e.g. ₹300 / hr)") }
                )
                OutlinedTextField(
                    value = offerDesc,
                    onValueChange = { offerDesc = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = { Text("Short description") }
                )

                statusMsg?.let {
                    Text(text = it, color = colors.secondary, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    enabled = !isSaving,
                    onClick = {
                        if (name.isBlank()) {
                            statusMsg = "Name cannot be empty."
                            return@Button
                        }
                        isSaving = true
                        statusMsg = null
                        scope.launch {
                            val avatarUrl = if (selectedAvatarUri != null) {
                                SupabaseClient.uploadAvatarImage(context, selectedAvatarUri, currentUser.id)
                                    ?: existingProfile?.avatarUrl.orEmpty()
                            } else {
                                existingProfile?.avatarUrl.orEmpty()
                            }

                            val savedProfile = SupabaseClient.upsertCreatorProfile(
                                user = currentUser,
                                name = name,
                                role = role,
                                location = location,
                                bio = bio,
                                avatarUrl = avatarUrl
                            )

                            if (savedProfile == null) {
                                isSaving = false
                                statusMsg = "Could not save profile. Check internet."
                                return@launch
                            }

                            val newOffering = if (offerTitle.isNotBlank() && offerPrice.isNotBlank()) {
                                SupabaseClient.addOffering(
                                    creatorId = savedProfile.id,
                                    title = offerTitle,
                                    type = offerType,
                                    priceLabel = offerPrice,
                                    description = offerDesc.ifBlank { offerTitle }
                                )
                            } else null

                            val finalProfile = if (newOffering != null) {
                                savedProfile.copy(offerings = savedProfile.offerings + newOffering)
                            } else {
                                savedProfile
                            }

                            isSaving = false
                            onSaved(finalProfile)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = colors.onPrimary, strokeWidth = 2.dp)
                    } else {
                        Text("Save Profile", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
