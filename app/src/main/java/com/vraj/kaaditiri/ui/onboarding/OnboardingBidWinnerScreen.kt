package com.vraj.kaaditiri.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.data.models.Card
import com.vraj.kaaditiri.data.models.Rank
import com.vraj.kaaditiri.data.models.Suit
import com.vraj.kaaditiri.ui.components.KtPlayingCard
import com.vraj.kaaditiri.ui.theme.KadiTiriTheme
import com.vraj.kaaditiri.ui.theme.KtAccent
import com.vraj.kaaditiri.ui.theme.KtBorder
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.KtOnBgMuted
import com.vraj.kaaditiri.ui.theme.KtSuitRed
import com.vraj.kaaditiri.ui.theme.KtSurface

@Composable
fun OnboardingBidWinnerScreen(
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    var selectedSuit by remember { mutableStateOf(Suit.SPADES) }

    OnboardingScaffold(
        stepIndex = 3,
        title = stringResource(R.string.txt_onboarding_bid_winner_title),
        subtitle = stringResource(R.string.txt_onboarding_bid_winner_subtitle),
        nextButtonText = stringResource(R.string.txt_next),
        onNext = onNext,
        onSkip = onSkip
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            KtPlayingCard(card = Card(selectedSuit, Rank.ACE), width = 70.dp, height = 100.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Suit.entries.forEach { suit ->
                    val isSel = suit == selectedSuit
                    val glyphColor = when (suit) {
                        Suit.HEARTS, Suit.DIAMONDS -> KtSuitRed
                        Suit.CLUBS, Suit.SPADES -> KtOnBg
                    }
                    Text(
                        text = suit.symbol(),
                        color = glyphColor,
                        fontSize = 22.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isSel) KtAccent.copy(alpha = 0.18f) else KtSurface)
                            .border(
                                width = if (isSel) 2.dp else 1.dp,
                                color = if (isSel) KtAccent else KtBorder,
                                shape = CircleShape
                            )
                            .clickable(
                                interactionSource = remember(suit) { MutableInteractionSource() },
                                indication = null
                            ) { selectedSuit = suit }
                            .padding(8.dp)
                    )
                }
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
