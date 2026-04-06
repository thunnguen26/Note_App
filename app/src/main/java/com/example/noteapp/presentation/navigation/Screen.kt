package com.example.noteapp.presentation.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login_screen")
    object Register : Screen("register_screen")
    object NoteList : Screen("note_list_screen")
    object NoteManage : Screen("note_manage_screen?noteId={noteId}") {
        fun passNoteId(noteId: String? = null): String {
            return "note_manage_screen?noteId=$noteId"
        }
    }
}
