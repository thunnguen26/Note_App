package com.example.noteapp.domain.repository

import android.net.Uri
import com.example.noteapp.utils.Resource

interface StorageRepository {
    suspend fun uploadFile(uri: Uri): Resource<String>
}
