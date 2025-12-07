package com.example.voicetotext

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FabPosition
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.material3.lightColorScheme
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.animateContentSize
import java.io.File
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.scale


import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.animation.Crossfade
import kotlinx.coroutines.delay
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.LinearEasing

// Updated Professional Color Palette
// Pro Design System
val ProPrimary = Color(0xFF4F46E5) // Indigo 600
val ProSecondary = Color(0xFF06B6D4) // Cyan 500
val ProTertiary = Color(0xFF8B5CF6) // Violet 500
val ProBackgroundStart = Color(0xFFF8FAFC) // Slate 50
val ProBackgroundEnd = Color(0xFFE2E8F0) // Slate 200
val ProSurface = Color(0xFFFFFFFF)
val ProError = Color(0xFFEF4444)
val ProText = Color(0xFF1E293B) // Slate 800

val AppColorScheme = lightColorScheme(
    primary = ProPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF3730A3),
    secondary = ProSecondary,
    onSecondary = Color.White,
    tertiary = ProTertiary,
    background = ProBackgroundStart,
    surface = ProSurface,
    onSurface = ProText,
    error = ProError,
    onError = Color.White
)



// ... inside VoiceToTextScreen ...




data class Language(val name: String, val code: String)

val supportedLanguages = listOf(
    Language("Auto (AI Detect)", "auto"),
    Language("English (US)", "en-US"),
    Language("Hindi", "hi-IN"),
    Language("Spanish", "es-ES"),
    Language("French", "fr-FR"),
    Language("German", "de-DE"),
    Language("Japanese", "ja-JP"),
    Language("Chinese", "zh-CN"),
    Language("Marathi", "mr-IN"),
    Language("Telugu", "te-IN"),
    Language("Russian", "ru-RU"),
    Language("Portuguese", "pt-BR"),
    Language("Italian", "it-IT"),
    Language("Korean", "ko-KR")
)

