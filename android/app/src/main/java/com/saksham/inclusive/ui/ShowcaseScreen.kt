package com.saksham.inclusive.ui

import com.saksham.inclusive.*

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
import androidx.compose.runtime.LaunchedEffect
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
fun ShowcaseFeedScreen(
    posts: List<ShowcasePost>,
    creators: List<CreatorProfile>,
    currentUserId: String,
    experienceMode: ExperienceMode,
    autoReadEnabled: Boolean,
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

    LaunchedEffect(autoReadEnabled, activePostIndex, posts.firstOrNull()?.id) {
        if (!autoReadEnabled) return@LaunchedEffect
        val post = posts.getOrNull(activePostIndex) ?: return@LaunchedEffect
        val creator = creators.firstOrNull { it.id == post.creatorId }
        val desc = post.audioDescription.ifBlank { post.caption }
        onSpeak("Showcase. ${creator?.name ?: "Creator"}. ${post.title}. $desc")
    }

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
                                SupabaseStorage.uploadShowcaseVideo(context, selectedVideoUri)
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

