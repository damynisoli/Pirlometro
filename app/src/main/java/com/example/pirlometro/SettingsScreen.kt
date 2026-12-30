package com.example.pirlometro

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.ui.theme.LocalInstrumentColors

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  assistantName: String,
  updateSettings: UpdateSettings,
  soundEnabled: Boolean,
  onBack: () -> Unit,
  onAssistantNameChange: (String) -> Unit,
  onDisableUpdatesChange: (Boolean) -> Unit,
  onDaySelected: (Int) -> Unit,
  onTimeSelected: (Int, Int) -> Unit,
  onToggleSound: () -> Unit,
  onOpenUpdatesLink: () -> Unit,
  onCheckUpdatesNow: () -> Unit,
  onOpenBannerLink: (String) -> Unit,
) {
  BackHandler(onBack = onBack)

  val context = LocalContext.current
  val focusManager = LocalFocusManager.current
  val instrument = LocalInstrumentColors.current
  var showTimeDialog by remember { mutableStateOf(false) }

  var hasNotificationPermission by remember {
    mutableStateOf(
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
          PackageManager.PERMISSION_GRANTED
      } else {
        true
      }
    )
  }

  val permissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasNotificationPermission = granted
    }

  val requestNotificationPermissionIfNeeded = {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
      permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  val nextCheckMillis =
    remember(updateSettings.disableUpdates, updateSettings.dayOfWeek, updateSettings.hour, updateSettings.minute) {
      if (updateSettings.disableUpdates) 0L
      else UpdateScheduler.computeNextTriggerMillis(updateSettings.dayOfWeek, updateSettings.hour, updateSettings.minute)
    }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = instrument.chassisOuter,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    HudBackdrop(modifier = Modifier.padding(innerPadding).imePadding()) {
      Column(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(
          modifier = Modifier.fillMaxWidth().weight(1f),
          contentAlignment = Alignment.TopCenter,
        ) {
        val compact = maxWidth < 360.dp || maxHeight < 640.dp
        val hPad = if (compact) 12.dp else 16.dp
        val gap = if (compact) 12.dp else 16.dp

        Column(
          modifier =
            Modifier.widthIn(max = 680.dp)
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = hPad, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(gap),
        ) {
          // Header with Back button
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = instrument.chassisInner,
              border = BorderStroke(1.dp, instrument.arcPrimary.copy(alpha = 0.6f)),
            ) {
              IconButton(
                onClick = onBack,
                modifier = Modifier.size(48.dp).testTag("settings_back_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = stringResource(R.string.cd_back),
                  tint = instrument.arcPrimary,
                )
              }
            }

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.settings_title),
                style =
                  MaterialTheme.typography.displayMedium.copy(
                    fontSize = if (compact) 21.sp else 26.sp,
                    letterSpacing = 1.6.sp,
                  ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = stringResource(R.string.settings_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = instrument.arcGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          // Assistant Name Section (default: Lyn)
          HudPanel(accentColor = instrument.arcGold) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(if (compact) 14.dp else 16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Badge,
                  contentDescription = null,
                  tint = instrument.arcGold,
                  modifier = Modifier.size(22.dp),
                )
                Text(
                  text = stringResource(R.string.assistant_section_title),
                  style = MaterialTheme.typography.titleLarge,
                  color = instrument.arcGold,
                )
              }

              Text(
                text = stringResource(R.string.assistant_name_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )

              OutlinedTextField(
                value = assistantName,
                onValueChange = onAssistantNameChange,
                modifier = Modifier.fillMaxWidth().testTag("assistant_name_input"),
                label = { Text(stringResource(R.string.assistant_name_label)) },
                placeholder = { Text(stringResource(R.string.assistant_name_placeholder)) },
                singleLine = true,
                colors =
                  OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = instrument.arcGold,
                    unfocusedBorderColor = instrument.hairlineBorder,
                    focusedLabelColor = instrument.arcGold,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = instrument.arcPrimary,
                  ),
                trailingIcon = {
                  if (assistantName.isNotEmpty()) {
                    IconButton(
                      onClick = { onAssistantNameChange("") },
                      modifier = Modifier.size(48.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.cd_clear_assistant_name),
                      )
                    }
                  }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
              )

              if (assistantName.trim() != AppPreferences.DEFAULT_ASSISTANT_NAME) {
                TextButton(
                  onClick = {
                    onAssistantNameChange(AppPreferences.DEFAULT_ASSISTANT_NAME)
                    focusManager.clearFocus()
                  },
                  modifier = Modifier.align(Alignment.End).testTag("reset_assistant_name_button"),
                ) {
                  Text(
                    text = stringResource(R.string.assistant_reset_default),
                    style = MaterialTheme.typography.labelMedium,
                    color = instrument.arcPrimary,
                  )
                }
              }
            }
          }

          // Updates Section
          HudPanel(accentColor = instrument.arcPrimary) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(if (compact) 14.dp else 16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.SystemUpdate,
                  contentDescription = null,
                  tint = instrument.arcPrimary,
                  modifier = Modifier.size(22.dp),
                )
                Text(
                  text = stringResource(R.string.updates_section_title),
                  style = MaterialTheme.typography.titleLarge,
                  color = instrument.arcPrimary,
                )
              }

              // Direct Google Drive Link Card
              Surface(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button, onClick = onOpenUpdatesLink)
                    .testTag("updates_drive_link_card"),
                shape = RoundedCornerShape(8.dp),
                color = instrument.oledBackground,
                border = BorderStroke(1.dp, instrument.arcPrimary.copy(alpha = 0.35f)),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(12.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = stringResource(R.string.updates_link_label).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = instrument.arcGold,
                  )
                  Text(
                    text = AppLinks.UPDATES_DRIVE_URL,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Button(
                  onClick = onOpenUpdatesLink,
                  modifier = Modifier.weight(1f).height(48.dp).testTag("download_updates_button"),
                  shape = RoundedCornerShape(8.dp),
                  contentPadding = PaddingValues(horizontal = 12.dp),
                  colors =
                    ButtonDefaults.buttonColors(
                      containerColor = instrument.arcPrimary,
                      contentColor = instrument.chassisOuter,
                    ),
                ) {
                  Icon(
                    imageVector = Icons.Filled.CloudDownload,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = stringResource(R.string.updates_download_btn),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }

                OutlinedButton(
                  onClick = onCheckUpdatesNow,
                  modifier = Modifier.height(48.dp).testTag("check_updates_now_button"),
                  shape = RoundedCornerShape(8.dp),
                  contentPadding = PaddingValues(horizontal = 12.dp),
                  border = BorderStroke(1.dp, instrument.arcGold.copy(alpha = 0.7f)),
                ) {
                  Text(
                    text = stringResource(R.string.updates_check_now_btn),
                    style = MaterialTheme.typography.labelSmall.copy(color = instrument.arcGold),
                    maxLines = 1,
                  )
                }
              }

              HorizontalDivider(color = instrument.arcPrimary.copy(alpha = 0.2f))

              // Flag: User does NOT want updates
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Checkbox) {
                      val nextDisabled = !updateSettings.disableUpdates
                      onDisableUpdatesChange(nextDisabled)
                      if (!nextDisabled) requestNotificationPermissionIfNeeded()
                    }
                    .padding(vertical = 4.dp)
                    .testTag("disable_updates_flag_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Checkbox(
                  checked = updateSettings.disableUpdates,
                  onCheckedChange = { checked ->
                    onDisableUpdatesChange(checked)
                    if (!checked) requestNotificationPermissionIfNeeded()
                  },
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("disable_updates_checkbox"),
                  colors =
                    CheckboxDefaults.colors(
                      checkedColor = instrument.ledAlert,
                      uncheckedColor = instrument.arcPrimary,
                      checkmarkColor = MaterialTheme.colorScheme.onBackground,
                    ),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = stringResource(R.string.updates_disable_flag),
                    style = MaterialTheme.typography.bodyLarge,
                    color =
                      if (updateSettings.disableUpdates) instrument.ledAlert
                      else MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = stringResource(R.string.updates_disable_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              HorizontalDivider(color = instrument.arcPrimary.copy(alpha = 0.2f))

              // Weekly Schedule Controls
              val scheduleEnabled = !updateSettings.disableUpdates
              Column(
                modifier = Modifier.fillMaxWidth().alpha(if (scheduleEnabled) 1f else 0.45f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    tint = instrument.arcGold,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = stringResource(R.string.updates_schedule_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = instrument.arcGold,
                  )
                }

                Text(
                  text = stringResource(R.string.updates_schedule_desc),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Text(
                  text = stringResource(R.string.updates_day_label).uppercase(),
                  style = MaterialTheme.typography.labelSmall,
                  color = instrument.arcPrimary,
                )

                FlowRow(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  UpdateScheduler.weekDays.forEach { day ->
                    val selected = updateSettings.dayOfWeek == day.calendarDay
                    Surface(
                      modifier =
                        Modifier.minimumInteractiveComponentSize()
                          .clip(RoundedCornerShape(6.dp))
                          .clickable(enabled = scheduleEnabled, role = Role.RadioButton) {
                            onDaySelected(day.calendarDay)
                            requestNotificationPermissionIfNeeded()
                          }
                          .testTag("day_chip_${day.shortLabel.lowercase()}"),
                      shape = RoundedCornerShape(6.dp),
                      color =
                        if (selected) instrument.arcPrimary.copy(alpha = 0.22f)
                        else instrument.oledBackground,
                      border =
                        BorderStroke(
                          width = if (selected) 1.5.dp else 1.dp,
                          color =
                            if (selected) instrument.arcPrimary
                            else instrument.hairlineBorder.copy(alpha = 0.6f),
                        ),
                    ) {
                      Text(
                        text = day.shortLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color =
                          if (selected) instrument.arcPrimary
                          else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                      )
                    }
                  }
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Hour & Minute Picker Row
                Surface(
                  modifier =
                    Modifier.fillMaxWidth()
                      .clip(RoundedCornerShape(8.dp))
                      .clickable(enabled = scheduleEnabled, role = Role.Button) {
                        showTimeDialog = true
                      }
                      .testTag("select_time_button"),
                  shape = RoundedCornerShape(8.dp),
                  color = instrument.oledBackground,
                  border = BorderStroke(1.dp, instrument.arcGold.copy(alpha = 0.55f)),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = instrument.arcGold,
                        modifier = Modifier.size(20.dp),
                      )
                      Column {
                        Text(
                          text = stringResource(R.string.updates_time_label).uppercase(),
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                          text =
                            "${UpdateScheduler.dayLabel(updateSettings.dayOfWeek)} • ${
                              UpdateScheduler.formatTime(updateSettings.hour, updateSettings.minute)
                            }",
                          style = MaterialTheme.typography.titleMedium,
                          color = MaterialTheme.colorScheme.onSurface,
                        )
                      }
                    }

                    Text(
                      text = stringResource(R.string.updates_change_time).uppercase(),
                      style = MaterialTheme.typography.labelSmall,
                      color = instrument.arcGold,
                    )
                  }
                }
              }

              // Status readout for next & last scheduled check
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = instrument.oledBackground,
                border = BorderStroke(1.dp, instrument.hairlineBorder.copy(alpha = 0.5f)),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(12.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  val nextText =
                    if (updateSettings.disableUpdates) stringResource(R.string.updates_disabled_status)
                    else
                      stringResource(
                        R.string.updates_next_check,
                        UpdateScheduler.formatDateTime(nextCheckMillis),
                      )
                  Text(
                    text = nextText,
                    style = MaterialTheme.typography.labelSmall,
                    color =
                      if (updateSettings.disableUpdates) instrument.ledAlert
                      else instrument.zoneLow,
                  )
                  val lastLabel =
                    if (updateSettings.lastCheckEpochMs > 0L)
                      UpdateScheduler.formatDateTime(updateSettings.lastCheckEpochMs)
                    else stringResource(R.string.updates_never_checked)
                  Text(
                    text = stringResource(R.string.updates_last_check, lastLabel),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              Text(
                text = stringResource(R.string.updates_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )

              AnimatedVisibility(
                visible =
                  Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    !updateSettings.disableUpdates &&
                    !hasNotificationPermission
              ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text(
                    text = stringResource(R.string.updates_permission_denied),
                    style = MaterialTheme.typography.labelSmall,
                    color = instrument.arcGold,
                  )
                  OutlinedButton(
                    onClick = {
                      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                      }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, instrument.arcGold),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.NotificationsActive,
                      contentDescription = null,
                      tint = instrument.arcGold,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = stringResource(R.string.updates_permission_btn),
                      style = MaterialTheme.typography.labelMedium,
                      color = instrument.arcGold,
                    )
                  }
                }
              }
            }
          }

          // Audio & Sensors Section
          HudPanel(accentColor = instrument.arcGold) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(if (compact) 14.dp else 16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = stringResource(R.string.audio_section_title),
                style = MaterialTheme.typography.titleLarge,
                color = instrument.arcGold,
              )
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Switch, onClick = onToggleSound)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(
                  imageVector =
                    if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp
                    else Icons.AutoMirrored.Filled.VolumeOff,
                  contentDescription = null,
                  tint =
                    if (soundEnabled) instrument.arcPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(22.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = stringResource(R.string.audio_toggle_title),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = stringResource(R.string.audio_toggle_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Switch(
                  checked = soundEnabled,
                  onCheckedChange = { onToggleSound() },
                  colors =
                    SwitchDefaults.colors(
                      checkedThumbColor = instrument.chassisOuter,
                      checkedTrackColor = instrument.arcPrimary,
                      uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                      uncheckedTrackColor = instrument.oledBackground,
                    ),
                )
              }
            }
          }

            Spacer(modifier = Modifier.height(6.dp))
          }
        }

        PinnedBannerBar(onClick = onOpenBannerLink)
      }
    }
  }

  if (showTimeDialog) {
    val timePickerState =
      rememberTimePickerState(
        initialHour = updateSettings.hour,
        initialMinute = updateSettings.minute,
        is24Hour = true,
      )
    AlertDialog(
      onDismissRequest = { showTimeDialog = false },
      containerColor = instrument.bezel,
      titleContentColor = instrument.arcPrimary,
      title = {
        Text(
          text = stringResource(R.string.time_picker_title),
          style = MaterialTheme.typography.titleLarge,
        )
      },
      text = {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          TimePicker(
            state = timePickerState,
            colors =
              TimePickerDefaults.colors(
                clockDialColor = instrument.oledBackground,
                selectorColor = instrument.arcPrimary,
                timeSelectorSelectedContainerColor = instrument.arcPrimary.copy(alpha = 0.25f),
                timeSelectorUnselectedContainerColor = instrument.oledBackground,
                timeSelectorSelectedContentColor = instrument.arcPrimary,
                timeSelectorUnselectedContentColor = MaterialTheme.colorScheme.onSurface,
              ),
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            onTimeSelected(timePickerState.hour, timePickerState.minute)
            showTimeDialog = false
            requestNotificationPermissionIfNeeded()
          }
        ) {
          Text(
            text = stringResource(R.string.dialog_confirm),
            color = instrument.arcPrimary,
          )
        }
      },
      dismissButton = {
        TextButton(onClick = { showTimeDialog = false }) {
          Text(
            text = stringResource(R.string.dialog_cancel),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      },
    )
  }
}
