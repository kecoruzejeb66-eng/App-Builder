package com.hash3.sararawaai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.hash3.sararawaai.ui.auth.AuthScreen
import com.hash3.sararawaai.ui.chat.ChatScreen
import com.hash3.sararawaai.ui.chat.ChatViewModel
import com.hash3.sararawaai.ui.theme.SararawaTheme

class MainActivity : ComponentActivity() {

    private val viewModel: ChatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val isDarkMode by viewModel.isDarkMode.collectAsState()
            val isAuthenticated by viewModel.isAuthenticated.collectAsState()
            val authError by viewModel.authError.collectAsState()
            val authNotice by viewModel.authNotice.collectAsState()
            val isLoadingAuth by viewModel.isLoadingAuth.collectAsState()

            SararawaTheme(darkTheme = isDarkMode) {
                if (!isAuthenticated) {
                    AuthScreen(
                        isDarkMode = isDarkMode,
                        onLogin = { email, pass -> viewModel.login(email, pass) },
                        onRegister = { email, pass -> viewModel.register(email, pass) },
                        authError = authError,
                        authNotice = authNotice,
                        isLoading = isLoadingAuth
                    )
                } else {
                    ChatScreen(viewModel = viewModel)
                }
            }
        }
    }
}
