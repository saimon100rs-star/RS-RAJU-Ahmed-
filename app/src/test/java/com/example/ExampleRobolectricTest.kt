package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CALENDAR_YEAR
import com.example.data.Calendar2027Helper
import com.example.data.CalendarPreferencesRepository
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `app name matches RS 2027 Calendar`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("RS 2027 Calendar", appName)
  }

  @Test
  fun `all 2027 months match YearMonth days and first weekday`() {
    for (month in 1..12) {
      val ym = YearMonth.of(CALENDAR_YEAR, month)
      assertEquals(ym.lengthOfMonth(), Calendar2027Helper.daysInMonth(month))
      assertEquals(ym.atDay(1).dayOfWeek.value - 1, Calendar2027Helper.firstDayOffsetMonBased(month))
    }
  }

  @Test
  fun `bengali digit conversion and offline note persistence work`() {
    assertEquals("২০২৭", Calendar2027Helper.toBengaliDigits(2027))
    assertEquals("১৪", Calendar2027Helper.toBengaliDigits(14))

    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = CalendarPreferencesRepository(context)
    repo.saveNote(4, 14, "Pohela Boishakh celebration")
    assertEquals("Pohela Boishakh celebration", repo.getNote(4, 14))
    assertTrue(repo.notes.value.containsKey("2027-4-14"))

    repo.deleteNote(4, 14)
    assertEquals("", repo.getNote(4, 14))
  }
}
