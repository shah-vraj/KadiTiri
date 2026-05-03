package com.vraj.kaaditiri.ui.onboarding

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.models.Card
import com.vraj.kaaditiri.data.models.Rank
import com.vraj.kaaditiri.data.models.Suit
import com.vraj.kaaditiri.ui.components.KtPlayingCard
import com.vraj.kaaditiri.ui.theme.KadiTiriTheme

@Composable
fun OnboardingBiddingScreen(
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    OnboardingScaffold(
        stepIndex = 2,
        title = stringResource(R.string.txt_onboarding_bidding_screen_title),
        subtitle = stringResource(R.string.txt_onboarding_bidding_screen_subtitle),
        nextButtonText = stringResource(R.string.txt_next),
        onNext = onNext,
        onSkip = onSkip
    ) {
        FannedCards()
    }
}

@Composable
internal fun FannedCards(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        KtPlayingCard(
            card = Card(Suit.HEARTS, Rank.ACE),
            width = 84.dp,
            height = 120.dp,
            modifier = Modifier
                .offset(x = 60.dp, y = 70.dp)
                .rotate(-12f)
        )
        KtPlayingCard(
            card = Card(Suit.SPADES, Rank.KING),
            width = 84.dp,
            height = 120.dp,
            modifier = Modifier
                .offset(x = 130.dp, y = 50.dp)
                .rotate(-2f)
        )
        KtPlayingCard(
            card = Card(Suit.DIAMONDS, Rank.JACK),
            width = 84.dp,
            height = 120.dp,
            modifier = Modifier
                .offset(x = 200.dp, y = 70.dp)
                .rotate(10f)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun OnboardingBiddingScreenPreview() {
    KadiTiriTheme {
        OnboardingBiddingScreen(onNext = {}, onSkip = {})
    }
}
