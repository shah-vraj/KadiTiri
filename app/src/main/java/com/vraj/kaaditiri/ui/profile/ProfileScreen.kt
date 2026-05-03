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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import com.vraj.kaaditiri.ui.base.BaseTextField
import com.vraj.kaaditiri.ui.base.KtButton
import com.vraj.kaaditiri.ui.base.KtButtonVariant
import com.vraj.kaaditiri.ui.getAlertDialogDataFor
import com.vraj.kaaditiri.ui.model.ProfileUiState
import com.vraj.kaaditiri.ui.theme.KtAccent
import com.vraj.kaaditiri.ui.theme.KtBg
import com.vraj.kaaditiri.ui.theme.KtBorder
import com.vraj.kaaditiri.ui.theme.KtOnBg
import com.vraj.kaaditiri.ui.theme.KtOnBgMuted
import com.vraj.kaaditiri.ui.theme.KtSurface
import com.vraj.kaaditiri.ui.theme.KtSurface2
import com.vraj.kaaditiri.ui.theme.KtType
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
    var isShowingLogoutDialog by remember { mutableStateOf(false) }
    val uiState by profileViewModel.uiState.collectAsState()
    val isImagePickerShown by profileViewModel.isImagePickerShown.collectAsState()
    val hasUserDataChanged by profileViewModel.hasUserDataChanged.collectAsState()
    val hasVoiceCommsEnabled by profileViewModel.hasVoiceCommsEnabled.collectAsState()
    val voiceLanguage by profileViewModel.voiceLanguage.collectAsState()
    val availableVoices by profileViewModel.availableVoices.collectAsState()
    val voiceName by profileViewModel.voiceName.collectAsState()

    LaunchedEffect(Unit) { profileViewModel.loadCurrentUser() }
    LaunchedEffect(voiceLanguage) { profileViewModel.loadAvailableVoices() }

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

    if (isShowingLogoutDialog) {
        getAlertDialogDataFor(
            AlertDialogType.Logout {
                profileViewModel.showAlertDialog(null)
                profileViewModel.logout()
                onLogout()
            }
        ).apply { profileViewModel.showAlertDialog(this) }
        isShowingLogoutDialog = false
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Header(onLogoutClick = { isShowingLogoutDialog = true }) }

        item {
            ProfileCard(
                avatarRes = uiState.selectedImage,
                isLoading = uiState.isLoading,
                onAvatarClick = { profileViewModel.onImagePickerShown(true) },
                username = uiState.username,
                onUsernameChange = profileViewModel::onUsernameChange,
                email = uiState.email
            )
        }

        item {
            Text(
                text = stringResource(R.string.txt_reset_password),
                style = KtType.bodyBold,
                color = KtAccent,
                textAlign = TextAlign.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        enabled = !uiState.isLoading
                    ) { isShowingForgotPasswordDialog = true }
                    .padding(end = 4.dp)
            )
        }

        if (hasUserDataChanged) {
            item {
                KtButton(
                    text = stringResource(R.string.txt_save),
                    onClick = { profileViewModel.saveProfile() },
                    enabled = !uiState.isLoading,
                    isLoading = uiState.isLoading
                )
            }
        }

        item {
            VoiceSection(
                hasVoiceCommsEnabled = hasVoiceCommsEnabled,
                onToggle = profileViewModel::setVoiceCommsEnabled,
                isLoading = uiState.isLoading,
                voiceLanguage = voiceLanguage,
                onLanguageSelected = profileViewModel::setVoiceLanguage,
                availableVoices = availableVoices,
                selectedVoiceName = voiceName,
                onVoiceSelected = { v, play ->
                    if (!play) profileViewModel.setVoice(v)
                    else profileViewModel.setVoiceAndPlayTestMessage(
                        voice = v,
                        message = "Hello!"
                    )
                }
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                KtButton(
                    text = stringResource(R.string.txt_how_to_play),
                    onClick = { if (!uiState.isLoading) onHowToPlayClick() },
                    enabled = !uiState.isLoading,
                    variant = KtButtonVariant.Primary
                )
                KtButton(
                    text = stringResource(R.string.txt_logout),
                    onClick = { if (!uiState.isLoading) isShowingLogoutDialog = true },
                    enabled = !uiState.isLoading,
                    variant = KtButtonVariant.Secondary
                )
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }

    if (uiState.isLoading && !hasUserDataChanged) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize().background(KtBg.copy(alpha = 0.4f))
        ) {
            CircularProgressIndicator(color = KtAccent)
        }
    }

    if (isImagePickerShown) {
        ImagePickerDialog(
            availableImages = ProfileUiState.availableImages,
            onImageSelected = {
                profileViewModel.onUserImageChange(it)
                profileViewModel.onImagePickerShown(false)
            },
            onDismiss = { profileViewModel.onImagePickerShown(false) }
        )
    }
}

