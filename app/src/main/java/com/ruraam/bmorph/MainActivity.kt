package com.ruraam.bmorph

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ruraam.bmorph.ui.Phase0Screen
import com.ruraam.bmorph.ui.theme.BMorphTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BMorphTheme {
                Phase0Screen()
            }
        }
    }
}
