package com.apps.tenisstation.hdstcb.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.apps.tenisstation.hdstcb.screens.*
import com.apps.tenisstation.hdstcb.viewmodel.TennisViewModel

sealed class Screen(val route: String) {
    object Main : Screen("main")
    object MatchSetup : Screen("match_setup")
    object Simulation : Screen("simulation")
    object InterimStats : Screen("interim_stats")
    object MatchResult : Screen("match_result")
    object SeasonTable : Screen("season_table")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: TennisViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Main.route
    ) {
        composable(Screen.Main.route) {
            MainScreen(
                onSimulateMatch = { navController.navigate(Screen.MatchSetup.route) },
                onSeasonTable = { navController.navigate(Screen.SeasonTable.route) },
                onClearData = { viewModel.clearAllData() }
            )
        }
        
        composable(Screen.MatchSetup.route) {
            MatchSetupScreen(
                onStartSimulation = { player1, player2, tournamentType ->
                    viewModel.startMatch(player1, player2, tournamentType)
                    navController.navigate(Screen.Simulation.route)
                },
                onBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.Simulation.route) {
            SimulationScreen(
                viewModel = viewModel,
                onSetFinished = { navController.navigate(Screen.InterimStats.route) },
                onMatchFinished = { navController.navigate(Screen.MatchResult.route) }
            )
        }
        
        composable(Screen.InterimStats.route) {
            InterimStatsScreen(
                viewModel = viewModel,
                onContinue = { navController.popBackStack() }
            )
        }
        
        composable(Screen.MatchResult.route) {
            MatchResultScreen(
                viewModel = viewModel,
                onMainMenu = {
                    viewModel.resetMatch()
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.SeasonTable.route) {
            SeasonTableScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

