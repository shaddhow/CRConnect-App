package com.example.crconnect.student.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.crconnect.student.ClassModel
import com.example.crconnect.R
import com.example.crconnect.StudentDashboardActivity
import java.util.Calendar
import java.util.Locale

object RoutineNotificationHelper {
    private const val TAG = "RoutineNotifHelper"

    const val CHANNEL_CLASS_REMINDERS = "crconnect_class_reminders"
    const val CHANNEL_CR_NOTICES = "crconnect_cr_notices"
    const val CHANNEL_ATTENDANCE = "crconnect_attendance_alerts"

    const val ACTION_CLASS_REMINDER = "com.example.crconnect.ACTION_CLASS_REMINDER"
    const val ACTION_MORNING_BRIEFING = "com.example.crconnect.ACTION_MORNING_BRIEFING"

    const val EXTRA_COURSE_NAME = "extra_course_name"
    const val EXTRA_TIME_SLOT = "extra_time_slot"
    const val EXTRA_ROOM = "extra_room"
    const val EXTRA_CLASS_COUNT = "extra_class_count"
    const val EXTRA_DAY_NAME = "extra_day_name"
    const val EXTRA_DAY_INDEX = "extra_day_index"
    const val EXTRA_REQUEST_CODE = "extra_request_code"
    const val EXTRA_REMINDER_MINS = "extra_reminder_mins"
    const val EXTRA_REMINDER_NOTE = "extra_reminder_note"

    private const val BRIEFING_CODE_BASE = 1000
    private const val CLASS_CODE_BASE = 1100
    private const val MAX_CLASS_ALARMS = 100
    private const val PREF_ALARM_META = "crconnect_alarm_meta"
    private const val KEY_LAST_CLASS_COUNT = "last_class_alarm_count"

    @JvmStatic
    fun initNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return

            // 1. Class Reminders Channel
            val reminderChannel = NotificationChannel(
                CHANNEL_CLASS_REMINDERS,
                "Class Reminders & Schedule",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Timely alerts 15 minutes before your upcoming classes and room assignments"
                enableVibration(true)
                setShowBadge(true)
            }

            // 2. CR Announcements Channel
            val noticeChannel = NotificationChannel(
                CHANNEL_CR_NOTICES,
                "CR Announcements & Urgent Notices",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Instant notifications when your CR broadcasts class changes, submissions, or notices"
                enableVibration(true)
                setShowBadge(true)
            }

            // 3. Attendance Alerts Channel
            val attendanceChannel = NotificationChannel(
                CHANNEL_ATTENDANCE,
                "Attendance & Academic Warnings",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Warning alerts if your course attendance drops below the 75% exam eligibility threshold"
                enableVibration(true)
                setShowBadge(true)
            }

