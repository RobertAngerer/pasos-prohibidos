package com.example.pasosprohibidos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.pasosprohibidos.data.AppDatabase
import com.example.pasosprohibidos.ui.screens.CalendarScreen
import com.example.pasosprohibidos.ui.screens.FiguresScreen
import com.example.pasosprohibidos.ui.screens.SensualScreen
import com.example.pasosprohibidos.ui.theme.PasosProhibidosTheme
import kotlinx.coroutines.launch

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    data object Figures : Screen("figures", "Figures", Icons.AutoMirrored.Filled.ViewList)
    data object Sensual : Screen("sensual", "Sensual", Icons.Default.LibraryMusic)
    data object Calendar : Screen("calendar", "Calendar", Icons.Default.CalendarMonth)
}

private val screens = listOf(Screen.Figures, Screen.Sensual, Screen.Calendar)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = AppDatabase.getDatabase(this)
        val figureDao = db.figureDao()

        enableEdgeToEdge()
        setContent {
            PasosProhibidosTheme {
                MainApp(figureDao)
            }
        }
    }
}

@Composable
private fun MainApp(figureDao: com.example.pasosprohibidos.data.FigureDao) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                screens.forEach { screen ->
                    NavigationBarItem(
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Figures.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Figures.route) {
                FiguresScreen(
                    figuresFlow = figureDao.getAllFigures(),
                    onAddFigure = { figure ->
                        scope.launch { figureDao.insert(figure) }
                    },
                    onUpdateFigure = { figure ->
                        scope.launch { figureDao.update(figure) }
                    },
                    onDeleteFigure = { figure ->
                        scope.launch { figureDao.delete(figure) }
                    }
                )
            }
            composable(Screen.Sensual.route) {
                SensualScreen()
            }
            composable(Screen.Calendar.route) {
                CalendarScreen()
            }
        }
    }
}
