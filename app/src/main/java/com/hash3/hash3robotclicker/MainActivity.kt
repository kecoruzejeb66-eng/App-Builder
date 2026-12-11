package com.hash3.hash3robotclicker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.hash3.hash3robotclicker.ui.MainScreen
import com.hash3.hash3robotclicker.ui.theme.Hash3RobotClickerTheme
import com.hash3.hash3robotclicker.ui.theme.DarkBg

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Hash3RobotClickerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DarkBg
                ) {
                    MainScreen()
                }
            }
        }
    }
}