package com.maksymhorobets.agendanure.ui.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.maksymhorobets.agendanure.ui.agenda.AgendaScreen
import com.maksymhorobets.agendanure.ui.savedgroups.AddGroupScreen
import com.maksymhorobets.agendanure.ui.savedgroups.SavedGroupListScreen
import com.maksymhorobets.agendanure.ui.savedgroups.GroupSubjectsScreen
import com.maksymhorobets.agendanure.ui.settings.SettingsScreen
import com.maksymhorobets.agendanure.ui.settings.AboutAppScreen
import org.koin.androidx.compose.koinViewModel

enum class MainTab(val route: String, val title: String, val icon: ImageVector) {
    Agenda("agenda", "Agenda", Icons.Default.Home),
    Groups("groups", "Groups", Icons.Default.List),
    Settings("settings", "Settings", Icons.Default.Settings)
}

@Composable
fun MainTabScreen(
    viewModel: MainViewModel = koinViewModel(),
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val launchTimes by viewModel.launchTimes.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.onLaunch()
    }

    LaunchedEffect(launchTimes) {
        if (launchTimes >= 3) {
            // Trigger in-app review
            viewModel.triggerReviewAndReset()
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                MainTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(imageVector = tab.icon, contentDescription = tab.title)
                        },
                        label = {
                            Text(text = tab.title)
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = MainTab.Agenda.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(MainTab.Agenda.route) {
                AgendaScreen()
            }
            composable(MainTab.Groups.route) {
                SavedGroupListScreen(navController = navController)
            }
            composable(MainTab.Settings.route) {
                SettingsScreen(navController = navController)
            }
            composable("add_group") {
                AddGroupScreen(navController = navController)
            }
            composable("about_app") {
                AboutAppScreen(navController = navController)
            }
            composable("group_subjects/{groupId}/{groupName}") { backStackEntry ->
                val groupId = backStackEntry.arguments?.getString("groupId")?.toIntOrNull() ?: 0
                val groupName = backStackEntry.arguments?.getString("groupName") ?: ""
                GroupSubjectsScreen(groupId = groupId, groupName = groupName, navController = navController)
            }
        }
    }
}
