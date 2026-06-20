package com.fridgemate.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fridgemate.app.BuildConfig
import com.fridgemate.app.R
import com.fridgemate.app.data.UserProfile
import com.fridgemate.app.i18n.AppLocaleHelper
import com.fridgemate.app.i18n.AppStrings
import com.fridgemate.app.i18n.LocalAppStrings
import com.fridgemate.app.notifications.NotificationPrefs
import com.fridgemate.app.notifications.NotificationScheduler
import com.fridgemate.app.ui.viewmodel.AuthViewModel
import com.fridgemate.app.ui.viewmodel.ProfileViewModel
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onSignOut: () -> Unit,
    authViewModel: AuthViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel()
) {
    val user = Firebase.auth.currentUser
    val userId = user?.uid.orEmpty()
    val s = LocalAppStrings.current
    val email = user?.email ?: s.noEmail
    val authDisplayName = user?.displayName.orEmpty()

    val profile by profileViewModel.profile.collectAsState()
    val isSaving by profileViewModel.isSaving.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val supportWhatsAppPhone = stringResource(R.string.support_whatsapp_phone)

    var displayName by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf(s.defaultStatus) }
    var showLanguageDialog by rememberSaveable { mutableStateOf(false) }
    var showPrivacyDialog by rememberSaveable { mutableStateOf(false) }
    var showAboutDialog by rememberSaveable { mutableStateOf(false) }

    val orange = Color(0xFFE85D04)
    val bg = Color(0xFFF8F6F4)
    val dark = Color(0xFF1A1A1A)
    val gray = Color(0xFF6B6B6B)
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = dark,
        unfocusedTextColor = dark,
        focusedPlaceholderColor = gray,
        unfocusedPlaceholderColor = gray,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        focusedBorderColor = orange,
        unfocusedBorderColor = Color(0xFFDDDDDD),
        cursorColor = orange
    )

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            profileViewModel.setNotificationsEnabled(userId, true)
            NotificationPrefs.setEnabled(context.applicationContext, true)
            NotificationScheduler.enableRecipeNotifications(context.applicationContext)
        } else {
            profileViewModel.setNotificationsEnabled(userId, false)
            NotificationPrefs.setEnabled(context.applicationContext, false)
            NotificationScheduler.disableRecipeNotifications(context.applicationContext)
        }
    }

    LaunchedEffect(userId, email) {
        if (userId.isNotEmpty()) {
            profileViewModel.loadProfile(userId, email, authDisplayName)
        }
    }

    LaunchedEffect(userId, profile) {
        profile?.let {
            displayName = it.displayName.ifBlank { authDisplayName.ifBlank { s.defaultUser } }
            status = it.status.ifBlank { s.defaultStatus }
        }
    }

    LaunchedEffect(userId, profile?.notificationsEnabled) {
        profile?.let {
            NotificationPrefs.setEnabled(context.applicationContext, it.notificationsEnabled)
            if (it.notificationsEnabled) {
                NotificationScheduler.scheduleRecipeNotificationsIfNeeded(context.applicationContext)
            } else {
                NotificationScheduler.disableRecipeNotifications(context.applicationContext)
            }
        }
    }

    LaunchedEffect(Unit) {
        profileViewModel.message.collect { message ->
            message?.let {
                snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short)
                profileViewModel.clearMessage()
            }
        }
    }

    val resolvedDisplayName = displayName.ifBlank { profile?.displayName ?: s.defaultUser }
    val initialsSource = resolvedDisplayName.trim().ifBlank { email }
    val initials = initialsSource.take(2).uppercase()
    val notificationsEnabled = profile?.notificationsEnabled ?: true

    fun onNotificationsToggle(enabled: Boolean) {
        if (userId.isEmpty()) return
        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        profileViewModel.setNotificationsEnabled(userId, enabled)
        NotificationPrefs.setEnabled(context.applicationContext, enabled)
        if (enabled) {
            NotificationScheduler.enableRecipeNotifications(context.applicationContext)
        } else {
            NotificationScheduler.disableRecipeNotifications(context.applicationContext)
        }
    }

    if (showLanguageDialog) {
        LanguagePickerDialog(
            currentCode = profile?.languageCode ?: s.languageCode,
            orange = orange,
            gray = gray,
            onDismiss = { showLanguageDialog = false },
            onSelect = { code ->
                AppLocaleHelper.saveLanguageCode(context, code)
                profileViewModel.setLanguage(userId, code)
                showLanguageDialog = false
                (context as? ComponentActivity)?.recreate()
            }
        )
    }

    if (showPrivacyDialog) {
        PrivacyDialog(
            current = profile?.privacyLevel ?: UserProfile.PRIVACY_STANDARD,
            orange = orange,
            gray = gray,
            onDismiss = { showPrivacyDialog = false },
            onSelect = { level ->
                profileViewModel.setPrivacyLevel(userId, level)
                showPrivacyDialog = false
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text(s.aboutApp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("FridgeMate", fontWeight = FontWeight.SemiBold, color = dark)
                    Text(
                        stringResource(R.string.about_app_version, BuildConfig.VERSION_NAME),
                        color = gray
                    )
                    Text(
                        s.aboutDescriptionLong,
                        color = gray,
                        lineHeight = 20.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text(s.understood, color = orange)
                }
            }
        )
    }

    Scaffold(
        containerColor = bg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(s.profileTitle, fontWeight = FontWeight.Bold, color = dark) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Spacer(Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(Color(0xFFFF8A3D), orange)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    initials,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    resolvedDisplayName,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = dark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    email,
                                    fontSize = 13.sp,
                                    color = gray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    status.ifBlank { profile?.status ?: s.defaultStatus },
                                    fontSize = 12.sp,
                                    color = orange,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                item {
                    ProfileSectionCard(title = s.accountSection) {
                        ProfileInfoRow(Icons.Outlined.Email, s.email, email)
                        HorizontalDivider(color = Color(0xFFF5F5F5))
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            label = { Text(s.name) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = status,
                            onValueChange = { status = it },
                            label = { Text(s.status) },
                            placeholder = { Text(s.statusPlaceholder, color = gray) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                profileViewModel.saveProfile(userId, displayName, status)
                            },
                            enabled = userId.isNotEmpty() && !isSaving,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = orange),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(s.saveProfile, color = Color.White)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                if (email != s.noEmail) {
                                    profileViewModel.sendPasswordReset(email) { result ->
                                        val text = if (result.isSuccess) {
                                            s.passwordResetSent
                                        } else {
                                            s.passwordResetFailed
                                        }
                                        scope.launch {
                                            snackbarHostState.showSnackbar(text)
                                        }
                                    }
                                }
                            },
                            enabled = email != s.noEmail,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Outlined.Security, null, tint = orange, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(s.changePassword, color = orange)
                        }
                    }
                }

                item {
                    ProfileSectionCard(title = s.preferencesSection) {
                        ProfileActionRow(
                            icon = Icons.Outlined.NotificationsNone,
                            label = s.notifications,
                            value = if (notificationsEnabled) s.notificationsOn else s.notificationsOff,
                            onClick = null,
                            trailing = {
                                Switch(
                                    checked = notificationsEnabled,
                                    onCheckedChange = { onNotificationsToggle(it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = orange,
                                        uncheckedThumbColor = Color.White,
                                        uncheckedTrackColor = Color(0xFFCCCCCC)
                                    )
                                )
                            }
                        )
                        HorizontalDivider(color = Color(0xFFF5F5F5))
                        ProfileActionRow(
                            icon = Icons.Outlined.Language,
                            label = s.appLanguage,
                            value = AppStrings.forCode(profile?.languageCode ?: s.languageCode).languageLabel,
                            onClick = { showLanguageDialog = true }
                        )
                        HorizontalDivider(color = Color(0xFFF5F5F5))
                        ProfileActionRow(
                            icon = Icons.Outlined.PrivacyTip,
                            label = s.privacy,
                            value = if (profile?.privacyLevel == UserProfile.PRIVACY_STRICT) {
                                s.privacyStrict
                            } else {
                                s.privacyStandard
                            },
                            onClick = { showPrivacyDialog = true }
                        )
                    }
                }

                item {
                    ProfileSectionCard(title = s.helpSection) {
                        ProfileActionRow(
                            icon = Icons.Outlined.SupportAgent,
                            label = s.supportWhatsApp,
                            value = s.writeAction,
                            onClick = {
                                val url = buildString {
                                    append("https://wa.me/")
                                    append(supportWhatsAppPhone)
                                    append("?text=")
                                    append(Uri.encode(s.supportWhatsAppMessage))
                                }
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                if (intent.resolveActivity(context.packageManager) != null) {
                                    context.startActivity(intent)
                                } else {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(s.whatsappNotInstalled)
                                    }
                                }
                            }
                        )
                        HorizontalDivider(color = Color(0xFFF5F5F5))
                        ProfileActionRow(
                            icon = Icons.AutoMirrored.Outlined.HelpOutline,
                            label = s.aboutApp,
                            value = "FridgeMate",
                            onClick = { showAboutDialog = true }
                        )
                    }
                }

                item { Spacer(Modifier.height(8.dp)) }
            }

            Button(
                onClick = {
                    authViewModel.signOut()
                    onSignOut()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFEEE8))
            ) {
                Icon(Icons.AutoMirrored.Outlined.Logout, null, tint = orange)
                Spacer(Modifier.width(8.dp))
                Text(s.signOut, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = orange)
            }
        }
    }
}

