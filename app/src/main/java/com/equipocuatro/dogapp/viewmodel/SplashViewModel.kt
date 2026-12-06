package com.equipocuatro.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor() : ViewModel() {

    private val _irAlLogin = MutableLiveData(false)
    val irAlLogin: LiveData<Boolean> = _irAlLogin

    private var esperaIniciada = false

    // La espera vive en el ViewModel para que no vuelva a empezar al girar el celular
    fun iniciarEspera() {
        if (esperaIniciada) return
        esperaIniciada = true
        viewModelScope.launch {
            delay(DURACION_SPLASH)
            _irAlLogin.value = true
        }
    }

    companion object {
        const val DURACION_SPLASH = 5000L
    }
}
