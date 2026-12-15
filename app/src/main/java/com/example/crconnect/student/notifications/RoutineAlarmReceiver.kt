package com.example.crconnect.student.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class RoutineAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return
        val action = intent.action ?: return
        Log.d("RoutineAlarmReceiver", "Alarm received: $action")

        when (action) {
            RoutineNotificationHelper.ACTION_CLASS_REMINDER -> {
                val courseName = intent.getStringExtra(RoutineNotificationHelper.EXTRA_COURSE_NAME) ?: "Upcoming Class"
                val timeSlot = intent.getStringExtra(RoutineNotificationHelper.EXTRA_TIME_SLOT) ?: "Upcoming"
                val room = intent.getStringExtra(RoutineNotificationHelper.EXTRA_ROOM) ?: "TBA"
                val reminderMins = intent.getIntExtra(RoutineNotificationHelper.EXTRA_REMINDER_MINS, -1)
                val reminderNote = intent.getStringExtra(RoutineNotificationHelper.EXTRA_REMINDER_NOTE) ?: ""

                RoutineNotificationHelper.showClassReminderNotification(
                    context = context,
                    courseName = courseName,
                    timeSlot = timeSlot,
                    room = room,
                    reminderMinsOverride = reminderMins,
                    reminderNote = reminderNote
                )
                RoutineNotificationHelper.rescheduleAlarmForNextWeek(context, intent)
            }
            RoutineNotificationHelper.ACTION_MORNING_BRIEFING -> {
                val dayName = intent.getStringExtra(RoutineNotificationHelper.EXTRA_DAY_NAME) ?: "Today"
                val classCount = intent.getIntExtra(RoutineNotificationHelper.EXTRA_CLASS_COUNT, 0)
                val firstTime = intent.getStringExtra(RoutineNotificationHelper.EXTRA_TIME_SLOT) ?: ""
                val firstCourse = intent.getStringExtra(RoutineNotificationHelper.EXTRA_COURSE_NAME) ?: ""

                RoutineNotificationHelper.showMorningBriefingNotification(
                    context = context,
                    dayName = dayName,
                    classCount = classCount,
                    firstTime = firstTime,
                    firstCourse = firstCourse
                )
                RoutineNotificationHelper.rescheduleAlarmForNextWeek(context, intent)
            }
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_TIME_CHANGED -> {
                Log.d("RoutineAlarmReceiver", "System event ($action). Rescheduling routine alarms...")
                try {
                    RoutineNotificationHelper.rescheduleAllFromRepository(context)
                } catch (e: Exception) {
                    Log.e("RoutineAlarmReceiver", "Failed to reschedule routine alarms", e)
                }
            }
        }
    }
}

