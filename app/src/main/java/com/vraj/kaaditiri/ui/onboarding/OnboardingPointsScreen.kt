package com.vraj.kaaditiri.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.models.Card
import com.vraj.kaaditiri.data.models.Rank
import com.vraj.kaaditiri.data.models.Suit
import com.vraj.kaaditiri.ui.base.BaseButton
import com.vraj.kaaditiri.ui.game.PlayingCard
import com.vraj.kaaditiri.ui.theme.KadiTiriTheme
import com.vraj.kaaditiri.ui.theme.KtAccent
import com.vraj.kaaditiri.ui.theme.KtBg
import com.vraj.kaaditiri.ui.theme.KtBorder
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.KtOnBgMuted
import com.vraj.kaaditiri.ui.theme.KtType

/**
 * The points screen needs vertical room for three rows of full-size playing cards, so
 * it can't share the fixed-height illustration box from [OnboardingScaffold]. It uses
 * the same visual language (skip · title · subtitle · dots · CTA) but lays the rows
 * out in a flexible LazyColumn that scrolls if the device is short.
 */
@Composable
fun OnboardingPointsScreen(
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KtBg)
            .padding(horizontal = 24.dp)
            .padding(top = 12.dp, bottom = 24.dp)
    ) {
        // Skip
        Box(
            contentAlignment = Alignment.CenterEnd,
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
        ) {
            Text(
                text = stringResource(R.string.txt_skip),
                style = KtType.bodyBold,
                color = KtOnBgMuted,
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onSkip
                    )
                    .padding(8.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.txt_onboarding_points_screen_title),
            style = KtType.h2,
            color = KtOnBg,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.txt_onboarding_points_screen_subtitle),
            style = KtType.body,
            color = KtOnBgMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                PointRow(
                    cards = listOf(Card(Suit.SPADES, Rank.THREE)),
                    points = 30,
                    anySuit = false
                )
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

        Spacer(modifier = Modifier.height(16.dp))

        Dots(stepIndex = 1)

        Spacer(modifier = Modifier.height(16.dp))

        BaseButton(
            text = stringResource(R.string.txt_next),
            onButtonClicked = { onNext() }
        )
    }
}

@Composable
private fun PointRow(
    cards: List<Card>,
    points: Int,
    anySuit: Boolean
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(
                R.string.txt_onboarding_points_screen_card_points_title,
                points,
                if (anySuit) "(Any suit)" else ""
            ),
            style = KtType.bodyBold,
            color = KtAccent
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(cards, key = { it.uniqueId }) { card ->
                PlayingCard(card = card)
            }
        }
    }
}

@Composable
private fun Dots(stepIndex: Int, modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth()
    ) {
        for (i in 0 until OnboardingStepCount) {
            val active = i == stepIndex
            Box(
                modifier = Modifier
                    .height(6.dp)
                    .width(if (active) 22.dp else 6.dp)
                    .clip(if (active) RoundedCornerShape(3.dp) else CircleShape)
                    .background(if (active) KtAccent else KtBorder)
            )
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
