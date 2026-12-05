package com.equipocuatro.dogapp.repository

import com.equipocuatro.dogapp.model.UserRequest
import com.equipocuatro.dogapp.model.UserResponse
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

class LoginRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) {
    suspend fun registerUser(userRequest: UserRequest): UserResponse {
        return withContext(Dispatchers.IO) {
            try {
                val result = firebaseAuth
                    .createUserWithEmailAndPassword(userRequest.email, userRequest.password)
                    .await()
                UserResponse(email = result.user?.email, isRegister = true)
            } catch (e: Exception) {
                UserResponse(isRegister = false)
            }
        }
    }

    suspend fun loginUser(email: String, password: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                firebaseAuth.signInWithEmailAndPassword(email, password).await()
                true
            } catch (e: Exception) {
                false
            }
        }
    }
}
