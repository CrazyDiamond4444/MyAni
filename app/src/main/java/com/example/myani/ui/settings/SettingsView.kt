package com.example.myani.ui.settings

import com.example.myani.data.user.datastore.BannerTextColor
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
import com.example.myani.ui.theme.appSwitchColors
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.myani.BuildConfig
import com.example.myani.ui.adult.LocalAdultContent
import com.example.myani.ui.adult.rememberAgeCheck
import com.example.myani.ui.items.usable
import com.example.myani.ui.moderation.BlockedPeopleSetting
import com.example.myani.ui.profile.TopBar

@Composable
fun SettingsView(
    navController: NavController,
    settingsViewModel: SettingsViewModel,
    viewerId: Int? = null,
    viewerName: String? = null,
    onLogOut: (() -> Unit)? = null
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopBar(onBackPress = { navController.popBackStack() }, title = "Settings")
        }
    ) { paddingValues ->
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = paddingValues,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            item { ThemeChange(settingsViewModel) }
            item { NotificationSettings(settingsViewModel) }
            item { BatteryOptimizationSetting() }
            item { BannerTextColorSetting(settingsViewModel) }
            item { AiringSoonSettings(settingsViewModel) }
            item { BlockedPeopleSetting() }
            if (BuildConfig.DEBUG) {
                item { NotificationTestTools(viewerId, viewerName) }
            }
            if (onLogOut != null) item { LogOutSetting(viewerName, onLogOut) }
        }
    }
}

@Composable
private fun LogOutSetting(name: String?, onLogOut: () -> Unit) {
    var confirming by rememberSaveable { mutableStateOf(false) }

    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        name.usable()?.let {
            Text(
                text = "Logged in as $it",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        OutlinedButton(
            onClick = { confirming = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Log out") }
    }

    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text("Log out?") },
            text = {
                Text(
                    "Your lists stay on AniList. To log in with a different account afterwards, " +
                        "log out of anilist.co in your browser too."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirming = false
                    onLogOut()
                }) { Text("Log out", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirming = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AiringSoonSettings(viewModel: SettingsViewModel) {
    val onlyMyList by viewModel.airingOnlyMyList.collectAsState()
    val showAdult by viewModel.airingShowAdult.collectAsState()
    val adult = LocalAdultContent.current
    val checkAge = rememberAgeCheck()

    Column {
        SettingSwitchRow(
            title = "Airing Soon: only from my list",
            checked = onlyMyList,
            onCheckedChange = { viewModel.setAiringOnlyMyList(it) }
        )
        if (adult.offered) {
            SettingSwitchRow(
                title = "Airing Soon: show 18+ titles",
                checked = showAdult && adult.allowed,
                onCheckedChange = { if (it) checkAge { viewModel.setAiringShowAdult(true) } else viewModel.setAiringShowAdult(false) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BannerTextColorSetting(viewModel: SettingsViewModel) {
    val selected by viewModel.bannerTextColor.collectAsState()
    val options = listOf(
        BannerTextColor.AUTO to "Auto",
        BannerTextColor.WHITE to "White",
        BannerTextColor.BLACK to "Black",
    )

    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = "Home banner text",
            style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Color of your name and stats on the home banner. Auto follows the theme.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, (value, label) ->
                SegmentedButton(
                    selected = selected == value,
                    onClick = { viewModel.setBannerTextColor(value) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                ) { Text(label) }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = appSwitchColors()
        )
    }
}

@Composable
fun NotificationSettings(viewModel: SettingsViewModel) {

    val context = LocalContext.current
    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true // Pre Android 13 doesn't need runtime permission
            }
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotificationPermission = isGranted

        Toast.makeText(context, "Changes will be applied after app restart", Toast.LENGTH_SHORT).show()
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Notifications",
            style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )

        Switch(
            checked = hasNotificationPermission,
            onCheckedChange = { isGranted ->
                if (isGranted) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission)
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
            colors = appSwitchColors()
        )
    }
}


@Composable
fun ThemeChange(viewModel: SettingsViewModel) {
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Dark Theme",
            style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )

        Switch(
            checked = isDarkTheme,
            onCheckedChange = { newThemeIsDark ->
                viewModel.changeTheme(newThemeIsDark)
            },
            colors = appSwitchColors()
        )
    }
}