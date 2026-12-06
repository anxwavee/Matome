package com.example.matome.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.matome.presentation.auth.LoginRoute
import com.example.matome.presentation.course.CourseDetailRoute
import com.example.matome.presentation.courseedit.CourseEditRoute
import com.example.matome.presentation.home.HomeRoute
import com.example.matome.presentation.settings.SettingsRoute
import com.example.matome.presentation.taskdetail.TaskDetailRoute
import com.example.matome.presentation.taskedit.TaskEditRoute
import com.example.matome.presentation.tasks.TasksRoute

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val TASKS = "tasks"
    const val SETTINGS = "settings"
    const val TASK_DETAIL = "task/{taskId}"
    const val TASK_EDIT = "task_edit?taskId={taskId}"
    const val COURSE_DETAIL = "course/{courseId}"
    const val COURSE_EDIT = "course_edit?courseId={courseId}"

    fun taskDetail(taskId: String) = "task/$taskId"
    fun newTask() = "task_edit"
    fun editTask(taskId: String) = "task_edit?taskId=$taskId"
    fun courseDetail(courseId: String) = "course/$courseId"
    fun newCourse() = "course_edit"
    fun editCourse(courseId: String) = "course_edit?courseId=$courseId"
}

@Composable
fun MatomeNavHost(
    startDestination: String,
    onScreenChanged: (route: String) -> Unit,
    navController: NavHostController = rememberNavController(),
) {
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route
    LaunchedEffect(currentRoute) {
        if (currentRoute != null) onScreenChanged(currentRoute)
    }

    val openTask: (String) -> Unit = { taskId -> navController.navigate(Routes.taskDetail(taskId)) }
    val openCourse: (String) -> Unit = { courseId -> navController.navigate(Routes.courseDetail(courseId)) }
    val addTask: () -> Unit = { navController.navigate(Routes.newTask()) }
    val addCourse: () -> Unit = { navController.navigate(Routes.newCourse()) }
    val goBack: () -> Unit = { navController.popBackStack() }
    val openSection: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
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
            HomeRoute(
                onTaskClick = openTask,
                onCourseClick = openCourse,
                onSeeAllClick = { openSection(Routes.TASKS) },
                onAddTask = addTask,
                onAddCourse = addCourse,
                onBottomNavClick = openSection,
            )
        }

        composable(Routes.TASKS) {
            TasksRoute(
                onTaskClick = openTask,
                onAddTask = addTask,
                onBottomNavClick = openSection,
            )
        }

        composable(Routes.SETTINGS) {
            SettingsRoute(
                onBottomNavClick = openSection,
                onSignedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(
            route = Routes.TASK_DETAIL,
            arguments = listOf(navArgument("taskId") { type = NavType.StringType }),
        ) { entry ->
            val taskId = entry.arguments?.getString("taskId").orEmpty()
            TaskDetailRoute(
                taskId = taskId,
                onBackClick = goBack,
                onEditClick = { navController.navigate(Routes.editTask(taskId)) },
                onCourseClick = openCourse,
            )
        }

        composable(
            route = Routes.TASK_EDIT,
            arguments = listOf(
                navArgument("taskId") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            ),
        ) { entry ->
            TaskEditRoute(
                taskId = entry.arguments?.getString("taskId").orEmpty(),
                onBackClick = goBack,
            )
        }

        composable(
            route = Routes.COURSE_DETAIL,
            arguments = listOf(navArgument("courseId") { type = NavType.StringType }),
        ) { entry ->
            val courseId = entry.arguments?.getString("courseId").orEmpty()
            CourseDetailRoute(
                courseId = courseId,
                onBackClick = goBack,
                onEditClick = { navController.navigate(Routes.editCourse(courseId)) },
                onTaskClick = openTask,
            )
        }

        composable(
            route = Routes.COURSE_EDIT,
            arguments = listOf(
                navArgument("courseId") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            ),
        ) { entry ->
            CourseEditRoute(
                courseId = entry.arguments?.getString("courseId").orEmpty(),
                onBackClick = goBack,
            )
        }
    }
}
