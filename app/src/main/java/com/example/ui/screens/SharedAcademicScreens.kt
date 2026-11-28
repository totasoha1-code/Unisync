package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.RingtonePlayer
import com.example.data.AouRoadmapsData
import com.example.data.AppStrings
import com.example.data.LocalAppPreferences
import com.example.data.LocalizationData
import com.example.model.CalendarEvent
import com.example.model.EmailPriority
import com.example.model.EventType
import com.example.model.TextScaleOption
import com.example.model.UiState
import com.example.model.UserRole
import com.example.model.safeEnumValue
import com.example.ui.components.PlatformDownloadsDialog
import com.example.ui.components.UserAvatarChip
import com.example.ui.theme.PriorityCriticalBg
import com.example.ui.theme.PriorityHighBg
import com.example.ui.theme.PriorityLowBg
import com.example.ui.theme.PriorityNormalBg
import com.example.ui.theme.SoftOffWhite
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun formatCountdown(
    targetMillis: Long,
    nowMillis: Long,
    startingNowLabel: String = "Starting Now",
    isArabic: Boolean = false
): String {
    val diff = (targetMillis - nowMillis).coerceAtLeast(0L)
    if (diff == 0L) return startingNowLabel
    val totalSeconds = diff / 1000L
    val days = totalSeconds / 86400L
    val hours = (totalSeconds % 86400L) / 3600L
    val mins = (totalSeconds % 3600L) / 60L
    val secs = totalSeconds % 60L
    return if (isArabic) {
        if (days > 0) "${days}ي ${hours}س ${mins}د ${secs}ث"
        else String.format(Locale.US, "%02dس %02dد %02dث", hours, mins, secs)
    } else {
        if (days > 0) "${days}d ${hours}h ${mins}m ${secs}s"
        else String.format(Locale.US, "%02dh %02dm %02ds", hours, mins, secs)
    }
}

fun formatEventDate(epochMillis: Long): String {
    val fmt = SimpleDateFormat("EEE, MMM d · HH:mm", Locale.getDefault())
    return fmt.format(Date(epochMillis))
}

private fun dayKeyForMillis(epochMillis: Long): String {
    val cal = Calendar.getInstance().apply { timeInMillis = epochMillis }
    return String.format(
        Locale.US,
        "%04d-%02d-%02d",
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH)
    )
}

fun priorityIcon(priority: EmailPriority) = when (priority) {
    EmailPriority.CRITICAL -> Icons.Default.Error
    EmailPriority.HIGH -> Icons.Default.WarningAmber
    EmailPriority.NORMAL -> Icons.Default.Info
    EmailPriority.LOW -> Icons.Default.ArrowDownward
}

fun priorityColor(priority: EmailPriority) = when (priority) {
    EmailPriority.CRITICAL -> PriorityCriticalBg
    EmailPriority.HIGH -> PriorityHighBg
    EmailPriority.NORMAL -> PriorityNormalBg
    EmailPriority.LOW -> PriorityLowBg
}

