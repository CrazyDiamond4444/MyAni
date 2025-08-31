package com.example.myani.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.myani.data.user.datastore.UserSettingsRepository
import com.example.myani.data.user.datastore.dataStore
import com.example.myani.ui.profile.TopBar
import com.example.myani.ui.theme.ThemeManager

@Composable
fun SettingsView(navController: NavController, settingsViewModel: SettingsViewModel) {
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
        }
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

        Toast.makeText(context, "Changes will be applied after app restart", Toast.LENGTH_LONG).show()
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
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF302A64),
                checkedTrackColor = Color(0xFFB4C0FF),
                checkedBorderColor = Color(0xFFB4C0FF),
                checkedIconColor = Color.Transparent,
                uncheckedThumbColor = Color(0xFF8F8B93),
                uncheckedTrackColor = Color(0xFFE0DDE4),
                uncheckedBorderColor = Color(0xFF848087),
                uncheckedIconColor = Color.Transparent,
            )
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
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF302A64),
                checkedTrackColor = Color(0xFFB4C0FF),
                checkedBorderColor = Color(0xFFB4C0FF),
                checkedIconColor = Color.Transparent,
                uncheckedThumbColor = Color(0xFF8F8B93),
                uncheckedTrackColor = Color(0xFFE0DDE4),
                uncheckedBorderColor = Color(0xFF848087),
                uncheckedIconColor = Color.Transparent,
            )
        )
    }
}