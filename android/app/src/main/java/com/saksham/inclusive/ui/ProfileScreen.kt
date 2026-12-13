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
                                SupabaseStorage.uploadAvatarImage(context, selectedAvatarUri, currentUser.id)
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
