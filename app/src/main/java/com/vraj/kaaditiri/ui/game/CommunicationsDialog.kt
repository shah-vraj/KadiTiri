package com.vraj.kaaditiri.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R

@Composable
fun CommunicationsDialog(
    modifier: Modifier = Modifier,
    messages: List<String>,
    onDismiss: () -> Unit,
    onMessageSelected: (Int) -> Unit
) {
    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.txt_send_a_message),
                style = typography.titleLarge,
                color = colorScheme.onPrimary
            )
        },
        text = {
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                itemsIndexed(messages) { index, message ->
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = message,
                            style = typography.labelMedium,
                            color = colorScheme.onPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = { onMessageSelected(index) })
                                .padding(vertical = 8.dp)
                        )

                        if (messages.indexOf(message) != messages.lastIndex)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(colorScheme.onPrimary.copy(alpha = 0.1f))
                            )
                    }
                }
            }
        },
        confirmButton = {
            Text(
                text = stringResource(R.string.txt_cancel),
                style = typography.labelMedium,
                color = colorScheme.onPrimary,
                modifier = Modifier
                    .border(1.dp, colorScheme.onPrimary, RoundedCornerShape(8.dp))
                    .padding(10.dp)
                    .clickable { onDismiss() },
            )
        }
    )
}