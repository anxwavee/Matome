package com.example.matome.ui.screens

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.example.matome.R
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import com.example.matome.ui.profile.ProfileViewModel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.matome.data.SampleData
import com.example.matome.navigation.Routes
import com.example.matome.ui.components.MatomeBottomBar
import com.example.matome.ui.components.MatomeTopBar
import com.example.matome.ui.components.SectionHeader
import com.example.matome.ui.theme.MatomeTheme
import com.example.matome.ui.theme.Spacing
import androidx.compose.material3.OutlinedButton

private val AvatarSize = 64.dp

@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onBottomNavClick: (route: String) -> Unit,
    modifier: Modifier = Modifier,
    onSignOut: () -> Unit = {},
    userName: String = SampleData.USER_NAME,
    profileViewModel: ProfileViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val photoState by profileViewModel.uiState.collectAsStateWithLifecycle()

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap -> profileViewModel.onPhotoResult(bitmap) }

    val openCamera: () -> Unit = {
        try {
            cameraLauncher.launch(null)
        } catch (e: ActivityNotFoundException) {
            profileViewModel.onCameraUnavailable()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (profileViewModel.onPermissionResult(granted)) openCamera() }

    val onAvatarClick: () -> Unit = {
        if (profileViewModel.onAvatarTapped()) {
            val alreadyGranted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
            if (alreadyGranted) openCamera() else permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var remindersOn by remember { mutableStateOf(true) }
    var showActivity by remember { mutableStateOf(true) }

    Scaffold(
        modifier = modifier,
        topBar = { MatomeTopBar(title = "Settings", onBackClick = onBackClick) },
        bottomBar = {
            MatomeBottomBar(currentRoute = Routes.SETTINGS, onItemClick = onBottomNavClick)
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(Spacing.m),
            verticalArrangement = Arrangement.spacedBy(Spacing.m),
        ) {
            SectionHeader(title = "Profile")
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
                            .clickable(enabled = !photoState.isLoading, onClick = onAvatarClick),
                        contentAlignment = Alignment.Center,
                    ) {
                        val photo = photoState.photo
                        when {
                            photoState.isLoading -> CircularProgressIndicator(modifier = Modifier.size(32.dp))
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
                    Column {
                        Text(text = userName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = stringResource(R.string.profile_photo_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            photoState.errorRes?.let { errorRes ->
                Text(
                    text = stringResource(errorRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
                TextButton(onClick = onAvatarClick) { Text(stringResource(R.string.profile_photo_retry)) }
            }

            SectionHeader(title = "Preferences")
            SettingSwitchRow(
                title = "Deadline reminders",
                subtitle = "Get notified before a task is due",
                checked = remindersOn,
                onCheckedChange = { remindersOn = it },
            )
            SettingSwitchRow(
                title = "Show activity on Home",
                subtitle = "The green activity grid",
                checked = showActivity,
                onCheckedChange = { showActivity = it },
            )
            Text(
                text = "Dark mode follows your phone's system setting.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            SectionHeader(title = "Account")
            val email = profileViewModel.currentEmail
            Text(
                text = email?.let { "Signed in as $it" } ?: "Not signed in",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
                onClick = {
                    profileViewModel.onSignOut()
                    onSignOut()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Sign out", color = MaterialTheme.colorScheme.error)
            }

            SectionHeader(title = "About")
            Text(
                text = "Matome 1.0 — courses, tasks and deadlines in one place.",
                style = MaterialTheme.typography.bodyMedium,
            )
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

@PreviewLightDark
@Composable
private fun SettingsScreenPreview() {
    MatomeTheme {
        SettingsScreen(onBackClick = {}, onBottomNavClick = {})
    }
}

@PreviewLightDark
@Composable
private fun SettingSwitchRowPreview() {
    MatomeTheme {
        Surface {
            SettingSwitchRow(
                title = "Deadline reminders",
                subtitle = "Get notified before a task is due",
                checked = true,
                onCheckedChange = {},
                modifier = Modifier.padding(Spacing.m),
            )
        }
    }
}
