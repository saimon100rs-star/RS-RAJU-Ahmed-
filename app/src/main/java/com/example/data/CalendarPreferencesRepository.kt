package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CalendarPreferencesRepository(context: Context) {
  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val _notes = MutableStateFlow(loadAllNotes())
  val notes: StateFlow<Map<String, String>> = _notes.asStateFlow()

  private val _isBengali = MutableStateFlow(prefs.getBoolean(KEY_IS_BENGALI, true))
  val isBengali: StateFlow<Boolean> = _isBengali.asStateFlow()

  private val _isDarkTheme = MutableStateFlow(prefs.getBoolean(KEY_IS_DARK, false))
  val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

  private fun loadAllNotes(): Map<String, String> {
    val result = mutableMapOf<String, String>()
    for ((key, value) in prefs.all) {
      if (key.startsWith("$CALENDAR_YEAR-") && value is String && value.isNotBlank()) {
        result[key] = value
      }
    }
    return result
  }

  fun getNote(month: Int, day: Int): String = _notes.value[Calendar2027Helper.noteKey(month, day)] ?: ""

  fun saveNote(month: Int, day: Int, text: String) {
    val key = Calendar2027Helper.noteKey(month, day)
    val trimmed = text.trim()
    if (trimmed.isEmpty()) {
      prefs.edit().remove(key).apply()
      _notes.value = _notes.value - key
    } else {
      prefs.edit().putString(key, text).apply()
      _notes.value = _notes.value + (key to text)
    }
  }

  fun deleteNote(month: Int, day: Int) {
    val key = Calendar2027Helper.noteKey(month, day)
    prefs.edit().remove(key).apply()
    _notes.value = _notes.value - key
  }

  fun setLanguage(isBengali: Boolean) {
    prefs.edit().putBoolean(KEY_IS_BENGALI, isBengali).apply()
    _isBengali.value = isBengali
  }

  fun setDarkTheme(isDark: Boolean) {
    prefs.edit().putBoolean(KEY_IS_DARK, isDark).apply()
    _isDarkTheme.value = isDark
  }

  companion object {
    private const val PREFS_NAME = "RS2027"
    private const val KEY_IS_BENGALI = "pref_is_bengali"
    private const val KEY_IS_DARK = "pref_is_dark"
  }
}
