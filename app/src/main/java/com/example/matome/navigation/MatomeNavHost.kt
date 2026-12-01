package com.example.matome.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.matome.domain.repository.AuthRepository
import com.example.matome.presentation.auth.LoginRoute
import org.koin.compose.koinInject
import com.example.matome.ui.screens.CourseDetailScreen
import com.example.matome.ui.screens.HomeScreen
import com.example.matome.ui.screens.SettingsScreen
import com.example.matome.ui.screens.TaskDetailScreen
import com.example.matome.presentation.tasks.TasksRoute

object Routes {
    const val HOME = "home"
    const val TASKS = "tasks"
    const val SETTINGS = "settings"
    const val TASK_DETAIL = "task/{taskId}"
    const val COURSE_DETAIL = "course/{courseId}"
    const val LOGIN = "login"

    fun taskDetail(taskId: Int) = "task/$taskId"
    fun courseDetail(courseId: Int) = "course/$courseId"
}

@Composable
fun MatomeNavHost(
    navController: NavHostController = rememberNavController(),
) {
    val authRepository: AuthRepository = koinInject()
    val startDestination = remember {
        if (authRepository.currentUserId != null) Routes.HOME else Routes.LOGIN
    }

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginRoute(
                onSignedIn = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onTaskClick = { taskId -> navController.navigate(Routes.taskDetail(taskId)) },
                onCourseClick = { courseId -> navController.navigate(Routes.courseDetail(courseId)) },
                onSeeAllClick = { navController.navigateToSection(Routes.TASKS) },
                onBottomNavClick = { route -> navController.navigateToSection(route) },
            )
        }

        composable(Routes.TASKS) {
            TasksRoute(
                onTaskClick = { taskId -> navController.navigate(Routes.taskDetail(taskId)) },
                onBackClick = { navController.popBackStack() },
                onBottomNavClick = { route -> navController.navigateToSection(route) },
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBackClick = { navController.popBackStack() },
                onBottomNavClick = { route -> navController.navigateToSection(route) },
                onSignOut = {
                    navController.navigate(Routes.LOGIN) {
                        // wipe the whole back stack so Back can't return to Settings/Home
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(
            route = Routes.TASK_DETAIL,
            arguments = listOf(navArgument("taskId") { type = NavType.IntType }),
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getInt("taskId") ?: -1
            TaskDetailScreen(
                taskId = taskId,
                onBackClick = { navController.popBackStack() },
                onCourseClick = { courseId -> navController.navigate(Routes.courseDetail(courseId)) },
            )
        }

        composable(
            route = Routes.COURSE_DETAIL,
            arguments = listOf(navArgument("courseId") { type = NavType.IntType }),
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getInt("courseId") ?: -1
            CourseDetailScreen(
                courseId = courseId,
                onBackClick = { navController.popBackStack() },
                onTaskClick = { taskId -> navController.navigate(Routes.taskDetail(taskId)) },
            )
        }
    }
}

private fun NavHostController.navigateToSection(route: String) {
    navigate(route) {
        popUpTo(Routes.HOME)
        launchSingleTop = true
    }
}
