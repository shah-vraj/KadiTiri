package com.vraj.kaaditiri.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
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
        Image(
            painter = painterResource(id = R.mipmap.ic_app_launcher),
            contentDescription = null,
            modifier = Modifier
                .size(140.dp)
                .clip(RoundedCornerShape(28.dp))
        )
    }
}

@Preview(showBackground = true)
@Composable
fun OnboardingScreenPreview() {
    KadiTiriTheme {
        OnboardingScreen(onNext = {}, onSkip = {})
    }
}
