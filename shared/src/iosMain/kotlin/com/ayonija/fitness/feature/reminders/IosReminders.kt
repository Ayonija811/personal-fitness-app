package com.ayonija.fitness.feature.reminders

import platform.Foundation.NSDateComponents
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter

private const val ID_PREFIX = "fitmate."

actual fun createReminderScheduler(): ReminderScheduler = IosReminderScheduler()

private class IosReminderScheduler : ReminderScheduler {
    private val center get() = UNUserNotificationCenter.currentNotificationCenter()

    override fun schedule(reminders: List<Reminder>) {
        val center = center
        // Remove every FitMate reminder first, then add the new set.
        center.getPendingNotificationRequestsWithCompletionHandler { pending ->
            val old = pending.orEmpty().mapNotNull { (it as? UNNotificationRequest)?.identifier }.filter { it.startsWith(ID_PREFIX) }
            center.removePendingNotificationRequestsWithIdentifiers(old)
            reminders.forEach { r ->
                val content = UNMutableNotificationContent().apply {
                    setTitle(r.title)
                    setBody(r.message)
                    setSound(UNNotificationSound.defaultSound())
                }
                val time = NSDateComponents().apply {
                    setHour(r.hour.toLong())
                    setMinute(r.minute.toLong())
                }
                val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(time, repeats = true)
                center.addNotificationRequest(UNNotificationRequest.requestWithIdentifier(ID_PREFIX + r.id, content, trigger), withCompletionHandler = null)
            }
        }
    }

    override fun requestPermission() {
        center.requestAuthorizationWithOptions(UNAuthorizationOptionAlert or UNAuthorizationOptionSound) { _, _ -> }
    }
}
