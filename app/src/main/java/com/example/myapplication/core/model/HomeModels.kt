package com.example.myapplication.core.model

import androidx.compose.runtime.Immutable

enum class WeekDayState(val label: String) {
    DONE("Done"),
    TODAY("Today"),
    PLANNED("Planned"),
    REST("Rest"),
}

@Immutable
data class WeekDayItem(
    val id: String,
    val dayShort: String,
    val dayNumber: String,
    val state: WeekDayState,
    val label: String,
)

@Immutable
data class UpcomingClass(
    val id: String,
    val title: String,
    val timeLabel: String,
    val trainerName: String,
    val spotsLeft: Int,
    val isBooked: Boolean,
)

@Immutable
data class GymAnnouncement(
    val id: String,
    val title: String,
    val body: String,
    val tag: String,
)

@Immutable
data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val timeLabel: String,
    val isUnread: Boolean,
)

@Immutable
data class HomeExtraSnapshot(
    val dateLabel: String,
    val weekDays: List<WeekDayItem>,
    val isCheckedInToday: Boolean,
    val checkInTimeLabel: String?,
    val hasStartedTodaysWorkout: Boolean,
    val upcomingClass: UpcomingClass,
    val announcement: GymAnnouncement,
    val notifications: List<AppNotification>,
    val weightChangeThisMonthKg: Float,
)
