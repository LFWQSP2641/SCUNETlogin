package com.lfwqsp2641.scunet_login.viewmodel

import android.app.Application
import androidx.annotation.StringRes
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lfwqsp2641.scunet_login.R
import com.lfwqsp2641.scunet_login.data.dto.Account
import com.lfwqsp2641.scunet_login.data.enums.ServiceType
import com.lfwqsp2641.scunet_login.data.utils.configDataStore
import com.lfwqsp2641.scunet_login.ui.model.ServiceDisplay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.UUID

class AccountEditorViewModel(application: Application) : AndroidViewModel(application) {
    private val dataStore = application.configDataStore

    var initialAccount = Account(
        id = "",
        remark = "",
        username = "",
        password = "",
        service = ServiceType.EduNet.code
    )
    val remarkState = TextFieldState()
    val usernameState = TextFieldState()
    val passwordState = TextFieldState()
    private val _serviceIndexState = MutableStateFlow(0)
    val serviceIndexState = _serviceIndexState.asStateFlow()

    private val _fieldErrors = MutableStateFlow(AccountFieldErrors())
    val fieldErrors = _fieldErrors.asStateFlow()

    private val _canSave = MutableStateFlow(false)
    val canSave = _canSave.asStateFlow()

    private val _saveSuccess = MutableSharedFlow<Unit>()
    val saveSuccess = _saveSuccess.asSharedFlow()

    private val touchedFields = mutableSetOf<AccountField>()
    private var submitAttempted = false

    init {
        viewModelScope.launch {
            combine(
                snapshotFlow { remarkState.text.toString() },
                snapshotFlow { usernameState.text.toString() },
                snapshotFlow { passwordState.text.toString() },
                _serviceIndexState,
            ) { _, _, _, _ -> Unit }
                .collect {
                    refreshValidation()
                }
        }
    }

    private fun computeErrors(): AccountFieldErrors {
        return AccountFieldErrors(
            remarkError = if (remarkState.text.isBlank()) R.string.error_remark_required else null,
            usernameError = if (usernameState.text.isBlank()) R.string.error_username_required else null,
            passwordError = if (passwordState.text.isBlank()) R.string.error_password_required else null,
            serviceError = if (serviceIndexState.value !in ServiceDisplay.entries.indices)
                R.string.error_service_required else null
        )
    }

    private fun refreshValidation() {
        val allErrors = computeErrors()
        _canSave.value = !allErrors.hasErrors
        _fieldErrors.value = allErrors.visibleFor(touchedFields, submitAttempted)
    }

    fun setServiceIndex(index: Int) {
        _serviceIndexState.value = index
        touchedFields.add(AccountField.Service)
        refreshValidation()
    }

    fun loadAccount(id: String) {
        viewModelScope.launch {
            dataStore.data.firstOrNull()?.accounts?.find { it.id == id }?.let { found ->
                initialAccount = found
                remarkState.setTextAndPlaceCursorAtEnd(found.remark)
                usernameState.setTextAndPlaceCursorAtEnd(found.username)
                passwordState.setTextAndPlaceCursorAtEnd(found.password)
                _serviceIndexState.value =
                    ServiceDisplay.entries.indexOfFirst { it.serviceType.code == found.service }
                touchedFields.clear()
                submitAttempted = false
                refreshValidation()
            }
        }
    }

    fun save() {
        viewModelScope.launch {
            submitAttempted = true
            refreshValidation()
            if (!_canSave.value) return@launch

            val currentAccount = initialAccount.copy(
                remark = remarkState.text.toString(),
                username = usernameState.text.toString(),
                password = passwordState.text.toString(),
                service = ServiceDisplay.entries.elementAtOrNull(_serviceIndexState.value)?.serviceType?.code
                    ?: ServiceType.EduNet.code
            )
            dataStore.updateData { config ->
                val newList = config.accounts.toMutableList()
                val index = newList.indexOfFirst { it.id == currentAccount.id }

                if (index != -1) {
                    newList[index] = currentAccount
                } else {
                    newList.add(currentAccount.copy(id = UUID.randomUUID().toString()))
                }
                config.copy(accounts = newList)
            }
            _saveSuccess.emit(Unit)
        }
    }
}

enum class AccountField {
    Remark,
    Service,
    Username,
    Password
}

data class AccountFieldErrors(
    @field:StringRes val remarkError: Int? = null,
    @field:StringRes val serviceError: Int? = null,
    @field:StringRes val usernameError: Int? = null,
    @field:StringRes val passwordError: Int? = null,
) {
    val hasErrors: Boolean
        get() = remarkError != null || serviceError != null || usernameError != null || passwordError != null

    fun visibleFor(touched: Set<AccountField>, submitAttempted: Boolean): AccountFieldErrors {
        val showRemark = submitAttempted || AccountField.Remark in touched
        val showService = submitAttempted || AccountField.Service in touched
        val showUsername = submitAttempted || AccountField.Username in touched
        val showPassword = submitAttempted || AccountField.Password in touched

        return AccountFieldErrors(
            remarkError = if (showRemark) remarkError else null,
            serviceError = if (showService) serviceError else null,
            usernameError = if (showUsername) usernameError else null,
            passwordError = if (showPassword) passwordError else null
        )
    }
}