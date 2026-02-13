package com.vraj.kaaditiri.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.domain.model.Card
import com.vraj.kaaditiri.domain.model.Rank
import com.vraj.kaaditiri.domain.model.Suit
import com.vraj.kaaditiri.ui.OnPrimarySolidButton
import com.vraj.kaaditiri.ui.OnPrimaryStrokeButton
import com.vraj.kaaditiri.ui.game.PlayingCard
import com.vraj.kaaditiri.ui.theme.KadiTiriTheme

@Composable
fun OnboardingBidWinnerScreen(
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    var selectedSuit by remember { mutableStateOf(Suit.SPADES) }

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
                    text = stringResource(R.string.txt_onboarding_bid_winner_title),
                    style = typography.headlineLarge,
                    color = colorScheme.onPrimary
                )

                Text(
                    text = stringResource(R.string.txt_onboarding_bid_winner_subtitle),
                    style = typography.labelMedium,
                    textAlign = TextAlign.Center,
                    color = colorScheme.onPrimary
                )

                Spacer(modifier = Modifier.weight(1f))

                PlayingCard(card = Card(selectedSuit, Rank.ACE))

                Spacer(modifier = Modifier.weight(1f))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Suit.entries.forEach { suit ->
                        Text(
                            text = suit.symbol(),
                            style = typography.headlineLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(if (suit == selectedSuit) colorScheme.onPrimary else colorScheme.primary)
                                .border(1.dp, colorScheme.onPrimary, CircleShape)
                                .padding(8.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { selectedSuit = suit }
                        )
                    }
                }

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
fun OnboardingBidWinnerScreenPreview() {
    KadiTiriTheme {
        OnboardingBidWinnerScreen(onNext = {}, onSkip = {})
    }
}
