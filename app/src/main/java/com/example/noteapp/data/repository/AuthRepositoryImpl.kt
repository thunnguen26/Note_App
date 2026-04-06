package com.example.noteapp.data.repository

import com.example.noteapp.data.model.User
import com.example.noteapp.domain.repository.AuthRepository
import com.example.noteapp.utils.Constants.USERS_COLLECTION
import com.example.noteapp.utils.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await

class AuthRepositoryImpl(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    override fun login(email: String, password: String): Flow<Resource<User>> = flow {
        emit(Resource.Loading())
        try {
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid ?: throw Exception("UID is null")
            
            // Lấy role từ Firestore
            val userDoc = firestore.collection(USERS_COLLECTION).document(uid).get().await()
            val role = userDoc.getString("role") ?: "user"
            
            val user = User(uid = uid, email = email, role = role)
            emit(Resource.Success(user))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Login failed"))
        }
    }

    override fun register(email: String, password: String): Flow<Resource<User>> = flow {
        emit(Resource.Loading())
        try {
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid ?: throw Exception("UID is null")
            
            val user = User(uid = uid, email = email, role = "user")
            
            // Lưu user vào Firestore
            firestore.collection(USERS_COLLECTION).document(uid).set(user).await()
            
            emit(Resource.Success(user))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Registration failed"))
        }
    }

    override fun logout() {
        auth.signOut()
    }

    override fun getCurrentUser(): User? {
        val firebaseUser = auth.currentUser
        return if (firebaseUser != null) {
            User(uid = firebaseUser.uid, email = firebaseUser.email ?: "")
        } else null
    }

    override suspend fun getUserRole(uid: String): String {
        return try {
            val userDoc = firestore.collection(USERS_COLLECTION).document(uid).get().await()
            userDoc.getString("role") ?: "user"
        } catch (e: Exception) {
            "user"
        }
    }
}
