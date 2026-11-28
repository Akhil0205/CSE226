package com.example.ca4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ca4.ui.navigation.CampusFindApp
import com.example.ca4.ui.theme.CA4Theme
import com.google.firebase.Firebase
import com.google.firebase.initialize
import org.maplibre.android.MapLibre

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Firebase
        try {
            Firebase.initialize(context = this)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Initialize MapLibre Native SDK BEFORE setContent
        MapLibre.getInstance(this)

        enableEdgeToEdge()
        setContent {
            CA4Theme {
                CampusFindApp()
            }
        }
    }
}
