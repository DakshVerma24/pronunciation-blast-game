package com.wordlock.parental

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.wordlock.parental.data.AppDatabase
import com.wordlock.parental.data.PreferencesManager

class WordLockApp : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val preferences by lazy { PreferencesManager(this) }

    companion object {
        const val CHANNEL_ID = "word_lock_monitor_channel"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_desc)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }
}
