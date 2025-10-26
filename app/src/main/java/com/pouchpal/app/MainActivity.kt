package com.pouchpal.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pouchpal.app.di.ServiceLocator
import com.pouchpal.app.ui.history.HistoryScreen
import com.pouchpal.app.ui.history.HistoryViewModel
import com.pouchpal.app.ui.home.HomeScreen
import com.pouchpal.app.ui.home.HomeViewModel
import com.pouchpal.app.ui.settings.SettingsScreen
import com.pouchpal.app.ui.settings.SettingsViewModel
import com.pouchpal.app.ui.theme.PouchPalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PouchPalApp() }
    }
}

private enum class BottomDestination(val route: String, val label: String) {
    Home("home", "Home"),
    History("history", "History"),
    Settings("settings", "Settings")
}

@Composable
private fun PouchPalApp() {
    PouchPalTheme {
        val navController = rememberNavController()
        val destinations = BottomDestination.values().toList()

        Scaffold(
            bottomBar = {
                NavigationBar {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination
                    destinations.forEach { destination ->
                        NavigationBarItem(
                            selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true,
                            onClick = {
                                navController.navigate(destination.route) {
                                    launchSingleTop = true
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = destination.icon(),
                                    contentDescription = destination.label
                                )
                            },
                            label = { Text(text = destination.label) },
                            colors = NavigationBarItemDefaults.colors()
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = BottomDestination.Home.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(BottomDestination.Home.route) {
                    val context = LocalContext.current
                    val viewModel: HomeViewModel = viewModel(
                        factory = ServiceLocator.provideHomeViewModelFactory(context)
                    )
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    HomeScreen(
                        uiState = uiState,
                        onIncrement = viewModel::increment,
                        onDecrement = viewModel::decrement,
                        onOpenSettings = {
                            navController.navigate(BottomDestination.Settings.route) {
                                launchSingleTop = true
                            }
                        }
                    )
                }
                composable(BottomDestination.History.route) {
                    val context = LocalContext.current
                    val viewModel: HistoryViewModel = viewModel(
                        factory = ServiceLocator.provideHistoryViewModelFactory(context)
                    )
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    HistoryScreen(uiState = uiState)
                }
                composable(BottomDestination.Settings.route) {
                    val context = LocalContext.current
                    val viewModel: SettingsViewModel = viewModel(
                        factory = ServiceLocator.provideSettingsViewModelFactory(context)
                    )
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    SettingsScreen(
                        uiState = uiState,
                        onLimitChange = viewModel::onLimitChange,
                        onSave = viewModel::saveLimit,
                        onResetToday = viewModel::resetToday
                    )
                }
            }
        }
    }
}

private fun BottomDestination.icon() = when (this) {
    BottomDestination.Home -> Icons.Default.Home
    BottomDestination.History -> Icons.Default.History
    BottomDestination.Settings -> Icons.Default.Settings
}
