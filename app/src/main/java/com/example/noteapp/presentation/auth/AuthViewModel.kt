package com.example.noteapp.presentation.auth

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteapp.data.model.User
import com.example.noteapp.domain.repository.AuthRepository
import com.example.noteapp.utils.Resource
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _authState = mutableStateOf<Resource<User>?>(null)
    val authState: State<Resource<User>?> = _authState

    private val _currentUser = mutableStateOf(repository.getCurrentUser())
    val currentUser: State<User?> = _currentUser

    fun login(email: String, password: String) {
        repository.login(email, password).onEach { result ->
            _authState.value = result
            if (result is Resource.Success) {
                _currentUser.value = result.data
            }
        }.launchIn(viewModelScope)
    }

    fun register(email: String, password: String) {
        repository.register(email, password).onEach { result ->
            _authState.value = result
            if (result is Resource.Success) {
                _currentUser.value = result.data
            }
        }.launchIn(viewModelScope)
    }

    fun logout() {
        repository.logout()
        _currentUser.value = null
        _authState.value = null
    }
}
