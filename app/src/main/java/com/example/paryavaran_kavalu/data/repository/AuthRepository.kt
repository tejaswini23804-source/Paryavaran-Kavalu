package com.example.paryavaran_kavalu.data.repository

import com.example.paryavaran_kavalu.data.model.UserProfile
import com.example.paryavaran_kavalu.utils.awaitResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

object AuthRepository {
    private val auth: FirebaseAuth = Firebase.auth
    private val firestore = Firebase.firestore

    fun isSignedIn(): Boolean = auth.currentUser != null

    fun getCurrentUserId(): String? = auth.currentUser?.uid

    fun getCurrentUserEmail(): String? = auth.currentUser?.email

    suspend fun login(email: String, password: String): UserProfile {
        return withContext(Dispatchers.IO) {
            auth.signInWithEmailAndPassword(email.trim(), password).awaitResult()
            getUserProfile(auth.currentUser?.uid ?: throw IllegalStateException("Missing user id"))
                ?: throw IllegalStateException("Unable to fetch profile")
        }
    }

    suspend fun register(name: String, email: String, password: String): UserProfile {
        return withContext(Dispatchers.IO) {
            auth.createUserWithEmailAndPassword(email.trim(), password).awaitResult()
            val uid = auth.currentUser?.uid ?: throw IllegalStateException("User registration failed")
            val profile = UserProfile(
                uid = uid,
                name = name.trim().replaceFirstChar { it.uppercase(Locale.getDefault()) },
                email = email.trim(),
                ecoPoints = 0,
                reportsCount = 0
            )
            firestore.collection("users")
                .document(uid)
                .set(profile)
                .awaitResult()
            profile
        }
    }

    suspend fun getUserProfile(userId: String): UserProfile? {
        return withContext(Dispatchers.IO) {
            firestore.collection("users")
                .document(userId)
                .get()
                .awaitResult()
                .toObject(UserProfile::class.java)
        }
    }

    suspend fun updateUserStats(userId: String, pointsDelta: Int, reportDelta: Int = 0) {
        withContext(Dispatchers.IO) {
            val userRef = firestore.collection("users").document(userId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(userRef)
                val currentPoints = snapshot.getLong("ecoPoints")?.toInt() ?: 0
                val currentReports = snapshot.getLong("reportsCount")?.toInt() ?: 0
                transaction.update(userRef, "ecoPoints", currentPoints + pointsDelta)
                transaction.update(userRef, "reportsCount", currentReports + reportDelta)
            }.awaitResult()
        }
    }

    fun logout() {
        auth.signOut()
    }
}
