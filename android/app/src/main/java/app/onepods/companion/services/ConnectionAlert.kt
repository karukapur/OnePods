package app.onepods.companion.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import app.onepods.companion.NotchActivity
import app.onepods.companion.R
import app.onepods.companion.data.Battery
import app.onepods.companion.data.BatteryComponent
import app.onepods.companion.presentation.components.available

/** Only a new direct session can arm this alert. Ordinary battery events never extend it. */
internal class ConnectionAlert(private val context: Context) {
    private val main = Handler(Looper.getMainLooper())
    private val notifications = context.getSystemService(NotificationManager::class.java)
    private var name = ""
    private var active = false
    private var last = -10000L
    private var deadline = 0L
    private val timeout = Runnable { dismiss() }
    private val fallback = Runnable { render("", null) }

    fun connected(deviceName: String, preview: Boolean = false) = main.post {
        if (active || (!preview && SystemClock.elapsedRealtime() - last < 8000) ||
            !context.getSharedPreferences("settings", Context.MODE_PRIVATE).getBoolean("show_island_popup", true)) return@post
        active = true
        name = deviceName
        if (!preview) last = SystemClock.elapsedRealtime()
        main.postDelayed(fallback, 1100)
    }

    fun battery(values: List<Battery>) = main.post {
        if (!active) return@post
        val detail = listOf(BatteryComponent.LEFT to "L", BatteryComponent.RIGHT to "R",
            BatteryComponent.CASE to "Case").mapNotNull { (component, label) ->
            values.firstOrNull { it.component == component && it.available() }?.let { "$label ${it.level}%" }
        }.joinToString("   ")
        val level = values.filter {
            (it.component == BatteryComponent.LEFT || it.component == BatteryComponent.RIGHT) && it.available()
        }.minOfOrNull { it.level }
        if (detail.isNotBlank()) render(detail, level)
    }

    fun clear() = main.post { dismiss() }

    private fun dismiss() {
        main.removeCallbacks(fallback)
        main.removeCallbacks(timeout)
        if (deadline != 0L) notifications.cancel(4062)
        deadline = 0L
        active = false
    }

    private fun controlsIntent() = Intent(context, NotchActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)

    private fun render(detail: String, level: Int?) {
        if (!active) return
        main.removeCallbacks(fallback)
        if (deadline == 0L) {
            deadline = SystemClock.elapsedRealtime() + 4000
            main.postDelayed(timeout, 4000)
        }
        val remaining = deadline - SystemClock.elapsedRealtime()
        if (remaining <= 0 || !notifications.areNotificationsEnabled()) return
        val channel = "connection_battery"
        notifications.createNotificationChannel(NotificationChannel(
            channel, "Connection battery", NotificationManager.IMPORTANCE_LOW
        ))
        val controls = PendingIntent.getActivity(context, 4062, controlsIntent(), PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.airpods_capsule)
            .setContentTitle(name)
            .setContentText(detail.ifBlank { context.getString(R.string.island_connected_text) })
            .setContentIntent(controls)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setTimeoutAfter(remaining)
        if (Build.VERSION.SDK_INT >= 36 && notifications.canPostPromotedNotifications()) {
            notification.setRequestPromotedOngoing(true)
                .setShortCriticalText(level?.let { "$it%" })
        }
        notifications.notify(4062, notification.build())
    }
}
