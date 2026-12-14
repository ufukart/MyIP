package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.IpViewModel
import com.example.ui.ZumboIpScreen
import com.example.ui.theme.ZumboIpTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
    )
    setContent {
      ZumboIpTheme {
        val ipViewModel: IpViewModel = viewModel(factory = IpViewModel.factory())
        val uiState by ipViewModel.state.collectAsStateWithLifecycle()

        ZumboIpScreen(
          state = uiState,
          onRefresh = ipViewModel::refreshIp,
          onCycleAutoRefresh = ipViewModel::cycleAutoRefresh
        )
      }
    }
  }
}
