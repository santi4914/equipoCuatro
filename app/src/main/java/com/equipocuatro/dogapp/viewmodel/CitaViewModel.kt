package com.equipocuatro.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.equipocuatro.dogapp.model.Cita
import com.equipocuatro.dogapp.repository.CitaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CitaViewModel @Inject constructor(
    private val citaRepository: CitaRepository
) : ViewModel() {

    enum class SaveResult { SAVED, IMAGE_ERROR, SAVE_ERROR }

    private val _listCitas = MutableLiveData<MutableList<Cita>>()
    val listCitas: LiveData<MutableList<Cita>> = _listCitas

    private val _progressState = MutableLiveData(false)
    val progressState: LiveData<Boolean> = _progressState

    private val _listRazas = MutableLiveData<MutableList<String>>()
    val listRazas: LiveData<MutableList<String>> = _listRazas

    private val _saveResult = MutableLiveData<SaveResult?>()
    val saveResult: LiveData<SaveResult?> = _saveResult

    private val _deleteResult = MutableLiveData<Boolean?>()
    val deleteResult: LiveData<Boolean?> = _deleteResult

    private val _listError = MutableLiveData(false)
    val listError: LiveData<Boolean> = _listError

    fun saveCita(cita: Cita) {
        if (_progressState.value == true) return
        _progressState.value = true
        viewModelScope.launch {
            try {
                val url = citaRepository.getImagenRaza(cita.raza.trim().lowercase())
                if (url.isBlank()) {
                    _saveResult.value = SaveResult.IMAGE_ERROR
                    return@launch
                }
                citaRepository.saveCita(cita.copy(urlImagen = url))
                _saveResult.value = SaveResult.SAVED
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _saveResult.value = SaveResult.SAVE_ERROR
            } finally {
                _progressState.value = false
            }
        }
    }

    fun consumeSaveResult() { _saveResult.value = null }

    fun getListCitas() {
        viewModelScope.launch {
            _progressState.value = true
            _listError.value = false
            try {
                _listCitas.value = citaRepository.getListCitas()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _listError.value = true
            } finally {
                _progressState.value = false
            }
        }
    }

    fun deleteCita(cita: Cita) {
        if (_progressState.value == true) return
        _progressState.value = true
        viewModelScope.launch {
            try {
                citaRepository.deleteCita(cita)
                _deleteResult.value = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _deleteResult.value = false
            } finally {
                _progressState.value = false
            }
        }
    }

    fun consumeDeleteResult() { _deleteResult.value = null }

    fun getRazas() {
        if (_listRazas.value != null || _progressState.value == true) return
        viewModelScope.launch {
            _progressState.value = true
            try {
                _listRazas.value = citaRepository.getRazas()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _listRazas.value = mutableListOf()
            } finally {
                _progressState.value = false
            }
        }
    }

    fun getImagenRaza(raza: String, urlImagen: (String) -> Unit) {
        viewModelScope.launch {
            _progressState.value = true
            val url = try {
                citaRepository.getImagenRaza(raza)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ""
            } finally {
                _progressState.value = false
            }
            urlImagen(url)
        }
    }


    fun updateCita(cita: Cita, onComplete: (Boolean) -> Unit) {
        if (_progressState.value == true) return
        _progressState.value = true

        viewModelScope.launch {
            val actualizada = try {
                citaRepository.updateCita(cita)
                true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                false
            } finally {
                _progressState.value = false
            }
            onComplete(actualizada)
        }
    }
}
