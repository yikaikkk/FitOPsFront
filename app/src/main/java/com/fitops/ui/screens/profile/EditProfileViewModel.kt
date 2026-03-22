package com.fitops.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitops.data.repositories.UserRepositoryImpl
import com.fitops.domain.entities.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EditProfileUiState(
    val userId: Long = 1,
    val userName: String = "",
    val gender: String = "",
    val age: String = "",
    val height: String = "",
    val weight: String = "",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val error: String? = null
)

class EditProfileViewModel(
    private val userRepository: UserRepositoryImpl
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    init {
        loadUserProfile()
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                val user = userRepository.getFirstUser()
                if (user != null) {
                    _uiState.value = _uiState.value.copy(
                        userId = user.id,
                        userName = user.name,
                        gender = user.gender ?: "",
                        age = user.age?.toString() ?: "",
                        height = user.height?.toString() ?: "",
                        weight = user.weight?.toString() ?: "",
                        isLoading = false,
                        error = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        userName = "健身达人",
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "加载失败: ${e.message}"
                )
            }
        }
    }

    fun updateUserName(name: String) {
        _uiState.value = _uiState.value.copy(userName = name)
    }

    fun updateGender(gender: String) {
        _uiState.value = _uiState.value.copy(gender = gender)
    }

    fun updateAge(age: String) {
        if (age.isEmpty() || age.all { it.isDigit() }) {
            _uiState.value = _uiState.value.copy(age = age)
        }
    }

    fun updateHeight(height: String) {
        if (height.isEmpty() || height.all { it.isDigit() }) {
            _uiState.value = _uiState.value.copy(height = height)
        }
    }

    fun updateWeight(weight: String) {
        if (weight.isEmpty() || weight.matches(Regex("^\\d*\\.?\\d*$"))) {
            _uiState.value = _uiState.value.copy(weight = weight)
        }
    }

    fun saveProfile() {
        val state = _uiState.value

        if (state.userName.isBlank()) {
            _uiState.value = state.copy(error = "用户名不能为空")
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(isSaving = true, error = null)

            try {
                val user = User(
                    id = state.userId,
                    name = state.userName,
                    email = "user@fitops.com",
                    gender = state.gender.ifBlank { null },
                    age = state.age.toIntOrNull(),
                    height = state.height.toIntOrNull(),
                    weight = state.weight.toDoubleOrNull()
                )

                userRepository.createOrUpdateUser(user)
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    saveSuccess = true
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    error = "保存失败: ${e.message}"
                )
            }
        }
    }

    fun resetSaveState() {
        _uiState.value = _uiState.value.copy(saveSuccess = false)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
