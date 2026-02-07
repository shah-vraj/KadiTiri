package com.vraj.kaaditiri.ui.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.base.BaseButton
import com.vraj.kaaditiri.ui.base.BaseTextField
import com.vraj.kaaditiri.viewmodel.AuthViewModel

@Composable
fun SignupScreen(viewModel: AuthViewModel) {
    val signUpUsername by viewModel.signUpUsername.collectAsState()
    val signUpEmail by viewModel.signUpEmail.collectAsState()
    val signUpPassword by viewModel.signUpPassword.collectAsState()
    val authState by viewModel.authState.collectAsState()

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
                text = stringResource(R.string.txt_create_an_account),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )

            BaseTextField(
                text = signUpUsername,
                onValueChanged = { viewModel.onSignUpUsernameChange(it) },
                placeholder = stringResource(R.string.txt_username),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                modifier = Modifier
                    .padding(top = 16.dp)
            )

            BaseTextField(
                text = signUpEmail,
                onValueChanged = { viewModel.onSignUpEmailChange(it) },
                placeholder = stringResource(R.string.txt_email),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            BaseTextField(
                text = signUpPassword,
                onValueChanged = { viewModel.onSignUpPasswordChange(it) },
                placeholder = stringResource(R.string.txt_password),
                isPassword = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )

            BaseButton(
                text = stringResource(R.string.btn_sign_up),
                modifier = Modifier.padding(top = 24.dp)
            ) {
                if (authState != AuthViewModel.AuthState.Loading)
                    viewModel.onSignupClicked()
            }

            Text(
                text = stringResource(R.string.txt_already_have_an_account_login),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .padding(top = 24.dp)
                    .clickable(remember { MutableInteractionSource() }, indication = null) {
                        viewModel.setIsOnLoginScreen(true)
                    }
            )

            if (authState == AuthViewModel.AuthState.Loading)
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(top = 16.dp)
                )
        }
    }
}
