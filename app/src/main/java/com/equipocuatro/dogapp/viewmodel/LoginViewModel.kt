package com.equipocuatro.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.equipocuatro.dogapp.model.UserRequest
import com.equipocuatro.dogapp.model.UserResponse
import com.equipocuatro.dogapp.repository.LoginRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginRepository: LoginRepository
) : ViewModel() {

    private val _isRegister = MutableLiveData<UserResponse?>()
    val isRegister: LiveData<UserResponse?> = _isRegister

    private val _isLogin = MutableLiveData<Boolean?>()
    val isLogin: LiveData<Boolean?> = _isLogin

    private val _progressState = MutableLiveData(false)
    val progressState: LiveData<Boolean> = _progressState

    fun registerUser(userRequest: UserRequest) {
        viewModelScope.launch {
            _progressState.value = true
            _isRegister.value = loginRepository.registerUser(userRequest)
            _progressState.value = false
        }
    }

    fun loginUser(email: String, password: String) {
        viewModelScope.launch {
            _progressState.value = true
            _isLogin.value = loginRepository.loginUser(email, password)
            _progressState.value = false
        }
    }

    fun camposLlenos(email: String, password: String): Boolean {
        return email.isNotEmpty() && password.isNotEmpty()
    }

    // Evita que el Toast o la navegacion se repitan al recrear la vista (p. ej. al girar)
    fun resultadoMostrado() {
        _isLogin.value = null
        _isRegister.value = null
    }
}
