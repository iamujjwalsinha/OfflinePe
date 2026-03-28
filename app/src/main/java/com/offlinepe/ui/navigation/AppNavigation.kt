package com.offlinepe.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.offlinepe.ui.screens.amount.AmountScreen
import com.offlinepe.ui.screens.history.HistoryScreen
import com.offlinepe.ui.screens.home.HomeScreen
import com.offlinepe.ui.screens.language.LanguageScreen
import com.offlinepe.ui.screens.mpin.MpinScreen
import com.offlinepe.ui.screens.processing.ProcessingScreen
import com.offlinepe.ui.screens.result.FailureScreen
import com.offlinepe.ui.screens.result.SuccessScreen
import com.offlinepe.ui.screens.scan.ScanScreen
import com.offlinepe.ui.screens.simsetup.SimSetupScreen

sealed class Screen(val route: String) {
    object Language   : Screen("language")
    object SimSetup   : Screen("sim_setup")
    object Home       : Screen("home")
    object Scan       : Screen("scan")
    // Single Amount route — prefilledAmount is an optional query param
    object Amount : Screen("amount/{upiId}/{merchantName}?prefilledAmount={prefilledAmount}") {
        fun createRoute(upiId: String, merchantName: String, prefilledAmount: String? = null): String {
            val base = "amount/$upiId/$merchantName"
            return if (prefilledAmount != null) "$base?prefilledAmount=$prefilledAmount" else base
        }
    }
    object Mpin : Screen("mpin/{upiId}/{merchantName}/{amount}") {
        fun createRoute(upiId: String, merchantName: String, amount: String) =
            "mpin/$upiId/$merchantName/$amount"
    }
    object Processing : Screen("processing") // no args — payment already started in MpinViewModel
    object Success : Screen("success/{txnId}/{amount}/{merchantName}?bankName={bankName}") {
        fun createRoute(
            txnId: String,
            amount: String,
            merchantName: String,
            bankName: String
        ): String {
            val path = buildString {
                append("success/")
                append(Uri.encode(txnId))
                append("/")
                append(Uri.encode(amount))
                append("/")
                append(Uri.encode(merchantName))
            }
            return "$path?bankName=${Uri.encode(bankName)}"
        }
    }
    object Failure : Screen("failure/{reason}") {
        fun createRoute(reason: String) = "failure/$reason"
    }
    object History : Screen("history")
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Language.route) {
            LanguageScreen(
                onContinueToSimSetup = {
                    navController.navigate(Screen.SimSetup.route) {
                        popUpTo(Screen.Language.route) { inclusive = true }
                    }
                },
                onContinueToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Language.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.SimSetup.route) {
            SimSetupScreen(
                onConfirm = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.SimSetup.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onScanPay = { navController.navigate(Screen.Scan.route) },
                onHistory = { navController.navigate(Screen.History.route) },
                onEnterUpi = { navController.navigate(Screen.Scan.route) }
            )
        }

        composable(Screen.Scan.route) {
            ScanScreen(
                onBack = { navController.popBackStack() },
                onPaymentDataReady = { upiId, merchantName, amount ->
                    navController.navigate(
                        Screen.Amount.createRoute(upiId, merchantName, amount)
                    )
                }
            )
        }

        composable(
            route = Screen.Amount.route,
            arguments = listOf(
                navArgument("upiId") { type = NavType.StringType },
                navArgument("merchantName") { type = NavType.StringType },
                navArgument("prefilledAmount") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val upiId = backStackEntry.arguments?.getString("upiId") ?: ""
            val merchantName = backStackEntry.arguments?.getString("merchantName") ?: ""
            val prefilledAmount = backStackEntry.arguments?.getString("prefilledAmount")
            AmountScreen(
                upiId = upiId,
                merchantName = merchantName,
                prefilledAmount = prefilledAmount,
                onBack = { navController.popBackStack() },
                onProceed = { amount ->
                    navController.navigate(Screen.Mpin.createRoute(upiId, merchantName, amount))
                }
            )
        }

        composable(
            route = Screen.Mpin.route,
            arguments = listOf(
                navArgument("upiId") { type = NavType.StringType },
                navArgument("merchantName") { type = NavType.StringType },
                navArgument("amount") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val upiId = backStackEntry.arguments?.getString("upiId") ?: ""
            val merchantName = backStackEntry.arguments?.getString("merchantName") ?: ""
            val amount = backStackEntry.arguments?.getString("amount") ?: "0"
            MpinScreen(
                upiId = upiId,
                merchantName = merchantName,
                amount = amount,
                onBack = { navController.popBackStack() },
                onMpinEntered = {
                    // Payment already fired inside MpinViewModel — just navigate
                    navController.navigate(Screen.Processing.route) {
                        popUpTo(Screen.Home.route)
                    }
                }
            )
        }

        // Processing has no nav args — payment data is held in PaymentRepository
        composable(Screen.Processing.route) {
            ProcessingScreen(
                onSuccess = { txnId, amount, merchantName, bankName ->
                    navController.navigate(
                        Screen.Success.createRoute(txnId, amount, merchantName, bankName)
                    ) {
                        popUpTo(Screen.Home.route)
                    }
                },
                onFailure = { reason ->
                    navController.navigate(Screen.Failure.createRoute(reason)) {
                        popUpTo(Screen.Home.route)
                    }
                }
            )
        }

        composable(
            route = Screen.Success.route,
            arguments = listOf(
                navArgument("txnId") { type = NavType.StringType },
                navArgument("amount") { type = NavType.StringType },
                navArgument("merchantName") { type = NavType.StringType },
                navArgument("bankName") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val txnId = backStackEntry.arguments?.getString("txnId") ?: ""
            val amount = backStackEntry.arguments?.getString("amount") ?: "0"
            val merchantName = backStackEntry.arguments?.getString("merchantName") ?: ""
            val bankName = backStackEntry.arguments?.getString("bankName").orEmpty()
            SuccessScreen(
                txnId = txnId,
                amount = amount,
                merchantName = merchantName,
                bankName = bankName,
                onDone = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                onShare = { /* handled in screen */ }
            )
        }

        composable(
            route = Screen.Failure.route,
            arguments = listOf(
                navArgument("reason") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val reason = backStackEntry.arguments?.getString("reason") ?: "Unknown error"
            FailureScreen(
                reason = reason,
                onRetry = {
                    navController.navigate(Screen.Scan.route) {
                        popUpTo(Screen.Home.route)
                    }
                },
                onGoHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.History.route) {
            HistoryScreen(onBack = { navController.popBackStack() })
        }
    }
}
