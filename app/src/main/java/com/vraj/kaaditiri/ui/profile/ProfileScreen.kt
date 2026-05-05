package com.vraj.kaaditiri.ui.profile

import android.speech.tts.Voice
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.HandleAlertDialog
import com.vraj.kaaditiri.ui.HandleToast
import com.vraj.kaaditiri.ui.OnPrimarySolidButton
import com.vraj.kaaditiri.ui.OnPrimaryStrokeButton
import com.vraj.kaaditiri.ui.base.BaseButton
import com.vraj.kaaditiri.ui.base.BaseTextField
import com.vraj.kaaditiri.ui.getAlertDialogDataFor
import com.vraj.kaaditiri.ui.model.ProfileUiState
import com.vraj.kaaditiri.util.AlertDialogType
import com.vraj.kaaditiri.viewmodel.ProfileViewModel

@Suppress("AssignedValueIsNeverRead")
@Composable
fun ProfileScreen(
    profileViewModel: ProfileViewModel,
    onLogout: () -> Unit,
    onHowToPlayClick: () -> Unit
) {
    var isShowingForgotPasswordDialog by remember { mutableStateOf(false) }
    val uiState by profileViewModel.uiState.collectAsState()
    val isImagePickerShown by profileViewModel.isImagePickerShown.collectAsState()
    val hasUserDataChanged by profileViewModel.hasUserDataChanged.collectAsState()
    val hasVoiceCommsEnabled by profileViewModel.hasVoiceCommsEnabled.collectAsState()
    val voiceLanguage by profileViewModel.voiceLanguage.collectAsState()
    val availableVoices by profileViewModel.availableVoices.collectAsState()
    val voiceName by profileViewModel.voiceName.collectAsState()

    LaunchedEffect(Unit) {
        profileViewModel.loadCurrentUser()
    }
    LaunchedEffect(voiceLanguage) {
        profileViewModel.loadAvailableVoices()
    }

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

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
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
            }

            item {
                BaseTextField(
                    text = uiState.username,
                    onValueChanged = profileViewModel::onUsernameChange,
                    placeholder = stringResource(R.string.txt_username),
                    enabled = uiState.isLoading.not(),
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            item {
                BaseTextField(
                    text = uiState.email,
                    placeholder = stringResource(R.string.txt_email),
                    enabled = false
                )
            }

            item {
                Text(
                    text = stringResource(R.string.txt_reset_password),
                    style = typography.labelMedium,
                    color = colorScheme.onPrimary,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = !uiState.isLoading
                        ) {
                            if (uiState.isLoading.not())
                                isShowingForgotPasswordDialog = true
                        }
                )
            }

            if (hasUserDataChanged) {
                item {
                    BaseButton(
                        text = stringResource(R.string.txt_save),
                        enabled = !uiState.isLoading,
                        isLoading = uiState.isLoading
                    ) {
                        profileViewModel.saveProfile()
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.txt_voice_comms),
                        style = typography.titleMedium,
                        color = colorScheme.onPrimary
                    )

                    Switch(
                        checked = hasVoiceCommsEnabled,
                        enabled = !uiState.isLoading,
                        colors = SwitchDefaults.colors(
                            uncheckedThumbColor = colorScheme.primary,
                            checkedThumbColor = colorScheme.primary,
                            uncheckedTrackColor = colorScheme.background,
                            checkedTrackColor = colorScheme.onPrimary
                        ),
                        onCheckedChange = { profileViewModel.setVoiceCommsEnabled(it) }
                    )
                }
            }

            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    AnimatedVisibility(visible = hasVoiceCommsEnabled) {
                        LanguageSelector(
                            selectedLanguage = voiceLanguage,
                            enabled = !uiState.isLoading,
                            onLanguageSelected = profileViewModel::setVoiceLanguage
                        )
                    }

                    AnimatedVisibility(visible = hasVoiceCommsEnabled && availableVoices.isNotEmpty()) {
                        VoiceSelector(
                            voices = availableVoices,
                            selectedVoiceName = voiceName,
                            enabled = !uiState.isLoading,
                            onVoiceSelected = { voice, playTestMessage ->
                                if (!playTestMessage) {
                                    profileViewModel.setVoice(voice)
                                    return@VoiceSelector
                                }
                                profileViewModel.setVoiceAndPlayTestMessage(
                                    voice = voice,
                                    message = stringResource(R.string.txt_test_voice_message)
                                )
                            }
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OnPrimarySolidButton(
                        text = stringResource(R.string.txt_how_to_play),
                        enabled = !uiState.isLoading,
                        onButtonClicked = {
                            if (uiState.isLoading.not())
                                onHowToPlayClick()
                        }
                    )

                    OnPrimaryStrokeButton(
                        text = stringResource(R.string.txt_logout),
                        enabled = !uiState.isLoading,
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

                    OnPrimaryStrokeButton(
                        text = stringResource(R.string.txt_delete_account),
                        enabled = !uiState.isLoading,
                        onButtonClicked = {
                            if (uiState.isLoading.not()) {
                                getAlertDialogDataFor(
                                    AlertDialogType.DeleteAccount(uiState.email) {
                                        profileViewModel.showAlertDialog(null)
                                        profileViewModel.deleteAccount()
                                    }
                                ).apply { profileViewModel.showAlertDialog(this) }
                            }
                        }
                    )
                }
            }
        }
    }

    if (uiState.isLoading && !hasUserDataChanged)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize(),
            content = { CircularProgressIndicator(color = colorScheme.onPrimary) }
        )

    if (isImagePickerShown)
        ImagePickerDialog(
            availableImages = ProfileUiState.availableImages,
            onImageSelected = {
                profileViewModel.onUserImageChange(it)
                profileViewModel.onImagePickerShown(false)
            },
            onDismiss = { profileViewModel.onImagePickerShown(false) })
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

