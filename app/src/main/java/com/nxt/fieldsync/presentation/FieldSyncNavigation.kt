package com.nxt.fieldsync.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

private const val TODAY_VISITS_ROUTE = "today-visits"
private const val ADD_VISIT_ROUTE = "add-visit"

@Composable
fun FieldSyncNavigation(viewModel: VisitsViewModel) {
    val navController = rememberNavController()
    val visits by viewModel.visits.collectAsState()
    val addVisitState by viewModel.addVisitState.collectAsState()

    NavHost(navController = navController, startDestination = TODAY_VISITS_ROUTE) {
        composable(TODAY_VISITS_ROUTE) {
            TodayVisitsScreen(
                visits = visits,
                syncWarning = addVisitState.syncWarning,
                onDismissSyncWarning = viewModel::clearSaveState,
                onAddVisit = {
                    viewModel.clearSaveState()
                    navController.navigate(ADD_VISIT_ROUTE) {
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(ADD_VISIT_ROUTE) {
            BackHandler {
                viewModel.cancelSaveAndClearState()
                if (navController.currentDestination?.route == ADD_VISIT_ROUTE) {
                    navController.popBackStack(TODAY_VISITS_ROUTE, false)
                }
            }
            AddVisitScreen(
                state = addVisitState,
                onBack = {
                    viewModel.cancelSaveAndClearState()
                    if (navController.currentDestination?.route == ADD_VISIT_ROUTE) {
                        navController.popBackStack(TODAY_VISITS_ROUTE, false)
                    }
                },
                onSave = viewModel::saveVisit
            )

            LaunchedEffect(addVisitState.saved) {
                if (addVisitState.saved) {
                    if (navController.currentDestination?.route == ADD_VISIT_ROUTE) {
                        navController.popBackStack(TODAY_VISITS_ROUTE, false)
                    }
                    if (addVisitState.syncWarning == null) {
                        viewModel.clearSaveState()
                    }
                }
            }
        }
    }
}
