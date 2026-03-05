package com.vraj.kaaditiri.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection.Companion.Left
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection.Companion.Right
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.vraj.kaaditiri.data.models.RoomDto
import com.vraj.kaaditiri.ui.auth.AuthScreen
import com.vraj.kaaditiri.ui.game.GameScreen
import com.vraj.kaaditiri.ui.home.HomeScreen
import com.vraj.kaaditiri.ui.onboarding.OnboardingBidWinnerScreen
import com.vraj.kaaditiri.ui.onboarding.OnboardingBiddingScreen
import com.vraj.kaaditiri.ui.onboarding.OnboardingPlayRoundScreen
import com.vraj.kaaditiri.ui.onboarding.OnboardingPointsScreen
import com.vraj.kaaditiri.ui.onboarding.OnboardingScreen
import com.vraj.kaaditiri.ui.onboarding.OnboardingWinConditionScreen
import com.vraj.kaaditiri.ui.theme.KadiTiriTheme
import com.vraj.kaaditiri.ui.waiting.WaitingScreen
import com.vraj.kaaditiri.util.AuthScreenRoute
import com.vraj.kaaditiri.util.GameScreenRoute
import com.vraj.kaaditiri.util.HomeScreenRoute
import com.vraj.kaaditiri.util.OnboardingBidWinnerScreenRoute
import com.vraj.kaaditiri.util.OnboardingBiddingScreenRoute
import com.vraj.kaaditiri.util.OnboardingPlayRoundScreenRoute
import com.vraj.kaaditiri.util.OnboardingPointsScreenRoute
import com.vraj.kaaditiri.util.OnboardingScreenRoute
import com.vraj.kaaditiri.util.OnboardingWinConditionScreenRoute
import com.vraj.kaaditiri.util.ResultsScreenRoute
import com.vraj.kaaditiri.util.SplashScreenRoute
import com.vraj.kaaditiri.util.WaitingScreenRoute
import com.vraj.kaaditiri.util.updateLocale
import com.vraj.kaaditiri.viewmodel.AuthViewModel
import com.vraj.kaaditiri.viewmodel.MainViewModel
import com.vraj.kaaditiri.viewmodel.ProfileViewModel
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
                val profileViewModel: ProfileViewModel = hiltViewModel()
                val authViewModel: AuthViewModel = hiltViewModel()
                val voiceLanguage by viewModel.voiceLanguage.collectAsState()
                val context = LocalContext.current
                val localizedContext = remember(voiceLanguage) {
                    context.updateLocale(voiceLanguage)
                }

                CompositionLocalProvider(LocalContext provides localizedContext) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.primary)
                    ) {
                        MainScreens(
                            navHostController = navHostController,
                            viewModel = viewModel,
                            profileViewModel = profileViewModel,
                            authViewModel = authViewModel,
                            modifier = Modifier
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun MainScreens(
        navHostController: NavHostController,
        viewModel: MainViewModel,
        profileViewModel: ProfileViewModel,
        authViewModel: AuthViewModel,
        modifier: Modifier = Modifier
    ) {
        val uiState by viewModel.uiState.collectAsState()
        val startDestination by viewModel.startDestination.collectAsState()
        val isShowingOnboardingFromProfile by viewModel.isShowingOnboardingFromProfile.collectAsState()

        LaunchedEffect(uiState.state) {
            when (uiState.state) {
                RoomDto.State.NOT_READY.name ->
                    navHostController.popBackStack(route = HomeScreenRoute, inclusive = false)

                RoomDto.State.WAITING.name ->
                    if (navHostController.currentDestination?.route != WaitingScreenRoute::class.qualifiedName)
                        navHostController.navigate(WaitingScreenRoute) { popUpTo(HomeScreenRoute) }

                RoomDto.State.BIDDING.name,
                RoomDto.State.VOTING.name,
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
            enterTransition = {
                fadeIn(tween(ANIMATION_DURATION)) +
                        slideIntoContainer(Left, tween(ANIMATION_DURATION))
            },
            exitTransition = { fadeOut(tween(ANIMATION_DURATION)) },
            popEnterTransition = { fadeIn(tween(ANIMATION_DURATION)) },
            popExitTransition = {
                fadeOut(tween(ANIMATION_DURATION)) +
                        slideOutOfContainer(Right, tween(ANIMATION_DURATION))
            },
            modifier = modifier
        ) {
            composable<SplashScreenRoute> { }

            composable<OnboardingScreenRoute> {
                OnboardingScreen(
                    onNext = { navHostController.navigate(OnboardingPointsScreenRoute) },
                    onSkip = {
                        onSkipOnboarding(
                            isShowingOnboardingFromProfile,
                            viewModel,
                            navHostController
                        )
                    }
                )
            }

            composable<OnboardingPointsScreenRoute> {
                OnboardingPointsScreen(
                    onNext = { navHostController.navigate(OnboardingBiddingScreenRoute) },
                    onSkip = {
                        onSkipOnboarding(
                            isShowingOnboardingFromProfile,
                            viewModel,
                            navHostController
                        )
                    }
                )
            }

            composable<OnboardingBiddingScreenRoute> {
                OnboardingBiddingScreen(
                    onNext = { navHostController.navigate(OnboardingBidWinnerScreenRoute) },
                    onSkip = {
                        onSkipOnboarding(
                            isShowingOnboardingFromProfile,
                            viewModel,
                            navHostController
                        )
                    }
                )
            }

            composable<OnboardingBidWinnerScreenRoute> {
                OnboardingBidWinnerScreen(
                    onNext = { navHostController.navigate(OnboardingPlayRoundScreenRoute) },
                    onSkip = {
                        onSkipOnboarding(
                            isShowingOnboardingFromProfile,
                            viewModel,
                            navHostController
                        )
                    }
                )
            }

            composable<OnboardingPlayRoundScreenRoute> {
                OnboardingPlayRoundScreen(
                    onNext = { navHostController.navigate(OnboardingWinConditionScreenRoute) },
                    onSkip = {
                        onSkipOnboarding(
                            isShowingOnboardingFromProfile,
                            viewModel,
                            navHostController
                        )
                    }
                )
            }

            composable<OnboardingWinConditionScreenRoute> {
                OnboardingWinConditionScreen(
                    onFinish = {
                        onSkipOnboarding(
                            isShowingOnboardingFromProfile,
                            viewModel,
                            navHostController
                        )
                    }
                )
            }

            composable<AuthScreenRoute> {
                AuthScreen(authViewModel) {
                    navHostController.navigate(HomeScreenRoute) {
                        popUpTo(AuthScreenRoute) { inclusive = true }
                    }
                }
            }

            composable<HomeScreenRoute> {
                HomeScreen(
                    viewModel = viewModel,
                    profileViewModel = profileViewModel,
                    onLogout = {
                        navHostController.navigate(AuthScreenRoute) {
                            popUpTo(HomeScreenRoute) { inclusive = true }
                        }
                    },
                    onHowToPlayClick = {
                        navHostController.navigate(OnboardingScreenRoute)
                    }
                )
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
        }
    }

    private fun onSkipOnboarding(
        isShowingOnboardingFromProfile: Boolean,
        viewModel: MainViewModel,
        navHostController: NavHostController,
    ) {
        if (isShowingOnboardingFromProfile) {
            viewModel.setIsShowingOnboardingFromProfile(false)
            navHostController.popBackStack(
                route = HomeScreenRoute,
                inclusive = false
            )
            return
        }

        viewModel.onOnboardingCompleted()
        navHostController.navigate(AuthScreenRoute) {
            popUpTo(OnboardingScreenRoute) { inclusive = true }
        }
    }

    companion object {
        private const val ANIMATION_DURATION = 700
    }
}
