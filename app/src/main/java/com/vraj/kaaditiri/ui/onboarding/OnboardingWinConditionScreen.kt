package com.vraj.kaaditiri.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.OnPrimarySolidButton
import com.vraj.kaaditiri.ui.theme.KadiTiriTheme

@Composable
fun OnboardingWinConditionScreen(
    onFinish: () -> Unit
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
                    text = stringResource(R.string.txt_onboarding_win_condition_title),
                    style = typography.headlineLarge,
                    color = colorScheme.onPrimary
                )

                Text(
                    text = stringResource(R.string.txt_onboarding_win_condition_subtitle),
                    style = typography.labelMedium,
                    textAlign = TextAlign.Center,
                    color = colorScheme.onPrimary
                )

                Spacer(modifier = Modifier.weight(1f))

                BidAndTeamScoreBlock(
                    actualScore = 155.toString(),
                    actualScoreColor = Color.Red
                )

                BidAndTeamScoreBlock(
                    actualScore = 160.toString(),
                    actualScoreColor = Color.Green,
                    modifier = Modifier.padding(top = 16.dp)
                )

                BidAndTeamScoreBlock(
                    actualScore = 175.toString(),
                    actualScoreColor = Color.Green,
                    modifier = Modifier.padding(top = 16.dp)
                )

                Spacer(modifier = Modifier.weight(1f))

                OnPrimarySolidButton(
                    text = stringResource(R.string.txt_let_s_play),
                    onButtonClicked = { onFinish() }
                )
            }
        }
    }
}

@Composable
fun BidAndTeamScoreBlock(
    modifier: Modifier = Modifier,
    actualScore: String,
    actualScoreColor: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        Text(
            text = stringResource(R.string.txt_onboarding_win_content_bid),
            style = typography.labelLarge,
            color = colorScheme.onPrimary
        )

        Row {
            Text(
                text = stringResource(R.string.txt_bidder_team_score),
                style = typography.labelLarge,
                color = colorScheme.onPrimary
            )

            Text(
                text = actualScore,
                style = typography.labelLarge,
                color = actualScoreColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OnboardingWinConditionScreenPreview() {
    KadiTiriTheme {
        OnboardingWinConditionScreen(onFinish = {})
    }
}
