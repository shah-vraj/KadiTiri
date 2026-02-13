package com.vraj.kaaditiri.ui.onboarding

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.OnPrimarySolidButton
import com.vraj.kaaditiri.ui.OnPrimaryStrokeButton
import com.vraj.kaaditiri.ui.theme.KadiTiriTheme
import kotlinx.coroutines.delay

@Composable
fun OnboardingBiddingScreen(
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    var bid by remember { mutableIntStateOf(125) }
    val animatedBid by animateIntAsState(targetValue = bid, animationSpec = tween(500))

    LaunchedEffect(Unit) {
        while (true) {
            delay(1500)
            bid += 5
            if (bid > 150) {
                bid = 125
            }
        }
    }

    Scaffold(
        containerColor = colorScheme.primary,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.txt_onboarding_bidding_screen_title),
                    style = typography.headlineLarge,
                    color = colorScheme.onPrimary
                )

                Text(
                    text = stringResource(R.string.txt_onboarding_bidding_screen_subtitle),
                    style = typography.labelMedium,
                    textAlign = TextAlign.Center,
                    color = colorScheme.onPrimary
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = animatedBid.toString(),
                    style = typography.displayLarge,
                    color = colorScheme.onPrimary
                )

                Spacer(modifier = Modifier.weight(1f))

                OnPrimarySolidButton(
                    text = stringResource(R.string.txt_next),
                    onButtonClicked = { onNext() }
                )

                OnPrimaryStrokeButton(
                    text = stringResource(R.string.txt_skip),
                    onButtonClicked = { onSkip() }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OnboardingBiddingScreenPreview() {
    KadiTiriTheme {
        OnboardingBiddingScreen(onNext = {}, onSkip = {})
    }
}