            manager.createNotificationChannel(reminderChannel)
            manager.createNotificationChannel(noticeChannel)
            manager.createNotificationChannel(attendanceChannel)
        }
    }

    /**
     * Schedules alarms for all classes in the student's weekly routine.
     */
    fun scheduleAllRoutines(context: Context, classMap: Map<Int, List<ClassModel>>) {
        if (!NotificationRepository.isClassReminderEnabled(context)) {
            cancelAllRoutineAlarms(context)
            return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val reminderMins = NotificationRepository.getReminderMinutes(context)

        // 1. Cancel previous pending alarms
        cancelAllRoutineAlarms(context)

        var classAlarmOffset = 0
        var totalScheduled = 0

        classMap.forEach { (dayIndex, classes) ->
            if (classes.isEmpty()) return@forEach
            val calendarDayOfWeek = mapBubtDayIndexToCalendarDay(dayIndex)

            // Schedule morning briefing at 8:00 AM on this class day (stable code 1000..1006)
            if (NotificationRepository.isMorningBriefingEnabled(context) && dayIndex in 0..6) {
                scheduleMorningBriefingAlarm(
                    context = context,
                    alarmManager = alarmManager,
                    calendarDayOfWeek = calendarDayOfWeek,
                    dayIndex = dayIndex,
                    classes = classes,
                    requestCode = BRIEFING_CODE_BASE + dayIndex
                )
                totalScheduled++
            }

            // Schedule individual reminder alarms before each class (respects per-class override & cancel-today)
            classes.forEach { classModel ->
                if (classAlarmOffset >= MAX_CLASS_ALARMS) return@forEach
                if (classModel.isCancelledToday) return@forEach
                val effectiveReminderMins = resolveEffectiveReminderMinutes(classModel.reminderMinutes, reminderMins)
                if (effectiveReminderMins <= 0) return@forEach

                val timeParts = parseStartTimeMinutes(classModel.timeSlot)
                if (timeParts != null) {
                    val (hour, minute) = timeParts
                    val triggerAtMillis = computeNextWeeklyTriggerMillis(
                        targetDayOfWeek = calendarDayOfWeek,
                        hourOfDay = hour,
                        minute = minute,
                        offsetMinutes = -effectiveReminderMins
                    )
                    val requestCode = CLASS_CODE_BASE + classAlarmOffset++

                    val intent = Intent(context, RoutineAlarmReceiver::class.java).apply {
                        action = ACTION_CLASS_REMINDER
                        putExtra(EXTRA_COURSE_NAME, classModel.courseName)
                        putExtra(EXTRA_TIME_SLOT, classModel.timeSlot)
                        putExtra(EXTRA_ROOM, classModel.room)
                        putExtra(EXTRA_DAY_INDEX, dayIndex)
                        putExtra(EXTRA_REQUEST_CODE, requestCode)
                        putExtra(EXTRA_REMINDER_MINS, effectiveReminderMins)
                        putExtra(EXTRA_REMINDER_NOTE, classModel.reminderNote)
                    }

                    val pendingIntent = PendingIntent.getBroadcast(
                        context,
                        requestCode,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

                    scheduleExactOrFallback(alarmManager, triggerAtMillis, pendingIntent)
                    totalScheduled++
                }
            }
        }
        context.getSharedPreferences(PREF_ALARM_META, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_LAST_CLASS_COUNT, classAlarmOffset)
            .apply()
        Log.d(TAG, "Scheduled $totalScheduled alarms successfully")
    }

    internal fun computeNextWeeklyTriggerMillis(
        targetDayOfWeek: Int,
        hourOfDay: Int,
        minute: Int,
        offsetMinutes: Int = 0,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            val currentDayOfWeek = get(Calendar.DAY_OF_WEEK)
            val daysUntil = (targetDayOfWeek - currentDayOfWeek + 7) % 7
            add(Calendar.DAY_OF_YEAR, daysUntil)
            set(Calendar.HOUR_OF_DAY, hourOfDay)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (offsetMinutes != 0) {
                add(Calendar.MINUTE, offsetMinutes)
            }
            while (timeInMillis <= nowMillis) {
                add(Calendar.DAY_OF_YEAR, 7)
            }
        }
        return cal.timeInMillis
    }

    private fun scheduleExactOrFallback(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        try {
            val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
            if (canExact) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                } else {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        } catch (e: SecurityException) {
            Log.w(TAG, "Cannot set exact alarm, falling back to standard alarm: ${e.message}")
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    fun rescheduleAlarmForNextWeek(context: Context, firedIntent: Intent) {
        if (!NotificationRepository.isClassReminderEnabled(context)) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val action = firedIntent.action ?: return
        val requestCode = firedIntent.getIntExtra(EXTRA_REQUEST_CODE, -1)
        val dayIndex = firedIntent.getIntExtra(EXTRA_DAY_INDEX, -1)
        if (requestCode < 0 || dayIndex !in 0..6) return

        val calendarDayOfWeek = mapBubtDayIndexToCalendarDay(dayIndex)
        val triggerAtMillis = when (action) {
            ACTION_CLASS_REMINDER -> {
                val timeSlot = firedIntent.getStringExtra(EXTRA_TIME_SLOT) ?: return
                val timeParts = parseStartTimeMinutes(timeSlot) ?: return
                val extraMins = firedIntent.getIntExtra(EXTRA_REMINDER_MINS, -1)
                val reminderMins = if (extraMins > 0) extraMins else NotificationRepository.getReminderMinutes(context)
                computeNextWeeklyTriggerMillis(
                    targetDayOfWeek = calendarDayOfWeek,
                    hourOfDay = timeParts.first,
                    minute = timeParts.second,
                    offsetMinutes = -reminderMins
                )
            }
            ACTION_MORNING_BRIEFING -> {
                if (!NotificationRepository.isMorningBriefingEnabled(context)) return
                computeNextWeeklyTriggerMillis(
                    targetDayOfWeek = calendarDayOfWeek,
                    hourOfDay = 8,
                    minute = 0
                )
            }
            else -> return
        }

        val nextIntent = Intent(context, RoutineAlarmReceiver::class.java).apply {
            this.action = action
            putExtras(firedIntent)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            nextIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleExactOrFallback(alarmManager, triggerAtMillis, pendingIntent)
    }

    fun rescheduleAllFromRepository(context: Context) {
        val repo = com.example.crconnect.student.RoutineRepository(context)
        val entries = repo.getClassEntries()
        val daysList = listOf("SAT", "SUN", "MON", "TUE", "WED", "THR", "FRI")
        val classMap = mutableMapOf<Int, MutableList<ClassModel>>()

        if (entries.isNotEmpty()) {
            entries.forEach { entry ->
                val normDay = repo.normalizeDay(entry.day)
                val dIdx = daysList.indexOf(normDay)
                if (dIdx >= 0) {
                    val slot = "${entry.startTime} - ${entry.endTime}"
                    val courseDisplay = if (entry.faculty.isNotBlank() && entry.faculty != "TBA" && !entry.course.contains("(")) {
                        "${entry.course} (${entry.faculty})"
                    } else {
                        entry.course
                    }
                    classMap.getOrPut(dIdx) { mutableListOf() }.add(
                        ClassModel(
                            id = "${normDay}_${entry.course}_${entry.startTime}",
                            timeSlot = slot,
                            courseName = courseDisplay,
                            room = entry.room,
                            reminderMinutes = entry.reminderMinutes,
                            reminderNote = entry.reminderNote.orEmpty(),
                            classType = entry.classType?.takeIf { it.isNotBlank() } ?: "Theory",
                            meetingLink = entry.meetingLink.orEmpty()
                        )
                    )
                }
            }
        } else {
            val cachedRoutine = com.example.crconnect.RoutineLocalCache.loadRoutineLocally(context)
            cachedRoutine?.forEach { entry ->
                val normDay = repo.normalizeDay(entry.getDay() ?: "")
                val dIdx = daysList.indexOf(normDay)
                if (dIdx >= 0) {
                    val code = entry.getDisplayCourseCode()
                    val slot = if (!entry.timeSlot.isNullOrBlank()) entry.timeSlot else "${entry.getStartTime()} - ${entry.getEndTime()}"
                    val faculty = entry.getDisplayFaculty()
                    val room = entry.getRoomNumber()
                    classMap.getOrPut(dIdx) { mutableListOf() }.add(
                        ClassModel(
                            id = "${code}_${slot}",
                            timeSlot = slot,
                            courseName = if (faculty.isNotBlank() && faculty != "Faculty") "$code ($faculty)" else code,
                            room = room
                        )
                    )
                }
            }
        }

        if (classMap.isNotEmpty()) {
            scheduleAllRoutines(context, classMap)
        }
    }

    private fun scheduleMorningBriefingAlarm(
        context: Context,
        alarmManager: AlarmManager,
        calendarDayOfWeek: Int,
        dayIndex: Int,
        classes: List<ClassModel>,
        requestCode: Int
    ) {
        val triggerAtMillis = computeNextWeeklyTriggerMillis(
            targetDayOfWeek = calendarDayOfWeek,
            hourOfDay = 8,
            minute = 0
        )

        val firstClass = classes.firstOrNull()
        val intent = Intent(context, RoutineAlarmReceiver::class.java).apply {
            action = ACTION_MORNING_BRIEFING
            putExtra(EXTRA_DAY_NAME, getDayNameByIndex(dayIndex))
            putExtra(EXTRA_DAY_INDEX, dayIndex)
            putExtra(EXTRA_REQUEST_CODE, requestCode)
            putExtra(EXTRA_CLASS_COUNT, classes.size)
            putExtra(EXTRA_TIME_SLOT, firstClass?.timeSlot ?: "")
            putExtra(EXTRA_COURSE_NAME, firstClass?.courseName ?: "")
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        scheduleExactOrFallback(alarmManager, triggerAtMillis, pendingIntent)
    }

    fun cancelAllRoutineAlarms(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        fun cancelCode(requestCode: Int, action: String) {
            val intent = Intent(context, RoutineAlarmReceiver::class.java).apply {
                this.action = action
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }

        // Cancel morning briefing slots (1000..1006) and legacy overlap slots
        for (i in BRIEFING_CODE_BASE until BRIEFING_CODE_BASE + 7) {
            cancelCode(i, ACTION_MORNING_BRIEFING)
            cancelCode(i, ACTION_CLASS_REMINDER)
        }
        val lastCount = context.getSharedPreferences(PREF_ALARM_META, Context.MODE_PRIVATE)
            .getInt(KEY_LAST_CLASS_COUNT, MAX_CLASS_ALARMS)
            .coerceIn(0, MAX_CLASS_ALARMS)
        for (i in CLASS_CODE_BASE until CLASS_CODE_BASE + lastCount) {
            cancelCode(i, ACTION_CLASS_REMINDER)
        }
    }

    internal fun resolveEffectiveReminderMinutes(perClassMinutes: Int?, globalDefaultMinutes: Int): Int {
        return perClassMinutes ?: globalDefaultMinutes
    }

    internal fun formatReminderTitle(courseName: String, reminderMins: Int): String {
        val cleanCourse = if (courseName.contains("(")) courseName.substringBefore("(").trim() else courseName.trim()
        val mins = reminderMins.coerceAtLeast(1)
        return "Class in $mins mins: $cleanCourse"
    }

    internal fun computeClassNotificationId(courseName: String, timeSlot: String): Int {
        return "${courseName.trim()}|${timeSlot.trim()}".hashCode()
    }

    /**
     * Show high-priority heads-up notification 15 mins before an upcoming class.
     */
    fun showClassReminderNotification(
        context: Context,
        courseName: String,
        timeSlot: String,
        room: String,
        reminderMinsOverride: Int = -1,
        reminderNote: String = ""
    ) {
        initNotificationChannels(context)

        val reminderMins = if (reminderMinsOverride > 0) reminderMinsOverride else NotificationRepository.getReminderMinutes(context)
        val cleanRoom = if (room.startsWith("Room", ignoreCase = true)) room else "Room $room"
        val cleanTime = timeSlot.split("-", "–").firstOrNull()?.trim() ?: timeSlot
        val cleanNote = reminderNote.trim()

        val title = formatReminderTitle(courseName, reminderMins)
        val body = if (cleanNote.isNotBlank()) {
            "Starts at $cleanTime in $cleanRoom · Note: $cleanNote"
        } else {
            "Starts at $cleanTime in $cleanRoom. Get ready!"
        }

        // Save to in-app notification center
        NotificationRepository.saveNotification(
            context,
            InAppNotificationModel(
                title = title,
                body = body,
                type = NotificationType.CLASS_REMINDER,
                actionData = timeSlot
            )
        )

        val intent = Intent(context, StudentDashboardActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            (System.currentTimeMillis() % 10000).toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notification = NotificationCompat.Builder(context, CHANNEL_CLASS_REMINDERS)
            .setSmallIcon(R.drawable.ic_nav_routine)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$body\nCourse: $courseName\nAssigned: $cleanRoom"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setAutoCancel(true)
            .setSound(soundUri)
            .setContentIntent(pendingIntent)
            .build()

        if (!NotificationPermissionHelper.hasNotificationPermission(context)) return
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        notificationManager?.notify(computeClassNotificationId(courseName, timeSlot), notification)
    }

    /**
     * Show morning briefing notification at 8:00 AM on class days.
     */
    fun showMorningBriefingNotification(
        context: Context,
        dayName: String,
        classCount: Int,
        firstTime: String,
        firstCourse: String
    ) {
        initNotificationChannels(context)

        val title = "Good morning! Classes on $dayName"
        val body = if (classCount > 0) {
            "You have $classCount ${if (classCount == 1) "class" else "classes"} today, starting with $firstCourse at $firstTime."
        } else {
            "No classes scheduled for today. Enjoy your day off!"
        }

        NotificationRepository.saveNotification(
            context,
            InAppNotificationModel(
                title = title,
                body = body,
                type = NotificationType.CLASS_REMINDER
            )
        )

        val intent = Intent(context, StudentDashboardActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            (System.currentTimeMillis() % 10000).toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_CLASS_REMINDERS)
            .setSmallIcon(R.drawable.ic_nav_routine)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        if (!NotificationPermissionHelper.hasNotificationPermission(context)) return
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        notificationManager?.notify(8001, notification)
    }

    /**
     * Show instant push notification when CR posts an announcement.
     */
    fun showCrNoticeNotification(
        context: Context,
        title: String,
        body: String,
        postedBy: String
    ) {
        if (!NotificationRepository.isCrAnnouncementEnabled(context)) return
        initNotificationChannels(context)

        val notifTitle = "CR Notice: $title"
        val notifBody = if (postedBy.isNotBlank()) "$body (by $postedBy)" else body

        NotificationRepository.saveNotification(
            context,
            InAppNotificationModel(
                title = notifTitle,
                body = notifBody,
                type = NotificationType.CR_NOTICE
            )
        )

        val intent = Intent(context, StudentDashboardActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            (System.currentTimeMillis() % 10000).toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notification = NotificationCompat.Builder(context, CHANNEL_CR_NOTICES)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(notifTitle)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$body\n\nPosted by: $postedBy"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setSound(soundUri)
            .setContentIntent(pendingIntent)
            .build()

        if (!NotificationPermissionHelper.hasNotificationPermission(context)) return
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        notificationManager?.notify((title + body).hashCode(), notification)
    }

    /**
     * Show warning notification when course attendance drops below 75%.
     */
    fun showAttendanceAlertNotification(
        context: Context,
        courseCode: String,
        percentage: Int
    ) {
        if (!NotificationRepository.isAttendanceAlertEnabled(context)) return
        initNotificationChannels(context)

        val title = "Attendance Alert: $courseCode"
        val body = "Your attendance is currently $percentage%. Attend upcoming classes to stay above the 75% exam safe zone."

        NotificationRepository.saveNotification(
            context,
            InAppNotificationModel(
                title = title,
                body = body,
                type = NotificationType.ATTENDANCE_ALERT
            )
        )

        val intent = Intent(context, StudentDashboardActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            (System.currentTimeMillis() % 10000).toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ATTENDANCE)
            .setSmallIcon(R.drawable.ic_nav_attendance)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        if (!NotificationPermissionHelper.hasNotificationPermission(context)) return
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        notificationManager?.notify(courseCode.hashCode(), notification)
    }

    private fun mapBubtDayIndexToCalendarDay(dayIndex: Int): Int {
        return when (dayIndex) {
            0 -> Calendar.SATURDAY
            1 -> Calendar.SUNDAY
            2 -> Calendar.MONDAY
            3 -> Calendar.TUESDAY
            4 -> Calendar.WEDNESDAY
            5 -> Calendar.THURSDAY
            6 -> Calendar.FRIDAY
            else -> Calendar.SATURDAY
        }
    }

    private fun getDayNameByIndex(dayIndex: Int): String {
        return when (dayIndex) {
            0 -> "Saturday"
            1 -> "Sunday"
            2 -> "Monday"
            3 -> "Tuesday"
            4 -> "Wednesday"
            5 -> "Thursday"
            6 -> "Friday"
            else -> "Today"
        }
    }

    private fun parseStartTimeMinutes(timeSlot: String): Pair<Int, Int>? {
        return try {
            val startPart = timeSlot.split("-", "–").firstOrNull()?.trim() ?: return null
            val isPm = startPart.contains("PM", ignoreCase = true)
            val isAm = startPart.contains("AM", ignoreCase = true)
            val cleanTime = startPart.replace("AM", "", ignoreCase = true).replace("PM", "", ignoreCase = true).trim()
            val colonParts = cleanTime.split(":")
            var hour = colonParts[0].trim().toInt()
            val min = if (colonParts.size > 1) colonParts[1].trim().toInt() else 0
            if (isPm && hour < 12) hour += 12
            if (isAm && hour == 12) hour = 0
            Pair(hour, min)
        } catch (e: Exception) {
            null
        }
    }
}

