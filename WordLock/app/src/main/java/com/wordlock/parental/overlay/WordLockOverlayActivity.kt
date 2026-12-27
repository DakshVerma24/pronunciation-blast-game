package com.wordlock.parental.overlay

import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.wordlock.parental.WordLockApp
import com.wordlock.parental.data.UsageLogEntity
import com.wordlock.parental.data.WordEntity
import com.wordlock.parental.service.AppMonitorService
import com.wordlock.parental.ui.theme.*
import com.wordlock.parental.util.SpeechMatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.cos
import kotlin.math.sin

class WordLockOverlayActivity : ComponentActivity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null

    private var wordsList by mutableStateOf<List<WordEntity>>(emptyList())
    private var currentIndex by mutableIntStateOf(0)
    private var chancesLeft by mutableIntStateOf(3)
    private var isListening by mutableStateOf(false)
    private var feedbackText by mutableStateOf<String?>(null)
    private var feedbackIsSuccess by mutableStateOf(false)
    private var heardText by mutableStateOf("")
    private var showBlast by mutableStateOf(false)
    private var scoreEarned by mutableIntStateOf(0)
    private var parentPin by mutableStateOf("1234")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Full-screen Regain-style immersive blocker
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        // Block back button so kid cannot dismiss the lock
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Intentionally disabled for kid safety
            }
        })

        tts = TextToSpeech(this, this)
        setupSpeechRecognizer()
        loadLockSessionData()

        setContent {
            WordLockTheme {
                WordLockOverlayScreen()
            }
        }
    }

    private fun loadLockSessionData() {
        val app = application as WordLockApp
        lifecycleScope.launch {
            parentPin = app.preferences.parentPin.first()
            val ageGroup = app.preferences.kidAgeGroup.first()
            val wordsCount = app.preferences.wordsPerBreak.first()
            val allWords = app.database.wordDao().getAllWordsByAge(ageGroup)
            val recent = app.preferences.recentWords.first()

            val loaded: List<WordEntity> = if (allWords.isEmpty()) {
                listOf(
                    WordEntity(
                        word = "Apple",
                        syllableBreakdown = "ap-ple",
                        pronunciationGuide = "AP-ul",
                        ageGroup = ageGroup,
                        difficulty = "Easy"
                    )
                )
            } else {
                val unseen = allWords.filter { it.word !in recent }.shuffled()
                if (unseen.size >= wordsCount) {
                    val picked = unseen.take(wordsCount)
                    app.preferences.updateRecentWords(recent + picked.map { it.word })
                    picked
                } else {
                    val picked = unseen.toMutableList()
                    val remainingNeeded = (wordsCount - picked.size).coerceAtLeast(0)
                    val rest = allWords.filter { w -> picked.none { it.word == w.word } }
                        .shuffled()
                        .take(remainingNeeded)
                    picked.addAll(rest)
                    // Reset cycle with newly picked words so every word is seen before repeating
                    app.preferences.updateRecentWords(picked.map { it.word }.toSet())
                    picked
                }
            }
            wordsList = loaded
            currentIndex = 0
            chancesLeft = 3
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
            tts?.setSpeechRate(0.88f)
        }
    }

    private fun speakCurrentWord() {
        val word = wordsList.getOrNull(currentIndex)?.word ?: return
        tts?.speak(word, TextToSpeech.QUEUE_FLUSH, null, "word_tts")
    }

    private fun setupSpeechRecognizer() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) return
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    isListening = true
                }

                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    isListening = false
                }

                override fun onError(error: Int) {
                    isListening = false
                    feedbackIsSuccess = false
                    feedbackText = "Tap Speak & say it loudly!"
                }

                override fun onResults(results: Bundle?) {
                    isListening = false
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    if (!matches.isNullOrEmpty()) {
                        evaluateSpokenWords(matches)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }
    }

    private fun startListening() {
        if (speechRecognizer == null) {
            feedbackIsSuccess = false
            feedbackText = "Speech recognition unavailable on this device"
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.US.toString())
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        feedbackText = null
        speechRecognizer?.startListening(intent)
    }

    private fun evaluateSpokenWords(alternatives: List<String>) {
        val currentWord = wordsList.getOrNull(currentIndex) ?: return
        val result = SpeechMatcher.evaluate(alternatives, currentWord.word)
        heardText = "Heard: \"${result.bestTranscript}\" (${result.scorePercent}%)"

        if (result.matched) {
            handleCorrectPronunciation(currentWord)
        } else {
            handleWrongPronunciation(currentWord)
        }
    }

    private fun handleCorrectPronunciation(wordEntity: WordEntity) {
        val app = application as WordLockApp
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val chancesUsed = 4 - chancesLeft

        scoreEarned += 10
        feedbackIsSuccess = true
        feedbackText = "Great Job! +10 Points"
        showBlast = true

        lifecycleScope.launch {
            app.database.usageLogDao().insertLog(
                UsageLogEntity(
                    date = today,
                    word = wordEntity.word,
                    isCorrect = true,
                    chancesUsed = chancesUsed
                )
            )
            delay(1300L)
            showBlast = false
            if (currentIndex + 1 < wordsList.size) {
                currentIndex += 1
                chancesLeft = 3
                feedbackText = null
                heardText = ""
            } else {
                unlockAndFinish()
            }
        }
    }

    private fun handleWrongPronunciation(wordEntity: WordEntity) {
        val app = application as WordLockApp
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        chancesLeft -= 1
        feedbackIsSuccess = false
        feedbackText = if (chancesLeft > 0) {
            "Try Again! ($chancesLeft chances left)"
        } else {
            "Listen closely & Try Again!"
        }
        speakCurrentWord()

        if (chancesLeft <= 0) {
            chancesLeft = 3
            lifecycleScope.launch {
                app.database.usageLogDao().insertLog(
                    UsageLogEntity(
                        date = today,
                        word = wordEntity.word,
                        isCorrect = false,
                        chancesUsed = 3
                    )
                )
            }
        }
    }

    private var notifiedDismiss = false

    private fun unlockAndFinish() {
        if (!notifiedDismiss) {
            notifiedDismiss = true
            val notifyIntent = Intent(this, AppMonitorService::class.java).apply {
                action = AppMonitorService.ACTION_LOCK_DISMISSED
            }
            startService(notifyIntent)
        }
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        tts?.stop()
        tts?.shutdown()
        speechRecognizer?.destroy()
    }

    @Composable
    private fun WordLockOverlayScreen() {
        var showPinDialog by remember { mutableStateOf(false) }
        val currentWord = wordsList.getOrNull(currentIndex)

        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
        val micScale by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = if (isListening) 1.12f else 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(550, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "micScale"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(SkyTop, SkyMid, SkyBottom)
                    )
                )
        ) {
            // Top bar: Word counter + Emergency Parent PIN button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.9f),
                    shadowElevation = 4.dp
                ) {
                    Text(
                        text = "Word ${currentIndex + 1} of ${wordsList.size.coerceAtLeast(1)}  |  ⭐ $scoreEarned",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        fontWeight = FontWeight.ExtraBold,
                        color = SkyPrimary,
                        fontSize = 14.sp
                    )
                }

                IconButton(
                    onClick = { showPinDialog = true },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.85f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Parent PIN Unlock",
                        tint = Color(0xFF334155)
                    )
                }
            }

            // Center Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Cartoon Mascot Bubble
                Surface(
                    shape = RoundedCornerShape(50),
                    color = BlastAmber,
                    shadowElevation = 6.dp,
                    modifier = Modifier.padding(bottom = 14.dp)
                ) {
                    Text(
                        text = "🦉 Owl Buddy says: Speak This Word!",
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF78350F),
                        fontSize = 15.sp
                    )
                }

                // Word Card
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(4.dp, Color(0xFF7DD3FC), RoundedCornerShape(28.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = currentWord?.word ?: "Loading...",
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0F172A),
                            textAlign = TextAlign.Center,
                            lineHeight = 48.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Syllables: ${currentWord?.syllableBreakdown.orEmpty()}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = SkyPrimary
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Say: ${currentWord?.pronunciationGuide.orEmpty()}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BlastOrange
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Feedback Banner
                AnimatedVisibility(visible = feedbackText != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (feedbackIsSuccess) BlastEmerald else BlastRose,
                        shadowElevation = 6.dp
                    ) {
                        Text(
                            text = feedbackText.orEmpty(),
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                    }
                }

                if (heardText.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = heardText,
                        color = Color(0xFF0C4A6E),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // ONLY 2 Buttons for Kid: [Speak Button] and [Hear Pronunciation]
                Button(
                    onClick = { startListening() },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isListening) BlastRose else BlastEmerald
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .scale(micScale)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isListening) "Listening..." else "Speak Word",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = { speakCurrentWord() },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = BlastOrange),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Hear Pronunciation",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Blast Confetti Overlay
            if (showBlast) {
                ConfettiBlastOverlay()
            }

            // Emergency Parent PIN Dialog
            if (showPinDialog) {
                ParentPinBypassDialog(
                    expectedPin = parentPin,
                    onDismiss = { showPinDialog = false },
                    onSuccess = {
                        showPinDialog = false
                        unlockAndFinish()
                    }
                )
            }
        }
    }

    @Composable
    private fun ConfettiBlastOverlay() {
        val anim = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            anim.animateTo(1f, animationSpec = tween(900, easing = FastOutSlowInEasing))
        }
        val colors = listOf(BlastAmber, BlastOrange, BlastRose, BlastEmerald, SkyPrimary)

        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val progress = anim.value
            for (i in 0 until 28) {
                val angle = (2 * Math.PI * i / 28).toFloat()
                val radius = (120f + (i % 5) * 85f) * progress
                val x = cx + cos(angle) * radius
                val y = cy + sin(angle) * radius
                drawCircle(
                    color = colors[i % colors.size].copy(alpha = 1f - progress * 0.6f),
                    radius = 16f * (1f - progress * 0.4f),
                    center = Offset(x, y)
                )
            }
        }
    }

    @Composable
    private fun ParentPinBypassDialog(
        expectedPin: String,
        onDismiss: () -> Unit,
        onSuccess: () -> Unit
    ) {
        var input by remember { mutableStateOf("") }
        var error by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Parent Emergency Unlock", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Enter 4-digit Parent PIN to close this word lock:")
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = input,
                        onValueChange = { if (it.length <= 4) input = it },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = error,
                        label = { Text("Parent PIN") }
                    )
                    if (error) {
                        Text("Incorrect PIN", color = BlastRose, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (input == expectedPin) onSuccess() else error = true
                }) {
                    Text("Unlock")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        )
    }
}
