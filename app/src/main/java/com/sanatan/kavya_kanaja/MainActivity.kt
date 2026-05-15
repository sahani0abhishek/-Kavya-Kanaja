package com.sanatan.kavya_kanaja

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.sanatan.kavya_kanaja.model.Poem
import com.sanatan.kavya_kanaja.ui.*
import com.sanatan.kavya_kanaja.viewmodel.PoemViewModel
import com.sanatan.kavya_kanaja.viewmodel.QuizViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val poemViewModel: PoemViewModel = viewModel()
            val isDarkMode by poemViewModel.isDarkMode
            
            KavyaKanajaTheme(darkTheme = isDarkMode) {
                KavyaKanajaApp(poemViewModel)
            }
        }
    }
}

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Streaks : Screen("streaks", "Streaks", Icons.Default.Star)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

@Composable
fun KavyaKanajaApp(poemViewModel: PoemViewModel) {
    val navController = rememberNavController()
    val quizViewModel: QuizViewModel = viewModel()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val items = listOf(
        Screen.Home,
        Screen.Streaks,
        Screen.Profile,
        Screen.Settings
    )

    val showBottomBar = currentDestination?.route in items.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    modifier = Modifier.padding(16.dp),
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    items.forEach { screen ->
                        val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = null) },
                            label = { Text(screen.label) },
                            selected = selected,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = Color.Gray,
                                indicatorColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(if (showBottomBar) innerPadding else PaddingValues(0.dp))
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = poemViewModel,
                    onPoetClick = { poetName ->
                        navController.navigate("poet/$poetName")
                    },
                    onTakeQuiz = { poem: Poem ->
                        quizViewModel.startQuiz(poem)
                        navController.navigate("quiz")
                    }
                )
            }
            composable(Screen.Streaks.route) {
                StreaksScreen(viewModel = poemViewModel)
            }
            composable(Screen.Profile.route) {
                ProfileScreen(viewModel = poemViewModel)
            }
            composable(Screen.Settings.route) {
                SettingsScreen(viewModel = poemViewModel)
            }
            composable(
                route = "poet/{poetName}",
                arguments = listOf(navArgument("poetName") { type = NavType.StringType })
            ) { backStackEntry ->
                val poetName = backStackEntry.arguments?.getString("poetName") ?: ""
                PoetScreen(
                    viewModel = poemViewModel,
                    poetName = poetName,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("quiz") {
                QuizScreen(
                    viewModel = quizViewModel,
                    onBack = { navController.popBackStack() },
                    onFinish = { score, total ->
                        navController.navigate("quiz_result/$score/$total") {
                            popUpTo("quiz") { inclusive = true }
                        }
                    }
                )
            }
            composable(
                route = "quiz_result/{score}/{total}",
                arguments = listOf(
                    navArgument("score") { type = NavType.IntType },
                    navArgument("total") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                val score = backStackEntry.arguments?.getInt("score") ?: 0
                val total = backStackEntry.arguments?.getInt("total") ?: 0
                val percentage = if (total > 0) (score.toFloat() / total) * 100 else 0f
                val isPassed = percentage >= 70

                QuizResultScreen(
                    score = score,
                    totalQuestions = total,
                    onRetry = {
                        quizViewModel.restartQuiz()
                        navController.navigate("quiz") {
                            popUpTo("quiz_result/$score/$total") { inclusive = true }
                        }
                    },
                    onNextLevel = {
                        val currentPoem = quizViewModel.currentPoem.value
                        if (currentPoem != null && isPassed) {
                            poemViewModel.unlockNextLevel(currentPoem.id)
                        }
                        navController.popBackStack(Screen.Home.route, inclusive = false)
                    },
                    onHome = {
                        navController.popBackStack(Screen.Home.route, inclusive = false)
                    }
                )
            }
        }
    }
}

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF58CC02),
    secondary = Color(0xFFD4AF37),
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = Color(0xFFE0E0E0),
    onSurface = Color(0xFFE0E0E0),
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF58CC02),
    secondary = Color(0xFFD4AF37),
    background = Color(0xFFFDF5E6),
    surface = Color(0xFFFDF5E6),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF3E2723),
    onSurface = Color(0xFF3E2723),
)

@Composable
fun KavyaKanajaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
