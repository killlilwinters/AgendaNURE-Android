package com.maksymhorobets.agendanure.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController, viewModel: SettingsViewModel = koinViewModel()) {
    var showClearCacheAlert by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Settings") })
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            
            ListItem(
                headlineContent = { Text("Clear cache", color = MaterialTheme.colorScheme.error) },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Clear cache",
                        tint = MaterialTheme.colorScheme.error
                    )
                },
                modifier = Modifier.clickable { showClearCacheAlert = true }
            )
            Divider()
            
            ListItem(
                headlineContent = { Text("About app", color = MaterialTheme.colorScheme.primary) },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "About App",
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                modifier = Modifier.clickable { navController.navigate("about_app") }
            )
        }

        if (showClearCacheAlert) {
            AlertDialog(
                onDismissRequest = { showClearCacheAlert = false },
                title = { Text("Clear Cache?") },
                text = { Text("This will delete all cached schedules and groups. This is useful if you are seeing outdated or incorrect data. All information will be re-downloaded automatically.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.clearCache()
                            showClearCacheAlert = false
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Clear")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearCacheAlert = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