@Composable
private fun LanguagePickerDialog(
    currentCode: String,
    orange: Color,
    gray: Color,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    val s = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.languageDialogTitle, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(s.languageDialogHint, color = gray, fontSize = 13.sp, lineHeight = 18.sp)
                LanguageOption(
                    title = s.languageRussian,
                    selected = AppLocaleHelper.normalize(currentCode) == "ru",
                    orange = orange,
                    onClick = { onSelect("ru") }
                )
                LanguageOption(
                    title = s.languageKazakh,
                    selected = AppLocaleHelper.normalize(currentCode) == "kk",
                    orange = orange,
                    onClick = { onSelect("kk") }
                )
                LanguageOption(
                    title = s.languageEnglish,
                    selected = AppLocaleHelper.normalize(currentCode) == "en",
                    orange = orange,
                    onClick = { onSelect("en") }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(s.close, color = gray) }
        }
    )
}

@Composable
private fun LanguageOption(
    title: String,
    selected: Boolean,
    orange: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) orange.copy(alpha = 0.1f) else Color(0xFFF8F8F8)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            title,
            modifier = Modifier.padding(12.dp),
            fontWeight = FontWeight.SemiBold,
            color = if (selected) orange else Color(0xFF1A1A1A)
        )
    }
}

@Composable
private fun PrivacyDialog(
    current: String,
    orange: Color,
    gray: Color,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    val s = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.privacy, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PrivacyOption(
                    title = s.privacyStandard,
                    description = s.privacyStandardDesc,
                    selected = current != UserProfile.PRIVACY_STRICT,
                    orange = orange,
                    onClick = { onSelect(UserProfile.PRIVACY_STANDARD) }
                )
                PrivacyOption(
                    title = s.privacyStrict,
                    description = s.privacyStrictDesc,
                    selected = current == UserProfile.PRIVACY_STRICT,
                    orange = orange,
                    onClick = { onSelect(UserProfile.PRIVACY_STRICT) }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(s.close, color = gray) }
        }
    )
}

