package com.vraj.kaaditiri.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.HandleAlertDialog
import com.vraj.kaaditiri.ui.HandleToast
import com.vraj.kaaditiri.ui.base.BaseButton
import com.vraj.kaaditiri.ui.base.BaseTextField
import com.vraj.kaaditiri.ui.getAlertDialogDataFor
import com.vraj.kaaditiri.ui.model.ProfileUiState
import com.vraj.kaaditiri.util.AlertDialogType
import com.vraj.kaaditiri.viewmodel.ProfileViewModel

@Suppress("AssignedValueIsNeverRead")
@Composable
fun ProfileScreen(onLogout: () -> Unit, onBackPressed: () -> Unit, onHowToPlayClick: () -> Unit) {
    val profileViewModel: ProfileViewModel = hiltViewModel()
    var isShowingForgotPasswordDialog by remember { mutableStateOf(false) }
    val uiState by profileViewModel.uiState.collectAsState()
    val isImagePickerShown by profileViewModel.isImagePickerShown.collectAsState()
    val hasUserDataChanged by profileViewModel.hasUserDataChanged.collectAsState()

    HandleToast(profileViewModel)

    HandleAlertDialog(profileViewModel)

    if (isShowingForgotPasswordDialog) {
        getAlertDialogDataFor(
            AlertDialogType.ForgotPassword(uiState.email) {
                profileViewModel.showAlertDialog(null)
                profileViewModel.sendPasswordReset()
            }
        ).apply { profileViewModel.showAlertDialog(this) }
        isShowingForgotPasswordDialog = false
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 25.dp)
                ) {
                    IconButton(
                        onClick = onBackPressed,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colorScheme.onPrimary
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .alpha(if (uiState.isLoading) 0.5f else 1f)
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    contentAlignment = Alignment.BottomEnd,
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = uiState.isLoading.not()
                        ) { profileViewModel.onImagePickerShown(true) }
                ) {
                    Image(
                        painter = painterResource(id = uiState.selectedImage),
                        contentDescription = "User Avatar",
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(colorScheme.onPrimary.copy(alpha = 0.90f))
                            .padding(10.dp)
                    )
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Avatar",
                        modifier = Modifier
                            .offset(y = 10.dp)
                            .clip(CircleShape)
                            .background(colorScheme.onPrimary)
                            .padding(8.dp),
                        tint = colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                BaseTextField(
                    text = uiState.username,
                    onValueChanged = profileViewModel::onUsernameChange,
                    placeholder = stringResource(R.string.txt_username),
                    enabled = uiState.isLoading.not()
                )
                BaseTextField(
                    text = uiState.email,
                    placeholder = stringResource(R.string.txt_email),
                    enabled = false
                )

                Text(
                    text = stringResource(R.string.txt_forgot_password),
                    style = typography.labelMedium,
                    color = colorScheme.onPrimary,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (uiState.isLoading.not())
                                isShowingForgotPasswordDialog = true
                        }
                )

                if (hasUserDataChanged) {
                    BaseButton(text = stringResource(R.string.txt_save)) {
                        profileViewModel.saveProfile()
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                BaseButton(
                    text = stringResource(R.string.txt_how_to_play),
                    backgroundColor = colorScheme.onPrimary,
                    textColor = colorScheme.primary,
                    onButtonClicked = {
                        if (uiState.isLoading.not())
                            onHowToPlayClick()
                    }
                )

                BaseButton(
                    text = stringResource(R.string.txt_logout),
                    backgroundColor = colorScheme.primary,
                    modifier = Modifier
                        .border(
                            1.dp,
                            colorScheme.onPrimary,
                            RoundedCornerShape(10.dp)
                        ),
                    onButtonClicked = {
                        if (uiState.isLoading.not()) {
                            getAlertDialogDataFor(
                                AlertDialogType.Logout {
                                    profileViewModel.showAlertDialog(null)
                                    profileViewModel.logout()
                                    onLogout()
                                }
                            ).apply { profileViewModel.showAlertDialog(this) }
                        }
                    }
                )
            }
        }

        if (uiState.isLoading)
            CircularProgressIndicator(color = colorScheme.onPrimary)

        if (isImagePickerShown)
            ImagePickerDialog(
                availableImages = ProfileUiState.availableImages,
                onImageSelected = {
                    profileViewModel.onUserImageChange(it)
                    profileViewModel.onImagePickerShown(false)
                },
                onDismiss = { profileViewModel.onImagePickerShown(false) })
    }
}

@Composable
fun ImagePickerDialog(
    availableImages: List<Int>,
    onImageSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.txt_select_an_image),
                style = typography.titleLarge,
                color = colorScheme.onPrimary
            )
        },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 80.dp),
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(25.dp)
            ) {
                items(availableImages) { id ->
                    Image(
                        painter = painterResource(id = id),
                        contentDescription = null,
                        modifier = Modifier
                            .size(60.dp)
                            .clickable { onImageSelected(id) }
                    )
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
