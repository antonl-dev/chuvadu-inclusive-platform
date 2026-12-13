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
    autoReadEnabled: Boolean,
    onToggleAutoRead: () -> Unit,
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

    LaunchedEffect(autoReadEnabled) {
        if (autoReadEnabled) {
            onSpeak(
                "Welcome to Chuvadu. Connect with creators, teachers, workshops and inclusive businesses. " +
                    "Enter your email and password to sign in, or tap Browse as Guest at the bottom."
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                color = colors.primary,
                modifier = Modifier.semantics { heading() }
            )
            AutoReadTogglePill(
                enabled = autoReadEnabled,
                onToggle = onToggleAutoRead
            )
        }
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
                val missingName = isSignUp && name.isBlank()
                if (email.isBlank() || password.isBlank() || missingName) {
                    errorMessage = "Please fill in all required fields."
                    return@Button
                }
                isLoading = true
                errorMessage = null
                scope.launch {
                    val res = if (isSignUp) {
                        SupabaseAuth.signUpWithEmail(name, email, password, role)
                    } else {
                        SupabaseAuth.signInWithEmail(email, password)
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

