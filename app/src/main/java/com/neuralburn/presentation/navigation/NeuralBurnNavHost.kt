package com.neuralburn.presentation.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.neuralburn.core.ui.theme.NbTheme
import com.neuralburn.presentation.home.HomeScreen
import com.neuralburn.presentation.profile.ProfileScreen
import com.neuralburn.presentation.progress.ProgressScreen
import com.neuralburn.presentation.quiz.QuizScreen
import com.neuralburn.presentation.result.ResultScreen
import com.neuralburn.presentation.study.StudyScreen

@Composable
fun NeuralBurnNavHost(
    navController: NavHostController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in BOTTOM_BAR_ROUTES

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NbBottomBar(currentRoute = currentRoute, onSelect = { navController.navigateToTab(it) })
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.HOME) {
                HomeScreen(onNavigateToStudy = { datasetId ->
                    navController.navigate(Routes.study(datasetId))
                })
            }

            composable(
                route = Routes.STUDY,
                arguments = listOf(navArgument(Routes.Args.DATASET_ID) { type = NavType.StringType }),
                enterTransition = { slideUpIn() },
                exitTransition = { fadeOut(tween(250)) },
            ) {
                StudyScreen(onStartQuiz = { datasetId, difficulty ->
                    navController.navigate(Routes.quiz(datasetId, difficulty)) {
                        popUpTo(Routes.STUDY) { inclusive = true }
                    }
                })
            }

            composable(
                route = Routes.QUIZ,
                arguments = listOf(
                    navArgument(Routes.Args.DATASET_ID) { type = NavType.StringType },
                    navArgument(Routes.Args.DIFFICULTY) { type = NavType.StringType },
                ),
                enterTransition = { slideUpIn() },
                exitTransition = { fadeOut(tween(250)) },
            ) {
                QuizScreen(onShowResult = { sessionId ->
                    navController.navigate(Routes.result(sessionId)) {
                        popUpTo(Routes.QUIZ) { inclusive = true }
                    }
                })
            }

            composable(
                route = Routes.RESULT,
                arguments = listOf(navArgument(Routes.Args.SESSION_ID) { type = NavType.StringType }),
                enterTransition = { fadeIn(tween(350)) },
                exitTransition = { fadeOut(tween(250)) },
            ) {
                ResultScreen(
                    onStartStudy = { datasetId ->
                        navController.navigate(Routes.study(datasetId)) {
                            popUpTo(Routes.RESULT) { inclusive = true }
                        }
                    },
                    onGoHome = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    },
                )
            }

            composable(Routes.PROGRESS) { ProgressScreen() }
            composable(Routes.PROFILE) { ProfileScreen() }
        }
    }
}

@Composable
private fun NbBottomBar(
    currentRoute: String?,
    onSelect: (BottomTab) -> Unit,
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        BottomTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = currentRoute == tab.route,
                onClick = { onSelect(tab) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = NbTheme.colors.accent,
                    selectedTextColor = NbTheme.colors.accent,
                    indicatorColor = NbTheme.colors.accent.copy(alpha = 0.14f),
                    unselectedIconColor = NbTheme.colors.textMuted,
                    unselectedTextColor = NbTheme.colors.textMuted,
                ),
            )
        }
    }
}

private fun NavHostController.navigateToTab(tab: BottomTab) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private fun AnimatedContentTransitionScope<*>.slideUpIn(): EnterTransition =
    slideInVertically(animationSpec = tween(320)) { full -> full / 2 } + fadeIn(tween(320))

@Suppress("unused")
private fun AnimatedContentTransitionScope<*>.slideDownOut(): ExitTransition =
    slideOutVertically(animationSpec = tween(280)) { full -> full / 2 } + fadeOut(tween(280))
