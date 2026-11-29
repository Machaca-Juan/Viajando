package com.example.viajando

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.viajando.navigation.AppNavHost
import com.example.viajando.ui.theme.ViajandoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ViajandoTheme {
                AppNavHost()
            }
        }
    }
}