@Composable
private fun LanguageSelector(
    modifier: Modifier = Modifier,
    selectedLanguage: String,
    enabled: Boolean = true,
    onLanguageSelected: (String) -> Unit
) {
    val languages = listOf(
        "en" to "English (US)",
        "en-GB" to "English (UK)",
        "gu" to "ગુજરાતી",
        "hi" to "हिन्दी"
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(R.string.txt_language),
            style = typography.titleMedium,
            color = colorScheme.onPrimary
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(languages, key = { it.first }) { (code, label) ->
                val isSelected = selectedLanguage == code

                Text(
                    text = label,
                    modifier = Modifier
                        .border(
                            1.dp,
                            if (isSelected)
                                colorScheme.onPrimary
                            else colorScheme.onPrimary.copy(0.3f),
                            RoundedCornerShape(8.dp)
                        )
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isSelected)
                                colorScheme.onPrimary.copy(0.2f)
                            else Color.Transparent
                        )
                        .clickable(enabled = enabled) { onLanguageSelected(code) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    style = typography.labelMedium,
                    color = colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
private fun VoiceSelector(
    modifier: Modifier = Modifier,
    voices: List<Voice>,
    selectedVoiceName: String,
    enabled: Boolean = true,
    onVoiceSelected: @Composable (Voice, Boolean) -> Unit
) {
    val triggerVoiceSelection = remember { mutableIntStateOf(-1) }

    if (selectedVoiceName.isBlank()) {
        val voice = voices.firstOrNull() ?: return
        onVoiceSelected(voice, false)
    }

    if (triggerVoiceSelection.intValue > -1) {
        val voice = voices.getOrNull(triggerVoiceSelection.intValue) ?: return
        onVoiceSelected(voice, true)
        triggerVoiceSelection.intValue = -1
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(R.string.txt_select_character_voice),
            style = typography.titleMedium,
            color = colorScheme.onPrimary
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(voices) { index, voice ->
                val isSelected = selectedVoiceName == voice.name

                Box(
                    modifier = Modifier
                        .border(
                            1.dp,
                            if (isSelected)
                                colorScheme.onPrimary
                            else colorScheme.onPrimary.copy(0.3f),
                            RoundedCornerShape(8.dp)
                        )
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isSelected)
                                colorScheme.onPrimary.copy(0.2f)
                            else Color.Transparent
                        )
                        .clickable(enabled = enabled) { triggerVoiceSelection.intValue = index }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.txt_voice_type, voices.indexOf(voice) + 1),
                        style = typography.labelMedium,
                        color = colorScheme.onPrimary
                    )
                }
            }
        }
    }
}
