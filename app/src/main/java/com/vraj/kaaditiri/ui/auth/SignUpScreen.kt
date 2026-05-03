package com.vraj.kaaditiri.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.base.BaseButton
import com.vraj.kaaditiri.ui.base.BaseTextField
import com.vraj.kaaditiri.ui.components.BrandMark
import com.vraj.kaaditiri.ui.theme.KtAccent
import com.vraj.kaaditiri.ui.theme.KtBg
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.KtOnBgMuted
import com.vraj.kaaditiri.ui.theme.KtType
import com.vraj.kaaditiri.viewmodel.AuthViewModel

@Composable
fun SignupScreen(viewModel: AuthViewModel) {
    val signUpUsername by viewModel.signUpUsername.collectAsState()
    val signUpEmail by viewModel.signUpEmail.collectAsState()
    val signUpPassword by viewModel.signUpPassword.collectAsState()
    val authState by viewModel.authState.collectAsState()

    val isLoading = remember(authState) {
        authState is AuthViewModel.AuthState.Loading
    }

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
                text = stringResource(R.string.txt_create_an_account),
                style = KtType.h1,
                color = KtOnBg,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.txt_join_the_community_and_start_playing),
                style = KtType.body,
                color = KtOnBgMuted,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            FieldLabel(stringResource(R.string.txt_username))
            BaseTextField(
                text = signUpUsername,
                onValueChanged = viewModel::onSignUpUsernameChange,
                placeholder = stringResource(R.string.txt_username),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))

            FieldLabel(stringResource(R.string.txt_email))
            BaseTextField(
                text = signUpEmail,
                onValueChanged = viewModel::onSignUpEmailChange,
                placeholder = stringResource(R.string.txt_email),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))

            FieldLabel(stringResource(R.string.txt_password))
            BaseTextField(
                text = signUpPassword,
                onValueChanged = viewModel::onSignUpPasswordChange,
                placeholder = stringResource(R.string.txt_password),
                isPassword = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(28.dp))

            BaseButton(
                text = stringResource(R.string.btn_sign_up),
                isLoading = isLoading
            ) {
                viewModel.onSignupClicked()
            }

            Spacer(modifier = Modifier.height(18.dp))

            val full = stringResource(R.string.txt_already_have_an_account_login)
            val login = stringResource(R.string.btn_login)
            val highlightStart = full.indexOf(login).coerceAtLeast(0)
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
                    ) { viewModel.setIsOnLoginScreen(true) }
                    .padding(8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
