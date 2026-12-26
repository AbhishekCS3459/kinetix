package com.example.myapplication.core.data

import com.example.myapplication.core.model.AppNotification
import com.example.myapplication.core.model.GymAnnouncement
import com.example.myapplication.core.model.HomeExtraSnapshot
import com.example.myapplication.core.model.UpcomingClass
import com.example.myapplication.core.model.WeekDayItem
import com.example.myapplication.core.model.WeekDayState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

interface HomeRepository {
    val homeExtras: Flow<HomeExtraSnapshot>
    suspend fun toggleCheckIn()
    suspend fun toggleClassBooking()
    suspend fun markWorkoutStarted()
    suspend fun markAllNotificationsRead()
    suspend fun sendTrainerMessage(text: String)
}

@Singleton
class FakeHomeRepository @Inject constructor() : HomeRepository {

    private val _extras = MutableStateFlow(
        HomeExtraSnapshot(
            dateLabel = "Saturday, Dec 26",
            weekDays = listOf(
                WeekDayItem("d1", "M", "21", WeekDayState.DONE, "Upper Power · Done"),
                WeekDayItem("d2", "T", "22", WeekDayState.DONE, "Turf MetCon · Done"),
                WeekDayItem("d3", "W", "23", WeekDayState.REST, "Rest & Mobility"),
                WeekDayItem("d4", "T", "24", WeekDayState.DONE, "Lower Lab · Done"),
                WeekDayItem("d5", "F", "25", WeekDayState.DONE, "Core Reset · Done"),
                WeekDayItem("d6", "S", "26", WeekDayState.TODAY, "Upper Body Power · Today"),
                WeekDayItem("d7", "S", "27", WeekDayState.PLANNED, "Active Recovery · Planned"),
            ),
            isCheckedInToday = false,
            checkInTimeLabel = null,
            hasStartedTodaysWorkout = false,
            upcomingClass = UpcomingClass(
                id = "cls-hiit-630",
                title = "Studio HIIT Burn",
                timeLabel = "Today · 6:30 PM",
                trainerName = "Coach Rohan Kulkarni",
                spotsLeft = 4,
                isBooked = false,
            ),
            announcement = GymAnnouncement(
                id = "ann-1",
                tag = "Branch Update",
                title = "New Recovery Sauna Hours",
                body = "Indiranagar sauna now opens at 6:00 AM daily with towel service included for Pro members.",
            ),
            notifications = listOf(
                AppNotification(
                    id = "n1",
                    title = "Coach Maya sent a note",
                    body = "Slow the eccentric on Incline DB Press to 3 seconds today.",
                    timeLabel = "25m ago",
                    isUnread = true,
                ),
                AppNotification(
                    id = "n2",
                    title = "Class spot available",
                    body = "4 spots remaining in Studio HIIT Burn at 6:30 PM.",
                    timeLabel = "2h ago",
                    isUnread = true,
                ),
                AppNotification(
                    id = "n3",
                    title = "6-day streak milestone",
                    body = "You're 1 day away from your longest week streak this month.",
                    timeLabel = "Yesterday",
                    isUnread = false,
                ),
            ),
            weightChangeThisMonthKg = -2.4f,
        )
    )

    override val homeExtras: Flow<HomeExtraSnapshot> = _extras.asStateFlow()

    override suspend fun toggleCheckIn() {
        _extras.update { current ->
            val next = !current.isCheckedInToday
            current.copy(
                isCheckedInToday = next,
                checkInTimeLabel = if (next) "Checked in · Now" else null,
            )
        }
    }

    override suspend fun toggleClassBooking() {
        _extras.update { current ->
            val cls = current.upcomingClass
            val nextBooked = !cls.isBooked
            current.copy(
                upcomingClass = cls.copy(
                    isBooked = nextBooked,
                    spotsLeft = (cls.spotsLeft + if (nextBooked) -1 else 1).coerceAtLeast(0),
                )
            )
        }
    }

    override suspend fun markWorkoutStarted() {
        _extras.update { it.copy(hasStartedTodaysWorkout = true) }
    }

    override suspend fun markAllNotificationsRead() {
        _extras.update { current ->
            current.copy(
                notifications = current.notifications.map { it.copy(isUnread = false) }
            )
        }
    }

    override suspend fun sendTrainerMessage(text: String) {
        if (text.isBlank()) return
        _extras.update { current ->
            val msg = AppNotification(
                id = "sent-${System.currentTimeMillis()}",
                title = "Message sent to coach",
                body = text.trim(),
                timeLabel = "Just now",
                isUnread = false,
            )
            current.copy(notifications = listOf(msg) + current.notifications)
        }
    }
}
