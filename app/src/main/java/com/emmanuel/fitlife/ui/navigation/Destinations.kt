package com.emmanuel.fitlife.ui.navigation

sealed class Destinations(val route: String) {
    data object Home : Destinations("home")
    data object Login : Destinations("auth/login")
    data object Signup : Destinations("auth/signup")
    data object RoutineList : Destinations("routines")
    data object RoutineDetail : Destinations("routine/{id}") {
        const val ARG_ID = "id"
    }
    data object CreateRoutine : Destinations("routine/create")
    data object Checklist : Destinations("checklist")
    data object Delegation : Destinations("delegation")
    data object Map : Destinations("map")
}
