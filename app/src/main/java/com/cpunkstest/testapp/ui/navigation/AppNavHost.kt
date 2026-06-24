package com.cpunkstest.testapp.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cpunkstest.testapp.ui.main.PizzaMainScreen
import com.cpunkstest.testapp.ui.main.PizzaViewModel
import com.cpunkstest.testapp.ui.splash.SplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

object Routes {
    const val SPLASH = "splash"
    const val MAIN = "main"
}

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    viewModel: PizzaViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        modifier = modifier,
    ) {
        composable(
            route = Routes.SPLASH,
            exitTransition = { fadeOut(animationSpec = tween(400)) },
        ) {
            SplashScreen(
                isDataReady = uiState.isReadyForMain,
                error = uiState.error.takeIf { !uiState.isLoading },
                onRetry = viewModel::retry,
                onFinished = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
            )
        }
        composable(
            route = Routes.MAIN,
            enterTransition = { fadeIn(animationSpec = tween(400)) },
        ) {
            PizzaMainScreen(viewModel = viewModel)
        }
    }
}
