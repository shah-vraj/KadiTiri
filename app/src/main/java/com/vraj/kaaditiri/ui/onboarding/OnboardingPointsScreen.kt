package com.vraj.kaaditiri.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.models.Card
import com.vraj.kaaditiri.data.models.Rank
import com.vraj.kaaditiri.data.models.Suit
import com.vraj.kaaditiri.ui.components.KtPlayingCard
import com.vraj.kaaditiri.ui.theme.KadiTiriTheme
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.KtOnBgMuted
import com.vraj.kaaditiri.ui.theme.KtType

@Composable
fun OnboardingPointsScreen(
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    OnboardingScaffold(
        stepIndex = 1,
        title = stringResource(R.string.txt_onboarding_points_screen_title),
        subtitle = stringResource(R.string.txt_onboarding_points_screen_subtitle),
        nextButtonText = stringResource(R.string.txt_next),
        onNext = onNext,
        onSkip = onSkip
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PointRow(
                cards = listOf(Card(Suit.SPADES, Rank.THREE)),
                points = 30
            )
            PointRow(
                cards = listOf(Card(Suit.SPADES, Rank.TEN), Card(Suit.HEARTS, Rank.JACK), Card(Suit.DIAMONDS, Rank.ACE)),
                points = 10,
                anySuit = true
            )
            PointRow(
                cards = listOf(Card(Suit.SPADES, Rank.FIVE)),
                points = 5,
                anySuit = true
            )
        }
    }
}

@Composable
private fun PointRow(
    cards: List<Card>,
    points: Int,
    anySuit: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy((-12).dp)) {
            cards.forEach { c ->
                KtPlayingCard(card = c, width = 38.dp, height = 54.dp)
            }
        }
        Text(
            text = stringResource(
                R.string.txt_onboarding_points_screen_card_points_title,
                points,
                if (anySuit) "(Any suit)" else ""
            ),
            style = KtType.bodyBold,
            color = KtOnBg
        )
    }
}

@Preview(showBackground = true)
@Composable
fun OnboardingPointsScreenPreview() {
    KadiTiriTheme {
        OnboardingPointsScreen(onNext = {}, onSkip = {})
    }
}
