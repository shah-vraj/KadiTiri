package com.vraj.kaaditiri.ui.onboarding

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import kotlinx.coroutines.delay

@Composable
fun OnboardingPlayRoundScreen(
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    var isPlayRoundInfoVisible by remember { mutableStateOf(false) }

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
                    text = stringResource(R.string.txt_onboarding_play_round_title),
                    style = typography.headlineLarge,
                    color = colorScheme.onPrimary
                )

                Text(
                    text = stringResource(R.string.txt_onboarding_play_round_subtitle),
                    style = typography.labelMedium,
                    textAlign = TextAlign.Center,
                    color = colorScheme.onPrimary
                )

                RoundAnimation(modifier = Modifier.padding(top = 16.dp)) {
                    isPlayRoundInfoVisible = true
                }

                Spacer(modifier = Modifier.weight(1f))

                if (isPlayRoundInfoVisible)
                    Text(
                        text = stringResource(R.string.txt_onboarding_play_round_information),
                        style = typography.labelMedium,
                        textAlign = TextAlign.Center,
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

@Composable
private fun RoundAnimation(
    modifier: Modifier = Modifier,
    onAnimationComplete: () -> Unit
) {
    var card1Visible by remember { mutableStateOf(false) }
    var card2Visible by remember { mutableStateOf(false) }
    var card3Visible by remember { mutableStateOf(false) }
    var card4Visible by remember { mutableStateOf(false) }

    val card1Offset by animateFloatAsState(
        targetValue = if (card1Visible) 0f else 100f,
        animationSpec = tween(500)
    )
    val card2Offset by animateFloatAsState(
        targetValue = if (card2Visible) 0f else 100f,
        animationSpec = tween(500)
    )
    val card3Offset by animateFloatAsState(
        targetValue = if (card3Visible) 0f else 100f,
        animationSpec = tween(500)
    )
    val card4Offset by animateFloatAsState(
        targetValue = if (card4Visible) 0f else 100f,
        animationSpec = tween(500)
    )

    LaunchedEffect(Unit) {
        card1Visible = false
        card2Visible = false
        card3Visible = false
        card4Visible = false
        delay(1500)
        card1Visible = true
        delay(1500)
        card2Visible = true
        delay(1500)
        card3Visible = true
        delay(1500)
        card4Visible = true
        onAnimationComplete()
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy((-90).dp),
        modifier = modifier
    ) {
        if (card1Visible) {
            item {
                PlayingCard(
                    card = Card(Suit.HEARTS, Rank.KING),
                    modifier = Modifier.offset(x = card1Offset.dp, y = 0.dp)
                )
            }
        }

        if (card2Visible) {
            item {
                PlayingCard(
                    card = Card(Suit.HEARTS, Rank.SEVEN),
                    modifier = Modifier.offset(x = card2Offset.dp, y = 0.dp)
                )
            }
        }

        if (card3Visible) {
            item {
                PlayingCard(
                    card = Card(Suit.HEARTS, Rank.THREE),
                    modifier = Modifier.offset(x = card3Offset.dp, y = 0.dp)
                )
            }
        }

        if (card4Visible) {
            item {
                PlayingCard(
                    card = Card(Suit.DIAMONDS, Rank.ACE),
                    modifier = Modifier.offset(x = card4Offset.dp, y = 0.dp)
                )
            }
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
