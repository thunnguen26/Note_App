package com.example.noteapp.presentation.note_manage

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.noteapp.presentation.auth.AuthViewModel
import com.example.noteapp.presentation.components.CustomTextField
import com.example.noteapp.presentation.components.FullScreenImageDialog
import com.example.noteapp.presentation.components.LoadingDialog
import com.example.noteapp.utils.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteManageScreen(
    navController: NavController,
    viewModel: NoteManageViewModel,
    authViewModel: AuthViewModel,
    noteId: String? = null
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var existingImageUrl by remember { mutableStateOf("") }
    
    // Khôi phục state hiển thị ảnh toàn màn hình
    var showFullScreenImage by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val noteState by viewModel.noteState
    val manageStatus by viewModel.manageStatus
    
    val currentUser by authViewModel.currentUser
    val isAdmin = currentUser?.role == "admin"

    val backgroundColor = Color(0xFF2D3E50)
    val accentColor = Color(0xFFFFA500)

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            imageUri = uri
        }
    }

    LaunchedEffect(Unit) {
        viewModel.resetStatus()
        if (noteId != null) {
            viewModel.getNoteById(noteId)
        }
    }

    LaunchedEffect(noteState) {
        if (noteState is Resource.Success) {
            val note = (noteState as Resource.Success).data
            title = note?.title ?: ""
            description = note?.description ?: ""
            existingImageUrl = note?.file ?: ""
        }
    }

    LaunchedEffect(manageStatus) {
        if (manageStatus is Resource.Success) {
            Toast.makeText(context, "Thao tác thành công", Toast.LENGTH_SHORT).show()
            navController.popBackStack()
        } else if (manageStatus is Resource.Error) {
            Toast.makeText(context, "Lỗi: ${manageStatus?.message}", Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { navController.popBackStack() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack, 
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.padding(end = 8.dp).size(24.dp)
                        )
                        Text(
                            text = if (isAdmin) "Quản lý Ghi chú" else "Chi tiết Ghi chú", 
                            color = accentColor, 
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = backgroundColor)
            )
        },
        bottomBar = {
            if (isAdmin) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(backgroundColor)
                        .padding(16.dp)
                ) {
                    Button(
                        onClick = {
                            if (title.isNotEmpty() && description.isNotEmpty()) {
                                viewModel.saveNote(noteId, title, description, imageUri)
                            } else {
                                Toast.makeText(context, "Vui lòng điền đủ thông tin", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (noteId == null) "THÊM MỚI" else "CẬP NHẬT",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor)
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CustomTextField(
                value = title, 
                onValueChange = { if (isAdmin) title = it },
                label = "Tiêu đề"
            )
            
            CustomTextField(
                value = description,
                onValueChange = { if (isAdmin) description = it },
                label = "Nội dung",
                isSingleLine = false,
                minLines = 8
            )

            Spacer(modifier = Modifier.height(16.dp))

            val displayData: Any? = imageUri ?: if (existingImageUrl.isNotEmpty()) existingImageUrl else null
            
            if (displayData != null) {
                AsyncImage(
                    model = displayData,
                    contentDescription = null,
                    modifier = Modifier
                        .size(200.dp)
                        .background(Color.DarkGray, RoundedCornerShape(8.dp))
                        .clickable { showFullScreenImage = true } // KHÔI PHỤC CLICK ĐỂ PHÓNG TO
                )
                Text(
                    text = "Chạm vào ảnh để phóng to", 
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (isAdmin) {
                Button(
                    onClick = { launcher.launch("image/*") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(top = 16.dp, bottom = 32.dp)
                ) {
                    Text(text = "Chọn hình ảnh", color = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // KHÔI PHỤC DIALOG ẢNH TOÀN MÀN HÌNH
    if (showFullScreenImage) {
        val displayData: Any? = imageUri ?: existingImageUrl
        displayData?.let {
            FullScreenImageDialog(
                imageUrl = it,
                onDismiss = { showFullScreenImage = false }
            )
        }
    }

    if (manageStatus is Resource.Loading || noteState is Resource.Loading) {
        LoadingDialog()
    }
}
