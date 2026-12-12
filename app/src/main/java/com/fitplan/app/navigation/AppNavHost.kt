package com.fitplan.app.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.fitplan.app.R
import com.fitplan.app.ui.FitPlanViewModel
import com.fitplan.app.ui.screens.*
import com.fitplan.app.ui.theme.HeaderGreen

private enum class Tab(val route: String, @StringRes val labelRes: Int, val symbol: String) {
    Home(Routes.HOME, R.string.ui_home, "⌂"),
    Plan(Routes.PLAN, R.string.ui_plan, "☷"),
    History(Routes.HISTORY, R.string.ui_history, "◷"),
    Settings(Routes.SETTINGS, R.string.ui_settings, "⚙")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHost(state: FitPlanViewModel) {
    state.error?.let { message ->
        AlertDialog(
            onDismissRequest = state::dismissError,
            text = { Text(message) },
            confirmButton = { TextButton(state::dismissError) { Text(stringResource(R.string.ui_ok)) } }
        )
    }
    if (!state.ready) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (state.busy) CircularProgressIndicator() else Button({ state.load() }) { Text(stringResource(R.string.ui_retry)) }
        }
        return
    }
    val navController = rememberNavController()
    val initialRoute = remember { if (state.current != null) Routes.HOME else Routes.GOAL }
    val entry by navController.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val tab = Tab.entries.firstOrNull { it.route == route }
    val back = navController.previousBackStackEntry != null && tab == null && route != Routes.TIMER
    val title = when (route) {
        Routes.GOAL -> R.string.ui_set_your_goal
        Routes.PLAN -> R.string.ui_today_s_plan
        Routes.TIMER -> R.string.ui_activity_timer
        Routes.PROGRESS -> R.string.ui_view_progress_title
        Routes.HISTORY -> R.string.ui_history
        Routes.WEEKLY -> R.string.ui_weekly_statistics
        Routes.SETTINGS -> R.string.ui_reminder_settings
        else -> R.string.ui_dashboard
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(title), Modifier.semantics { heading() }) },
                navigationIcon = {
                    if (back) {
                        TextButton({ navController.popBackStack() }) {
                            Text(stringResource(R.string.ui_back), color = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = HeaderGreen,
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            if (tab != null) {
                NavigationBar {
                    Tab.entries.forEach { item ->
                        NavigationBarItem(
                            selected = item == tab,
                            onClick = {
                                if (item != tab) when (item) {
                                    Tab.Home -> navController.navigateToHome()
                                    Tab.Plan -> navController.navigateToPlan(state.today)
                                    Tab.History -> navController.navigateToHistory()
                                    Tab.Settings -> navController.navigateToSettings()
                                }
                            },
                            icon = {
                                Text(
                                    item.symbol,
                                    modifier = Modifier.clearAndSetSemantics {},
                                    style = MaterialTheme.typography.titleLarge
                                )
                            },
                            label = { Text(stringResource(item.labelRes)) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = initialRoute,
            modifier = Modifier.padding(padding).imePadding()
        ) {
            composable(Routes.GOAL) {
                GoalInputRoute(state) { firstPlan ->
                    if (firstPlan) {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.GOAL) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                    navController.navigateToPlan(state.today)
                }
            }
            composable(Routes.HOME) {
                HomeRoute(
                    state = state,
                    onPlan = { navController.navigateToPlan(state.today) },
                    onEditGoal = navController::navigateToGoalInput,
                    onProgress = { navController.navigateToProgress(state.today) },
                    onHistory = navController::navigateToHistory,
                    onWeekly = navController::navigateToWeeklyStats,
                    onSettings = navController::navigateToSettings
                )
            }
            composable(Routes.PLAN, arguments = listOf(navArgument("date") { type = NavType.StringType })) { destination ->
                val date = requireNotNull(destination.arguments?.getString("date"))
                PlanRoute(state, date, navController::navigateToTimer, navController::navigateToGoalInput)
            }
            composable(Routes.TIMER, arguments = listOf(navArgument("planItemId") { type = NavType.LongType })) { destination ->
                val id = requireNotNull(destination.arguments).getLong("planItemId")
                TimerRoute(state, id) { navController.popBackStack() }
            }
            composable(Routes.PROGRESS, arguments = listOf(navArgument("date") { type = NavType.StringType })) { destination ->
                val date = requireNotNull(destination.arguments?.getString("date"))
                ProgressDetailsRoute(state, date) {
                    navController.navigateToPlan(state.today)
                }
            }
            composable(Routes.HISTORY) {
                HistoryRoute(state, navController::navigateToProgress, navController::navigateToWeeklyStats) {
                    navController.navigateToPlan(state.today)
                }
            }
            composable(Routes.WEEKLY) {
                WeeklyStatsRoute(state) {
                    navController.navigateToPlan(state.today)
                }
            }
            composable(Routes.SETTINGS) {
                ReminderSettingsRoute(state)
            }
        }
    }
}
