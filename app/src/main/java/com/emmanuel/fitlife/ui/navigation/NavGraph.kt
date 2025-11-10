package com.emmanuel.fitlife.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.emmanuel.fitlife.ui.screens.Auth.LoginScreen
import com.emmanuel.fitlife.ui.screens.Auth.SignupScreen
import com.emmanuel.fitlife.ui.screens.Checklist.ChecklistScreen
import com.emmanuel.fitlife.ui.screens.Delegation.DelegationScreen
import com.emmanuel.fitlife.ui.screens.HomeScreen
import com.emmanuel.fitlife.ui.screens.Map.MapScreen
import com.emmanuel.fitlife.ui.screens.Routines.CreateRoutineScreen
import com.emmanuel.fitlife.ui.screens.Routines.RoutineDetailScreen
import com.emmanuel.fitlife.ui.screens.Routines.RoutineListScreen

@Composable
fun FitLifeNavGraph(sharedImportText: String? = null) {
    val nav = rememberNavController()

    val startDestination =
        if (sharedImportText.isNullOrBlank()) Destinations.Home.route
        else Destinations.CreateRoutine.route + "?imported=1"

    NavHost(navController = nav, startDestination = startDestination) {

        composable(Destinations.Home.route) {
            HomeScreen(nav)
        }

        composable(Destinations.Login.route) {
            LoginScreen(nav)
        }

        composable(Destinations.Signup.route) {
            SignupScreen(nav)
        }

        composable(Destinations.RoutineList.route) {
            RoutineListScreen(nav)
        }

        composable(
            route = Destinations.RoutineDetail.route,
            arguments = listOf(
                navArgument(Destinations.RoutineDetail.ARG_ID) { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong(Destinations.RoutineDetail.ARG_ID) ?: 0L
            RoutineDetailScreen(nav, id)
        }

        composable(
            route = Destinations.CreateRoutine.route + "?imported={imported}",
            arguments = listOf(
                navArgument("imported") {
                    type = NavType.IntType
                    defaultValue = 0
                }
            )
        ) { backStackEntry ->
            val importedFlag = backStackEntry.arguments?.getInt("imported") == 1
            val prefill = if (importedFlag) sharedImportText.orEmpty() else ""
            CreateRoutineScreen(nav = nav, prefillNotes = prefill)
        }

        composable(Destinations.Checklist.route) {
            ChecklistScreen(nav)
        }

        composable(Destinations.Delegation.route) {
            DelegationScreen(nav)
        }

        composable(Destinations.Map.route) {
            MapScreen(nav)
        }
    }
}
