package com.vraj.kaaditiri.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.HandleAlertDialog
import com.vraj.kaaditiri.ui.base.BaseButton
import com.vraj.kaaditiri.ui.base.BaseTextField
import com.vraj.kaaditiri.ui.getAlertDialogDataFor
import com.vraj.kaaditiri.ui.theme.KtAccent
import com.vraj.kaaditiri.ui.theme.KtBg
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.KtOnBgMuted
import com.vraj.kaaditiri.ui.theme.KtType
import com.vraj.kaaditiri.ui.theme.PoppinsFontFamily
import com.vraj.kaaditiri.util.AlertDialogType
import com.vraj.kaaditiri.viewmodel.AuthViewModel

@Suppress("AssignedValueIsNeverRead")
@Composable
fun LoginScreen(viewModel: AuthViewModel) {
    val loginEmail by viewModel.loginEmail.collectAsState()
    val loginPassword by viewModel.loginPassword.collectAsState()
    val authState by viewModel.authState.collectAsState()
    var isShowingForgotPasswordDialog by remember { mutableStateOf(false) }

    val isLoading = remember(authState) {
        authState is AuthViewModel.AuthState.Loading
    }

    if (isShowingForgotPasswordDialog) {
        getAlertDialogDataFor(
            AlertDialogType.ForgotPassword(loginEmail) {
                viewModel.showAlertDialog(null)
                viewModel.sendPasswordResetMail(loginEmail)
            }
        ).apply { viewModel.showAlertDialog(this) }
        isShowingForgotPasswordDialog = false
    }

    HandleAlertDialog(viewModel)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KtBg)
            .padding(horizontal = 24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))
            BrandMark()
            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = stringResource(R.string.txt_welcome_back),
                style = KtType.h1,
                color = KtOnBg,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.txt_log_in_to_continue_your_card_game_adventure),
                style = KtType.body,
                color = KtOnBgMuted,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            FieldLabel(stringResource(R.string.txt_email))
            BaseTextField(
                text = loginEmail,
                onValueChanged = viewModel::onLoginEmailChange,
                placeholder = stringResource(R.string.txt_email),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))

            FieldLabel(stringResource(R.string.txt_password))
            BaseTextField(
                text = loginPassword,
                onValueChanged = viewModel::onLoginPasswordChange,
                placeholder = stringResource(R.string.txt_password),
                isPassword = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                enabled = !isLoading
            )

            Box(
                contentAlignment = Alignment.CenterEnd,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            ) {
                Text(
                    text = stringResource(R.string.txt_forgot_password),
                    style = KtType.bodyBold,
                    color = KtAccent,
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        enabled = !isLoading
                    ) {
                        if (viewModel.validateEmail(loginEmail))
                            isShowingForgotPasswordDialog = true
                    }
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            BaseButton(
                text = stringResource(R.string.btn_login),
                isLoading = isLoading
            ) {
                viewModel.onLoginClicked()
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Existing single string "Don't have an account? Sign up" — reused verbatim
            // with the suffix coloured in accent.
            val full = stringResource(R.string.txt_don_t_have_an_account_sign_up)
            val signUp = stringResource(R.string.btn_sign_up)
            val highlightStart = full.indexOf(signUp).coerceAtLeast(0)
            val annotated: AnnotatedString = buildAnnotatedString {
                withStyle(SpanStyle(color = KtOnBgMuted)) {
                    append(full.substring(0, highlightStart))
                }
                withStyle(SpanStyle(color = KtAccent, fontWeight = FontWeight.SemiBold)) {
                    append(full.substring(highlightStart))
                }
            }
            Text(
                text = annotated,
                style = KtType.body,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        enabled = !isLoading
                    ) { viewModel.setIsOnLoginScreen(false) }
                    .padding(8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
internal fun BrandMark(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(76.dp)
            .shadow(elevation = 24.dp, shape = RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(KtAccent)
    ) {
        Text(
            text = "♠",
            color = KtOnBg,
            fontFamily = PoppinsFontFamily,
            fontSize = 38.sp
        )
    }
}

@Composable
internal fun FieldLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = KtType.caption,
        color = KtOnBgMuted,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 4.dp, bottom = 6.dp)
    )
}
