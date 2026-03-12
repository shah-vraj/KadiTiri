package com.vraj.kaaditiri.ui.nointernet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.base.BaseButton

@Composable
fun InternetNotAvailable(
    modifier: Modifier = Modifier,
    onExitClicked: () -> Unit
) {
    Scaffold(
        containerColor = colorScheme.primary,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WifiOff,
                    contentDescription = null,
                    modifier = Modifier.size(100.dp),
                    tint = colorScheme.onPrimary
                )

                Text(
                    text = stringResource(R.string.no_internet_title),
                    style = typography.headlineLarge,
                    color = colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 12.dp)
                )

                Text(
                    text = stringResource(R.string.no_internet_description),
                    style = typography.bodyMedium,
                    color = colorScheme.onPrimary,
                    textAlign = TextAlign.Center
                )

                BaseButton(
                    modifier = Modifier.padding(top = 24.dp),
                    text = stringResource(R.string.btn_exit)
                ) { onExitClicked() }
            }
        }
    }
}