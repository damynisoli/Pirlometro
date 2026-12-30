package com.example.pirlometro

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.LocalInstrumentColors

@Composable
fun OfflineDisclosureDialog(
  onAccept: () -> Unit,
) {
  val instrument = LocalInstrumentColors.current
  val scrollState = rememberScrollState()

  Dialog(
    onDismissRequest = {},
    properties =
      DialogProperties(
        dismissOnBackPress = false,
        dismissOnClickOutside = false,
        usePlatformDefaultWidth = false,
      ),
  ) {
    HudPanel(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 24.dp)
          .widthIn(max = 520.dp)
          .testTag("offline_disclosure_dialog"),
      accentColor = instrument.arcPrimary,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Header badge + title
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier =
                Modifier.size(34.dp)
                  .clip(CircleShape)
                  .background(instrument.arcGold.copy(alpha = 0.16f))
                  .border(1.dp, instrument.arcGold.copy(alpha = 0.55f), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Outlined.Shield,
                contentDescription = null,
                tint = instrument.arcGold,
                modifier = Modifier.size(19.dp),
              )
            }
            Text(
              text = stringResource(R.string.disclosure_badge),
              style = MaterialTheme.typography.labelSmall,
              color = instrument.arcGold,
              letterSpacing = 1.4.sp,
            )
          }

          Text(
            text = stringResource(R.string.disclosure_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.disclosure_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        HorizontalDivider(color = instrument.arcPrimary.copy(alpha = 0.25f))

        // Scrollable disclosure items so compact/landscape screens never clip the button
        Column(
          modifier = Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(scrollState),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          DisclosureItemRow(
            icon = Icons.Outlined.WifiOff,
            accent = instrument.zoneLow,
            title = stringResource(R.string.disclosure_item_offline_title),
            body = stringResource(R.string.disclosure_item_offline_body),
          )
          DisclosureItemRow(
            icon = Icons.Outlined.OpenInNew,
            accent = instrument.arcPrimary,
            title = stringResource(R.string.disclosure_item_links_title),
            body = stringResource(R.string.disclosure_item_links_body),
          )
          DisclosureItemRow(
            icon = Icons.Outlined.NotificationsNone,
            accent = instrument.arcGold,
            title = stringResource(R.string.disclosure_item_updates_title),
            body = stringResource(R.string.disclosure_item_updates_body),
          )
          DisclosureItemRow(
            icon = Icons.Outlined.Campaign,
            accent = instrument.arcPrimary,
            title = stringResource(R.string.disclosure_item_banner_title),
            body = stringResource(R.string.disclosure_item_banner_body),
          )
        }

        HorizontalDivider(color = instrument.arcPrimary.copy(alpha = 0.25f))

        Text(
          text = stringResource(R.string.disclosure_footer_note),
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 16.sp),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth(),
        )

        Button(
          onClick = onAccept,
          modifier =
            Modifier.fillMaxWidth()
              .height(52.dp)
              .testTag("disclosure_accept_button"),
          shape = RoundedCornerShape(10.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = instrument.arcPrimary,
              contentColor = instrument.chassisOuter,
            ),
          contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.size(8.dp))
          Text(
            text = stringResource(R.string.disclosure_accept_button),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}

@Composable
private fun DisclosureItemRow(
  icon: ImageVector,
  accent: Color,
  title: String,
  body: String,
) {
  val instrument = LocalInstrumentColors.current
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(8.dp),
    color = instrument.oledBackground,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Box(
        modifier =
          Modifier.size(34.dp)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(18.dp),
        )
      }
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = body,
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 18.sp),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
