package com.hash3.puchreck

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hash3.puchreck.ui.PuchReckApp
import com.hash3.puchreck.ui.PuchReckTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PuchReckTheme {
                val model: AppViewModel = viewModel()
                PuchReckApp(model)
            }
        }
    }
}
