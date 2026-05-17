package com.example.paryavaran_kavalu.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.paryavaran_kavalu.data.model.WasteReport
import com.example.paryavaran_kavalu.utils.awaitResult
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.UUID

object ReportRepository {
    private val firestore = Firebase.firestore
    private val storage = Firebase.storage

    /**
     * Compress image to under 500KB and upload to Firebase Storage.
     * Returns the public download URL string.
     */
    suspend fun uploadReportImage(imageUri: Uri, context: Context): String = withContext(Dispatchers.IO) {
        val inputStream = context.contentResolver.openInputStream(imageUri)
            ?: throw IllegalStateException("Unable to read image data")
        val originalBitmap = BitmapFactory.decodeStream(inputStream)

        // Compress until under 500 KB
        var quality = 90
        var outputBytes: ByteArray
        do {
            val out = ByteArrayOutputStream()
            originalBitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
            outputBytes = out.toByteArray()
            quality -= 10
        } while (outputBytes.size > 500_000 && quality > 10)

        val fileName = "reports/${UUID.randomUUID()}.jpg"
        val storageRef = storage.reference.child(fileName)
        storageRef.putBytes(outputBytes).awaitResult()
        storageRef.downloadUrl.awaitResult().toString()
    }

    suspend fun submitReport(report: WasteReport): WasteReport = withContext(Dispatchers.IO) {
        val document = firestore.collection("reports").document()
        val reportWithId = report.copy(id = document.id, timestamp = System.currentTimeMillis())
        document.set(reportWithId).awaitResult()
        // Award +10 eco points to reporter and increment reportsCount
        AuthRepository.updateUserStats(report.userId, pointsDelta = 10, reportDelta = 1)
        reportWithId
    }

    suspend fun getAllReports(): List<WasteReport> = withContext(Dispatchers.IO) {
        firestore.collection("reports")
            .get()
            .awaitResult()
            .mapNotNull { it.toObject(WasteReport::class.java) }
    }

    suspend fun getReportsForUser(userId: String): List<WasteReport> = withContext(Dispatchers.IO) {
        firestore.collection("reports")
            .whereEqualTo("userId", userId)
            .get()
            .awaitResult()
            .mapNotNull { it.toObject(WasteReport::class.java) }
    }

    /**
     * Mark a report as cleaned by the current user.
     * Awards +20 eco points to the cleaner.
     */
    suspend fun markReportCleaned(reportId: String) = withContext(Dispatchers.IO) {
        if (reportId.isBlank()) throw IllegalArgumentException("Report id is required")
        val cleanerId = AuthRepository.getCurrentUserId()
            ?: throw IllegalStateException("User not signed in")
        val cleanerProfile = AuthRepository.getUserProfile(cleanerId)
        val cleanerName = cleanerProfile?.name ?: cleanerId

        firestore.collection("reports")
            .document(reportId)
            .update(
                mapOf(
                    "status" to "Cleaned",
                    "cleanedBy" to cleanerName
                )
            )
            .awaitResult()
        // Award +20 eco points to the cleaner
        AuthRepository.updateUserStats(cleanerId, pointsDelta = 20)
    }
}

