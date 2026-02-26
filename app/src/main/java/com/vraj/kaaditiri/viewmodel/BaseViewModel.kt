package com.vraj.kaaditiri.viewmodel

import androidx.lifecycle.ViewModel
import com.vraj.kaaditiri.ui.model.AlertDialogData
import com.vraj.kaaditiri.util.AppToast
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

abstract class BaseViewModel : ViewModel() {

    private val _toastMessage = MutableStateFlow<AppToast>(AppToast.Nothing)
    val toastMessage: StateFlow<AppToast> = _toastMessage.asStateFlow()

    private val _showAlertDialog = MutableStateFlow<AlertDialogData?>(null)
    val showAlertDialog = _showAlertDialog.asStateFlow()

    fun showToast(appToast: AppToast) {
        _toastMessage.value = appToast
    }

    fun onToastMessageShown() {
        _toastMessage.value = AppToast.Nothing
    }

    fun showAlertDialog(alertDialogData: AlertDialogData?) {
        _showAlertDialog.value = alertDialogData
    }

    protected fun onFailure(throwable: Throwable) {
        showToast(AppToast.Message(throwable.message ?: "An unknown error occurred"))
    }
}