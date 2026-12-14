package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.AllNotesModalSheet
import com.example.ui.components.CalendarHeaderCard
import com.example.ui.components.MonthCalendarCard
import com.example.ui.components.PersonalNotesCard
import kotlinx.coroutines.launch

@Composable
fun CalendarScreen(
  viewModel: CalendarViewModel,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val context = LocalContext.current

  if (uiState.showAllNotesSheet) {
    BackHandler { viewModel.setShowAllNotesSheet(false) }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      val isWideLayout = maxWidth >= 720.dp
      val savedEntries = remember(uiState.savedNotes) { uiState.allSavedEntries }

      if (isWideLayout) {
        Row(
          modifier =
            Modifier.fillMaxSize()
              .widthIn(max = 1120.dp)
              .padding(horizontal = 20.dp, vertical = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
          Column(
            modifier = Modifier.weight(1.1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            CalendarHeaderCard(
              isBengali = uiState.isBengali,
              isDarkTheme = uiState.isDarkTheme,
              savedNotesCount = savedEntries.size,
              onSelectLanguage = viewModel::setLanguage,
              onToggleTheme = { viewModel.setDarkTheme(!uiState.isDarkTheme) },
              onOpenAllNotes = { viewModel.setShowAllNotesSheet(true) },
            )
            MonthCalendarCard(
              selectedMonth = uiState.selectedMonth,
              selectedDay = uiState.selectedDay,
              isBengali = uiState.isBengali,
              savedNotes = uiState.savedNotes,
              onSelectMonth = viewModel::selectMonth,
              onPreviousMonth = viewModel::previousMonth,
              onNextMonth = viewModel::nextMonth,
              onSelectDay = viewModel::selectDay,
            )
          }

          Column(
            modifier = Modifier.weight(0.9f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            PersonalNotesCard(
              selectedMonth = uiState.selectedMonth,
              selectedDay = uiState.selectedDay,
              noteDraft = uiState.noteDraft,
              hasSavedNote = uiState.currentSavedNote.isNotEmpty(),
              hasUnsavedChanges = uiState.hasUnsavedChanges,
              isBengali = uiState.isBengali,
              onNoteDraftChange = viewModel::updateNoteDraft,
              onSaveNote = {
                viewModel.saveCurrentNote()
                val msg =
                  context.getString(
                    if (uiState.isBengali) R.string.note_saved_toast_bn
                    else R.string.note_saved_toast_en
                  )
                scope.launch { snackbarHostState.showSnackbar(msg) }
              },
              onClearNote = {
                viewModel.clearCurrentNote()
                val msg =
                  context.getString(
                    if (uiState.isBengali) R.string.note_cleared_toast_bn
                    else R.string.note_cleared_toast_en
                  )
                scope.launch { snackbarHostState.showSnackbar(msg) }
              },
            )

            Text(
              text =
                stringResource(
                  id = if (uiState.isBengali) R.string.footer_bn else R.string.footer_en
                ),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 12.dp),
            )
          }
        }
      } else {
        Column(
          modifier =
            Modifier.fillMaxSize()
              .widthIn(max = 600.dp)
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          CalendarHeaderCard(
            isBengali = uiState.isBengali,
            isDarkTheme = uiState.isDarkTheme,
            savedNotesCount = savedEntries.size,
            onSelectLanguage = viewModel::setLanguage,
            onToggleTheme = { viewModel.setDarkTheme(!uiState.isDarkTheme) },
            onOpenAllNotes = { viewModel.setShowAllNotesSheet(true) },
          )

          MonthCalendarCard(
            selectedMonth = uiState.selectedMonth,
            selectedDay = uiState.selectedDay,
            isBengali = uiState.isBengali,
            savedNotes = uiState.savedNotes,
            onSelectMonth = viewModel::selectMonth,
            onPreviousMonth = viewModel::previousMonth,
            onNextMonth = viewModel::nextMonth,
            onSelectDay = viewModel::selectDay,
          )

          PersonalNotesCard(
            selectedMonth = uiState.selectedMonth,
            selectedDay = uiState.selectedDay,
            noteDraft = uiState.noteDraft,
            hasSavedNote = uiState.currentSavedNote.isNotEmpty(),
            hasUnsavedChanges = uiState.hasUnsavedChanges,
            isBengali = uiState.isBengali,
            onNoteDraftChange = viewModel::updateNoteDraft,
            onSaveNote = {
              viewModel.saveCurrentNote()
              val msg =
                context.getString(
                  if (uiState.isBengali) R.string.note_saved_toast_bn
                  else R.string.note_saved_toast_en
                )
              scope.launch { snackbarHostState.showSnackbar(msg) }
            },
            onClearNote = {
              viewModel.clearCurrentNote()
              val msg =
                context.getString(
                  if (uiState.isBengali) R.string.note_cleared_toast_bn
                  else R.string.note_cleared_toast_en
                )
              scope.launch { snackbarHostState.showSnackbar(msg) }
            },
          )

          Text(
            text =
              stringResource(
                id = if (uiState.isBengali) R.string.footer_bn else R.string.footer_en
              ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
          )
          Spacer(modifier = Modifier.height(4.dp))
        }
      }
    }
  }

  if (uiState.showAllNotesSheet) {
    AllNotesModalSheet(
      entries = uiState.allSavedEntries,
      isBengali = uiState.isBengali,
      onDismiss = { viewModel.setShowAllNotesSheet(false) },
      onSelectEntry = { entry -> viewModel.selectDate(entry.month, entry.day) },
      onDeleteEntry = { entry -> viewModel.deleteSavedEntry(entry) },
    )
  }
}
