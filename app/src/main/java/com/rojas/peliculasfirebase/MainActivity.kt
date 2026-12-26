package com.rojas.peliculasfirebase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.rojas.peliculasfirebase.screens.AppNavigation
import com.rojas.peliculasfirebase.ui.theme.AppPeliculasFirebaseRojasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppPeliculasFirebaseRojasTheme { AppNavigation() }
        }
    }
}
