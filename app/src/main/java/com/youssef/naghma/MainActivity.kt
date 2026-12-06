package com.youssef.naghma

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.youssef.naghma.ui.components.BottomTabBar
import com.youssef.naghma.ui.components.NaghmaTab
import com.youssef.naghma.ui.screens.HistoryScreen
import com.youssef.naghma.ui.screens.MainScreen
import com.youssef.naghma.ui.theme.NaghmaTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // If the app was opened via the share menu with a YouTube link,
        // seed the input field from the intent.
        val sharedText = intent?.getStringExtra(Intent.EXTRA_TEXT)?.trim().orEmpty()

        setContent {
            NaghmaTheme {
                NaghmaAppContent(sharedText = sharedText)
            }
        }
    }
}

@Composable
private fun NaghmaAppContent(
    sharedText: String,
    viewModel: NaghmaViewModel = viewModel()
) {
    var currentTab by remember { mutableStateOf(NaghmaTab.HOME) }

    // Seed the URL field when a link was shared into the app.
    if (sharedText.isNotEmpty() && viewModel.urlInput.value.isEmpty()) {
        viewModel.setUrl(sharedText)
        viewModel.loadVideo()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 80.dp)
    ) {
        when (currentTab) {
            NaghmaTab.HOME -> MainScreen(viewModel = viewModel)
            NaghmaTab.HISTORY -> HistoryScreen(viewModel = viewModel)
        }

        BottomTabBar(
            current = currentTab,
            onTabSelected = { currentTab = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 16.dp)
        )
    }
}
