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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.base.BaseButton
import com.vraj.kaaditiri.ui.theme.KtAccent
import com.vraj.kaaditiri.ui.theme.KtBg
import com.vraj.kaaditiri.ui.theme.KtBorder
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.KtOnBgMuted
import com.vraj.kaaditiri.ui.theme.KtSurface
import com.vraj.kaaditiri.ui.theme.KtType

const val OnboardingStepCount = 6

/**
 * Shared layout for every onboarding step: Skip top-right, fixed-height illustration card,
 * title + subtitle, pagination dots, primary CTA at the bottom.
 *
 * @param stepIndex 0-based index used to drive the dot indicator
 * @param onSkip null suppresses the skip control (e.g., the final step says "Let's Play!" only)
 */
@Composable
fun OnboardingScaffold(
    stepIndex: Int,
    title: String,
    subtitle: String,
    nextButtonText: String,
    onNext: () -> Unit,
    onSkip: (() -> Unit)?,
    modifier: Modifier = Modifier,
    illustration: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KtBg)
            .padding(horizontal = 24.dp)
            .padding(top = 12.dp, bottom = 24.dp)
    ) {
        // Skip pinned top-right (kept invisible/disabled when onSkip is null so layout stays steady)
        Box(
            contentAlignment = Alignment.CenterEnd,
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
        ) {
            if (onSkip != null) {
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
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 240dp illustration card
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(KtSurface)
                .border(1.dp, KtBorder, RoundedCornerShape(24.dp))
        ) { illustration() }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = title,
            style = KtType.h2,
            color = KtOnBg,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = subtitle,
            style = KtType.body,
            color = KtOnBgMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.weight(1f))

        Dots(activeIndex = stepIndex)

        Spacer(modifier = Modifier.height(16.dp))

        BaseButton(
            text = nextButtonText,
            onButtonClicked = { onNext() }
        )
    }
}

@Composable
private fun Dots(activeIndex: Int, modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth()
    ) {
        for (i in 0 until OnboardingStepCount) {
            val active = i == activeIndex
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