@Composable
private fun PrivacyOption(
    title: String,
    description: String,
    selected: Boolean,
    orange: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) orange.copy(alpha = 0.1f) else Color(0xFFF8F8F8)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = if (selected) orange else Color(0xFF1A1A1A))
            Spacer(Modifier.height(4.dp))
            Text(description, fontSize = 12.sp, color = Color(0xFF6B6B6B), lineHeight = 16.sp)
        }
    }
}

@Composable
private fun ProfileSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1A1A1A))
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = Color(0xFFF0F0F0))
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun ProfileInfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = Color(0xFFE85D04), modifier = Modifier.size(18.dp))
            Text(label, fontSize = 14.sp, color = Color(0xFF1A1A1A))
        }
        Text(
            value,
            fontSize = 13.sp,
            color = Color(0xFF6B6B6B),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
    }
}

@Composable
private fun ProfileActionRow(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: (() -> Unit)?,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            )
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(icon, null, tint = Color(0xFFE85D04), modifier = Modifier.size(18.dp))
            Text(label, fontSize = 14.sp, color = Color(0xFF1A1A1A))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (trailing != null) {
                trailing()
            } else {
                Text(value, fontSize = 13.sp, color = Color(0xFF6B6B6B), maxLines = 1)
                if (onClick != null) {
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color(0xFFBBBBBB),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