class MainActivity : ComponentActivity() {
    private val voiceToTextParser by lazy {
        VoiceToTextParser(applicationContext)
    }
    private val audioRecorder by lazy {
        AudioRecorder(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = AppColorScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var showSplash by rememberSaveable { mutableStateOf(true) }

                    LaunchedEffect(Unit) {
                        delay(2500) // Show splash for 2.5 seconds
                        showSplash = false
                    }

                    if (showSplash) {
                        WelcomeScreen()
                    } else {
                        VoiceToTextScreen(voiceToTextParser, audioRecorder)
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        voiceToTextParser.destroy()
    }
}

@Composable
fun WelcomeScreen() {
    var startAnimation by remember { mutableStateOf(false) }
    val alphaAnim = animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1500)
    )
    val scaleAnim = animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.5f,
        animationSpec = tween(durationMillis = 1500, easing = androidx.compose.animation.core.FastOutSlowInEasing)
    )

    LaunchedEffect(Unit) {
        startAnimation = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(ProPrimary, ProTertiary)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.graphicsLayer(
                scaleX = scaleAnim.value,
                scaleY = scaleAnim.value,
                alpha = alphaAnim.value
            )
        ) {
            // Animated Icon
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(Color.White, androidx.compose.foundation.shape.CircleShape)
                    .shadow(20.dp, androidx.compose.foundation.shape.CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_mic),
                    contentDescription = "Logo",
                    tint = ProPrimary,
                    modifier = Modifier.size(60.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Voice Note Pro",
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "AI-Powered Dictation",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
        
        // Loading Indicator at bottom
        Box(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 64.dp)) {
             androidx.compose.material3.CircularProgressIndicator(
                 color = Color.White,
                 modifier = Modifier.size(32.dp),
                 strokeWidth = 3.dp
             )
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun VoiceToTextScreen(parser: VoiceToTextParser, recorder: AudioRecorder? = null) {
    val state by parser.state.collectAsState()
    var canRecord by remember { mutableStateOf(false) }
    var selectedLanguage by remember { mutableStateOf(Language("Auto (AI Detect)", "auto")) }
    var expanded by remember { mutableStateOf(false) }
    var showTranslateDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var fullText by remember { mutableStateOf("") }
    var lineLimit by remember { mutableStateOf(1000) }
    
    val lineCount = remember(fullText) { fullText.lines().size }
    val isLimitReached = lineCount >= lineLimit

    // Collect finalized speech results
    LaunchedEffect(key1 = parser) {
        parser.speechResults.collect { text ->
            if (!isLimitReached) {
                fullText += (if (fullText.isNotEmpty()) " " else "") + text
            }
        }
    }
    
    // UI State
    val snackbarHostState = remember { SnackbarHostState() }
    
    // AI & Settings State
    val apiKey = BuildConfig.GEMINI_API_KEY
    var geminiHelper by remember { mutableStateOf<GeminiHelper?>(null) }
    var aiOutput by remember { mutableStateOf<String?>(null) }
    var isAiLoading by remember { mutableStateOf(false) }
    var isAutoCorrectEnabled by remember { mutableStateOf(false) }

    // Initialize GeminiHelper
    LaunchedEffect(Unit) {
        geminiHelper = GeminiHelper(apiKey)
    }

    // Digital Voice / Music Mode State
    var isDigitalMode by remember { mutableStateOf(false) }
    var isRecordingDigital by remember { mutableStateOf(false) }
    val audioFile = remember { File(context.cacheDir, "audio_record.mp4") }

    val scope = rememberCoroutineScope()

    // Speech Analysis
    var speakingStartTime by remember { mutableStateOf(0L) }
    var totalSpeakingTimeSeconds by remember { mutableStateOf(0L) }
    val wpm = remember(fullText, totalSpeakingTimeSeconds) {
        if (totalSpeakingTimeSeconds > 0) {
            val wordCount = fullText.split("\\s+".toRegex()).count()
            (wordCount * 60 / totalSpeakingTimeSeconds).toInt()
        } else 0
    }

    LaunchedEffect(state.isSpeaking) {
        if (state.isSpeaking) {
            speakingStartTime = System.currentTimeMillis()
        } else {
            if (speakingStartTime > 0) {
                totalSpeakingTimeSeconds += (System.currentTimeMillis() - speakingStartTime) / 1000
                speakingStartTime = 0
            }
            
            // Auto-Correct Trigger
            if (isAutoCorrectEnabled && fullText.isNotEmpty() && geminiHelper != null) {
                scope.launch {
                    isAiLoading = true
                    val langParam = if (selectedLanguage.code == "auto") "English" else selectedLanguage.name
                    val corrected = geminiHelper?.fixGrammar(fullText, langParam)
                    if (!corrected.isNullOrEmpty()) {
                        fullText = corrected
                        snackbarHostState.showSnackbar("Auto-Corrected by AI")
                    }
                    isAiLoading = false
                }
            }
        }
    }
    
    // Save to File Launcher
    val saveFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain"),
        onResult = { uri ->
            uri?.let {
                context.contentResolver.openOutputStream(it)?.use { stream ->
                    stream.write(fullText.toByteArray())
                }
                scope.launch { snackbarHostState.showSnackbar("File Saved Successfully") }
            }
        }
    )

    val recordAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            canRecord = isGranted
        }
    )

    LaunchedEffect(key1 = recordAudioLauncher) {
        val permissionCheckResult = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        )
        canRecord = permissionCheckResult == PackageManager.PERMISSION_GRANTED
        if (!canRecord) {
            recordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // Main Gradient Background
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(ProBackgroundStart, ProBackgroundEnd)
                )
            )
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { 
                        Column {
                            Text(
                                "Voice to Text AI", 
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = ProPrimary
                            )
                            Text(
                                if (selectedLanguage.code == "auto") "Auto-Detecting Language" else selectedLanguage.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        Box(modifier = Modifier.wrapContentSize(Alignment.TopStart)) {
                            IconButton(onClick = { expanded = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = ProText)
                            }
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier.background(ProSurface)
                            ) {
                                supportedLanguages.forEach { language ->
                                    DropdownMenuItem(
                                        text = { Text(language.name) },
                                        onClick = {
                                            selectedLanguage = language
                                            expanded = false
                                            
                                            // Auto-translate existing text if valid
                                            if (language.code != "auto" && fullText.isNotEmpty() && geminiHelper != null) {
                                                scope.launch {
                                                    isAiLoading = true
                                                    val translated = geminiHelper?.translate(fullText, language.name)
                                                    if (!translated.isNullOrEmpty() && !translated.startsWith("Error")) {
                                                        fullText = translated
                                                        snackbarHostState.showSnackbar("Translated to ${language.name}")
                                                    }
                                                    isAiLoading = false
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = ProText
                    )
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Status & Analysis Card
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = ProSurface.copy(alpha = 0.8f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .shadow(8.dp, RoundedCornerShape(24.dp), spotColor = ProPrimary.copy(alpha = 0.1f))
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (state.isSpeaking) "Listening..." else if (isRecordingDigital) "Recording..." else "Ready",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (state.isSpeaking || isRecordingDigital) ProPrimary else ProText
                            )
                            Text(
                                text = if (isDigitalMode) "Mode: Digital/Music" else "Speed: $wpm WPM",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        // Toggles
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                androidx.compose.material3.Switch(
                                    checked = isAutoCorrectEnabled,
                                    onCheckedChange = { isAutoCorrectEnabled = it },
                                    modifier = Modifier.scale(0.8f)
                                )
                                Text("Auto-Fix", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                androidx.compose.material3.Switch(
                                    checked = isDigitalMode,
                                    onCheckedChange = { isDigitalMode = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = ProTertiary,
                                        checkedTrackColor = ProTertiary.copy(alpha = 0.2f)
                                    ),
                                    modifier = Modifier.scale(0.8f)
                                )
                                Text("Digital", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp)
                            }
                        }
                    }
                    if (state.isSpeaking || isRecordingDigital) {
                        androidx.compose.material3.LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().height(4.dp),
                            color = ProPrimary,
                            trackColor = ProPrimary.copy(alpha = 0.2f)
                        )
                    }
                }

                // AI Actions Row
                if (geminiHelper != null && fullText.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .animateContentSize()
                    ) {
                        var showAiOptions by remember { mutableStateOf(false) }
                        
                        if (!showAiOptions) {
                            Button(
                                onClick = { showAiOptions = true },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ProSecondary
                                ),
                                shape = RoundedCornerShape(16.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                            ) {
                                Icon(painterResource(android.R.drawable.ic_menu_edit), contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("AI Magic Tools", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            AnimatedVisibility(
                                visible = showAiOptions,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = ProSurface),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.shadow(4.dp, RoundedCornerShape(16.dp))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                                        ) {
                                            Text("AI Tools", style = MaterialTheme.typography.titleSmall, color = ProPrimary, fontWeight = FontWeight.Bold)
                                            IconButton(onClick = { showAiOptions = false }, modifier = Modifier.size(24.dp)) {
                                                Icon(painterResource(android.R.drawable.ic_menu_close_clear_cancel), contentDescription = "Close", tint = ProText)
                                            }
                                        }
                                        
                                        Row(
                                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                    Button(onClick = { 
                                        scope.launch {
                                            isAiLoading = true
                                            val langParam = if (selectedLanguage.code == "auto") "English" else selectedLanguage.name
                                            aiOutput = geminiHelper?.fixGrammar(fullText, langParam)
                                            isAiLoading = false
                                        }
                                    }, enabled = !isAiLoading, shape = RoundedCornerShape(12.dp)) { Text("Fix Grammar") }

                                    Button(onClick = { 
                                        scope.launch {
                                            isAiLoading = true
                                            val langParam = if (selectedLanguage.code == "auto") "English" else selectedLanguage.name
                                            aiOutput = geminiHelper?.rewriteTone(fullText, "Professional", langParam)
                                            isAiLoading = false
                                        }
                                    }, enabled = !isAiLoading, shape = RoundedCornerShape(12.dp)) { Text("Professional") }

                                    Button(onClick = { 
                                        scope.launch {
                                            isAiLoading = true
                                            val langParam = if (selectedLanguage.code == "auto") "English" else selectedLanguage.name
                                            aiOutput = geminiHelper?.rewriteTone(fullText, "Email", langParam)
                                            isAiLoading = false
                                        }
                                    }, enabled = !isAiLoading, shape = RoundedCornerShape(12.dp)) { Text("Email Format") }

                                    Button(onClick = { 
                                        scope.launch {
                                            isAiLoading = true
                                            aiOutput = geminiHelper?.translate(fullText, "English") 
                                            isAiLoading = false
                                        }
                                    }, enabled = !isAiLoading, shape = RoundedCornerShape(12.dp)) { Text("Translate") }
                                    
                                    Button(onClick = { 
                                         scope.launch {
                                            isAiLoading = true
                                            val langParam = if (selectedLanguage.code == "auto") "English" else selectedLanguage.name
                                            aiOutput = geminiHelper?.summarize(fullText, langParam)
                                            isAiLoading = false
                                        }
                                    }, enabled = !isAiLoading, shape = RoundedCornerShape(12.dp)) { Text("Summarize") }
                                    
                                    Button(onClick = { 
                                         scope.launch {
                                            isAiLoading = true
                                            val langParam = if (selectedLanguage.code == "auto") "English" else selectedLanguage.name
                                            aiOutput = geminiHelper?.extractInfo(fullText, langParam)
                                            isAiLoading = false
                                        }
                                    }, enabled = !isAiLoading, shape = RoundedCornerShape(12.dp)) { Text("Extract Info") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                
                AnimatedVisibility(visible = isAiLoading) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.material3.CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = ProPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI is thinking...", style = MaterialTheme.typography.labelMedium, color = ProPrimary)
                    }
                }
                
                if (aiOutput != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ProTertiary.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).border(1.dp, ProTertiary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("AI Output", style = MaterialTheme.typography.labelLarge, color = ProTertiary, fontWeight = FontWeight.Bold)
                                // Fixed Close Button Visibility
                                TextButton(
                                    onClick = { aiOutput = null }, 
                                    modifier = Modifier.height(32.dp),
                                    colors = ButtonDefaults.textButtonColors(contentColor = ProError)
                                ) { 
                                    Text("CLOSE", fontWeight = FontWeight.Bold) 
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(aiOutput!!, style = MaterialTheme.typography.bodyMedium, color = ProText)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { 
                                    fullText = aiOutput!!
                                    aiOutput = null 
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = ProTertiary)
                            ) {
                                Text("Replace Original Text")
                            }
                        }
                    }
                }

                // Main Text Area
                Card(
                    modifier = Modifier.weight(1f).fillMaxWidth().shadow(4.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ProSurface)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        TextField(
                            value = fullText,
                            onValueChange = { fullText = it },
                            modifier = Modifier.fillMaxSize(),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            placeholder = { Text("Start speaking...", color = Color.Gray) }
                        )

                        if (isRecordingDigital) {
                            DigitalRecordingAnimation()
                        }
                    }
                }
                
                // Limit Warning
                if (isLimitReached) {
                    Text(
                        "Line limit reached. Upgrade or clear text.",
                        color = ProError,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                // Real-time Preview
                if (state.isSpeaking && state.spokenText.isNotEmpty()) {
                    Text(
                        text = state.spokenText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = ProPrimary,
                        modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    )
                } else {
                    Spacer(modifier = Modifier.height(16.dp))
                }
                
                // Bottom Control Panel
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Clear Button
                    IconButton(
                        onClick = { 
                            fullText = "" 
                            parser.reset() 
                            scope.launch { snackbarHostState.showSnackbar("Cleared") }
                        },
                        modifier = Modifier.background(ProError.copy(alpha = 0.1f), androidx.compose.foundation.shape.CircleShape)
                    ) {
                        Icon(painterResource(R.drawable.ic_stop), contentDescription = "Clear", tint = ProError)
                    }

                    // Mic Button (Center)
                    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                    val pulseScale by infiniteTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = if (state.isSpeaking || isRecordingDigital) 1.2f else 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1000, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "pulse_scale"
                    )

                    Box(contentAlignment = Alignment.Center) {
                        if (state.isSpeaking || isRecordingDigital) {
                            // Ripples
                            Surface(
                                modifier = Modifier.size(110.dp * pulseScale),
                                shape = androidx.compose.foundation.shape.CircleShape,
                                color = ProPrimary.copy(alpha = 0.1f)
                            ) {}
                            Surface(
                                modifier = Modifier.size(90.dp * pulseScale),
                                shape = androidx.compose.foundation.shape.CircleShape,
                                color = ProPrimary.copy(alpha = 0.2f)
                            ) {}
                        }
                        FloatingActionButton(
                            onClick = {
                                if (canRecord) {
                                    if (isDigitalMode) {
                                        if (isRecordingDigital) {
                                            isRecordingDigital = false
                                            recorder?.stop()
                                            scope.launch {
                                                isAiLoading = true
                                                if (audioFile.exists() && audioFile.length() > 0) {
                                                    val bytes = audioFile.readBytes()
                                                    val langParam = if (selectedLanguage.code == "auto") "auto" else selectedLanguage.name
                                                    val transcription = geminiHelper?.transcribeAudio(bytes, langParam)
                                                    if (!transcription.isNullOrEmpty()) {
                                                        fullText += (if (fullText.isNotEmpty()) " " else "") + transcription
                                                    }
                                                } else {
                                                    snackbarHostState.showSnackbar("Error: No audio captured.")
                                                }
                                                isAiLoading = false
                                            }
                                        } else {
                                            isRecordingDigital = true
                                            recorder?.start(audioFile)
                                            scope.launch { snackbarHostState.showSnackbar("Recording High Quality Audio...") }
                                        }
                                    } else {
                                        if (state.isSpeaking) {
                                            parser.stopListening()
                                        } else {
                                            if (!isLimitReached) {
                                                parser.startContinuousListening(selectedLanguage.code)
                                            }
                                        }
                                    }
                                } else {
                                    recordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            containerColor = if (state.isSpeaking || isRecordingDigital) ProError else ProPrimary,
                            contentColor = Color.White,
                            modifier = Modifier.size(80.dp).shadow(10.dp, androidx.compose.foundation.shape.CircleShape),
                            shape = androidx.compose.foundation.shape.CircleShape
                        ) {
                            Icon(
                                painterResource(if (state.isSpeaking || isRecordingDigital) R.drawable.ic_stop else R.drawable.ic_mic),
                                contentDescription = "Record",
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    // Copy/Export Group
                    Row {
                        var showCopyMenu by remember { mutableStateOf(false) }
                        Box {
                            IconButton(
                                onClick = { showCopyMenu = true },
                                modifier = Modifier.background(ProSecondary.copy(alpha = 0.1f), androidx.compose.foundation.shape.CircleShape)
                            ) {
                                Icon(painterResource(R.drawable.ic_copy), contentDescription = "Copy", tint = ProSecondary)
                            }
                            DropdownMenu(
                                expanded = showCopyMenu,
                                onDismissRequest = { showCopyMenu = false },
                                modifier = Modifier.background(ProSurface)
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Copy Text") },
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(fullText))
                                        scope.launch { snackbarHostState.showSnackbar("Copied to Clipboard") }
                                        showCopyMenu = false
                                    }
                                )
                                if (geminiHelper != null) {
                                    DropdownMenuItem(
                                        text = { Text("Translate & Copy") },
                                        onClick = {
                                            showCopyMenu = false
                                            showTranslateDialog = true
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text("Share/Export") },
                                    onClick = {
                                        val sendIntent: Intent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            putExtra(Intent.EXTRA_TEXT, fullText)
                                            type = "text/plain"
                                        }
                                        val shareIntent = Intent.createChooser(sendIntent, "Export Text")
                                        context.startActivity(shareIntent)
                                        showCopyMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Save to File") },
                                    onClick = {
                                        showCopyMenu = false
                                        val fileName = "VoiceNote_${System.currentTimeMillis()}.txt"
                                        saveFileLauncher.launch(fileName)
                                    }
                                )
                            }
                        }

                        if (showTranslateDialog) {
                            AlertDialog(
                                onDismissRequest = { showTranslateDialog = false },
                                title = { Text("Select Target Language") },
                                text = {
                                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                        supportedLanguages.forEach { language ->
                                            if (language.code != "auto") {
                                                TextButton(
                                                    onClick = {
                                                        scope.launch {
                                                            isAiLoading = true
                                                            showTranslateDialog = false
                                                            val translated = geminiHelper?.translate(fullText, language.name) ?: ""
                                                            if (translated.isNotEmpty()) {
                                                                clipboardManager.setText(AnnotatedString(translated))
                                                                snackbarHostState.showSnackbar("Translated to ${language.name} & Copied")
                                                            } else {
                                                                snackbarHostState.showSnackbar("Translation Failed")
                                                            }
                                                            isAiLoading = false
                                                        }
                                                    },
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(language.name, textAlign = TextAlign.Start)
                                                }
                                            }
                                        }
                                    }
                                },
                                confirmButton = {
                                    TextButton(onClick = { showTranslateDialog = false }) { Text("Cancel") }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DigitalRecordingAnimation() {
    val infiniteTransition = rememberInfiniteTransition(label = "digital_wave")
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = 0.8f)), // Semi-transparent overlay
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val bars = 5
                repeat(bars) { index ->
                    val height by infiniteTransition.animateFloat(
                        initialValue = 20f,
                        targetValue = 60f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(500, delayMillis = index * 100, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "bar_$index"
                    )
                    
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .height(height.dp)
                            .background(ProPrimary, RoundedCornerShape(50))
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Listening to Audio...", 
                color = ProPrimary, 
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// Helper for scaling
fun Modifier.scale(scale: Float): Modifier = this.then(Modifier.graphicsLayer(scaleX = scale, scaleY = scale))
