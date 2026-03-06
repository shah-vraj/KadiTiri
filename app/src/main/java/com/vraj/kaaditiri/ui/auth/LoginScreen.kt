package com.vraj.kaaditiri.ui.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.HandleAlertDialog
import com.vraj.kaaditiri.ui.base.BaseButton
import com.vraj.kaaditiri.ui.base.BaseTextField
import com.vraj.kaaditiri.ui.getAlertDialogDataFor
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
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.txt_welcome_back),
                style = typography.titleLarge,
                color = colorScheme.onPrimary
            )

            BaseTextField(
                text = loginEmail,
                onValueChanged = viewModel::onLoginEmailChange,
                placeholder = stringResource(R.string.txt_email),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier
                    .padding(top = 16.dp),
                enabled = !isLoading
            )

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
                    style = typography.labelMedium,
                    color = colorScheme.onPrimary,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = !isLoading
                        ) {
                            if (viewModel.validateEmail(loginEmail))
                                isShowingForgotPasswordDialog = true
                        }
                )
            }

            BaseButton(
                text = stringResource(R.string.btn_login),
                modifier = Modifier.padding(top = 24.dp),
                isLoading = isLoading
            ) {
                viewModel.onLoginClicked()
            }

            Text(
                text = stringResource(R.string.txt_don_t_have_an_account_sign_up),
                style = typography.labelSmall,
                color = colorScheme.onPrimary,
                modifier = Modifier
                    .padding(top = 24.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        enabled = !isLoading
                    ) {
                        viewModel.setIsOnLoginScreen(false)
                    }
            )
        }
    }
}
