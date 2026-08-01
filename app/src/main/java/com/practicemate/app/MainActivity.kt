package com.practicemate.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.practicemate.app.ui.PracticeMateApp
import com.practicemate.app.ui.theme.PracticeMateTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PracticeMateTheme {
                PracticeMateApp()
            }
        }
    }
}

