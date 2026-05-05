package com.vraj.kaaditiri.ui

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vraj.kaaditiri.R
import com.vraj.kaaditiri.ui.base.BaseButton
import com.vraj.kaaditiri.ui.base.BaseConfirmationDialog
import com.vraj.kaaditiri.ui.model.AlertDialogData
import com.vraj.kaaditiri.util.AlertDialogType
import com.vraj.kaaditiri.util.AppToast
import com.vraj.kaaditiri.viewmodel.BaseViewModel

@Composable
fun HandleToast(viewModel: BaseViewModel, length: Int = Toast.LENGTH_SHORT) {
    val context = LocalContext.current
    val appToast by viewModel.toastMessage.collectAsState()

    when (val toast = appToast) {
        is AppToast.StringResource ->
            Toast.makeText(context, stringResource(toast.id), length).show()

        is AppToast.Message ->
            Toast.makeText(context, toast.message, length).show()

        is AppToast.Nothing -> {}
    }.also { viewModel.onToastMessageShown() }
}

@Composable
fun HandleAlertDialog(viewModel: BaseViewModel) {
    val alertDialogData by viewModel.showAlertDialog.collectAsState()

    alertDialogData?.let {
        BaseConfirmationDialog(
            title = it.title,
            message = it.message,
            subMessage = it.subMessage,
            onConfirm = { it.onConfirmAction() },
            onCancel = { viewModel.showAlertDialog(null) }
        )
    }
}

@Composable
fun getAlertDialogDataFor(type: AlertDialogType): AlertDialogData = when (type) {
    is AlertDialogType.JoinRoom -> AlertDialogData(
        title = stringResource(R.string.txt_join_room_title),
        message = stringResource(R.string.txt_join_room_message),
        subMessage = stringResource(
            R.string.txt_join_room_sub_message,
            type.roomCode
        ),
        onConfirmAction = type.onJoin
    )

    is AlertDialogType.Logout -> AlertDialogData(
        title = stringResource(R.string.txt_log_out_title),
        message = stringResource(R.string.txt_log_out_message),
        subMessage = "",
        onConfirmAction = type.onLogout
    )

    is AlertDialogType.ForgotPassword -> AlertDialogData(
        title = stringResource(R.string.txt_forgot_password),
        message = stringResource(R.string.txt_forgot_password_dialog_message),
        subMessage = type.email,
        onConfirmAction = type.onForgotPassword
    )

    is AlertDialogType.DeleteAccount -> AlertDialogData(
        title = stringResource(R.string.txt_delete_account),
        message = stringResource(R.string.txt_delete_account_message),
        subMessage = type.email,
        onConfirmAction = type.onDeleteAccount
    )
}

@Composable
fun OnPrimarySolidButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    onButtonClicked: @Composable () -> Unit
) {
    BaseButton(
        text = text,
        backgroundColor = colorScheme.onPrimary,
        textColor = colorScheme.primary,
        modifier = modifier,
        enabled = enabled,
        isLoading = isLoading,
        onButtonClicked = onButtonClicked
    )
}

@Composable
fun OnPrimaryStrokeButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    onButtonClicked: @Composable () -> Unit
) {
    BaseButton(
        text = text,
        backgroundColor = colorScheme.primary,
        textColor = colorScheme.onPrimary,
        modifier = modifier
            .border(1.dp, colorScheme.onPrimary, RoundedCornerShape(10.dp)),
        enabled = enabled,
        isLoading = isLoading,
        onButtonClicked = onButtonClicked
    )
}
