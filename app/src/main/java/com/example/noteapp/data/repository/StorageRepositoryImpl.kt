package com.example.noteapp.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.noteapp.domain.repository.StorageRepository
import com.example.noteapp.utils.Resource
import java.io.ByteArrayOutputStream
import java.io.InputStream

class StorageRepositoryImpl(
    private val context: Context
) : StorageRepository {

    override suspend fun uploadFile(uri: Uri): Resource<String> {
        return try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            val originalBitmap = BitmapFactory.decodeStream(inputStream)

            // 1. Resize ảnh để giảm dung lượng (Max 600px để an toàn cho Firestore 1MB)
            val ratio = originalBitmap.width.toFloat() / originalBitmap.height.toFloat()
            val targetWidth = 600
            val targetHeight = (targetWidth / ratio).toInt()
            val scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, targetWidth, targetHeight, true)

            // 2. Nén ảnh chất lượng 50%
            val outputStream = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 50, outputStream)
            val byteArray = outputStream.toByteArray()

            // 3. Chuyển sang Base64 NO_WRAP
            val base64String = Base64.encodeToString(byteArray, Base64.NO_WRAP)

            Resource.Success("data:image/jpeg;base64,$base64String")
        } catch (e: Exception) {
            Resource.Error("Lỗi xử lý ảnh: ${e.message}")
        }
    }
}
