package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DayClock
import com.example.data.DaySnapshotEntity
import com.example.data.ReminderSettings
import com.example.data.RoutineTaskEntity
import com.example.data.RuntunRepository
import com.example.data.StreakCalculator
import com.example.data.StreakStats
import com.example.notifications.NotificationHelper
import com.example.notifications.ReminderScheduler
import com.example.util.LauncherIconManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DailyTaskItem(
    val task: RoutineTaskEntity,
    val isCompletedToday: Boolean
)

data class WeekDayDot(
    val epochDay: Long,
    val shortLabel: String,
    val dayNumber: Int,
    val isToday: Boolean,
    val allCompleted: Boolean,
    val hasPartialProgress: Boolean
)

data class TodayUiState(
    val todayEpochDay: Long = DayClock.todayEpochDay(),
    val formattedDate: String = DayClock.formattedFullDate(DayClock.todayEpochDay()),
    val tasks: List<DailyTaskItem> = emptyList(),
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val streakStats: StreakStats = StreakStats(0, 0, 0, false),
    val weekStrip: List<WeekDayDot> = emptyList(),
    val allDoneToday: Boolean = false
)

data class HistoryUiState(
    val todayEpochDay: Long = DayClock.todayEpochDay(),
    val streakStats: StreakStats = StreakStats(0, 0, 0, false),
    val snapshotsByDay: Map<Long, DaySnapshotEntity> = emptyMap(),
    val last7Days: List<DaySnapshotEntity> = emptyList()
)

