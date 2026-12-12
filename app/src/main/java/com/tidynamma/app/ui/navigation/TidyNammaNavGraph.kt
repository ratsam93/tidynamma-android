package com.tidynamma.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.tidynamma.app.ui.screens.*
import com.tidynamma.app.viewmodel.TicketViewModel

@Composable
fun TidyNammaNavGraph(navController: NavHostController) {

    val ticketViewModel: TicketViewModel = hiltViewModel()

    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                onReportDebris = { navController.navigate(Routes.CAMERA) },
                onMyTickets    = { navController.navigate(Routes.MY_TICKETS) }
            )
        }

        composable(Routes.CAMERA) {
            CameraScreen(
                onPhotoTaken = { navController.navigate(Routes.CREATE_TICKET) },
                onBack       = { navController.popBackStack() },
                viewModel    = ticketViewModel
            )
        }

        composable(Routes.CREATE_TICKET) {
            CreateTicketScreen(
                onReviewTicket = { navController.navigate(Routes.REVIEW_TICKET) },
                onBack         = { navController.popBackStack() },
                viewModel      = ticketViewModel
            )
        }

        composable(Routes.REVIEW_TICKET) {
            ReviewTicketScreen(
                onSubmit  = {
                    navController.navigate(Routes.TICKET_SUBMITTED) {
                        popUpTo(Routes.HOME) { inclusive = false }
                    }
                },
                onEdit    = { navController.popBackStack() },
                viewModel = ticketViewModel
            )
        }

        composable(Routes.TICKET_SUBMITTED) {
            TicketSubmittedScreen(
                onViewMyTickets = {
                    navController.navigate(Routes.MY_TICKETS) {
                        popUpTo(Routes.HOME) { inclusive = false }
                    }
                },
                onGoHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
                viewModel = ticketViewModel
            )
        }

        composable(Routes.MY_TICKETS) {
            MyTicketsScreen(
                onBack = { navController.popBackStack() },
                onTicketClick = { ticketId ->
                    navController.navigate(Routes.ticketDetail(ticketId))
                }
            )
        }

        // Ticket detail — opened from My Tickets
        composable(
            route = Routes.TICKET_DETAIL,
            arguments = listOf(navArgument("ticketId") { type = NavType.LongType })
        ) { backStackEntry ->
            val ticketId = backStackEntry.arguments?.getLong("ticketId") ?: return@composable
            TicketDetailScreen(
                ticketId = ticketId,
                onBack   = { navController.popBackStack() }
            )
        }
    }
}
