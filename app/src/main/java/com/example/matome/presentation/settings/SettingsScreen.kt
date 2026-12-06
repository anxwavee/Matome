package com.example.matome.presentation.settings

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.matome.BuildConfig
import com.example.matome.R
import com.example.matome.domain.model.ThemeMode
import com.example.matome.presentation.components.ConfirmDeleteDialog
import com.example.matome.presentation.components.MatomeBottomBar
import com.example.matome.presentation.components.MatomeTopBar
import com.example.matome.presentation.components.SectionHeader
import com.example.matome.presentation.navigation.Routes
import com.example.matome.presentation.theme.MatomeTheme
import com.example.matome.presentation.theme.Spacing
import org.koin.androidx.compose.koinViewModel

private val AvatarSize = 64.dp

@Composable
fun SettingsRoute(
    onBottomNavClick: (route: String) -> Unit,
    onSignedOut: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.isSignedOut) {
        if (state.isSignedOut) onSignedOut()
    }

    val accountError = state.accountErrorRes?.let { stringResource(it) }
    LaunchedEffect(accountError) {
        if (accountError != null) {
            snackbarHostState.showSnackbar(accountError)
            viewModel.onAccountErrorShown()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap -> viewModel.onPhotoResult(bitmap) }

    val openCamera: () -> Unit = {
        try {
            cameraLauncher.launch(null)
        } catch (e: ActivityNotFoundException) {
            viewModel.onCameraUnavailable()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (viewModel.onPermissionResult(granted)) openCamera() }

    val onAvatarClick: () -> Unit = {
        if (viewModel.onAvatarTapped()) {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
            if (granted) openCamera() else permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val openAppSettings: () -> Unit = {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
        context.startActivity(intent)
    }

    SettingsScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onAvatarClick = onAvatarClick,
        onOpenAppSettings = openAppSettings,
        onThemeModeSelected = viewModel::onThemeModeSelected,
        onShowActivityChange = viewModel::onShowActivityChange,
        onSignOut = viewModel::onSignOut,
        onDeleteAccount = viewModel::onDeleteAccount,
        onBottomNavClick = onBottomNavClick,
    )
}

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    snackbarHostState: SnackbarHostState,
    onAvatarClick: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onShowActivityChange: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    onBottomNavClick: (route: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = { MatomeTopBar(title = stringResource(R.string.settings_title)) },
        bottomBar = { MatomeBottomBar(currentRoute = Routes.SETTINGS, onItemClick = onBottomNavClick) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(Spacing.m),
            verticalArrangement = Arrangement.spacedBy(Spacing.m),
        ) {
            SectionHeader(title = stringResource(R.string.settings_profile))
            ProfileCard(state = state, onAvatarClick = onAvatarClick)

            state.photoErrorRes?.let { errorRes ->
                Text(
                    text = stringResource(errorRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                    TextButton(onClick = onAvatarClick) { Text(stringResource(R.string.action_retry)) }
                    if (errorRes == R.string.profile_photo_error_permission_denied) {
                        TextButton(onClick = onOpenAppSettings) { Text(stringResource(R.string.settings_open_app_settings)) }
                    }
                }
            }

            SectionHeader(title = stringResource(R.string.settings_appearance))
            Text(text = stringResource(R.string.settings_theme), style = MaterialTheme.typography.bodyLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = state.themeMode == mode,
                        onClick = { onThemeModeSelected(mode) },
                        label = { Text(stringResource(mode.labelRes())) },
                    )
                }
            }
            SettingSwitchRow(
                title = stringResource(R.string.settings_show_activity),
                subtitle = stringResource(R.string.settings_show_activity_hint),
                checked = state.showActivity,
                onCheckedChange = onShowActivityChange,
            )

            SectionHeader(title = stringResource(R.string.settings_account))
            OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.settings_sign_out))
            }
            TextButton(
                onClick = { showDeleteDialog = true },
                enabled = !state.isDeletingAccount,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (state.isDeletingAccount) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.settings_delete_account), color = MaterialTheme.colorScheme.error)
                }
            }

            SectionHeader(title = stringResource(R.string.settings_about))
            Text(
                text = stringResource(R.string.settings_about_text, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (showDeleteDialog) {
        ConfirmDeleteDialog(
            title = stringResource(R.string.settings_delete_dialog_title),
            message = stringResource(R.string.settings_delete_dialog_message),
            onConfirm = onDeleteAccount,
            onDismiss = { showDeleteDialog = false },
        )
    }
}

@Composable
private fun ProfileCard(state: SettingsUiState, onAvatarClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(Spacing.m),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.m),
        ) {
            Box(
                modifier = Modifier
                    .size(AvatarSize)
                    .clip(CircleShape)
                    .clickable(
                        enabled = !state.isPhotoLoading,
                        onClickLabel = stringResource(R.string.profile_photo_add_content_description),
                        onClick = onAvatarClick,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                val photo = state.photo
                when {
                    state.isPhotoLoading -> CircularProgressIndicator(modifier = Modifier.size(32.dp))
                    photo != null -> Image(
                        bitmap = photo.asImageBitmap(),
                        contentDescription = stringResource(R.string.profile_photo_content_description),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(AvatarSize),
                    )
                    else -> Icon(
                        imageVector = Icons.Filled.AccountCircle,
                        contentDescription = stringResource(R.string.profile_photo_add_content_description),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(AvatarSize),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = state.userName, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = state.email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.profile_photo_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.m),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@StringRes
private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.System -> R.string.theme_system
    ThemeMode.Light -> R.string.theme_light
    ThemeMode.Dark -> R.string.theme_dark
}

@PreviewLightDark
@Composable
private fun SettingsScreenPreview() {
    MatomeTheme {
        Surface {
            SettingsScreen(
                state = SettingsUiState(userName = "Anel", email = "anel@kbtu.kz"),
                snackbarHostState = remember { SnackbarHostState() },
                onAvatarClick = {}, onOpenAppSettings = {}, onThemeModeSelected = {}, onShowActivityChange = {},
                onSignOut = {}, onDeleteAccount = {}, onBottomNavClick = {},
            )
        }
    }
}
