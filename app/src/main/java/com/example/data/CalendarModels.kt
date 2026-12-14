package com.example.data

import java.util.Calendar
import java.util.GregorianCalendar

const val CALENDAR_YEAR = 2027

data class Observance(
  val month: Int,
  val day: Int,
  val titleEn: String,
  val titleBn: String,
)

data class SavedNoteEntry(
  val month: Int,
  val day: Int,
  val text: String,
)

object Calendar2027Helper {
  val monthsEn =
    listOf(
      "January",
      "February",
      "March",
      "April",
      "May",
      "June",
      "July",
      "August",
      "September",
      "October",
      "November",
      "December",
    )

  val monthsShortEn =
    listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

  val monthsBn =
    listOf(
      "জানুয়ারি",
      "ফেব্রুয়ারি",
      "মার্চ",
      "এপ্রিল",
      "মে",
      "জুন",
      "জুলাই",
      "আগস্ট",
      "সেপ্টেম্বর",
      "অক্টোবর",
      "নভেম্বর",
      "ডিসেম্বর",
    )

  val monthsShortBn =
    listOf(
      "জানু",
      "ফেব্রু",
      "মার্চ",
      "এপ্রি",
      "মে",
      "জুন",
      "জুলা",
      "আগ",
      "সেপ্টে",
      "অক্টো",
      "নভে",
      "ডিসে",
    )

  val weekdaysShortEn = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
  val weekdaysShortBn = listOf("সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি", "রবি")

  val weekdaysFullEn =
    listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
  val weekdaysFullBn =
    listOf("সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার", "রবিবার")

  private val fixedObservances2027 =
    listOf(
      Observance(1, 1, "New Year's Day", "ইংরেজি নববর্ষ"),
      Observance(2, 21, "International Mother Language Day", "শহীদ দিবস ও আন্তর্জাতিক মাতৃভাষা দিবস"),
      Observance(3, 26, "Independence Day", "স্বাধীনতা ও জাতীয় দিবস"),
      Observance(4, 14, "Pohela Boishakh (Bengali New Year 1434)", "পহেলা বৈশাখ (বাংলা নববর্ষ ১৪৩৪)"),
      Observance(5, 1, "International Workers' Day", "মহান মে দিবস"),
      Observance(8, 15, "National Observance", "১৫ আগস্ট"),
      Observance(12, 16, "Victory Day", "মহান বিজয় দিবস"),
      Observance(12, 25, "Christmas Day", "শুভ বড়দিন"),
    ).associateBy { "${it.month}-${it.day}" }

  private val daysPerMonth2027 = intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)

  fun daysInMonth(month: Int): Int {
    val safeMonth = month.coerceIn(1, 12)
    return daysPerMonth2027[safeMonth - 1]
  }

  /** Returns 0 for Monday .. 6 for Sunday. */
  fun firstDayOffsetMonBased(month: Int): Int = dayOfWeekMonBased(month, 1)

  /** Returns 0 for Monday .. 6 for Sunday. */
  fun dayOfWeekMonBased(month: Int, day: Int): Int {
    val cal = GregorianCalendar(CALENDAR_YEAR, month - 1, day)
    return when (cal.get(Calendar.DAY_OF_WEEK)) {
      Calendar.MONDAY -> 0
      Calendar.TUESDAY -> 1
      Calendar.WEDNESDAY -> 2
      Calendar.THURSDAY -> 3
      Calendar.FRIDAY -> 4
      Calendar.SATURDAY -> 5
      else -> 6
    }
  }

  fun observanceFor(month: Int, day: Int): Observance? = fixedObservances2027["$month-$day"]

  fun observancesForMonth(month: Int): List<Observance> =
    fixedObservances2027.values.filter { it.month == month }.sortedBy { it.day }

  fun noteKey(month: Int, day: Int): String = "$CALENDAR_YEAR-$month-$day"

  fun parseNoteKey(key: String): Pair<Int, Int>? {
    val parts = key.split("-")
    if (parts.size != 3) return null
    val year = parts[0].toIntOrNull() ?: return null
    val month = parts[1].toIntOrNull() ?: return null
    val day = parts[2].toIntOrNull() ?: return null
    if (year != CALENDAR_YEAR || month !in 1..12) return null
    if (day !in 1..daysInMonth(month)) return null
    return month to day
  }

  fun toBengaliDigits(value: Int): String = toBengaliDigits(value.toString())

  fun toBengaliDigits(text: String): String {
    val bengaliDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    val sb = StringBuilder(text.length)
    for (ch in text) {
      if (ch in '0'..'9') {
        sb.append(bengaliDigits[ch - '0'])
      } else {
        sb.append(ch)
      }
    }
    return sb.toString()
  }

  fun formatFullDate(month: Int, day: Int, isBengali: Boolean): String {
    val dow = dayOfWeekMonBased(month, day)
    return if (isBengali) {
      "${weekdaysFullBn[dow]}, ${toBengaliDigits(day)} ${monthsBn[month - 1]} ${toBengaliDigits(CALENDAR_YEAR)}"
    } else {
      "${weekdaysFullEn[dow]}, $day ${monthsEn[month - 1]} $CALENDAR_YEAR"
    }
  }
}
