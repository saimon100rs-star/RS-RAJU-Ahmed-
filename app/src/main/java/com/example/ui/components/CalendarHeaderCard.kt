package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalCalendarColors

@Composable
fun CalendarHeaderCard(
  isBengali: Boolean,
  isDarkTheme: Boolean,
  savedNotesCount: Int,
  onSelectLanguage: (Boolean) -> Unit,
  onToggleTheme: () -> Unit,
  onOpenAllNotes: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extendedColors = LocalCalendarColors.current

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    shadowElevation = 6.dp,
    color = Color.Transparent,
  ) {
    Box(
      modifier =
        Modifier.background(
            brush =
              Brush.linearGradient(
                colors =
                  listOf(extendedColors.headerGradientStart, extendedColors.headerGradientEnd)
              )
          )
          .padding(16.dp)
    ) {
      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Image(
            painter = painterResource(id = R.drawable.rs_calendar_logo),
            contentDescription = stringResource(id = R.string.app_logo_desc),
            contentScale = ContentScale.Crop,
            modifier =
              Modifier.size(54.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.5.dp, extendedColors.goldAccent.copy(alpha = 0.85f), RoundedCornerShape(14.dp)),
          )

          Spacer(modifier = Modifier.width(12.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(id = R.string.app_name),
              style = MaterialTheme.typography.titleLarge,
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier =
                Modifier.clip(RoundedCornerShape(50))
                  .background(Color.White.copy(alpha = 0.14f))
                  .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.OfflinePin,
                contentDescription = null,
                tint = extendedColors.goldAccent,
                modifier = Modifier.size(13.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text =
                  stringResource(
                    id = if (isBengali) R.string.offline_badge_bn else R.string.offline_badge_en
                  ),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          IconButton(
            onClick = onOpenAllNotes,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("all_notes_button"),
          ) {
            BadgedBox(
              badge = {
                if (savedNotesCount > 0) {
                  Badge(
                    containerColor = extendedColors.goldAccent,
                    contentColor = Color(0xFF1F1600),
                  ) {
                    Text(
                      text = savedNotesCount.toString(),
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Notes,
                contentDescription =
                  stringResource(
                    id = if (isBengali) R.string.saved_notes_bn else R.string.saved_notes_en
                  ),
                tint = Color.White,
              )
            }
          }

          IconButton(
            onClick = onToggleTheme,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("theme_toggle_button"),
          ) {
            Icon(
              imageVector =
                if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
              contentDescription = stringResource(id = R.string.toggle_theme_desc),
              tint = extendedColors.goldAccent,
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(Color.Black.copy(alpha = 0.22f))
              .padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          LanguageSegmentButton(
            label = "বাংলা",
            selected = isBengali,
            onClick = { onSelectLanguage(true) },
            modifier = Modifier.weight(1f).testTag("lang_bengali_button"),
          )
          LanguageSegmentButton(
            label = "English",
            selected = !isBengali,
            onClick = { onSelectLanguage(false) },
            modifier = Modifier.weight(1f).testTag("lang_english_button"),
          )
        }
      }
    }
  }
}

@Composable
private fun LanguageSegmentButton(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extendedColors = LocalCalendarColors.current
  Box(
    modifier =
      modifier
        .height(40.dp)
        .clip(RoundedCornerShape(11.dp))
        .background(if (selected) extendedColors.goldAccent else Color.Transparent)
        .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.Bold,
      color = if (selected) Color(0xFF1F1600) else Color.White.copy(alpha = 0.85f),
    )
  }
}
