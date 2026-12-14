package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CalendarPreferencesRepository
import com.example.ui.CalendarScreen
import com.example.ui.CalendarViewModel
import com.example.ui.theme.RSCalendarTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val repository = remember { CalendarPreferencesRepository(applicationContext) }
      val calendarViewModel: CalendarViewModel =
        viewModel(factory = CalendarViewModel.Factory(repository))
      val uiState by calendarViewModel.uiState.collectAsStateWithLifecycle()

      LaunchedEffect(uiState.isDarkTheme) {
        enableEdgeToEdge(
          statusBarStyle =
            if (uiState.isDarkTheme) {
              SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
              SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
              )
            },
          navigationBarStyle =
            if (uiState.isDarkTheme) {
              SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
              SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
              )
            },
        )
      }

      RSCalendarTheme(
        darkTheme = uiState.isDarkTheme,
        isBengali = uiState.isBengali,
      ) {
        CalendarScreen(viewModel = calendarViewModel)
      }
    }
  }
}
