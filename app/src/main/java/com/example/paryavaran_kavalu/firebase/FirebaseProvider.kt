package com.example.paryavaran_kavalu.firebase

import android.content.Context
import com.google.firebase.FirebaseApp

object FirebaseProvider {
    fun initialize(context: Context) {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
    }
}
