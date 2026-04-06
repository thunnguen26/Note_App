package com.example.noteapp.domain.repository

import com.example.noteapp.data.model.Note
import com.example.noteapp.utils.Resource
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun getNotes(): Flow<Resource<List<Note>>>
    suspend fun addNote(note: Note): Resource<Unit>
    suspend fun updateNote(note: Note): Resource<Unit>
    suspend fun deleteNote(noteId: String): Resource<Unit>
}
