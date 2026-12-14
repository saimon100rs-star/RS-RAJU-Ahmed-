package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Calendar2027Helper
import com.example.ui.theme.LocalCalendarColors

@Composable
fun PersonalNotesCard(
  selectedMonth: Int,
  selectedDay: Int,
  noteDraft: String,
  hasSavedNote: Boolean,
  hasUnsavedChanges: Boolean,
  isBengali: Boolean,
  onNoteDraftChange: (String) -> Unit,
  onSaveNote: () -> Unit,
  onClearNote: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extendedColors = LocalCalendarColors.current
  val formattedDate = Calendar2027Helper.formatFullDate(selectedMonth, selectedDay, isBengali)
  val observance = Calendar2027Helper.observanceFor(selectedMonth, selectedDay)

  ElevatedCard(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Icon(
            imageVector = Icons.Rounded.CalendarToday,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(8.dp).size(18.dp),
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text =
              stringResource(
                id = if (isBengali) R.string.notes_title_bn else R.string.notes_title_en
              ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = formattedDate,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      AnimatedVisibility(visible = observance != null) {
        observance?.let { obs ->
          Surface(
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
            shape = RoundedCornerShape(12.dp),
            color = extendedColors.observanceGreen.copy(alpha = 0.12f),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.Celebration,
                contentDescription = null,
                tint = extendedColors.observanceGreen,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = if (isBengali) obs.titleBn else obs.titleEn,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = extendedColors.observanceGreen,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = noteDraft,
        onValueChange = onNoteDraftChange,
        label = {
          Text(
            text =
              stringResource(
                id = if (isBengali) R.string.note_hint_bn else R.string.note_hint_en
              )
          )
        },
        modifier = Modifier.fillMaxWidth().testTag("note_input_field"),
        minLines = 3,
        maxLines = 6,
        shape = RoundedCornerShape(16.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
          ),
      )

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = onSaveNote,
          enabled = hasUnsavedChanges || noteDraft.isNotBlank(),
          modifier = Modifier.weight(1f).height(48.dp).testTag("save_note_button"),
          shape = RoundedCornerShape(14.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
          Icon(
            imageVector = Icons.Rounded.BookmarkAdd,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text =
              stringResource(
                id = if (isBengali) R.string.save_note_bn else R.string.save_note_en
              ),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        if (hasSavedNote || noteDraft.isNotEmpty()) {
          OutlinedButton(
            onClick = onClearNote,
            modifier = Modifier.height(48.dp).testTag("clear_note_button"),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = stringResource(id = R.string.delete_note_desc),
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text =
                stringResource(
                  id = if (isBengali) R.string.clear_note_bn else R.string.clear_note_en
                ),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }
}
