package com.wordlock.parental

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import com.wordlock.parental.service.AppMonitorService
import com.wordlock.parental.ui.ParentDashboardScreen
import com.wordlock.parental.ui.ParentSetupScreen
import com.wordlock.parental.ui.theme.WordLockTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as WordLockApp

        setContent {
            WordLockTheme {
                val isSetupDone by app.preferences.isSetupCompleted.collectAsState(initial = false)
                val kidName by app.preferences.kidName.collectAsState(initial = "Kid")
                val kidAgeGroup by app.preferences.kidAgeGroup.collectAsState(initial = "7-9 Years")
                val isMonitoring by app.preferences.isMonitoringEnabled.collectAsState(initial = false)
                val parentPin by app.preferences.parentPin.collectAsState(initial = "1234")
                val recentLogs by app.database.usageLogDao().getRecentLogs().collectAsState(initial = emptyList())

                var forceSetup by remember { mutableStateOf(false) }
                var todayTotal by remember { mutableIntStateOf(0) }
                var todayCorrect by remember { mutableIntStateOf(0) }

                val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
                LaunchedEffect(recentLogs) {
                    todayTotal = app.database.usageLogDao().getTodayTotalWords(today)
                    todayCorrect = app.database.usageLogDao().getTodayCorrectWords(today)
                }

                if (!isSetupDone || forceSetup) {
                    ParentSetupScreen(
                        onSetupComplete = { pin, name, age, interval, wordsCount, apps ->
                            lifecycleScope.launch {
                                app.preferences.saveSetup(pin, name, age, interval, wordsCount, apps)
                                AppMonitorService.start(this@MainActivity)
                                forceSetup = false
                            }
                        }
                    )
                } else {
                    ParentDashboardScreen(
                        kidName = kidName,
                        kidAgeGroup = kidAgeGroup,
                        isMonitoringEnabled = isMonitoring,
                        parentPin = parentPin,
                        todayTotalWords = todayTotal,
                        todayCorrectWords = todayCorrect,
                        recentLogs = recentLogs,
                        onToggleMonitoring = { enable ->
                            lifecycleScope.launch {
                                app.preferences.setMonitoringEnabled(enable)
                                if (enable) {
                                    AppMonitorService.start(this@MainActivity)
                                } else {
                                    AppMonitorService.stop(this@MainActivity)
                                }
                            }
                        },
                        onImportWords = { newWords ->
                            lifecycleScope.launch {
                                app.database.wordDao().insertWords(newWords)
                            }
                        },
                        onResetSetup = {
                            forceSetup = true
                        }
                    )
                }
            }
        }
    }
}
