package com.wordlock.parental.service

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.wordlock.parental.MainActivity
import com.wordlock.parental.R
import com.wordlock.parental.WordLockApp
import com.wordlock.parental.overlay.WordLockOverlayActivity
import com.wordlock.parental.util.PermissionHelper
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first

class AppMonitorService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var monitorJob: Job? = null

    private var watchedSeconds = 0
    private var isLockShowing = false
    private var lockLaunchedAtMs = 0L
    private var lastForegroundPackage: String? = null
    private var lastNotifText: String = ""

    companion object {
        const val NOTIFICATION_ID = 1001
        const val ACTION_LOCK_DISMISSED = "com.wordlock.parental.LOCK_DISMISSED"
        const val ACTION_STOP_MONITOR = "com.wordlock.parental.STOP_MONITOR"

        fun start(context: Context) {
            val intent = Intent(context, AppMonitorService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, AppMonitorService::class.java))
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForeground(NOTIFICATION_ID, buildNotification(getString(R.string.notification_running)))
        startMonitoringLoop()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_LOCK_DISMISSED -> {
                isLockShowing = false
                lockLaunchedAtMs = 0L
                watchedSeconds = 0
            }
            ACTION_STOP_MONITOR -> {
                stopSelf()
            }
        }
        return START_STICKY
    }

    private fun buildNotification(statusText: String): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, WordLockApp.CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(statusText)
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .build()
    }

    private fun updateNotification(statusText: String) {
        if (statusText == lastNotifText) return
        lastNotifText = statusText
        val manager = getSystemService(NotificationManager::class.java)
        manager?.notify(NOTIFICATION_ID, buildNotification(statusText))
    }

    private fun formatCountdown(secondsLeft: Int): String {
        val safe = secondsLeft.coerceAtLeast(0)
        val m = safe / 60
        val s = safe % 60
        return String.format("%02d:%02d", m, s)
    }

    private fun startMonitoringLoop() {
        monitorJob?.cancel()
        monitorJob = serviceScope.launch {
            val prefs = (application as WordLockApp).preferences
            while (isActive) {
                delay(1000L)

                val enabled = prefs.isMonitoringEnabled.first()
                if (!enabled) {
                    watchedSeconds = 0
                    updateNotification("Protection is OFF")
                    continue
                }

                if (!PermissionHelper.hasUsageStatsPermission(this@AppMonitorService) ||
                    !PermissionHelper.hasOverlayPermission(this@AppMonitorService)
                ) {
                    updateNotification("Paused: Missing Usage or Overlay permission")
                    continue
                }

                val fgPackage = getForegroundPackageName()
                val monitoredApps = prefs.monitoredApps.first()

                // Regain-style lock enforcement: if locked and kid switches back to a monitored app,
                // immediately pull WordLockOverlayActivity back over the screen.
                if (isLockShowing) {
                    updateNotification("Word Lock active — pronounce word to unlock")
                    if (fgPackage != null && fgPackage != packageName && monitoredApps.contains(fgPackage)) {
                        val sinceLastLaunch = System.currentTimeMillis() - lockLaunchedAtMs
                        if (sinceLastLaunch > 1200L) {
                            lockLaunchedAtMs = System.currentTimeMillis()
                            launchWordLockOverlay()
                        }
                    }
                    continue
                }

                val intervalMinutes = prefs.popupIntervalMinutes.first()
                val thresholdSeconds = intervalMinutes * 60

                if (fgPackage != null && monitoredApps.contains(fgPackage)) {
                    watchedSeconds++
                    val remaining = thresholdSeconds - watchedSeconds
                    updateNotification("Monitored app active • Next Word Lock in ${formatCountdown(remaining)}")

                    if (watchedSeconds >= thresholdSeconds) {
                        watchedSeconds = 0
                        isLockShowing = true
                        lockLaunchedAtMs = System.currentTimeMillis()
                        updateNotification("Launching Word Lock...")
                        launchWordLockOverlay()
                    }
                } else {
                    val remaining = thresholdSeconds - watchedSeconds
                    updateNotification("Running • Waiting for YouTube/Reels (${formatCountdown(remaining)} left)")
                }
            }
        }
    }

    private fun getForegroundPackageName(): String? {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val endTime = System.currentTimeMillis()
        val beginTime = endTime - 120_000L
        val events = usm.queryEvents(beginTime, endTime)
        val event = UsageEvents.Event()
        var currentPkg = lastForegroundPackage
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            @Suppress("DEPRECATION")
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND
            ) {
                currentPkg = event.packageName
            }
        }

        if (currentPkg == null) {
            val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, beginTime, endTime)
            currentPkg = stats?.maxByOrNull { it.lastTimeUsed }?.packageName
        }

        lastForegroundPackage = currentPkg
        return currentPkg
    }

    private fun launchWordLockOverlay() {
        val intent = Intent(this, WordLockOverlayActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
        }
        startActivity(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        monitorJob?.cancel()
        serviceScope.cancel()
    }
}
