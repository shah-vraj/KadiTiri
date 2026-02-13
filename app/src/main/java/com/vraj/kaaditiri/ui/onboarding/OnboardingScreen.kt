package com.vraj.kaaditiri.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.OnPrimarySolidButton
import com.vraj.kaaditiri.ui.OnPrimaryStrokeButton
import com.vraj.kaaditiri.ui.theme.KadiTiriTheme

@Composable
fun OnboardingScreen(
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
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.weight(1f))

                Image(
                    painter = painterResource(id = R.mipmap.ic_app_launcher),
                    contentDescription = "",
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(25.dp))
                )

                Text(
                    text = stringResource(R.string.txt_onboarding_screen_title),
                    style = typography.headlineLarge,
                    color = colorScheme.onPrimary,
                    modifier = Modifier.padding(top = 16.dp)
                )

                Text(
                    text = stringResource(R.string.txt_onboarding_screen_subtitle),
                    style = typography.bodyLarge,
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

@Preview(showBackground = true)
@Composable
fun OnboardingScreenPreview() {
    KadiTiriTheme {
        OnboardingScreen(onNext = {}, onSkip = {})
    }
}
