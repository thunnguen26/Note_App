package com.example.noteapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.noteapp.data.repository.AuthRepositoryImpl
import com.example.noteapp.data.repository.NoteRepositoryImpl
import com.example.noteapp.data.repository.StorageRepositoryImpl
import com.example.noteapp.presentation.auth.AuthViewModel
import com.example.noteapp.presentation.navigation.NavGraph
import com.example.noteapp.presentation.note_list.NoteListViewModel
import com.example.noteapp.presentation.note_manage.NoteManageViewModel
import com.example.noteapp.ui.theme.NoteAppTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            NoteAppTheme {
                val auth = remember { FirebaseAuth.getInstance() }
                val firestore = remember { FirebaseFirestore.getInstance() }

                val authRepository = remember { AuthRepositoryImpl(auth, firestore) }
                val noteRepository = remember { NoteRepositoryImpl(firestore) }
                val storageRepository = remember { StorageRepositoryImpl(applicationContext) }

                val authViewModel = remember { AuthViewModel(authRepository) }
                val noteListViewModel = remember { NoteListViewModel(noteRepository) }
                val noteManageViewModel = remember { NoteManageViewModel(noteRepository, storageRepository) }

                val navController = rememberNavController()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavGraph(
                        navController = navController,
                        authViewModel = authViewModel,
                        noteListViewModel = noteListViewModel,
                        noteManageViewModel = noteManageViewModel
                    )
                }
            }
        }
    }
}
