package com.hash3.gwaji

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.hash3.gwaji.data.repository.GwajiRepository
import com.hash3.gwaji.ui.screens.MainScreen
import com.hash3.gwaji.ui.theme.DarkBackground
import com.hash3.gwaji.ui.theme.GwajiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GwajiTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DarkBackground
                ) {
                    val repository = remember { GwajiRepository() }
                    MainScreen(repository = repository)
                }
            }
        }
    }
}
