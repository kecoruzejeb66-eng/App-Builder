package com.hash3.mrcoupurbrowser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hash3.mrcoupurbrowser.ui.BrowserViewModel
import com.hash3.mrcoupurbrowser.ui.ScreenState
import com.hash3.mrcoupurbrowser.ui.components.OverflowMenu
import com.hash3.mrcoupurbrowser.ui.screens.*
import com.hash3.mrcoupurbrowser.ui.theme.MrCoupurBrowserTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MrCoupurBrowserTheme {
                val viewModel: BrowserViewModel = viewModel()
                val currentScreen by viewModel.currentScreen.collectAsState()
                var showMenu by remember { mutableStateOf(false) }

                Surface(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        when (currentScreen) {
                            ScreenState.NEW_TAB -> NewTabScreen(viewModel) { showMenu = true }
                            ScreenState.TAB_SWITCHER -> TabSwitcherScreen(viewModel) { showMenu = true }
                            ScreenState.WEBVIEW -> WebViewScreen(viewModel) { showMenu = true }
                            ScreenState.HISTORY -> HistoryScreen(viewModel)
                            ScreenState.BOOKMARKS -> BookmarksScreen(viewModel)
                            ScreenState.DOWNLOADS -> DownloadsScreen(viewModel)
                            ScreenState.SETTINGS -> SettingsScreen(viewModel)
                        }

                        if (showMenu) {
                            OverflowMenu(viewModel) { showMenu = false }
                        }
                    }
                }
            }
        }
    }
}
