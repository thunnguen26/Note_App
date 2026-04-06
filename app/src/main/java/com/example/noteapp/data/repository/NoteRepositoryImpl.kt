package com.example.noteapp.data.repository

import com.example.noteapp.data.model.Note
import com.example.noteapp.domain.repository.NoteRepository
import com.example.noteapp.utils.Constants.NOTES_COLLECTION
import com.example.noteapp.utils.Resource
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class NoteRepositoryImpl(
    private val firestore: FirebaseFirestore
) : NoteRepository {

    override fun getNotes(): Flow<Resource<List<Note>>> = callbackFlow {
        trySend(Resource.Loading())
        val subscription = firestore.collection(NOTES_COLLECTION)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Unknown error"))
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val notes = snapshot.toObjects(Note::class.java)
                    trySend(Resource.Success(notes))
                }
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun addNote(note: Note): Resource<Unit> {
        return try {
            val docRef = firestore.collection(NOTES_COLLECTION).document()
            val newNote = note.copy(id = docRef.id)
            docRef.set(newNote).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error adding note")
        }
    }

    override suspend fun updateNote(note: Note): Resource<Unit> {
        return try {
            firestore.collection(NOTES_COLLECTION).document(note.id).set(note).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error updating note")
        }
    }

    override suspend fun deleteNote(noteId: String): Resource<Unit> {
        return try {
            firestore.collection(NOTES_COLLECTION).document(noteId).delete().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error deleting note")
        }
    }
}
