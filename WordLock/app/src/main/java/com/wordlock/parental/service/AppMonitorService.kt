package com.wordlock.parental.service

import android.app.Notification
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
    private var lastForegroundPackage: String? = null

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
        startForeground(NOTIFICATION_ID, buildNotification())
        startMonitoringLoop()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_LOCK_DISMISSED -> {
                isLockShowing = false
                watchedSeconds = 0
            }
            ACTION_STOP_MONITOR -> {
                stopSelf()
            }
        }
        return START_STICKY
    }

    private fun buildNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, WordLockApp.CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.notification_running))
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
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
                    continue
                }

                if (!PermissionHelper.hasUsageStatsPermission(this@AppMonitorService) ||
                    !PermissionHelper.hasOverlayPermission(this@AppMonitorService)
                ) {
                    continue
                }

                if (isLockShowing) continue

                val fgPackage = getForegroundPackageName()
                val monitoredApps = prefs.monitoredApps.first()

                if (fgPackage != null && monitoredApps.contains(fgPackage)) {
                    watchedSeconds++
                    val intervalMinutes = prefs.popupIntervalMinutes.first()
                    val thresholdSeconds = intervalMinutes * 60

                    if (watchedSeconds >= thresholdSeconds) {
                        watchedSeconds = 0
                        isLockShowing = true
                        launchWordLockOverlay()
                    }
                } else if (fgPackage != null && fgPackage != packageName) {
                    // Kid switched away from monitored apps; pause/reset counter if desired
                    // Keep watchedSeconds or reset gently so they don't bypass by switching for 1s
                }
            }
        }
    }

    private fun getForegroundPackageName(): String? {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val endTime = System.currentTimeMillis()
        val beginTime = endTime - 10_000L
        val events = usm.queryEvents(beginTime, endTime)
        val event = UsageEvents.Event()
        var currentPkg = lastForegroundPackage
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                currentPkg = event.packageName
            }
        }
        lastForegroundPackage = currentPkg
        return currentPkg
    }

    private fun launchWordLockOverlay() {
        val intent = Intent(this, WordLockOverlayActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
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
