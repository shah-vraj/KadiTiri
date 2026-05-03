package com.vraj.kaaditiri.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.theme.KadiTiriTheme
import com.vraj.kaaditiri.ui.theme.KtBorder
import com.vraj.kaaditiri.ui.theme.KtDanger
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.KtOnBgMuted
import com.vraj.kaaditiri.ui.theme.KtSuccess
import com.vraj.kaaditiri.ui.theme.KtSurface2
import com.vraj.kaaditiri.ui.theme.KtType

@Composable
fun OnboardingWinConditionScreen(
    onFinish: () -> Unit
) {
    OnboardingScaffold(
        stepIndex = 5,
        title = stringResource(R.string.txt_onboarding_win_condition_title),
        subtitle = stringResource(R.string.txt_onboarding_win_condition_subtitle),
        nextButtonText = stringResource(R.string.txt_let_s_play),
        onNext = onFinish,
        onSkip = null
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 14.dp)
        ) {
            ScoreRow(score = "155", scoreColor = KtDanger)
            ScoreRow(score = "160", scoreColor = KtSuccess)
            ScoreRow(score = "175", scoreColor = KtSuccess)
        }
    }
}

@Composable
private fun ScoreRow(score: String, scoreColor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(KtSurface2)
            .border(1.dp, KtBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = stringResource(R.string.txt_onboarding_win_content_bid),
            style = KtType.bodyBold,
            color = KtOnBg
        )
        Text(
            text = stringResource(R.string.txt_bidder_team_score),
            style = KtType.body,
            color = KtOnBgMuted
        )
        Text(
            text = score,
            style = KtType.tabularBodyBold,
            color = scoreColor
        )
    }
}

@Preview(showBackground = true)
@Composable
fun OnboardingWinConditionScreenPreview() {
    KadiTiriTheme {
        OnboardingWinConditionScreen(onFinish = {})
    }
}
