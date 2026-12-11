package com.clay.homecinema.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clay.homecinema.model.EpisodeSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {
    private val _authScreen = MutableStateFlow<EpisodeSource?>(null)
    val authScreen: StateFlow<EpisodeSource?> = _authScreen

    private val _toast = MutableStateFlow<String?>(null)
    val toast: StateFlow<String?> = _toast

    private val uiScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    fun showAuth(source: EpisodeSource) {
        _authScreen.value = source
    }

    fun dismissAuth() {
        _authScreen.value = null
    }

    fun showToast(message: String) {
        _toast.value = message
        uiScope.launch {
            kotlinx.coroutines.delay(3000)
            if (_toast.value == message) {
                _toast.value = null
            }
        }
    }
}