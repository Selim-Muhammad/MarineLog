package com.selim.marinelog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.selim.marinelog.ui.MarineLogApp
import com.selim.marinelog.ui.theme.MarineLogTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            MarineLogTheme {
                MarineLogApp()
            }
        }
    }
}