package com.example.noteapp.presentation.auth

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.noteapp.presentation.components.CustomTextField
import com.example.noteapp.presentation.components.LoadingDialog
import com.example.noteapp.utils.Resource

@Composable
fun RegisterScreen(
    navController: NavController,
    viewModel: AuthViewModel
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }

    val authState by viewModel.authState
    val context = LocalContext.current
    
    val backgroundColor = Color(0xFF2D3E50)
    val accentColor = Color(0xFFFFA500)

    LaunchedEffect(authState) {
        if (authState is Resource.Success) {
            navController.popBackStack()
            Toast.makeText(context, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
        } else if (authState is Resource.Error) {
            Toast.makeText(context, "Lỗi: ${authState?.message}", Toast.LENGTH_SHORT).show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Tạo Tài Khoản", 
                fontSize = 32.sp, 
                fontWeight = FontWeight.ExtraBold,
                color = accentColor
            )
            Text(
                text = "Tham gia cùng NoteApp ngay hôm nay", 
                fontSize = 14.sp, 
                color = Color.White.copy(alpha = 0.6f)
            )
            
            Spacer(modifier = Modifier.height(48.dp))

            CustomTextField(
                value = email, 
                onValueChange = { email = it }, 
                label = "Email",
                leadingIcon = Icons.Default.Email
            )
            
            CustomTextField(
                value = password, 
                onValueChange = { password = it }, 
                label = "Mật khẩu",
                leadingIcon = Icons.Default.Lock,
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                        Icon(
                            imageVector = if (isPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = null,
                            tint = accentColor
                        )
                    }
                }
            )

            CustomTextField(
                value = confirmPassword, 
                onValueChange = { confirmPassword = it }, 
                label = "Xác nhận mật khẩu",
                leadingIcon = Icons.Default.Lock,
                visualTransformation = if (isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { isConfirmPasswordVisible = !isConfirmPasswordVisible }) {
                        Icon(
                            imageVector = if (isConfirmPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = null,
                            tint = accentColor
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (email.isNotEmpty() && password.isNotEmpty() && confirmPassword.isNotEmpty()) {
                        if (password == confirmPassword) {
                            viewModel.register(email, password)
                        } else {
                            Toast.makeText(context, "Mật khẩu không khớp", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(context, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "ĐĂNG KÝ NGAY", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row {
                Text(text = "Đã có tài khoản? ", color = Color.White.copy(alpha = 0.7f))
                Text(
                    text = "Đăng nhập",
                    modifier = Modifier.clickable { 
                        navController.popBackStack()
                    },
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (authState is Resource.Loading) {
        LoadingDialog()
    }
}
