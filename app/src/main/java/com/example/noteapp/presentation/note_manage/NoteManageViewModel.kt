package com.example.noteapp.presentation.note_manage

import android.net.Uri
import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteapp.data.model.Note
import com.example.noteapp.domain.repository.NoteRepository
import com.example.noteapp.domain.repository.StorageRepository
import com.example.noteapp.utils.Resource
import kotlinx.coroutines.launch

class NoteManageViewModel(
    private val noteRepository: NoteRepository,
    private val storageRepository: StorageRepository
) : ViewModel() {

    private val _noteState = mutableStateOf<Resource<Note>?>(null)
    val noteState: State<Resource<Note>?> = _noteState

    private val _manageStatus = mutableStateOf<Resource<Unit>?>(null)
    val manageStatus: State<Resource<Unit>?> = _manageStatus

    fun resetStatus() {
        _manageStatus.value = null
        _noteState.value = null
    }

    fun getNoteById(id: String) {
        viewModelScope.launch {
            _noteState.value = Resource.Loading()
            noteRepository.getNotes().collect { resource ->
                if (resource is Resource.Success) {
                    val note = resource.data?.find { it.id == id }
                    if (note != null) {
                        _noteState.value = Resource.Success(note)
                    }
                }
            }
        }
    }

    fun saveNote(id: String?, title: String, description: String, imageUri: Uri?) {
        viewModelScope.launch {
            _manageStatus.value = Resource.Loading()
            
            var imageUrl = ""

            // CHỈ UPLOAD NẾU CÓ URI MỚI (Từ bộ nhớ máy)
            if (imageUri != null) {
                val uploadResult = storageRepository.uploadFile(imageUri)
                if (uploadResult is Resource.Success) {
                    imageUrl = uploadResult.data ?: ""
                } else {
                    _manageStatus.value = Resource.Error(uploadResult.message ?: "Lỗi upload ảnh")
                    return@launch
                }
            } else {
                // Nếu không chọn ảnh mới, lấy lại URL ảnh cũ
                imageUrl = (noteState.value as? Resource.Success)?.data?.file ?: ""
            }

            val note = Note(
                id = id ?: "",
                title = title,
                description = description,
                file = imageUrl
            )

            val result = if (id == null) {
                noteRepository.addNote(note)
            } else {
                noteRepository.updateNote(note)
            }
            _manageStatus.value = result
        }
    }
}