@Composable
private fun Header(onLogoutClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(R.string.txt_profile),
            style = KtType.h3,
            color = KtOnBg
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(KtSurface)
                .border(1.dp, KtBorder, CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onLogoutClick
                )
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = "Logout",
                tint = KtOnBg,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ProfileCard(
    avatarRes: Int,
    isLoading: Boolean,
    onAvatarClick: () -> Unit,
    username: String,
    onUsernameChange: (String) -> Unit,
    email: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(KtSurface)
            .border(1.dp, KtBorder, RoundedCornerShape(20.dp))
            .padding(20.dp)
    ) {
        Box(
            contentAlignment = Alignment.BottomEnd,
            modifier = Modifier
                .size(96.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = !isLoading,
                    onClick = onAvatarClick
                )
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(KtSurface2)
                    .border(2.dp, KtAccent, CircleShape)
            ) {
                Image(
                    painter = painterResource(id = avatarRes),
                    contentDescription = "Avatar",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .padding(8.dp)
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset(x = 4.dp, y = 4.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(KtAccent)
                    .border(2.dp, KtSurface, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = KtOnBg,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            BaseTextField(
                text = username,
                onValueChanged = onUsernameChange,
                placeholder = stringResource(R.string.txt_username),
                enabled = !isLoading
            )
            BaseTextField(
                text = email,
                placeholder = stringResource(R.string.txt_email),
                enabled = false
            )
        }
    }
}

@Composable
private fun VoiceSection(
    hasVoiceCommsEnabled: Boolean,
    onToggle: (Boolean) -> Unit,
    isLoading: Boolean,
    voiceLanguage: String,
    onLanguageSelected: (String) -> Unit,
    availableVoices: List<Voice>,
    selectedVoiceName: String,
    onVoiceSelected: @Composable (Voice, Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.txt_voice_comms),
            style = KtType.bodyBold,
            color = KtOnBg
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(KtSurface)
                .border(1.dp, KtBorder, RoundedCornerShape(14.dp))
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.txt_voice_comms),
                    style = KtType.body,
                    color = KtOnBgMuted
                )
                Switch(
                    checked = hasVoiceCommsEnabled,
                    enabled = !isLoading,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = KtOnBg,
                        checkedTrackColor = KtAccent,
                        uncheckedThumbColor = KtOnBg,
                        uncheckedTrackColor = KtSurface2
                    ),
                    onCheckedChange = onToggle
                )
            }

            AnimatedVisibility(visible = hasVoiceCommsEnabled) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LanguageSelector(
                        selectedLanguage = voiceLanguage,
                        enabled = !isLoading,
                        onLanguageSelected = onLanguageSelected
                    )
                    if (availableVoices.isNotEmpty()) {
                        VoiceSelector(
                            voices = availableVoices,
                            selectedVoiceName = selectedVoiceName,
                            enabled = !isLoading,
                            onVoiceSelected = onVoiceSelected
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageSelector(
    selectedLanguage: String,
    enabled: Boolean,
    onLanguageSelected: (String) -> Unit
) {
    val languages = listOf(
        "en" to "English (US)",
        "en-GB" to "English (UK)",
        "gu" to "ગુજરાતી",
        "hi" to "हिन्दी"
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.txt_language),
            style = KtType.body,
            color = KtOnBgMuted
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(languages, key = { it.first }) { (code, label) ->
                Chip(
                    text = label,
                    selected = code == selectedLanguage,
                    enabled = enabled,
                    onClick = { onLanguageSelected(code) }
                )
            }
        }
    }
}

@Composable
private fun VoiceSelector(
    voices: List<Voice>,
    selectedVoiceName: String,
    enabled: Boolean,
    onVoiceSelected: @Composable (Voice, Boolean) -> Unit
) {
    val triggerVoiceSelection = remember { mutableIntStateOf(-1) }

    if (selectedVoiceName.isBlank()) {
        val v = voices.firstOrNull() ?: return
        onVoiceSelected(v, false)
    }

    if (triggerVoiceSelection.intValue > -1) {
        val v = voices.getOrNull(triggerVoiceSelection.intValue) ?: return
        onVoiceSelected(v, true)
        triggerVoiceSelection.intValue = -1
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.txt_select_character_voice),
            style = KtType.body,
            color = KtOnBgMuted
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(voices) { index, voice ->
                Chip(
                    text = stringResource(R.string.txt_voice_type, voices.indexOf(voice) + 1),
                    selected = selectedVoiceName == voice.name,
                    enabled = enabled,
                    onClick = { triggerVoiceSelection.intValue = index }
                )
            }
        }
    }
}

@Composable
private fun Chip(
    text: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) KtAccent.copy(alpha = 0.18f) else KtSurface2
    val border = if (selected) KtAccent else KtBorder
    val textColor = if (selected) KtAccent else KtOnBg
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(999.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(text = text, style = KtType.bodyBold, color = textColor)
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
        containerColor = KtSurface,
        textContentColor = KtOnBg,
        titleContentColor = KtOnBg,
        title = {
            Text(
                text = stringResource(R.string.txt_select_an_image),
                style = KtType.h3,
                color = KtOnBg
            )
        },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 80.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(availableImages) { id ->
                    Image(
                        painter = painterResource(id = id),
                        contentDescription = null,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(KtSurface2)
                            .clickable { onImageSelected(id) }
                            .padding(6.dp)
                    )
                }
            }
        },
        confirmButton = {
            KtButton(
                text = stringResource(R.string.txt_cancel),
                onClick = { onDismiss() },
                variant = KtButtonVariant.Secondary
            )
        }
    )
}
