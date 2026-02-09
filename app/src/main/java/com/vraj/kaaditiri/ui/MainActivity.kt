package com.vraj.kaaditiri.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.vraj.kaaditiri.data.models.RoomDto
import com.vraj.kaaditiri.ui.auth.AuthScreen
import com.vraj.kaaditiri.ui.game.GameScreen
import com.vraj.kaaditiri.ui.home.HomeScreen
import com.vraj.kaaditiri.ui.profile.ProfileScreen
import com.vraj.kaaditiri.ui.theme.KadiTiriTheme
import com.vraj.kaaditiri.ui.waiting.WaitingScreen
import com.vraj.kaaditiri.util.AuthScreenRoute
import com.vraj.kaaditiri.util.GameScreenRoute
import com.vraj.kaaditiri.util.HomeScreenRoute
import com.vraj.kaaditiri.util.ProfileScreenRoute
import com.vraj.kaaditiri.util.ResultsScreenRoute
import com.vraj.kaaditiri.util.SplashScreenRoute
import com.vraj.kaaditiri.util.WaitingScreenRoute
import com.vraj.kaaditiri.viewmodel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KadiTiriTheme {
                val navHostController = rememberNavController()
                val viewModel: MainViewModel = hiltViewModel()

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    MainScreens(
                        navHostController = navHostController,
                        viewModel = viewModel,
                        modifier = Modifier
                    )
                }
            }
        }
    }

    @Composable
    private fun MainScreens(
        navHostController: NavHostController,
        viewModel: MainViewModel,
        modifier: Modifier = Modifier
    ) {
        val uiState by viewModel.uiState.collectAsState()
        val roomCode by viewModel.roomCode.collectAsState()
        val startDestination by viewModel.startDestination.collectAsState()

        LaunchedEffect(uiState.state, roomCode) {
            if (roomCode.isBlank())
                return@LaunchedEffect

            when (uiState.state) {
                RoomDto.State.WAITING.name ->
                    if (navHostController.currentDestination?.route != WaitingScreenRoute::class.qualifiedName)
                        navHostController.navigate(WaitingScreenRoute) { popUpTo(HomeScreenRoute) }

                RoomDto.State.BIDDING.name,
                RoomDto.State.TRUMP_SELECTION.name,
                RoomDto.State.PLAYING.name ->
                    if (navHostController.currentDestination?.route != GameScreenRoute::class.qualifiedName)
                        navHostController.navigate(GameScreenRoute) { popUpTo(HomeScreenRoute) }

                RoomDto.State.RESULT.name ->
                    if (navHostController.currentDestination?.route != ResultsScreenRoute::class.qualifiedName)
                        navHostController.navigate(ResultsScreenRoute)
            }
        }

        NavHost(
            navController = navHostController,
            startDestination = startDestination,
            modifier = modifier
        ) {
            composable<SplashScreenRoute> { }

            composable<AuthScreenRoute> {
                AuthScreen {
                    navHostController.navigate(HomeScreenRoute) {
                        popUpTo(AuthScreenRoute) { inclusive = true }
                    }
                }
            }

            composable<HomeScreenRoute> {
                HomeScreen(viewModel) {
                    navHostController.navigate(ProfileScreenRoute)
                }
            }

            composable<WaitingScreenRoute> {
                WaitingScreen(viewModel) {
                    navHostController.popBackStack()
                }
            }

            composable<GameScreenRoute> {
                GameScreen(viewModel)
            }

            composable<ResultsScreenRoute> {
                ResultsScreen(viewModel) {
                    navHostController.popBackStack(route = HomeScreenRoute, inclusive = false)
                }
            }

            composable<ProfileScreenRoute> {
                ProfileScreen(
                    onLogout = {
                        navHostController.navigate(AuthScreenRoute) {
                            popUpTo(HomeScreenRoute) { inclusive = true }
                        }
                    },
                    onBackPressed = { navHostController.popBackStack() }
                )
            }
        }
    }
}
