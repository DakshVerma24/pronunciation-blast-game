package com.wordlock.parental.ui

import android.content.Intent
import android.net.Uri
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
import com.wordlock.parental.data.UsageLogEntity
import com.wordlock.parental.data.WordEntity
import com.wordlock.parental.overlay.WordLockOverlayActivity
import com.wordlock.parental.ui.theme.*
import java.io.BufferedReader
import java.io.InputStreamReader

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParentDashboardScreen(
    kidName: String,
    kidAgeGroup: String,
    isMonitoringEnabled: Boolean,
    parentPin: String,
    todayTotalWords: Int,
    todayCorrectWords: Int,
    recentLogs: List<UsageLogEntity>,
    onToggleMonitoring: (Boolean) -> Unit,
    onImportWords: (List<WordEntity>) -> Unit,
    onResetSetup: () -> Unit
) {
    val context = LocalContext.current
    var showPinDialogForToggle by remember { mutableStateOf(false) }
    var pendingToggleState by remember { mutableStateOf(false) }
    var csvImportMessage by remember { mutableStateOf<String?>(null) }

    val csvPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val imported = parseCsvUri(context.contentResolver.openInputStream(uri))
            if (imported.isNotEmpty()) {
                onImportWords(imported)
                csvImportMessage = "Imported ${imported.size} custom words!"
            } else {
                csvImportMessage = "No valid rows found. Format: word, pronunciation_guide, age_group, difficulty"
            }
        }
    }

    val accuracy = if (todayTotalWords > 0) (todayCorrectWords * 100) / todayTotalWords else 100
    val learnedWords = recentLogs.filter { it.isCorrect }.map { it.word }.distinct().take(10)
    val failedWords = recentLogs.filter { !it.isCorrect }.map { it.word }.distinct().take(10)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SkyTop, SkyMid, Color(0xFFF0F9FF))))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Word Lock Dashboard", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.White)
                Text("Protecting $kidName ($kidAgeGroup)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0C4A6E))
            }

            Switch(
                checked = isMonitoringEnabled,
                onCheckedChange = { desired ->
                    pendingToggleState = desired
                    showPinDialogForToggle = true
                }
            )
        }

        // Motivational Star Banner
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = BlastAmber),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "⭐ $kidName spoke $todayCorrectWords words today! You are a Star!",
                modifier = Modifier.padding(16.dp),
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF78350F),
                fontSize = 16.sp
            )
        }

        // Today's Stats Row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Words Spoken", "$todayTotalWords", SkyPrimary, Modifier.weight(1f))
            StatCard("Accuracy", "$accuracy%", BlastEmerald, Modifier.weight(1f))
            StatCard("Score", "${todayCorrectWords * 10}", BlastOrange, Modifier.weight(1f))
        }

        // Weekly Report Card
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Weekly Learning Report", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = SkyPrimary)

                Text("Words Learned:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BlastEmerald)
                if (learnedWords.isEmpty()) {
                    Text("No words spoken yet.", fontSize = 13.sp, color = Color.Gray)
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        learnedWords.forEach { w ->
                            AssistChip(onClick = {}, label = { Text(w, fontWeight = FontWeight.Bold) })
                        }
                    }
                }

                Text("Needs Practice:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BlastRose)
                if (failedWords.isEmpty()) {
                    Text("None! Doing great.", fontSize = 13.sp, color = Color.Gray)
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        failedWords.forEach { w ->
                            AssistChip(onClick = {}, label = { Text(w, fontWeight = FontWeight.Bold) })
                        }
                    }
                }
            }
        }

        // Actions Card (Test Popup + CSV Upload + Edit Setup)
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Parent Controls", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = SkyPrimary)

                Button(
                    onClick = {
                        context.startActivity(Intent(context, WordLockOverlayActivity::class.java))
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = BlastOrange),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Test Word Lock Popup Now", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }

                OutlinedButton(
                    onClick = { csvPicker.launch("text/*") },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Upload Custom Words CSV", fontWeight = FontWeight.Bold)
                }

                if (csvImportMessage != null) {
                    Text(csvImportMessage.orEmpty(), color = BlastEmerald, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                TextButton(
                    onClick = onResetSetup,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Edit Kid Profile & Rules")
                }
            }
        }
    }

    if (showPinDialogForToggle) {
        var inputPin by remember { mutableStateOf("") }
        var pinError by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showPinDialogForToggle = false },
            title = { Text("Enter Parent PIN", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = inputPin,
                        onValueChange = { if (it.length <= 4) inputPin = it },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = pinError,
                        label = { Text("4-digit PIN") }
                    )
                    if (pinError) Text("Incorrect PIN", color = BlastRose, fontSize = 12.sp)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (inputPin == parentPin) {
                        showPinDialogForToggle = false
                        onToggleMonitoring(pendingToggleState)
                    } else {
                        pinError = true
                    }
                }) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialogForToggle = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun StatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 26.sp, fontWeight = FontWeight.Black, color = color)
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
        }
    }
}

private fun parseCsvUri(inputStream: java.io.InputStream?): List<WordEntity> {
    if (inputStream == null) return emptyList()
    val result = mutableListOf<WordEntity>()
    BufferedReader(InputStreamReader(inputStream)).use { reader ->
        reader.lineSequence().forEachIndexed { idx, line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty()) return@forEachIndexed
            val parts = trimmed.split(",").map { it.trim() }
            if (idx == 0 && parts.firstOrNull()?.lowercase() == "word") return@forEachIndexed
            if (parts.isNotEmpty() && parts[0].isNotBlank()) {
                result.add(
                    WordEntity(
                        word = parts[0],
                        syllableBreakdown = parts[0],
                        pronunciationGuide = parts.getOrElse(1) { parts[0] },
                        ageGroup = parts.getOrElse(2) { "7-9 Years" },
                        difficulty = parts.getOrElse(3) { "Medium" },
                        isCustom = true
                    )
                )
            }
        }
    }
    return result
}
