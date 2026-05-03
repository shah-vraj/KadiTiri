package com.vraj.kaaditiri.ui.base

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.theme.KtBorder
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.KtOnBgMuted
import com.vraj.kaaditiri.ui.theme.KtSurface
import com.vraj.kaaditiri.ui.theme.KtType

@Composable
fun BaseConfirmationDialog(
    modifier: Modifier = Modifier,
    title: String,
    message: String,
    subMessage: String,
    confirmButtonText: String = stringResource(R.string.txt_confirm),
    cancelButtonText: String = stringResource(R.string.txt_cancel),
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    Dialog(onDismissRequest = onCancel) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(KtSurface)
                .border(1.dp, KtBorder, RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Text(text = title, style = KtType.h3, color = KtOnBg)
            Text(text = message, style = KtType.body, color = KtOnBgMuted)
            if (subMessage.isNotBlank()) {
                Text(text = subMessage, style = KtType.body, color = KtOnBgMuted)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            ) {
                KtButton(
                    text = cancelButtonText,
                    onClick = { onCancel() },
                    variant = KtButtonVariant.Secondary,
                    modifier = Modifier.weight(1f)
                )
                KtButton(
                    text = confirmButtonText,
                    onClick = { onConfirm() },
                    variant = KtButtonVariant.Primary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
