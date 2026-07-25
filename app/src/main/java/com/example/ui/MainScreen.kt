package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.MovieEntity
import com.example.ui.diagnostics.DiagnosticViewModel
import com.example.ui.player.PlayerViewModel
import com.example.ui.screens.AddMovieScreen
import com.example.ui.screens.DiagnosticScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.SettingsScreen

enum class Screen(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    ADD_MOVIE("Add Movie", Icons.Filled.AddCircle, Icons.Outlined.AddCircle),
    DIAGNOSTICS("Problem Solver", Icons.Filled.Build, Icons.Outlined.Build),
    SETTINGS("Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

@Composable
fun MainScreen(
    mainViewModel: MainViewModel = viewModel(),
    playerViewModel: PlayerViewModel = viewModel(),
    diagnosticViewModel: DiagnosticViewModel = viewModel()
) {
    var currentScreen by remember { mutableStateOf(Screen.HOME) }
    var selectedMovieForPlayback by remember { mutableStateOf<MovieEntity?>(null) }

    // Full screen video player mode when a movie is active
    if (selectedMovieForPlayback != null) {
        PlayerScreen(
            movie = selectedMovieForPlayback!!,
            mainViewModel = mainViewModel,
            playerViewModel = playerViewModel,
            onBackClick = { selectedMovieForPlayback = null }
        )
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xFF141022),
                    contentColor = Color.White,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    Screen.entries.forEach { screen ->
                        val isSelected = currentScreen == screen
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { currentScreen = screen },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                                    contentDescription = screen.title
                                )
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = Color(0xFFE50914),
                                indicatorColor = Color(0xFFE50914),
                                unselectedIconColor = Color(0xFF8E89AF),
                                unselectedTextColor = Color(0xFF8E89AF)
                            ),
                            modifier = Modifier.testTag("nav_${screen.name.lowercase()}")
                        )
                    }
                }
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = Color(0xFF0D0B14)
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedContent(targetState = currentScreen, label = "ScreenTransition") { targetScreen ->
                    when (targetScreen) {
                        Screen.HOME -> HomeScreen(
                            viewModel = mainViewModel,
                            onMovieSelected = { movie -> selectedMovieForPlayback = movie },
                            onNavigateToAddMovie = { currentScreen = Screen.ADD_MOVIE }
                        )

                        Screen.ADD_MOVIE -> AddMovieScreen(
                            viewModel = mainViewModel,
                            onMovieAdded = { currentScreen = Screen.HOME }
                        )

                        Screen.DIAGNOSTICS -> DiagnosticScreen(
                            diagnosticViewModel = diagnosticViewModel
                        )

                        Screen.SETTINGS -> SettingsScreen(
                            mainViewModel = mainViewModel
                        )
                    }
                }
            }
        }
    }
}
