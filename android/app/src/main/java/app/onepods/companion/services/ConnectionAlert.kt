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

internal data class AlertReading(val detail: String, val level: Int?)

internal fun alertReading(values: List<Battery>): AlertReading {
    val readings = values.filter { it.available() }.associateBy { it.component }
    val detail = listOf(BatteryComponent.LEFT to "L", BatteryComponent.RIGHT to "R",
        BatteryComponent.CASE to "Case").mapNotNull { (id, label) ->
        readings[id]?.let { "$label ${it.level}%" }
    }.joinToString("   ")
    return AlertReading(detail, listOfNotNull(
        readings[BatteryComponent.LEFT]?.level, readings[BatteryComponent.RIGHT]?.level
    ).minOrNull())
}

// Keep the compact label in one format for the entire notification. Late readings
// still update the expanded detail, even when we started with the name fallback.
internal class AlertSession(initial: List<Battery>) {
    private var latest = alertReading(initial)
    private var fallback = false

    fun ready(): AlertReading? = when {
        fallback -> latest.copy(level = null)
        latest.level != null -> latest
        else -> null
    }

    fun update(values: List<Battery>): AlertReading? {
        latest = alertReading(values)
        return ready()
    }

    fun onWaitExpired(): AlertReading? {
        if (latest.level != null) return null
        fallback = true
        return ready()
    }
}

/** Only a new direct session can arm this alert. Ordinary battery events never extend it. */
internal class ConnectionAlert(private val context: Context) {
    private val main = Handler(Looper.getMainLooper())
    private val notifications = context.getSystemService(NotificationManager::class.java)
    private var name = ""
    private var session: AlertSession? = null
    private val showFallback = Runnable { session?.onWaitExpired()?.let(::render) }
    private var deadline = 0L
    private val timeout = Runnable { dismiss() }

    private var lastReading: AlertReading? = null

    fun connected(deviceName: String, initial: List<Battery> = emptyList()) = main.post {
        if (session != null ||
            !context.getSharedPreferences("settings", Context.MODE_PRIVATE).getBoolean("show_island_popup", true)) return@post
        name = deviceName
        val current = AlertSession(initial)
        session = current
        val first = current.ready()
        if (first != null) render(first)
        else main.postDelayed(showFallback, 850L) // Allow the 600 ms handshake retry to respond.
    }

    fun battery(values: List<Battery>) = main.post {
        session?.update(values)?.let(::render)
    }

    fun clear() = main.post { dismiss() }

    private fun dismiss() {
        main.removeCallbacks(showFallback)
        main.removeCallbacks(timeout)
        if (deadline != 0L) notifications.cancel(4062)
        lastReading = null
        deadline = 0L
        session = null
    }

    private fun controlsIntent() = Intent(context, NotchActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)

    private fun render(reading: AlertReading) {
        if (session == null || reading == lastReading) return
        main.removeCallbacks(showFallback)
        val (detail, level) = reading
        if (deadline == 0L) {
            deadline = SystemClock.elapsedRealtime() + 4000
            main.postDelayed(timeout, 4000)
        }
        val remaining = deadline - SystemClock.elapsedRealtime()
        if (remaining <= 0 || !notifications.areNotificationsEnabled()) return
        val channel = "connection_battery"
        if (lastReading == null) notifications.createNotificationChannel(NotificationChannel(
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
                .setShortCriticalText(level?.let { "$it%" } ?: "AirPods")
        }
        notifications.notify(4062, notification.build())
        lastReading = reading
    }
}
