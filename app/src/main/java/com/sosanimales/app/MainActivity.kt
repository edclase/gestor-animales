package com.sosanimales.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sosanimales.app.presentation.navegacion.SosAnimalesApp
import com.sosanimales.app.presentation.theme.SosAnimalesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SosAnimalesTheme {
                SosAnimalesApp()
            }
        }
    }
}
