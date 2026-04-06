package com.example.noteapp.presentation.note_list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.noteapp.presentation.auth.AuthViewModel
import com.example.noteapp.presentation.components.LoadingDialog
import com.example.noteapp.presentation.components.NoteItem
import com.example.noteapp.presentation.navigation.Screen
import com.example.noteapp.utils.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteListScreen(
    navController: NavController,
    viewModel: NoteListViewModel,
    authViewModel: AuthViewModel
) {
    val notesState by viewModel.notesState
    val searchQuery by viewModel.searchQuery
    val currentUser by authViewModel.currentUser
    
    val isAdmin = currentUser?.role == "admin"

    val backgroundColor = Color(0xFF2D3E50)
    val accentColor = Color(0xFFFFA500)

    var noteToDeleteId by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = "Ghi chú", 
                        color = accentColor, 
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    ) 
                },
                actions = {
                    TextButton(onClick = { 
                        authViewModel.logout()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0)
                        }
                    }) {
                        Text(text = "Đăng xuất", color = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = backgroundColor)
            )
        },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = { navController.navigate(Screen.NoteManage.passNoteId(null)) },
                    containerColor = accentColor,
                    contentColor = Color.White
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Thêm mới")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(backgroundColor)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Tìm kiếm ghi chú...", color = Color.LightGray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.LightGray) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Xóa", tint = accentColor)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = Color.Gray,
                    focusedContainerColor = Color(0xFF34495E),
                    unfocusedContainerColor = Color(0xFF34495E),
                    cursorColor = accentColor
                )
            )

            Box(modifier = Modifier.fillMaxSize()) {
                when (notesState) {
                    is Resource.Loading -> { LoadingDialog() }
                    is Resource.Success -> {
                        val notes = (notesState as Resource.Success).data ?: emptyList()
                        if (notes.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(text = "Chưa có ghi chú nào", color = Color.LightGray)
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 80.dp, top = 8.dp)
                            ) {
                                items(notes) { note ->
                                    NoteItem(
                                        note = note,
                                        isAdmin = isAdmin,
                                        onClick = {
                                            // Cho phép cả Admin và User bấm vào xem detail
                                            navController.navigate(Screen.NoteManage.passNoteId(note.id))
                                        },
                                        onDeleteClick = { noteToDeleteId = note.id }
                                    )
                                }
                            }
                        }
                    }
                    is Resource.Error -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(text = "Lỗi: ${notesState.message}", color = Color.Red)
                        }
                    }
                }
            }
        }
    }

    if (noteToDeleteId != null) {
        AlertDialog(
            onDismissRequest = { noteToDeleteId = null },
            title = { Text(text = "Xác nhận xóa") },
            text = { Text(text = "Bạn có chắc chắn muốn xóa ghi chú này không?") },
            confirmButton = {
                Button(
                    onClick = {
                        noteToDeleteId?.let { viewModel.deleteNote(it) }
                        noteToDeleteId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Xóa", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { noteToDeleteId = null }) {
                    Text("Hủy")
                }
            }
        )
    }
}
