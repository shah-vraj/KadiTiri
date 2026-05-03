package com.vraj.kaaditiri.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.models.Card
import com.vraj.kaaditiri.data.models.Rank
import com.vraj.kaaditiri.data.models.Suit
import com.vraj.kaaditiri.ui.components.KtPlayingCard
import com.vraj.kaaditiri.ui.theme.KadiTiriTheme
import com.vraj.kaaditiri.ui.theme.KtFelt
import com.vraj.kaaditiri.ui.theme.KtHighlight
import com.vraj.kaaditiri.ui.theme.KtType

@Composable
fun OnboardingPlayRoundScreen(
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    OnboardingScaffold(
        stepIndex = 4,
        title = stringResource(R.string.txt_onboarding_play_round_title),
        subtitle = stringResource(R.string.txt_onboarding_play_round_subtitle),
        nextButtonText = stringResource(R.string.txt_next),
        onNext = onNext,
        onSkip = onSkip
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(KtFelt)
            ) {
                KtPlayingCard(
                    card = Card(Suit.HEARTS, Rank.QUEEN),
                    width = 56.dp,
                    height = 80.dp,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(x = (-44).dp, y = 4.dp)
                        .rotate(-12f)
                )
                KtPlayingCard(
                    card = Card(Suit.SPADES, Rank.KING),
                    width = 56.dp,
                    height = 80.dp,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(x = 0.dp, y = (-12).dp)
                        .rotate(2f)
                )
                KtPlayingCard(
                    card = Card(Suit.DIAMONDS, Rank.ACE),
                    width = 56.dp,
                    height = 80.dp,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(x = 44.dp, y = 4.dp)
                        .rotate(14f)
                )
            }
            Text(
                text = stringResource(R.string.txt_onboarding_play_round_information),
                style = KtType.caption,
                color = KtHighlight,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OnboardingPlayRoundScreenPreview() {
    KadiTiriTheme {
        OnboardingPlayRoundScreen(onNext = {}, onSkip = {})
    }
}
