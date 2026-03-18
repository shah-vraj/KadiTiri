package com.vraj.kaaditiri.ui.base

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun BaseTextField(
    modifier: Modifier = Modifier,
    text: String = "",
    onValueChanged: (String) -> Unit = { },
    placeholder: String = "",
    isPassword: Boolean = false,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions(),
    keyboardActions: KeyboardActions = KeyboardActions()
) {
    Box(
        modifier = modifier
            .height(52.dp)
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(colorScheme.background)
            .padding(start = 19.dp, end = 21.dp)
    ) {
        BasicTextField(
            value = text,
            onValueChange = { onValueChanged(it) },
            textStyle = typography.bodyMedium,
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            singleLine = true,
            enabled = enabled,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            decorationBox = { innerTextField ->
                Box {
                    if (text.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = typography.bodyMedium,
                            color = colorScheme.primary,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .alpha(0.5f)
                        )
                    }
                }
                innerTextField()
            },
            cursorBrush = SolidColor(colorScheme.secondary),
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
        )
    }
}