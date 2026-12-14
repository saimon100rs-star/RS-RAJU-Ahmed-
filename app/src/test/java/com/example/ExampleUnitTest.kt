package com.example

import com.example.data.CALENDAR_YEAR
import com.example.data.Calendar2027Helper
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun allMonths2027MatchJavaTimeYearMonth() {
    for (month in 1..12) {
      val ym = YearMonth.of(CALENDAR_YEAR, month)
      assertEquals(ym.lengthOfMonth(), Calendar2027Helper.daysInMonth(month))
      assertEquals(ym.atDay(1).dayOfWeek.value - 1, Calendar2027Helper.firstDayOffsetMonBased(month))
    }
  }

  @Test
  fun bengaliDigitsAndKeyParsingWork() {
    assertEquals("২০২৭", Calendar2027Helper.toBengaliDigits(2027))
    assertEquals("১৪", Calendar2027Helper.toBengaliDigits(14))
    assertEquals(4 to 14, Calendar2027Helper.parseNoteKey("2027-4-14"))
    assertNull(Calendar2027Helper.parseNoteKey("2026-4-14"))
    assertNull(Calendar2027Helper.parseNoteKey("2027-2-29"))
    assertNotNull(Calendar2027Helper.observanceFor(4, 14))
  }
}
