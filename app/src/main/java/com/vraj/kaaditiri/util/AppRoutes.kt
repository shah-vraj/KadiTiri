package com.vraj.kaaditiri.util

import kotlinx.serialization.Serializable

@Serializable
object InternetNotAvailableRoute

@Serializable
object SplashScreenRoute

@Serializable
object AuthScreenRoute

@Serializable
data object HomeScreenRoute

@Serializable
data object WaitingScreenRoute

@Serializable
data object GameScreenRoute

@Serializable
data object ResultsScreenRoute

//region: Onboarding

// Onboarding screen one
@Serializable
object OnboardingScreenRoute

// Onboarding screen two
@Serializable
object OnboardingPointsScreenRoute

// Onboarding screen three
@Serializable
object OnboardingBiddingScreenRoute

// Onboarding screen four
@Serializable
object OnboardingBidWinnerScreenRoute

// Onboarding screen five
@Serializable
object OnboardingPlayRoundScreenRoute

// Onboarding screen six
@Serializable
object OnboardingWinConditionScreenRoute

//endregion: Onboarding
