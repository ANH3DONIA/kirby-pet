package com.kirbypet.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kirbypet.app.theme.KirbyTheme
import com.kirbypet.app.ui.KirbyPetApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KirbyTheme {
                KirbyPetApp()
            }
        }
    }
}
