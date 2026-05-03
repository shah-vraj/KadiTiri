package com.vraj.kaaditiri.ui.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.components.BrandMark
import com.vraj.kaaditiri.ui.theme.KadiTiriTheme

@Composable
fun OnboardingScreen(
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    OnboardingScaffold(
        stepIndex = 0,
        title = stringResource(R.string.txt_onboarding_screen_title),
        subtitle = stringResource(R.string.txt_onboarding_screen_subtitle),
        nextButtonText = stringResource(R.string.txt_next),
        onNext = onNext,
        onSkip = onSkip
    ) {
        // Branded hero — replaces the launcher-icon Image, which crashed on API 26+
        // because @mipmap/ic_launcher is now an adaptive-icon XML.
        BrandMark(size = 120.dp)
    }
}

@Preview(showBackground = true)
@Composable
fun OnboardingScreenPreview() {
    KadiTiriTheme {
        OnboardingScreen(onNext = {}, onSkip = {})
    }
}
