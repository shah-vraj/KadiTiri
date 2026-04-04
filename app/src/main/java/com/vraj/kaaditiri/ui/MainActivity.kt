package com.vraj.kaaditiri.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection.Companion.Left
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection.Companion.Right
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.ads.MobileAds
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.android.play.core.ktx.isImmediateUpdateAllowed
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.models.RoomDto
import com.vraj.kaaditiri.ui.auth.AuthScreen
import com.vraj.kaaditiri.ui.game.GameScreen
import com.vraj.kaaditiri.ui.home.HomeScreen
import com.vraj.kaaditiri.ui.nointernet.InternetNotAvailable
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
import com.vraj.kaaditiri.util.InternetNotAvailableRoute
import com.vraj.kaaditiri.util.OnboardingBidWinnerScreenRoute
import com.vraj.kaaditiri.util.OnboardingBiddingScreenRoute
import com.vraj.kaaditiri.util.OnboardingPlayRoundScreenRoute
import com.vraj.kaaditiri.util.OnboardingPointsScreenRoute
import com.vraj.kaaditiri.util.OnboardingScreenRoute
import com.vraj.kaaditiri.util.OnboardingWinConditionScreenRoute
import com.vraj.kaaditiri.util.ResultsScreenRoute
import com.vraj.kaaditiri.util.SplashScreenRoute
import com.vraj.kaaditiri.util.WaitingScreenRoute
import com.vraj.kaaditiri.viewmodel.AuthViewModel
import com.vraj.kaaditiri.viewmodel.MainViewModel
import com.vraj.kaaditiri.viewmodel.ProfileViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private lateinit var appUpdateManager: AppUpdateManager
    private val backgroundScope by lazy {
        CoroutineScope(Dispatchers.IO)
    }
    private val updateLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode != RESULT_OK) {
            Toast.makeText(
                this,
                getString(R.string.txt_update_required_to_continue_playing),
                Toast.LENGTH_LONG
            ).show()
            checkForUpdates()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        AdProvider.destroy()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        appUpdateManager = AppUpdateManagerFactory.create(this)
        backgroundScope.launch { MobileAds.initialize(this@MainActivity) { } }
        checkForUpdates()

        setContent {
            KadiTiriTheme {
                val navHostController = rememberNavController()
                val viewModel: MainViewModel = hiltViewModel()
                val profileViewModel: ProfileViewModel = hiltViewModel()
                val authViewModel: AuthViewModel = hiltViewModel()

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colorScheme.primary)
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

    override fun onResume() {
        super.onResume()
        appUpdateManager.appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    updateLauncher,
                    AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()
                )
            }
        }
    }

    private fun checkForUpdates() {
        val appUpdateInfoTask = appUpdateManager.appUpdateInfo
        appUpdateInfoTask.addOnSuccessListener { info ->
            val isUpdateAvailable = info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
            val isUpdateAllowed = info.isImmediateUpdateAllowed
            if (isUpdateAvailable && isUpdateAllowed) {
                appUpdateManager.startUpdateFlowForResult(
                    info,
                    updateLauncher,
                    AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()
                )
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
            // 1. Check if the lifecycle is RESUMED.
            // If it's STARTED or DESTROYING (like during a back gesture), don't navigate.
            val lifecycleState = navHostController.currentBackStackEntry?.lifecycle?.currentState
            if (lifecycleState != Lifecycle.State.RESUMED) return@LaunchedEffect

            when (uiState.state) {
                RoomDto.State.NOT_READY.name -> {
                    if (navHostController.previousBackStackEntry != null)
                        navHostController.popBackStack(route = HomeScreenRoute, inclusive = false)
                }

                RoomDto.State.WAITING.name -> {
                    val currentRoute = navHostController.currentDestination?.route
                    val targetRoute = WaitingScreenRoute::class.qualifiedName
                    if (currentRoute != targetRoute) {
                        navHostController.navigate(WaitingScreenRoute) {
                            popUpTo(HomeScreenRoute)
                        }
                    }
                }

                RoomDto.State.BIDDING.name,
                RoomDto.State.VOTING.name,
                RoomDto.State.TRUMP_SELECTION.name,
                RoomDto.State.PLAYING.name -> {
                    val currentRoute = navHostController.currentDestination?.route
                    val targetRoute = GameScreenRoute::class.qualifiedName
                    if (currentRoute != targetRoute) {
                        navHostController.navigate(GameScreenRoute) {
                            popUpTo(HomeScreenRoute)
                        }
                    }
                }

                RoomDto.State.RESULT.name -> {
                    val currentRoute = navHostController.currentDestination?.route
                    val targetRoute = ResultsScreenRoute::class.qualifiedName
                    if (currentRoute != targetRoute) {
                        navHostController.navigate(ResultsScreenRoute)
                    }
                }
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
            composable<InternetNotAvailableRoute> {
                InternetNotAvailable {
                    finish()
                }
            }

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
                    if (navHostController.currentDestination?.route != HomeScreenRoute::class.qualifiedName) {
                        navHostController.navigate(HomeScreenRoute) {
                            popUpTo(AuthScreenRoute) { inclusive = true }
                        }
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
