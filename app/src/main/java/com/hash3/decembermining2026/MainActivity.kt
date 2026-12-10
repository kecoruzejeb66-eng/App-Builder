package com.hash3.decembermining2026

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.hash3.decembermining2026.data.MiningRepository
import com.hash3.decembermining2026.data.UserProfile
import com.hash3.decembermining2026.ui.AuthScreen
import com.hash3.decembermining2026.ui.MainScreen
import com.hash3.decembermining2026.ui.theme.DecemberMining2026Theme
import com.hash3.decembermining2026.ui.theme.RoyalBlue
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = MiningRepository(applicationContext)

        setContent {
            DecemberMining2026Theme {
                var token by remember { mutableStateOf<String?>(null) }
                var userProfile by remember { mutableStateOf<UserProfile?>(null) }
                var checkingSession by remember { mutableStateOf(true) }

                val scope = rememberCoroutineScope()

                LaunchedEffect(Unit) {
                    val savedToken = repository.getSavedToken()
                    val savedUserId = repository.getSavedUserId()
                    if (savedToken != null && savedUserId != null) {
                        val profile = repository.getProfile(savedToken, savedUserId)
                        if (profile != null) {
                            token = savedToken
                            userProfile = profile
                        } else {
                            repository.clearSession()
                        }
                    }
                    checkingSession = false
                }

                if (checkingSession) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = RoyalBlue)
                    }
                } else if (token == null || userProfile == null) {
                    AuthScreen(
                        repository = repository,
                        onLoginSuccess = { t, p ->
                            token = t
                            userProfile = p
                        }
                    )
                } else {
                    MainScreen(
                        token = token!!,
                        initialProfile = userProfile!!,
                        repository = repository,
                        onLogout = {
                            repository.clearSession()
                            token = null
                            userProfile = null
                        }
                    )
                }
            }
        }
    }
}