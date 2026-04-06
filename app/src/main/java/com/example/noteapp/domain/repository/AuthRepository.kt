package com.example.noteapp.domain.repository

import com.example.noteapp.data.model.User
import com.example.noteapp.utils.Resource
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun login(email: String, password: String): Flow<Resource<User>>
    fun register(email: String, password: String): Flow<Resource<User>>
    fun logout()
    fun getCurrentUser(): User?
    suspend fun getUserRole(uid: String): String
}
