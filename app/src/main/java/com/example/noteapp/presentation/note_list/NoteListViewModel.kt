package com.example.noteapp.presentation.note_list

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteapp.data.model.Note
import com.example.noteapp.domain.repository.NoteRepository
import com.example.noteapp.utils.Resource
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class NoteListViewModel(
    private val repository: NoteRepository
) : ViewModel() {

    private val _notesState = mutableStateOf<Resource<List<Note>>>(Resource.Loading())
    val notesState: State<Resource<List<Note>>> = _notesState

    // State cho tìm kiếm
    private val _searchQuery = mutableStateOf("")
    val searchQuery: State<String> = _searchQuery

    private var allNotes = listOf<Note>()

    init {
        getNotes()
    }

    private fun getNotes() {
        repository.getNotes().onEach { result ->
            if (result is Resource.Success) {
                allNotes = result.data ?: emptyList()
                filterNotes(_searchQuery.value)
            } else {
                _notesState.value = result
            }
        }.launchIn(viewModelScope)
    }

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
        filterNotes(newQuery)
    }

    private fun filterNotes(query: String) {
        val filteredNotes = if (query.isEmpty()) {
            allNotes
        } else {
            allNotes.filter {
                it.title.contains(query, ignoreCase = true) || 
                it.description.contains(query, ignoreCase = true)
            }
        }
        _notesState.value = Resource.Success(filteredNotes)
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteNote(noteId)
        }
    }
}