@Composable
fun PriorityBadge(
    priority: EmailPriority,
    strings: AppStrings = LocalizationData.stringsFor("en")
) {
    val bg = priorityColor(priority)
    val icon = priorityIcon(priority)
    val label = LocalizationData.localizedPriority(priority, strings)
    Surface(
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = SoftOffWhite,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SoftOffWhite,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun EmailPriorityFilterAndSortBar(
    selectedFilter: EmailPriority?,
    criticalFirst: Boolean,
    allLabel: String = "All",
    strings: AppStrings = LocalizationData.stringsFor("en"),
    onSelectFilter: (EmailPriority?) -> Unit,
    onToggleSort: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChip(
            selected = !criticalFirst,
            onClick = onToggleSort,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.SwapVert,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
            },
            label = {
                Text(
                    text = if (criticalFirst) strings.criticalToLow else strings.lowToCritical,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                )
            },
            modifier = Modifier.testTag("email_priority_sort_chip")
        )

        FilterChip(
            selected = selectedFilter == null,
            onClick = { onSelectFilter(null) },
            label = { Text(allLabel, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
            modifier = Modifier.testTag("email_filter_all")
        )

        EmailPriority.entries.forEach { prio ->
            val tint = priorityColor(prio)
            val label = LocalizationData.localizedPriority(prio, strings)
            FilterChip(
                selected = selectedFilter == prio,
                onClick = { onSelectFilter(if (selectedFilter == prio) null else prio) },
                leadingIcon = {
                    Icon(
                        imageVector = priorityIcon(prio),
                        contentDescription = label,
                        tint = if (selectedFilter == prio) MaterialTheme.colorScheme.primary else tint,
                        modifier = Modifier.size(14.dp)
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                },
                modifier = Modifier.testTag("email_filter_${prio.name.lowercase()}")
            )
        }
    }
}

@Composable
fun NextUpCountdownCard(
    events: List<CalendarEvent>,
    currentTimeMillis: Long,
    sectionTitle: String,
    strings: AppStrings = LocalizationData.stringsFor("en"),
    modifier: Modifier = Modifier
) {
    val nextEvent = remember(events, currentTimeMillis) {
        events.filter { it.triggerEpochMillis >= currentTimeMillis - 60_000L }
            .minByOrNull { it.triggerEpochMillis }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = sectionTitle.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                    )
                }
                if (nextEvent != null) {
                    val evTypeEnum = safeEnumValue(nextEvent.eventType, EventType.LECTURE)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = LocalizationData.localizedEventType(evTypeEnum, strings),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            if (nextEvent == null) {
                Text(
                    text = strings.noUpcomingEventsLabel,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(
                    text = if (nextEvent.courseCode.isNotBlank()) "${nextEvent.courseCode} · ${nextEvent.title}" else nextEvent.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = formatCountdown(
                        targetMillis = nextEvent.triggerEpochMillis,
                        nowMillis = currentTimeMillis,
                        startingNowLabel = strings.startingNowLabel,
                        isArabic = strings.isArabic
                    ),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${formatEventDate(nextEvent.triggerEpochMillis)}${if (nextEvent.notes.isNotBlank()) " · ${nextEvent.notes}" else ""}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.86f)
                )
            }
        }
    }
}

@Composable
fun CalendarAndSmartAlarmScreen(
    calendarState: UiState<List<CalendarEvent>>,
    currentTimeMillis: Long,
    strings: AppStrings,
    onAddEvent: (String, String, EventType, Long, Boolean, String, Int, String) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onTestOverlayAlert: (CalendarEvent) -> Unit
) {
    val scope = rememberCoroutineScope()
    var showCreateDialog by remember { mutableStateOf(false) }
    var createAsAlarm by remember { mutableStateOf(false) }

    val nowCal = remember(currentTimeMillis / 60_000L) {
        Calendar.getInstance().apply { timeInMillis = currentTimeMillis }
    }
    var visibleMonthOffset by remember { mutableIntStateOf(0) }
    var selectedDayKey by remember { mutableStateOf<String?>(null) }

    val monthCal = remember(visibleMonthOffset) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, visibleMonthOffset)
        }
    }
    val monthHeaderFmt = remember(strings.isArabic) {
        SimpleDateFormat("MMMM yyyy", if (strings.isArabic) Locale("ar") else Locale.getDefault())
    }
    val monthTitle = monthHeaderFmt.format(monthCal.time)

    val events = (calendarState as? UiState.Success)?.data.orEmpty()
    val eventsByDay = remember(events) { events.groupBy { dayKeyForMillis(it.triggerEpochMillis) } }
    val filteredEvents = remember(events, selectedDayKey) {
        if (selectedDayKey == null) events else events.filter { dayKeyForMillis(it.triggerEpochMillis) == selectedDayKey }
    }
    val scheduledEvents = remember(filteredEvents) {
        filteredEvents.filter { it.eventType != EventType.ALARM.name }
    }
    val manualAlarms = remember(filteredEvents) {
        filteredEvents.filter { it.eventType == EventType.ALARM.name }
    }

    val selectedDateSeedMillis = remember(selectedDayKey, currentTimeMillis) {
        if (selectedDayKey == null) {
            currentTimeMillis
        } else {
            val parts = selectedDayKey!!.split("-")
            Calendar.getInstance().apply {
                timeInMillis = currentTimeMillis
                if (parts.size == 3) {
                    set(Calendar.YEAR, parts[0].toIntOrNull() ?: get(Calendar.YEAR))
                    set(Calendar.MONTH, (parts[1].toIntOrNull() ?: 1) - 1)
                    set(Calendar.DAY_OF_MONTH, parts[2].toIntOrNull() ?: get(Calendar.DAY_OF_MONTH))
                }
            }.timeInMillis
        }
    }

    val weekdays = if (strings.isArabic) {
        listOf("ح", "ن", "ث", "ر", "خ", "ج", "س")
    } else {
        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    }
    val todayKey = dayKeyForMillis(currentTimeMillis)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(6.dp))
            NextUpCountdownCard(
                events = events,
                currentTimeMillis = currentTimeMillis,
                sectionTitle = strings.nextUp,
                strings = strings
            )
        }

        // Interactive Visual Month Calendar Card
        item {
            val daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
            val firstDayOffset = monthCal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
            val totalCells = ((firstDayOffset + daysInMonth + 6) / 7) * 7
            val year = monthCal.get(Calendar.YEAR)
            val month = monthCal.get(Calendar.MONTH)

            Card(
                modifier = Modifier.fillMaxWidth().testTag("interactive_month_calendar"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { visibleMonthOffset -= 1 }, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = strings.prevLabel)
                        }
                        Text(
                            text = monthTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(onClick = { visibleMonthOffset += 1 }, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = strings.nextLabel)
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekdays.forEach { dayName ->
                            Text(
                                text = dayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    for (week in 0 until (totalCells / 7)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (dow in 0 until 7) {
                                val cellIdx = week * 7 + dow
                                val dayNum = cellIdx - firstDayOffset + 1
                                if (dayNum in 1..daysInMonth) {
                                    val keyStr = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayNum)
                                    val hasEvents = !eventsByDay[keyStr].isNullOrEmpty()
                                    val isToday = keyStr == todayKey
                                    val isSelected = selectedDayKey == keyStr

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = when {
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            isToday -> MaterialTheme.colorScheme.primaryContainer
                                            else -> MaterialTheme.colorScheme.surface
                                        },
                                        border = if (hasEvents && !isSelected) {
                                            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
                                        } else null,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                selectedDayKey = if (isSelected) null else keyStr
                                            }
                                            .testTag("calendar_day_$keyStr")
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = dayNum.toString(),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                                color = when {
                                                    isSelected -> MaterialTheme.colorScheme.onPrimary
                                                    isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                                                    else -> MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                            if (hasEvents) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                            else MaterialTheme.colorScheme.primary
                                                        )
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(Modifier.weight(1f).height(40.dp))
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedDayKey == null,
                            onClick = { selectedDayKey = null },
                            label = { Text(strings.allDatesLabel, style = MaterialTheme.typography.labelSmall) }
                        )
                        FilterChip(
                            selected = selectedDayKey == todayKey,
                            onClick = {
                                visibleMonthOffset = 0
                                selectedDayKey = todayKey
                            },
                            label = { Text(strings.todayLabel, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        createAsAlarm = false
                        showCreateDialog = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("add_calendar_event_button")
                ) {
                    Icon(Icons.Default.Event, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.addEvent, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }

                OutlinedButton(
                    onClick = {
                        createAsAlarm = true
                        showCreateDialog = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("add_manual_alarm_button")
                ) {
                    Icon(Icons.Default.Alarm, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.addAlarm, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
        }

        if (filteredEvents.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = strings.noEventsYetLabel,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        } else {
            if (scheduledEvents.isNotEmpty()) {
                item {
                    Text(
                        text = "${strings.scheduledEventsHeading} (${scheduledEvents.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(scheduledEvents, key = { it.id }) { ev ->
                    CalendarEventCard(
                        ev = ev,
                        strings = strings,
                        onPreviewTone = {
                            RingtonePlayer.playTone(ev.ringtoneId, ev.volumePercent.toInt(), scope)
                        },
                        onDelete = { onDeleteEvent(ev.id) },
                        onTestOverlay = { onTestOverlayAlert(ev) }
                    )
                }
            }

            if (manualAlarms.isNotEmpty()) {
                item {
                    Text(
                        text = "${strings.manualAlarmsHeading} (${manualAlarms.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(manualAlarms, key = { it.id }) { ev ->
                    CalendarEventCard(
                        ev = ev,
                        strings = strings,
                        onPreviewTone = {
                            RingtonePlayer.playTone(ev.ringtoneId, ev.volumePercent.toInt(), scope)
                        },
                        onDelete = { onDeleteEvent(ev.id) },
                        onTestOverlay = { onTestOverlayAlert(ev) }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showCreateDialog) {
        CreateEventOrAlarmDialog(
            isAlarmDefault = createAsAlarm,
            initialDateMillis = selectedDateSeedMillis,
            strings = strings,
            onDismiss = { showCreateDialog = false },
            onSave = { title, code, type, triggerEpochMillis, alarmOn, ringtoneId, volume, notes ->
                onAddEvent(
                    title,
                    code,
                    type,
                    triggerEpochMillis,
                    alarmOn,
                    ringtoneId,
                    volume,
                    notes
                )
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun CalendarEventCard(
    ev: CalendarEvent,
    strings: AppStrings,
    onPreviewTone: () -> Unit,
    onDelete: () -> Unit,
    onTestOverlay: () -> Unit
) {
    val rawOption = RingtonePlayer.options.firstOrNull { it.id == ev.ringtoneId }
    val toneLabel = LocalizationData.localizedRingtone(
        ev.ringtoneId,
        rawOption?.label ?: "Crystal Chime",
        strings
    )
    val evType = safeEnumValue(ev.eventType, EventType.LECTURE)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = LocalizationData.localizedEventType(evType, strings),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        if (ev.courseCode.isNotBlank()) {
                            Text(
                                text = ev.courseCode,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = ev.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = formatEventDate(ev.triggerEpochMillis),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = strings.deleteLabel,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (ev.notes.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = ev.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (ev.alarmEnabled) "$toneLabel · ${ev.volumePercent}%" else strings.alarmMutedLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = onPreviewTone) {
                        Text(strings.previewLabel, style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onTestOverlay,
                        modifier = Modifier.testTag("test_overlay_alert_${ev.id}")
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.fullAlertLabel, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateEventOrAlarmDialog(
    isAlarmDefault: Boolean,
    initialDateMillis: Long,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (String, String, EventType, Long, Boolean, String, Int, String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val seedCal = remember(initialDateMillis, isAlarmDefault) {
        Calendar.getInstance().apply {
            timeInMillis = initialDateMillis
            add(Calendar.MINUTE, if (isAlarmDefault) 1 else 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
    var pickedEpochMillis by remember { mutableLongStateOf(seedCal.timeInMillis) }
    var title by remember {
        mutableStateOf(
            if (isAlarmDefault) (if (strings.isArabic) "منبه تذكير دراسي" else "Study Reminder Alarm") else ""
        )
    }
    var courseCode by remember { mutableStateOf("M251") }
    var eventType by remember { mutableStateOf(if (isAlarmDefault) EventType.ALARM else EventType.LECTURE) }
    var alarmEnabled by remember { mutableStateOf(true) }
    var selectedRingtone by remember { mutableStateOf(RingtonePlayer.options.first().id) }
    var volumePercent by remember { mutableFloatStateOf(85f) }
    var notes by remember { mutableStateOf("") }

    val activeCal = remember(pickedEpochMillis) {
        Calendar.getInstance().apply { timeInMillis = pickedEpochMillis }
    }
    val dateFmt = remember(strings.isArabic) {
        SimpleDateFormat("EEE, MMM d, yyyy", if (strings.isArabic) Locale("ar") else Locale.getDefault())
    }
    val hourStr = String.format(Locale.US, "%02d", activeCal.get(Calendar.HOUR_OF_DAY))
    val minStr = String.format(Locale.US, "%02d", activeCal.get(Calendar.MINUTE))

    fun shiftField(field: Int, delta: Int) {
        val c = Calendar.getInstance().apply {
            timeInMillis = pickedEpochMillis
            add(field, delta)
            set(Calendar.SECOND, 0)
        }
        pickedEpochMillis = c.timeInMillis
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isAlarmDefault) strings.addManualAlarmTitle else strings.createEventTitle)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.alarmTitleLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = courseCode,
                    onValueChange = { courseCode = it },
                    label = { Text(strings.courseLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Exact Date Picker
                Text(strings.pickDateLabel, style = MaterialTheme.typography.labelLarge)
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { shiftField(Calendar.DAY_OF_MONTH, -1) }) {
                            Icon(Icons.Default.Remove, contentDescription = null)
                        }
                        Text(
                            text = dateFmt.format(Date(pickedEpochMillis)),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        IconButton(onClick = { shiftField(Calendar.DAY_OF_MONTH, 1) }) {
                            Icon(Icons.Default.Add, contentDescription = null)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = false,
                        onClick = {
                            val now = Calendar.getInstance()
                            val c = Calendar.getInstance().apply {
                                timeInMillis = pickedEpochMillis
                                set(Calendar.YEAR, now.get(Calendar.YEAR))
                                set(Calendar.MONTH, now.get(Calendar.MONTH))
                                set(Calendar.DAY_OF_MONTH, now.get(Calendar.DAY_OF_MONTH))
                            }
                            pickedEpochMillis = c.timeInMillis
                        },
                        label = { Text(strings.todayLabel) }
                    )
                    FilterChip(
                        selected = false,
                        onClick = {
                            val tmr = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 1) }
                            val c = Calendar.getInstance().apply {
                                timeInMillis = pickedEpochMillis
                                set(Calendar.YEAR, tmr.get(Calendar.YEAR))
                                set(Calendar.MONTH, tmr.get(Calendar.MONTH))
                                set(Calendar.DAY_OF_MONTH, tmr.get(Calendar.DAY_OF_MONTH))
                            }
                            pickedEpochMillis = c.timeInMillis
                        },
                        label = { Text(strings.tomorrowLabel) }
                    )
                    FilterChip(
                        selected = false,
                        onClick = { shiftField(Calendar.DAY_OF_MONTH, 3) },
                        label = { Text(if (strings.isArabic) "+3 أيام" else "+3d") }
                    )
                    FilterChip(
                        selected = false,
                        onClick = { shiftField(Calendar.DAY_OF_MONTH, 7) },
                        label = { Text(if (strings.isArabic) "+7 أيام" else "+7d") }
                    )
                }

                // Exact Time Picker
                Text(strings.pickTimeLabel, style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { shiftField(Calendar.HOUR_OF_DAY, -1) }) {
                                Icon(Icons.Default.Remove, contentDescription = null)
                            }
                            Text("${hourStr}h", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { shiftField(Calendar.HOUR_OF_DAY, 1) }) {
                                Icon(Icons.Default.Add, contentDescription = null)
                            }
                        }
                    }
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { shiftField(Calendar.MINUTE, -5) }) {
                                Icon(Icons.Default.Remove, contentDescription = null)
                            }
                            Text("${minStr}m", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { shiftField(Calendar.MINUTE, 5) }) {
                                Icon(Icons.Default.Add, contentDescription = null)
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(1 to "+1m", 15 to "+15m", 60 to "+1h").forEach { (mins, lbl) ->
                        FilterChip(
                            selected = false,
                            onClick = { pickedEpochMillis = System.currentTimeMillis() + mins * 60_000L },
                            label = { Text(lbl) }
                        )
                    }
                }

                Text(strings.appointmentTypeLabel, style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EventType.entries.forEach { t ->
                        FilterChip(
                            selected = eventType == t,
                            onClick = { eventType = t },
                            label = { Text(LocalizationData.localizedEventType(t, strings), style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.alarmEnabledLabel, style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = alarmEnabled, onCheckedChange = { alarmEnabled = it })
                }

                Text(strings.ringtoneLabel, style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    RingtonePlayer.options.forEach { opt ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = selectedRingtone == opt.id,
                                onClick = { selectedRingtone = opt.id },
                                label = { Text(LocalizationData.localizedRingtone(opt.id, opt.label, strings)) }
                            )
                            TextButton(onClick = {
                                RingtonePlayer.playTone(opt.id, volumePercent.toInt(), scope)
                            }) {
                                Text(strings.previewLabel)
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VolumeUp, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("${strings.volumeLabel}: ${volumePercent.toInt()}%", style = MaterialTheme.typography.bodyMedium)
                }
                Slider(
                    value = volumePercent,
                    onValueChange = { volumePercent = it },
                    valueRange = 10f..100f
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(strings.notesLocationLabel) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val fallbackTitle = if (strings.isArabic) "تذكير أكاديمي" else "AOU Academic Reminder"
                    onSave(
                        title.ifBlank { fallbackTitle },
                        courseCode,
                        eventType,
                        pickedEpochMillis,
                        alarmEnabled,
                        selectedRingtone,
                        volumePercent.toInt(),
                        notes
                    )
                }
            ) {
                Text(strings.saveLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelLabel) }
        }
    )
}

@Composable
fun DrawerAccountSettingsContent(
    prefs: LocalAppPreferences,
    strings: AppStrings,
    isCloudAuthenticated: Boolean,
    onCloseDrawer: () -> Unit,
    onRoleSwitch: (UserRole) -> Unit,
    onLanguageSelected: (String) -> Unit,
    onToggleDarkMode: () -> Unit,
    onTextScaleSelected: (TextScaleOption) -> Unit,
    onBranchSelected: (String) -> Unit,
    onMajorSelected: (String) -> Unit,
    onProfilePhotoPicked: (Uri) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var branchMenuExpanded by remember { mutableStateOf(false) }
    var majorMenuExpanded by remember { mutableStateOf(false) }
    var langMenuExpanded by remember { mutableStateOf(false) }
    var showDownloadsDialog by remember { mutableStateOf(false) }

    val profilePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onProfilePhotoPicked(uri)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Non-blocking internal avatar upload inside Account & Settings ONLY
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UserAvatarChip(
                profilePhotoUri = prefs.profilePhotoUri,
                size = 54.dp,
                showCameraBadge = true,
                testTag = "upload_profile_photo_button",
                onClick = {
                    profilePhotoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(strings.profilePhoto, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${if (isCloudAuthenticated) strings.cloudLabel else strings.demoLabel} · ${strings.profileTapHint}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Data Protection badge
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = strings.dataProtectionLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Role Switch
        Text(strings.chooseRole, style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = prefs.role == UserRole.STUDENT,
                onClick = { onRoleSwitch(UserRole.STUDENT) },
                label = { Text(strings.studentRole, maxLines = 1) }
            )
            FilterChip(
                selected = prefs.role == UserRole.INSTRUCTOR,
                onClick = { onRoleSwitch(UserRole.INSTRUCTOR) },
                label = { Text(strings.instructorRole, maxLines = 1) }
            )
        }

        // AOU Branch
        Box {
            OutlinedButton(
                onClick = { branchMenuExpanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("${strings.aouBranch}: ${LocalizationData.localizedBranchName(prefs.aouBranch, strings)}", maxLines = 1)
            }
            DropdownMenu(expanded = branchMenuExpanded, onDismissRequest = { branchMenuExpanded = false }) {
                AouRoadmapsData.aouBranches.forEach { branch ->
                    DropdownMenuItem(
                        text = { Text("${strings.aouPrefix} · ${LocalizationData.localizedBranchName(branch, strings)}") },
                        onClick = {
                            branchMenuExpanded = false
                            onBranchSelected(branch)
                        }
                    )
                }
            }
        }

        if (prefs.role == UserRole.STUDENT) {
            val activeMajor = AouRoadmapsData.allMajors.firstOrNull { it.id == prefs.majorId } ?: AouRoadmapsData.allMajors.first()
            Box {
                OutlinedButton(
                    onClick = { majorMenuExpanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("${strings.majorLabel}: ${LocalizationData.localizedMajorName(activeMajor, strings)}", maxLines = 1)
                }
                DropdownMenu(expanded = majorMenuExpanded, onDismissRequest = { majorMenuExpanded = false }) {
                    AouRoadmapsData.allMajors.forEach { major ->
                        DropdownMenuItem(
                            text = { Text(LocalizationData.localizedMajorName(major, strings)) },
                            onClick = {
                                majorMenuExpanded = false
                                onMajorSelected(major.id)
                            }
                        )
                    }
                }
            }
        }

        // Language (20 Languages)
        val currentLang = LocalizationData.languages.firstOrNull { it.code == prefs.languageCode }
            ?: LocalizationData.languages.first()
        Box {
            OutlinedButton(
                onClick = { langMenuExpanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("${strings.language}: ${currentLang.nativeName} (${currentLang.englishName})", maxLines = 1)
            }
            DropdownMenu(expanded = langMenuExpanded, onDismissRequest = { langMenuExpanded = false }) {
                LocalizationData.languages.forEach { lang ->
                    DropdownMenuItem(
                        text = { Text("${lang.nativeName} (${lang.englishName})") },
                        onClick = {
                            langMenuExpanded = false
                            onLanguageSelected(lang.code)
                        }
                    )
                }
            }
        }

        // Font Size Scaling (Medium, Large, Extra Large)
        Text(strings.fontSizeLabel, style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextScaleOption.entries.forEach { option ->
                FilterChip(
                    selected = prefs.textScale == option,
                    onClick = { onTextScaleSelected(option) },
                    label = { Text(LocalizationData.localizedTextScale(option, strings), maxLines = 1) },
                    modifier = Modifier.testTag("text_scale_${option.name.lowercase()}")
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(strings.darkMode, style = MaterialTheme.typography.titleMedium)
            Switch(checked = prefs.darkMode, onCheckedChange = { onToggleDarkMode() })
        }

        OutlinedButton(
            onClick = { showDownloadsDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_platform_downloads_button")
        ) {
            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(strings.getAppsLabel, maxLines = 1)
        }

        Button(
            onClick = {
                onCloseDrawer()
                onSignOut()
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("sign_out_button")
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(strings.signOut)
        }

        Spacer(Modifier.height(14.dp))
    }

    if (showDownloadsDialog) {
        PlatformDownloadsDialog(strings = strings, onDismiss = { showDownloadsDialog = false })
    }
}
