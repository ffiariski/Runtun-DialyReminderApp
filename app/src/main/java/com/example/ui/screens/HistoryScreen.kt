package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DayClock
import com.example.data.DaySnapshotEntity
import com.example.ui.HistoryUiState
import java.util.Calendar

@Composable
fun HistoryScreen(
    uiState: HistoryUiState,
    modifier: Modifier = Modifier
) {
    val todayCal = remember(uiState.todayEpochDay) {
        DayClock.epochDayToCalendar(uiState.todayEpochDay)
    }
    var displayYear by remember { mutableIntStateOf(todayCal.get(Calendar.YEAR)) }
    var displayMonth by remember { mutableIntStateOf(todayCal.get(Calendar.MONTH)) }
    var selectedEpochDay by remember { mutableLongStateOf(uiState.todayEpochDay) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "title") {
                Text(
                    text = stringResource(R.string.history_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // KPI Summary Strip
            item(key = "kpis") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiStatCard(
                        icon = Icons.Rounded.LocalFireDepartment,
                        iconTint = MaterialTheme.colorScheme.primary,
                        label = stringResource(R.string.kpi_current_streak),
                        value = uiState.streakStats.currentStreak.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        icon = Icons.Rounded.EmojiEvents,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        label = stringResource(R.string.kpi_best_streak),
                        value = uiState.streakStats.bestStreak.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        icon = Icons.Rounded.CheckCircle,
                        iconTint = MaterialTheme.colorScheme.tertiary,
                        label = stringResource(R.string.kpi_total_days),
                        value = uiState.streakStats.totalCompletedDays.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 7-day bar chart built with Compose Canvas
            item(key = "chart") {
                WeeklyCompletionChartCard(last7Days = uiState.last7Days)
            }

            // Interactive Monthly Calendar
            item(key = "calendar") {
                MonthlyCalendarCard(
                    year = displayYear,
                    monthZeroBased = displayMonth,
                    todayEpochDay = uiState.todayEpochDay,
                    selectedEpochDay = selectedEpochDay,
                    snapshotsByDay = uiState.snapshotsByDay,
                    onPrevMonth = {
                        if (displayMonth == 0) {
                            displayMonth = 11
                            displayYear--
                        } else {
                            displayMonth--
                        }
                    },
                    onNextMonth = {
                        if (displayMonth == 11) {
                            displayMonth = 0
                            displayYear++
                        } else {
                            displayMonth++
                        }
                    },
                    onSelectDay = { selectedEpochDay = it }
                )
            }
        }
    }
}

@Composable
private fun KpiStatCard(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFeatureSettings = "tnum",
                    fontWeight = FontWeight.ExtraBold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WeeklyCompletionChartCard(last7Days: List<DaySnapshotEntity>) {
    val doneColor = MaterialTheme.colorScheme.tertiary
    val partialColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.section_weekly_chart),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                val count = last7Days.size.coerceAtLeast(1)
                val slotWidth = size.width / count
                val barWidth = (slotWidth * 0.44f).coerceAtMost(36.dp.toPx())
                val radius = CornerRadius(10.dp.toPx(), 10.dp.toPx())

                last7Days.forEachIndexed { idx, snapshot ->
                    val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                    // Track bar
                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset(left, 0f),
                        size = Size(barWidth, size.height),
                        cornerRadius = radius
                    )
                    val ratio = if (snapshot.totalTasks > 0) {
                        (snapshot.completedTasks.toFloat() / snapshot.totalTasks.toFloat()).coerceIn(0f, 1f)
                    } else 0f

                    if (ratio > 0f) {
                        val barHeight = (size.height * ratio).coerceAtLeast(14.dp.toPx())
                        drawRoundRect(
                            color = if (snapshot.allCompleted) doneColor else partialColor,
                            topLeft = Offset(left, size.height - barHeight),
                            size = Size(barWidth, barHeight),
                            cornerRadius = radius
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                last7Days.forEach { snapshot ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = DayClock.dayOfWeekShortLabel(snapshot.epochDay),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val pct = if (snapshot.totalTasks > 0) {
                            "${(snapshot.completedTasks * 100 / snapshot.totalTasks)}%"
                        } else "-"
                        Text(
                            text = pct,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFeatureSettings = "tnum",
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = if (snapshot.allCompleted) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlyCalendarCard(
    year: Int,
    monthZeroBased: Int,
    todayEpochDay: Long,
    selectedEpochDay: Long,
    snapshotsByDay: Map<Long, DaySnapshotEntity>,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDay: (Long) -> Unit
) {
    val firstDayCal = remember(year, monthZeroBased) {
        DayClock.yearMonthToFirstDay(year, monthZeroBased)
    }
    val daysInMonth = firstDayCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    // Convert Sunday=1..Saturday=7 to Monday=0..Sunday=6 offset
    val firstDayOffset = (firstDayCal.get(Calendar.DAY_OF_WEEK) + 5) % 7
    val firstEpochDay = remember(year, monthZeroBased) {
        DayClock.calendarToEpochDay(firstDayCal)
    }

    val weekdayHeaders = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
    val selectedSnapshot = snapshotsByDay[selectedEpochDay]

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = DayClock.monthYearLabel(year, monthZeroBased),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row {
                    IconButton(
                        onClick = onPrevMonth,
                        modifier = Modifier.testTag("calendar_prev_month")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.cd_prev_month)
                        )
                    }
                    IconButton(
                        onClick = onNextMonth,
                        modifier = Modifier.testTag("calendar_next_month")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.cd_next_month)
                        )
                    }
                }
            }

            // Weekday labels
            Row(modifier = Modifier.fillMaxWidth()) {
                weekdayHeaders.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Calendar grid
            val totalCells = firstDayOffset + daysInMonth
            val rows = (totalCells + 6) / 7
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (c in 0 until 7) {
                            val cellIndex = r * 7 + c
                            val dayNum = cellIndex - firstDayOffset + 1
                            if (dayNum < 1 || dayNum > daysInMonth) {
                                Spacer(modifier = Modifier.weight(1f))
                            } else {
                                val epochDay = firstEpochDay + (dayNum - 1)
                                val snap = snapshotsByDay[epochDay]
                                val isToday = epochDay == todayEpochDay
                                val isSelected = epochDay == selectedEpochDay
                                val allDone = snap?.allCompleted == true && snap.totalTasks > 0
                                val partial = snap != null && snap.completedTasks > 0 && !snap.allCompleted

                                val bgColor = when {
                                    allDone -> MaterialTheme.colorScheme.tertiary
                                    partial -> MaterialTheme.colorScheme.primaryContainer
                                    else -> Color.Transparent
                                }
                                val textColor = when {
                                    allDone -> MaterialTheme.colorScheme.onTertiary
                                    partial -> MaterialTheme.colorScheme.onPrimaryContainer
                                    else -> MaterialTheme.colorScheme.onSurface
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(CircleShape)
                                        .background(bgColor)
                                        .then(
                                            when {
                                                isSelected -> Modifier.border(
                                                    2.dp,
                                                    MaterialTheme.colorScheme.primary,
                                                    CircleShape
                                                )
                                                isToday -> Modifier.border(
                                                    1.dp,
                                                    MaterialTheme.colorScheme.outline,
                                                    CircleShape
                                                )
                                                else -> Modifier
                                            }
                                        )
                                        .clickable { onSelectDay(epochDay) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayNum.toString(),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFeatureSettings = "tnum",
                                            fontWeight = if (isToday || isSelected || allDone) {
                                                FontWeight.Bold
                                            } else FontWeight.Normal
                                        ),
                                        color = textColor
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Legend
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendChip(color = MaterialTheme.colorScheme.tertiary, label = stringResource(R.string.legend_done))
                LegendChip(color = MaterialTheme.colorScheme.primaryContainer, label = stringResource(R.string.legend_partial))
                LegendChip(color = MaterialTheme.colorScheme.surfaceContainerHigh, label = stringResource(R.string.legend_missed))
            }

            // Selected day breakdown card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = DayClock.formattedFullDate(selectedEpochDay),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val detailText = when {
                        selectedSnapshot == null || selectedSnapshot.totalTasks == 0 ->
                            stringResource(R.string.day_detail_empty)
                        selectedSnapshot.allCompleted ->
                            stringResource(
                                R.string.day_detail_done,
                                selectedSnapshot.completedTasks,
                                selectedSnapshot.totalTasks
                            )
                        else ->
                            stringResource(
                                R.string.day_detail_partial,
                                selectedSnapshot.completedTasks,
                                selectedSnapshot.totalTasks
                            )
                    }
                    Text(
                        text = detailText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (selectedSnapshot?.allCompleted == true && selectedSnapshot.totalTasks > 0) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendChip(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
