package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CALENDAR_YEAR
import com.example.data.Calendar2027Helper
import com.example.ui.theme.LocalCalendarColors

@Composable
fun MonthCalendarCard(
  selectedMonth: Int,
  selectedDay: Int,
  isBengali: Boolean,
  savedNotes: Map<String, String>,
  onSelectMonth: (Int) -> Unit,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onSelectDay: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val extendedColors = LocalCalendarColors.current
  val monthsList = if (isBengali) Calendar2027Helper.monthsBn else Calendar2027Helper.monthsEn
  val shortMonths =
    if (isBengali) Calendar2027Helper.monthsShortBn else Calendar2027Helper.monthsShortEn
  val weekdays =
    if (isBengali) Calendar2027Helper.weekdaysShortBn else Calendar2027Helper.weekdaysShortEn

  val monthRowState = rememberLazyListState()
  LaunchedEffect(selectedMonth) {
    monthRowState.animateScrollToItem((selectedMonth - 1).coerceAtLeast(0))
  }

  val totalDays = remember(selectedMonth) { Calendar2027Helper.daysInMonth(selectedMonth) }
  val firstDayOffset =
    remember(selectedMonth) { Calendar2027Helper.firstDayOffsetMonBased(selectedMonth) }
  val observances =
    remember(selectedMonth) { Calendar2027Helper.observancesForMonth(selectedMonth) }

  val yearLabel =
    if (isBengali) Calendar2027Helper.toBengaliDigits(CALENDAR_YEAR) else CALENDAR_YEAR.toString()

  ElevatedCard(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(modifier = Modifier.padding(vertical = 14.dp)) {
      LazyRow(
        state = monthRowState,
        contentPadding = PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        itemsIndexed(shortMonths) { index, label ->
          val monthNum = index + 1
          val isSelected = monthNum == selectedMonth
          Surface(
            modifier =
              Modifier.clip(RoundedCornerShape(50))
                .clickable { onSelectMonth(monthNum) }
                .testTag("month_chip_$monthNum"),
            color =
              if (isSelected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            shape = RoundedCornerShape(50),
          ) {
            Text(
              text = label,
              style = MaterialTheme.typography.labelMedium,
              color =
                if (isSelected) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        IconButton(
          onClick = onPreviousMonth,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("prev_month_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = stringResource(id = R.string.prev_month_desc),
            tint = MaterialTheme.colorScheme.primary,
          )
        }

        Text(
          text = "${monthsList[selectedMonth - 1]} $yearLabel",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
        )

        IconButton(
          onClick = onNextMonth,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("next_month_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = stringResource(id = R.string.next_month_desc),
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      // Weekday Headers (Mon..Sun; Fri & Sun highlighted subtly)
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        weekdays.forEachIndexed { index, dayLabel ->
          val isWeekend = index == 4 || index == 6
          Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Text(
              text = dayLabel,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color =
                if (isWeekend) extendedColors.weekendRed
                else MaterialTheme.colorScheme.primary,
              maxLines = 1,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // 7-column calendar grid built with Rows so text scaling never clips
      val totalCells = firstDayOffset + totalDays
      val rowCount = (totalCells + 6) / 7

      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        for (rowIdx in 0 until rowCount) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            for (colIdx in 0 until 7) {
              val cellIndex = rowIdx * 7 + colIdx
              val dayNum = cellIndex - firstDayOffset + 1
              if (dayNum in 1..totalDays) {
                val isSelected = dayNum == selectedDay
                val noteKey = Calendar2027Helper.noteKey(selectedMonth, dayNum)
                val hasNote = !savedNotes[noteKey].isNullOrBlank()
                val observance = Calendar2027Helper.observanceFor(selectedMonth, dayNum)
                val isWeekend = colIdx == 4 || colIdx == 6

                CalendarDayCell(
                  day = dayNum,
                  isBengali = isBengali,
                  isSelected = isSelected,
                  isWeekend = isWeekend,
                  hasNote = hasNote,
                  hasObservance = observance != null,
                  onClick = { onSelectDay(dayNum) },
                  modifier = Modifier.weight(1f).testTag("day_cell_$dayNum"),
                )
              } else {
                Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
              }
            }
          }
        }
      }

      if (observances.isNotEmpty()) {
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(
          modifier = Modifier.padding(horizontal = 16.dp),
          color = MaterialTheme.colorScheme.outlineVariant,
        )
        Spacer(modifier = Modifier.height(10.dp))

        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          observances.forEach { obs ->
            val dayStr =
              if (isBengali) Calendar2027Helper.toBengaliDigits(obs.day) else obs.day.toString()
            val monthShort = shortMonths[obs.month - 1]
            val title = if (isBengali) obs.titleBn else obs.titleEn
            val isSelectedObs = obs.day == selectedDay

            Surface(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { onSelectDay(obs.day) },
              shape = RoundedCornerShape(12.dp),
              color =
                if (isSelectedObs) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.EventAvailable,
                  contentDescription = null,
                  tint = extendedColors.observanceGreen,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "$dayStr $monthShort",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = extendedColors.observanceGreen,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = title,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CalendarDayCell(
  day: Int,
  isBengali: Boolean,
  isSelected: Boolean,
  isWeekend: Boolean,
  hasNote: Boolean,
  hasObservance: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extendedColors = LocalCalendarColors.current
  val containerColor by
    animateColorAsState(
      targetValue =
        when {
          isSelected -> MaterialTheme.colorScheme.primary
          hasObservance -> extendedColors.observanceGreen.copy(alpha = 0.12f)
          else -> Color.Transparent
        },
      label = "dayCellBg",
    )

  val textColor =
    when {
      isSelected -> MaterialTheme.colorScheme.onPrimary
      hasObservance -> extendedColors.observanceGreen
      isWeekend -> extendedColors.weekendRed
      else -> MaterialTheme.colorScheme.onSurface
    }

  Box(
    modifier =
      modifier
        .aspectRatio(1f)
        .clip(RoundedCornerShape(12.dp))
        .background(containerColor)
        .then(
          if (hasNote && !isSelected) {
            Modifier.border(
              width = 1.dp,
              color = extendedColors.noteDot.copy(alpha = 0.65f),
              shape = RoundedCornerShape(12.dp),
            )
          } else {
            Modifier
          }
        )
        .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Text(
        text = if (isBengali) Calendar2027Helper.toBengaliDigits(day) else day.toString(),
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = if (isSelected || hasObservance) FontWeight.Bold else FontWeight.SemiBold,
        color = textColor,
      )
      if (hasNote || hasObservance) {
        Spacer(modifier = Modifier.height(2.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
          if (hasNote) {
            Box(
              modifier =
                Modifier.size(5.dp)
                  .clip(CircleShape)
                  .background(
                    if (isSelected) MaterialTheme.colorScheme.onPrimary
                    else extendedColors.noteDot
                  )
            )
          }
          if (hasObservance) {
            Box(
              modifier =
                Modifier.size(5.dp)
                  .clip(CircleShape)
                  .background(
                    if (isSelected) MaterialTheme.colorScheme.onPrimary
                    else extendedColors.observanceGreen
                  )
            )
          }
        }
      }
    }
  }
}