sealed interface UiEvent {
    data class ShowMessage(val message: String) : UiEvent
    data class StreakIncremented(val newStreak: Int) : UiEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class RuntunViewModel(
    application: Application,
    private val repository: RuntunRepository
) : AndroidViewModel(application) {

    private val _todayEpochDay = MutableStateFlow(DayClock.todayEpochDay())

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private val todayCompletionsFlow = _todayEpochDay.flatMapLatest { day ->
        repository.observeCompletionsForDay(day)
    }

    val todayUiState: StateFlow<TodayUiState> = combine(
        _todayEpochDay,
        repository.activeTasks,
        todayCompletionsFlow,
        repository.allSnapshots
    ) { today, activeTasks, completions, snapshots ->
        val completedIds = completions.map { it.taskId }.toSet()
        val items = activeTasks.map { task ->
            DailyTaskItem(
                task = task,
                isCompletedToday = task.id in completedIds
            )
        }
        val completedCount = items.count { it.isCompletedToday }
        val totalCount = items.size
        val allDone = totalCount > 0 && completedCount == totalCount

        val snapshotsMap = snapshots.associateBy { it.epochDay }
        // Build live week strip (last 7 days ending today)
        val weekStrip = (today - 6L..today).map { day ->
            val snap = snapshotsMap[day]
            val isToday = day == today
            val done = if (isToday) allDone else (snap?.allCompleted == true && (snap.totalTasks > 0))
            val partial = if (isToday) {
                completedCount > 0 && !allDone
            } else {
                snap != null && snap.completedTasks > 0 && !snap.allCompleted
            }
            val cal = DayClock.epochDayToCalendar(day)
            WeekDayDot(
                epochDay = day,
                shortLabel = DayClock.dayOfWeekShortLabel(day),
                dayNumber = cal.get(java.util.Calendar.DAY_OF_MONTH),
                isToday = isToday,
                allCompleted = done,
                hasPartialProgress = partial
            )
        }

        val effectiveSnapshots = if (totalCount > 0) {
            snapshots.filterNot { it.epochDay == today } + DaySnapshotEntity(
                epochDay = today,
                totalTasks = totalCount,
                completedTasks = completedCount,
                allCompleted = allDone
            )
        } else {
            snapshots.filterNot { it.epochDay == today }
        }

        val stats = StreakCalculator.calculate(effectiveSnapshots, today)

        TodayUiState(
            todayEpochDay = today,
            formattedDate = DayClock.formattedFullDate(today),
            tasks = items,
            completedCount = completedCount,
            totalCount = totalCount,
            streakStats = stats,
            weekStrip = weekStrip,
            allDoneToday = allDone
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TodayUiState()
    )

    val historyUiState: StateFlow<HistoryUiState> = combine(
        _todayEpochDay,
        repository.allSnapshots
    ) { today, snapshots ->
        val map = snapshots.associateBy { it.epochDay }
        val stats = StreakCalculator.calculate(snapshots, today)
        val last7 = (today - 6L..today).map { day ->
            map[day] ?: DaySnapshotEntity(
                epochDay = day,
                totalTasks = 0,
                completedTasks = 0,
                allCompleted = false
            )
        }
        HistoryUiState(
            todayEpochDay = today,
            streakStats = stats,
            snapshotsByDay = map,
            last7Days = last7
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HistoryUiState()
    )

    val reminderSettings: StateFlow<ReminderSettings> = repository.preferences.reminderSettings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ReminderSettings()
        )

    init {
        viewModelScope.launch {
            val settings = repository.preferences.getReminderSettingsOnce()
            if (settings.enabled && NotificationHelper.hasNotificationPermission(application)) {
                ReminderScheduler.scheduleDaily(application, settings.hour, settings.minute)
            }
        }
        // Keep Android home-screen launcher icon synced with real Room state (avoiding initial placeholder flicker).
        viewModelScope.launch {
            combine(
                repository.activeTasks,
                todayCompletionsFlow
            ) { activeTasks, completions ->
                val activeIds = activeTasks.map { it.id }.toSet()
                val completedCount = completions.count { it.taskId in activeIds }
                activeTasks.isNotEmpty() && completedCount == activeTasks.size
            }
                .distinctUntilChanged()
                .collect { isStreakLit ->
                    LauncherIconManager.sync(getApplication(), isStreakLit = isStreakLit)
                }
        }
    }

    fun refreshTodayIfNeeded() {
        val current = DayClock.todayEpochDay()
        if (_todayEpochDay.value != current) {
            _todayEpochDay.value = current
        }
    }

    fun addTask(title: String, note: String, preferredTime: String, iconKey: String) {
        viewModelScope.launch {
            repository.addTask(title, note, preferredTime, iconKey)
            _events.emit(UiEvent.ShowMessage("Tugas \"${title.trim()}\" ditambahkan"))
        }
    }

    fun updateTask(task: RoutineTaskEntity, title: String, note: String, preferredTime: String, iconKey: String) {
        viewModelScope.launch {
            repository.updateTask(
                task.copy(
                    title = title,
                    note = note,
                    preferredTime = preferredTime,
                    iconKey = iconKey
                )
            )
            _events.emit(UiEvent.ShowMessage("Tugas diperbarui"))
        }
    }

    fun deleteTask(task: RoutineTaskEntity) {
        viewModelScope.launch {
            val result = repository.archiveTask(task.id)
            _events.emit(UiEvent.ShowMessage("Tugas \"${task.title}\" dihapus"))
            handleStreakCelebration(result.becameAllCompletedToday, result.newStreakCount)
        }
    }

    fun toggleTask(item: DailyTaskItem) {
        viewModelScope.launch {
            val result = repository.toggleTaskCompletion(
                taskId = item.task.id,
                currentlyDone = item.isCompletedToday,
                epochDay = _todayEpochDay.value
            )
            handleStreakCelebration(result.becameAllCompletedToday, result.newStreakCount)
        }
    }

    private suspend fun handleStreakCelebration(becameAllCompleted: Boolean, newStreak: Int) {
        if (!becameAllCompleted || newStreak <= 0) return
        _events.emit(UiEvent.StreakIncremented(newStreak))
        val settings = repository.preferences.getReminderSettingsOnce()
        if (settings.celebrateStreak) {
            NotificationHelper.showCelebrationNotification(getApplication(), newStreak)
        }
    }

    fun setReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.preferences.setReminderEnabled(enabled)
            val app = getApplication<Application>()
            if (enabled) {
                val settings = repository.preferences.getReminderSettingsOnce()
                ReminderScheduler.scheduleDaily(app, settings.hour, settings.minute)
                val formatted = DayClock.formatTime(settings.hour, settings.minute)
                _events.emit(UiEvent.ShowMessage("Pengingat diatur pukul $formatted"))
            } else {
                ReminderScheduler.cancelDaily(app)
                _events.emit(UiEvent.ShowMessage("Pengingat harian dimatikan"))
            }
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.preferences.setReminderTime(hour, minute)
            val settings = repository.preferences.getReminderSettingsOnce()
            if (settings.enabled) {
                ReminderScheduler.scheduleDaily(getApplication(), hour, minute)
            }
            val formatted = DayClock.formatTime(hour, minute)
            _events.emit(UiEvent.ShowMessage("Pengingat diatur pukul $formatted"))
        }
    }

    fun setSmartOnlyIncomplete(enabled: Boolean) {
        viewModelScope.launch {
            repository.preferences.setSmartOnlyIncomplete(enabled)
        }
    }

    fun setCelebrateStreak(enabled: Boolean) {
        viewModelScope.launch {
            repository.preferences.setCelebrateStreak(enabled)
        }
    }

    fun sendTestNotification() {
        viewModelScope.launch {
            val sent = NotificationHelper.showTestNotification(getApplication())
            if (sent) {
                _events.emit(UiEvent.ShowMessage("Notifikasi uji coba dikirim"))
            } else {
                _events.emit(UiEvent.ShowMessage("Aktifkan izin notifikasi terlebih dahulu"))
            }
        }
    }

    fun onNotificationPermissionResult(granted: Boolean) {
        viewModelScope.launch {
            if (granted) {
                val settings = repository.preferences.getReminderSettingsOnce()
                if (settings.enabled) {
                    ReminderScheduler.scheduleDaily(getApplication(), settings.hour, settings.minute)
                }
                _events.emit(UiEvent.ShowMessage("Notifikasi aktif!"))
            }
        }
    }

    class Factory(
        private val application: Application,
        private val repository: RuntunRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RuntunViewModel(application, repository) as T
        }
    }
}
