package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CALENDAR_YEAR
import com.example.data.Calendar2027Helper
import com.example.data.CalendarPreferencesRepository
import com.example.data.SavedNoteEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalendarUiState(
  val year: Int = CALENDAR_YEAR,
  val selectedMonth: Int = 1,
  val selectedDay: Int = 1,
  val noteDraft: String = "",
  val savedNotes: Map<String, String> = emptyMap(),
  val isBengali: Boolean = true,
  val isDarkTheme: Boolean = false,
  val showAllNotesSheet: Boolean = false,
) {
  val currentSavedNote: String
    get() = savedNotes[Calendar2027Helper.noteKey(selectedMonth, selectedDay)] ?: ""

  val hasUnsavedChanges: Boolean
    get() = noteDraft != currentSavedNote

  val allSavedEntries: List<SavedNoteEntry>
    get() =
      savedNotes.entries
        .mapNotNull { (key, value) ->
          if (value.isBlank()) return@mapNotNull null
          val parsed = Calendar2027Helper.parseNoteKey(key) ?: return@mapNotNull null
          SavedNoteEntry(month = parsed.first, day = parsed.second, text = value)
        }
        .sortedWith(compareBy({ it.month }, { it.day }))
}

class CalendarViewModel(
  private val repository: CalendarPreferencesRepository,
) : ViewModel() {

  private val _uiState =
    MutableStateFlow(
      CalendarUiState(
        noteDraft = repository.getNote(1, 1),
        savedNotes = repository.notes.value,
        isBengali = repository.isBengali.value,
        isDarkTheme = repository.isDarkTheme.value,
      )
    )
  val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      repository.notes.collect { notes ->
        _uiState.update { state -> state.copy(savedNotes = notes) }
      }
    }
    viewModelScope.launch {
      repository.isBengali.collect { bengali ->
        _uiState.update { state -> state.copy(isBengali = bengali) }
      }
    }
    viewModelScope.launch {
      repository.isDarkTheme.collect { dark ->
        _uiState.update { state -> state.copy(isDarkTheme = dark) }
      }
    }
  }

  fun selectMonth(month: Int) {
    val targetMonth = month.coerceIn(1, 12)
    val clampedDay = 1
    _uiState.update { state ->
      state.copy(
        selectedMonth = targetMonth,
        selectedDay = clampedDay,
        noteDraft = repository.getNote(targetMonth, clampedDay),
      )
    }
  }

  fun previousMonth() {
    val current = _uiState.value.selectedMonth
    selectMonth(if (current == 1) 12 else current - 1)
  }

  fun nextMonth() {
    val current = _uiState.value.selectedMonth
    selectMonth(if (current == 12) 1 else current + 1)
  }

  fun selectDate(month: Int, day: Int) {
    val validMonth = month.coerceIn(1, 12)
    val validDay = day.coerceIn(1, Calendar2027Helper.daysInMonth(validMonth))
    _uiState.update { state ->
      state.copy(
        selectedMonth = validMonth,
        selectedDay = validDay,
        noteDraft = repository.getNote(validMonth, validDay),
        showAllNotesSheet = false,
      )
    }
  }

  fun selectDay(day: Int) {
    selectDate(_uiState.value.selectedMonth, day)
  }

  fun updateNoteDraft(text: String) {
    _uiState.update { state -> state.copy(noteDraft = text) }
  }

  fun saveCurrentNote() {
    val state = _uiState.value
    repository.saveNote(state.selectedMonth, state.selectedDay, state.noteDraft)
    if (state.noteDraft.trim().isEmpty()) {
      _uiState.update { it.copy(noteDraft = "") }
    }
  }

  fun clearCurrentNote() {
    val state = _uiState.value
    repository.deleteNote(state.selectedMonth, state.selectedDay)
    _uiState.update { it.copy(noteDraft = "") }
  }

  fun deleteSavedEntry(entry: SavedNoteEntry) {
    repository.deleteNote(entry.month, entry.day)
    val state = _uiState.value
    if (state.selectedMonth == entry.month && state.selectedDay == entry.day) {
      _uiState.update { it.copy(noteDraft = "") }
    }
  }

  fun setLanguage(isBengali: Boolean) {
    repository.setLanguage(isBengali)
  }

  fun setDarkTheme(isDark: Boolean) {
    repository.setDarkTheme(isDark)
  }

  fun setShowAllNotesSheet(show: Boolean) {
    _uiState.update { it.copy(showAllNotesSheet = show) }
  }

  class Factory(
    private val repository: CalendarPreferencesRepository,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      if (modelClass.isAssignableFrom(CalendarViewModel::class.java)) {
        return CalendarViewModel(repository) as T
      }
      throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}
