package com.vraj.kaaditiri.ui.onboarding

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.models.Card
import com.vraj.kaaditiri.data.models.Rank
import com.vraj.kaaditiri.data.models.Suit
import com.vraj.kaaditiri.ui.game.PlayingCard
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
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.fillMaxSize()
    ) {
        // Three full-size cards centered in the illustration with gentle rotation —
        // the same 90×130 dimension used in-game so the cards look consistent everywhere.
        PlayingCard(
            card = Card(Suit.HEARTS, Rank.ACE),
            modifier = Modifier
                .offset(x = (-70).dp, y = 12.dp)
                .rotate(-12f)
        )
        PlayingCard(
            card = Card(Suit.SPADES, Rank.KING),
            modifier = Modifier
                .offset(x = 0.dp, y = (-8).dp)
                .rotate(-2f)
        )
        PlayingCard(
            card = Card(Suit.DIAMONDS, Rank.JACK),
            modifier = Modifier
                .offset(x = 70.dp, y = 12.dp)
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
