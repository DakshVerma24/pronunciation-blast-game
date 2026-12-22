package com.wordlock.parental.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.wordlock.parental.ui.theme.*
import com.wordlock.parental.util.PermissionHelper

data class AppOption(val label: String, val packageName: String)

val MONITORABLE_APPS = listOf(
    AppOption("YouTube", "com.google.android.youtube"),
    AppOption("YouTube Kids", "com.google.android.apps.youtube.kids"),
    AppOption("Instagram Reels", "com.instagram.android"),
    AppOption("Games (Play Games)", "com.google.android.play.games")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParentSetupScreen(
    onSetupComplete: (
        pin: String,
        name: String,
        ageGroup: String,
        intervalMinutes: Int,
        wordsPerBreak: Int,
        apps: Set<String>
    ) -> Unit
) {
    val context = LocalContext.current

    var pin by remember { mutableStateOf("") }
    var kidName by remember { mutableStateOf("") }
    var selectedAge by remember { mutableStateOf("7-9 Years") }
    var selectedInterval by remember { mutableIntStateOf(1) }
    var selectedWordsPerBreak by remember { mutableIntStateOf(1) }
    var selectedApps by remember {
        mutableStateOf(
            setOf(
                "com.google.android.youtube",
                "com.google.android.apps.youtube.kids",
                "com.instagram.android"
            )
        )
    }

    var hasUsage by remember { mutableStateOf(PermissionHelper.hasUsageStatsPermission(context)) }
    var hasOverlay by remember { mutableStateOf(PermissionHelper.hasOverlayPermission(context)) }
    var hasMic by remember { mutableStateOf(PermissionHelper.hasMicPermission(context)) }
    var pendingStep by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val allPermissionsGranted = hasUsage && hasOverlay && hasMic
    val grantedCount = listOf(hasUsage, hasOverlay, hasMic).count { it }

    fun refreshPermissions() {
        hasUsage = PermissionHelper.hasUsageStatsPermission(context)
        hasOverlay = PermissionHelper.hasOverlayPermission(context)
        hasMic = PermissionHelper.hasMicPermission(context)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshPermissions()
                if (pendingStep == "overlay" && hasOverlay && !hasUsage) {
                    pendingStep = "usage"
                    PermissionHelper.openUsageAccessSettings(context)
                } else {
                    pendingStep = null
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val runtimePermsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        refreshPermissions()
        if (hasMic) {
            if (!hasOverlay) {
                pendingStep = "overlay"
                PermissionHelper.openOverlaySettings(context)
            } else if (!hasUsage) {
                pendingStep = "usage"
                PermissionHelper.openUsageAccessSettings(context)
            }
        }
    }

    fun launchGuidedPermissions() {
        refreshPermissions()
        val runtimeNeeded = buildList {
            if (!hasMic) add(Manifest.permission.RECORD_AUDIO)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !PermissionHelper.hasNotificationPermission(context)
            ) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        when {
            runtimeNeeded.isNotEmpty() -> runtimePermsLauncher.launch(runtimeNeeded.toTypedArray())
            !hasOverlay -> {
                pendingStep = "overlay"
                PermissionHelper.openOverlaySettings(context)
            }
            !hasUsage -> {
                pendingStep = "usage"
                PermissionHelper.openUsageAccessSettings(context)
            }
        }
    }

    val ageOptions = listOf("4-6 Years", "7-9 Years", "10-12 Years", "13+ Years")
    val intervalOptions = listOf(1, 2, 5)
    val wordCountOptions = listOf(1, 3, 5)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SkyTop, SkyMid, Color(0xFFF0F9FF))))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Word Lock Setup",
            fontSize = 30.sp,
            fontWeight = FontWeight.Black,
            color = Color.White
        )
        Text(
            text = "Break YouTube Addiction with English Words",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0C4A6E)
        )

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("1. Parent & Kid Profile", fontWeight = FontWeight.ExtraBold, color = SkyPrimary, fontSize = 17.sp)

                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pin = it },
                    label = { Text("Create 4-Digit Parent PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = kidName,
                    onValueChange = { kidName = it },
                    label = { Text("Kid Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Kid Age Group", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ageOptions.forEach { age ->
                        FilterChip(
                            selected = selectedAge == age,
                            onClick = { selectedAge = age },
                            label = { Text(age, fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                HorizontalDivider()
                Text("2. Break & Word Rules", fontWeight = FontWeight.ExtraBold, color = SkyPrimary, fontSize = 17.sp)

                Text("Popup Interval", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    intervalOptions.forEach { min ->
                        FilterChip(
                            selected = selectedInterval == min,
                            onClick = { selectedInterval = min },
                            label = { Text("Every ${min}m", fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                Text("Words Per Break", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    wordCountOptions.forEach { count ->
                        FilterChip(
                            selected = selectedWordsPerBreak == count,
                            onClick = { selectedWordsPerBreak = count },
                            label = { Text("$count ${if (count == 1) "Word" else "Words"}", fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                Text("Apps to Monitor", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MONITORABLE_APPS.forEach { app ->
                        val checked = selectedApps.contains(app.packageName)
                        FilterChip(
                            selected = checked,
                            onClick = {
                                selectedApps = if (checked) selectedApps - app.packageName else selectedApps + app.packageName
                            },
                            label = { Text(app.label, fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                HorizontalDivider()
                Text("3. Required Permissions", fontWeight = FontWeight.ExtraBold, color = SkyPrimary, fontSize = 17.sp)

                PermissionStatusRow(
                    title = "Microphone (Speech Check)",
                    granted = hasMic
                )
                PermissionStatusRow(
                    title = "Display Over Other Apps",
                    granted = hasOverlay
                )
                PermissionStatusRow(
                    title = "Usage Access (Detect YouTube)",
                    granted = hasUsage
                )

                Button(
                    onClick = { launchGuidedPermissions() },
                    enabled = !allPermissionsGranted,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (allPermissionsGranted) BlastEmerald else BlastOrange,
                        disabledContainerColor = BlastEmerald.copy(alpha = 0.25f),
                        disabledContentColor = Color(0xFF065F46)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = if (allPermissionsGranted) {
                            "All Permissions Granted ✓"
                        } else {
                            "Grant All Permissions ($grantedCount/3)"
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                if (errorMsg != null) {
                    Text(errorMsg.orEmpty(), color = BlastRose, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Button(
                    onClick = {
                        refreshPermissions()
                        when {
                            !allPermissionsGranted -> errorMsg = "Please grant all 3 required permissions first."
                            pin.length != 4 -> errorMsg = "Please enter a 4-digit Parent PIN."
                            kidName.isBlank() -> errorMsg = "Please enter your kid's name."
                            selectedApps.isEmpty() -> errorMsg = "Select at least one app to monitor."
                            else -> {
                                errorMsg = null
                                onSetupComplete(
                                    pin,
                                    kidName.trim(),
                                    selectedAge,
                                    selectedInterval,
                                    selectedWordsPerBreak,
                                    selectedApps
                                )
                            }
                        }
                    },
                    enabled = allPermissionsGranted,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = BlastEmerald),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text("Save & Start Protection", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun PermissionStatusRow(
    title: String,
    granted: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        if (granted) {
            Text("Granted ✓", color = BlastEmerald, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
        } else {
            Text("Required", color = BlastOrange, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}
