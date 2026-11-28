package com.example.ca4.firebase

import com.example.ca4.model.User
import com.example.ca4.model.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

class FirebaseAuthManager {

    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()

    val currentFirebaseUser get() = auth.currentUser

    suspend fun signInWithEmail(email: String, pass: String): User? {
        return try {
            val result = auth.signInWithEmailAndPassword(email, pass).await()
            val fbUser = result.user ?: return null
            User(
                id = fbUser.uid,
                username = email.substringBefore("@"),
                email = fbUser.email ?: email,
                fullName = fbUser.displayName ?: email.substringBefore("@"),
                role = UserRole.STUDENT,
                phone = fbUser.phoneNumber ?: ""
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun registerWithEmail(email: String, pass: String, fullName: String, role: UserRole, phone: String): User? {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, pass).await()
            val fbUser = result.user ?: return null
            User(
                id = fbUser.uid,
                username = email.substringBefore("@"),
                email = fbUser.email ?: email,
                fullName = fullName,
                role = role,
                phone = phone
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun signInWithGoogleToken(idToken: String): User? {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            val fbUser = result.user ?: return null
            User(
                id = fbUser.uid,
                username = (fbUser.email ?: "user").substringBefore("@"),
                email = fbUser.email ?: "google@campus.edu",
                fullName = fbUser.displayName ?: "Google User",
                role = UserRole.STUDENT,
                phone = ""
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun signOut() {
        try {
            auth.signOut()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
