package com.example.matome.presentation.components

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.matome.R
import com.example.matome.presentation.navigation.Routes
import com.example.matome.presentation.theme.MatomeTheme

private data class BottomNavItem(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
)

private val bottomNavItems = listOf(
    BottomNavItem(Routes.HOME, R.string.nav_home, Icons.Filled.Home),
    BottomNavItem(Routes.TASKS, R.string.nav_tasks, Icons.AutoMirrored.Filled.List),
    BottomNavItem(Routes.SETTINGS, R.string.nav_settings, Icons.Filled.Settings),
)

@Composable
fun MatomeBottomBar(
    currentRoute: String,
    onItemClick: (route: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(modifier = modifier) {
        bottomNavItems.forEach { item ->
            NavigationBarItem(
                selected = item.route == currentRoute,
                onClick = { onItemClick(item.route) },
                icon = { Icon(imageVector = item.icon, contentDescription = null) },
                label = { Text(text = stringResource(item.labelRes)) },
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun MatomeBottomBarPreview() {
    MatomeTheme {
        MatomeBottomBar(currentRoute = Routes.HOME, onItemClick = {})
    }
}
