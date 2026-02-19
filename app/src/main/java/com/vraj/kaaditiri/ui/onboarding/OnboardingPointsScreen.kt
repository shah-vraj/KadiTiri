package com.vraj.kaaditiri.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
fun OnboardingPointsScreen(
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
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
                    text = stringResource(R.string.txt_onboarding_points_screen_title),
                    style = typography.headlineLarge,
                    color = colorScheme.onPrimary
                )
                Text(
                    text = stringResource(R.string.txt_onboarding_points_screen_subtitle),
                    style = typography.labelMedium,
                    textAlign = TextAlign.Center,
                    color = colorScheme.onPrimary
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.75f)
                ) {
                    item {
                        PointRow(cards = listOf(Card(Suit.SPADES, Rank.THREE)), points = 30)
                    }

                    item {
                        PointRow(
                            cards = listOf(
                                Card(Suit.SPADES, Rank.TEN),
                                Card(Suit.SPADES, Rank.JACK),
                                Card(Suit.SPADES, Rank.QUEEN),
                                Card(Suit.SPADES, Rank.KING),
                                Card(Suit.SPADES, Rank.ACE)
                            ),
                            points = 10,
                            anySuit = true
                        )
                    }

                    item {
                        PointRow(
                            cards = listOf(Card(Suit.SPADES, Rank.FIVE)),
                            points = 5,
                            anySuit = true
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

@Composable
private fun PointRow(
    modifier: Modifier = Modifier,
    cards: List<Card>,
    points: Int,
    anySuit: Boolean = false
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
    ) {
        Text(
            text = stringResource(
                R.string.txt_onboarding_points_screen_card_points_title,
                points,
                if (anySuit) "(Any suit)" else ""
            ),
            style = typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onPrimary
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(cards, key = { it.uniqueId }) {
                PlayingCard(card = it)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OnboardingPointsScreenPreview() {
    KadiTiriTheme {
        OnboardingPointsScreen(onNext = {}, onSkip = {})
    }
}
