package com.example.ui

import android.Manifest
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.example.MainActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.comm.SathiNotificationListenerService
import com.example.core.OfflinePackState
import com.example.core.OfflinePackTier
import com.example.core.SathiAiProviderMode
import com.example.core.SathiPreferences
import com.example.core.SathiThemeMode
import com.example.data.SathiAiService
import com.example.data.WebSearchService
import com.example.model.PlanTier
import com.example.model.SathiLanguage
import com.example.model.SathiMood
import com.example.model.SathiVoiceProfile
import com.example.overlay.SathiFloatingService
import com.example.overlay.SathiScreenReaderService
import com.example.overlay.SathiWakeWordService
import com.example.ui.theme.SathiListeningOrbPink
import com.example.ui.theme.SathiSpeakingOrbTeal

@Composable
fun SettingsAndPlanScreen(
    viewModel: SathiViewModel,
    onOpenAdminPanel: () -> Unit,
    initialOpenLookAndFeel: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val composeClipboard = LocalClipboardManager.current
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val localSettings by viewModel.localSettings.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val isThinking by viewModel.isThinking.collectAsStateWithLifecycle()
    val googleKeyCheckState by viewModel.googleKeyCheckState.collectAsStateWithLifecycle()
    val googleBackupKeyCheckState by viewModel.googleBackupKeyCheckState.collectAsStateWithLifecycle()
    val openAiKeyCheckState by viewModel.openAiKeyCheckState.collectAsStateWithLifecycle()
    val openAiBackupKeyCheckState by viewModel.openAiBackupKeyCheckState.collectAsStateWithLifecycle()
    val searchKeyCheckState by viewModel.searchKeyCheckState.collectAsStateWithLifecycle()
    val elevenLabsKeyCheckState by viewModel.elevenLabsKeyCheckState.collectAsStateWithLifecycle()
    val elevenLabsBackupKeyCheckState by viewModel.elevenLabsBackupKeyCheckState.collectAsStateWithLifecycle()
    val isOwnerAdmin by viewModel.isOwnerAdmin.collectAsStateWithLifecycle()
    val downloadStatus by viewModel.offlineDownloadStatus.collectAsStateWithLifecycle()
    val floatingRunning by SathiFloatingService.isRunning.collectAsStateWithLifecycle()
    val wakeRunning by SathiWakeWordService.isRunning.collectAsStateWithLifecycle()
    val screenReaderActive by SathiScreenReaderService.isConnected.collectAsStateWithLifecycle()
    val incomingSummaries by viewModel.incomingSummaries.collectAsStateWithLifecycle()
    val notifListenerConnected by SathiNotificationListenerService.isConnected.collectAsStateWithLifecycle()

    val language = SathiLanguage.fromCode(profile?.preferredLanguage)
    val voice = SathiVoiceProfile.fromCode(profile?.preferredVoice)

    var nameInput by remember(profile?.userName) {
        mutableStateOf(profile?.userName.orEmpty())
    }
    var geminiKeyInput by remember { mutableStateOf(localSettings.customGeminiApiKey) }
    var showGeminiKey by remember { mutableStateOf(true) }
    var keyPasteNotice by remember { mutableStateOf<String?>(null) }
    var geminiBackupKeyInput by remember { mutableStateOf(localSettings.customGeminiApiKeyBackup) }
    var showGeminiBackupKey by remember { mutableStateOf(true) }
    var geminiBackupPasteNotice by remember { mutableStateOf<String?>(null) }
    var openAiKeyInput by remember { mutableStateOf(localSettings.openAiApiKey) }
    var showOpenAiKey by remember { mutableStateOf(true) }
    var openAiPasteNotice by remember { mutableStateOf<String?>(null) }
    var openAiBackupKeyInput by remember { mutableStateOf(localSettings.openAiApiKeyBackup) }
    var showOpenAiBackupKey by remember { mutableStateOf(true) }
    var openAiBackupPasteNotice by remember { mutableStateOf<String?>(null) }
    var searchKeyInput by remember { mutableStateOf(localSettings.searchApiKey) }
    var showSearchKey by remember { mutableStateOf(true) }
    var searchPasteNotice by remember { mutableStateOf<String?>(null) }
    var elevenLabsKeyInput by remember { mutableStateOf(localSettings.elevenLabsApiKey) }
    var showElevenLabsKey by remember { mutableStateOf(true) }
    var elevenLabsPasteNotice by remember { mutableStateOf<String?>(null) }
    var elevenLabsBackupKeyInput by remember { mutableStateOf(localSettings.elevenLabsApiKeyBackup) }
    var showElevenLabsBackupKey by remember { mutableStateOf(true) }
    var elevenLabsBackupPasteNotice by remember { mutableStateOf<String?>(null) }
    var elevenLabsVoiceIdInput by remember { mutableStateOf(localSettings.elevenLabsVoiceId) }
    var showVoiceElevenLabsGuideDialog by remember { mutableStateOf(false) }
    var codeInput by remember { mutableStateOf("") }
    var customTopicInput by remember { mutableStateOf("") }
    var systemPromptInput by remember(localSettings.customSystemPrompt) {
        mutableStateOf(localSettings.customSystemPrompt)
    }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showOverlayDialog by remember { mutableStateOf(false) }
    var showAccessibilityDialog by remember { mutableStateOf(false) }
    var showLookAndFeel by remember(initialOpenLookAndFeel) { mutableStateOf(initialOpenLookAndFeel) }
    var openOrbPickerDirectly by remember { mutableStateOf(false) }
    var showPhoneSafety by remember { mutableStateOf(false) }
    var showDataBackup by remember { mutableStateOf(false) }
    var settingsQuery by remember { mutableStateOf("") }

    val basicPermsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {}

    if (showLookAndFeel) {
        LookAndFeelScreen(
            localSettings = localSettings,
            language = language,
            onSelectOrbStyle = { viewModel.setOrbStyle(it) },
            onToggleStartEndSounds = { viewModel.setStartEndSoundsEnabled(it) },
            onToggleReduceMotion = { viewModel.setReduceMotion(it) },
            onSelectAnimationStyle = { viewModel.setAnimationStyle(it) },
            onSelectColorTheme = { viewModel.setColorTheme(it) },
            onBack = {
                showLookAndFeel = false
                openOrbPickerDirectly = false
            },
            initialOpenOrbPicker = openOrbPickerDirectly,
            modifier = modifier
        )
        return
    }

    if (showPhoneSafety) {
        PhoneControlAndSafetyScreen(
            localSettings = localSettings,
            language = language,
            screenReaderActive = screenReaderActive,
            onRequestBasicPermissions = {
                val list = mutableListOf(
                    Manifest.permission.RECORD_AUDIO,
                    Manifest.permission.READ_CONTACTS
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    list.add(Manifest.permission.POST_NOTIFICATIONS)
                }
                MainActivity.suppressNextAutoVirtualWindow()
                basicPermsLauncher.launch(list.toTypedArray())
            },
            onSelectScrollLimit = { viewModel.setScrollLimit(it) },
            onToggleStopOnUserTouch = { viewModel.setStopOnUserTouch(it) },
            onToggleAppLock = { viewModel.setAppLockEnabled(it) },
            onToggleAutoVirtualWindow = { viewModel.setAutoVirtualWindowEnabled(it) },
            onAddSosContact = { n, p -> viewModel.addSosContact(n, p) },
            onRemoveSosContact = { viewModel.removeSosContact(it) },
            onSaveSosMessage = { viewModel.saveSosMessage(it) },
            onToggleSosLocation = { viewModel.setSosIncludeLocation(it) },
            onTriggerSosNow = { viewModel.triggerEmergencySos() },
            onBack = { showPhoneSafety = false },
            modifier = modifier
        )
        return
    }

    if (showDataBackup) {
        DataAndBackupScreen(
            localSettings = localSettings,
            language = language,
            onExportBackupJson = { viewModel.buildBackupJson() },
            onImportBackupJson = { viewModel.importBackupJson(it) },
            onToggleAutoBackup = { viewModel.setAutoBackupEnabled(it) },
            onRedetectModels = { viewModel.redetectAiModels() },
            onBack = { showDataBackup = false },
            modifier = modifier
        )
        return
    }

    LaunchedEffect(localSettings.customGeminiApiKey) {
        if (localSettings.customGeminiApiKey.isNotBlank() && geminiKeyInput.isBlank()) {
            geminiKeyInput = localSettings.customGeminiApiKey
        }
    }
    LaunchedEffect(localSettings.customGeminiApiKeyBackup) {
        if (localSettings.customGeminiApiKeyBackup.isNotBlank() && geminiBackupKeyInput.isBlank()) {
            geminiBackupKeyInput = localSettings.customGeminiApiKeyBackup
        }
    }
    LaunchedEffect(localSettings.openAiApiKey) {
        if (localSettings.openAiApiKey.isNotBlank() && openAiKeyInput.isBlank()) {
            openAiKeyInput = localSettings.openAiApiKey
        }
    }
    LaunchedEffect(localSettings.openAiApiKeyBackup) {
        if (localSettings.openAiApiKeyBackup.isNotBlank() && openAiBackupKeyInput.isBlank()) {
            openAiBackupKeyInput = localSettings.openAiApiKeyBackup
        }
    }
    LaunchedEffect(localSettings.searchApiKey) {
        if (localSettings.searchApiKey.isNotBlank() && searchKeyInput.isBlank()) {
            searchKeyInput = localSettings.searchApiKey
        }
    }
    LaunchedEffect(localSettings.elevenLabsApiKey) {
        if (localSettings.elevenLabsApiKey.isNotBlank() && elevenLabsKeyInput.isBlank()) {
            elevenLabsKeyInput = localSettings.elevenLabsApiKey
        }
    }
    LaunchedEffect(localSettings.elevenLabsApiKeyBackup) {
        if (localSettings.elevenLabsApiKeyBackup.isNotBlank() && elevenLabsBackupKeyInput.isBlank()) {
            elevenLabsBackupKeyInput = localSettings.elevenLabsApiKeyBackup
        }
    }
    LaunchedEffect(localSettings.elevenLabsVoiceId) {
        if (localSettings.elevenLabsVoiceId.isNotBlank() && elevenLabsVoiceIdInput.isBlank()) {
            elevenLabsVoiceIdInput = localSettings.elevenLabsVoiceId
        }
    }

    val wakeMicLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setWakeWordEnabled(true)
            SathiWakeWordService.startService(context)
        }
    }

    val settingsVoiceOrbMicLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.onMicButtonTapped()
        } else {
            val msg = if (language == SathiLanguage.BN) {
                "ভয়েস চ্যাটের জন্য মাইক্রোফোন অনুমতি দিন।"
            } else {
                "Allow microphone permission for Voice Chat."
            }
            viewModel.speakMessage(msg, SathiMood.WARM)
        }
    }

    if (showAccessibilityDialog) {
        AlertDialog(
            onDismissRequest = { showAccessibilityDialog = false },
            icon = { Icon(Icons.Default.Visibility, contentDescription = null) },
            title = {
                Text(if (language == SathiLanguage.BN) "স্ক্রিন ডাটা রিডার (Accessibility)" else "Screen Data Reader")
            },
            text = {
                Text(
                    if (language == SathiLanguage.BN) {
                        "স্ক্রিন শেয়ার চলাকালে চলমান অ্যাপ ও স্ক্রিনের লেখা সম্পূর্ণভাবে বুঝে উত্তর দিতে সাথী আপনার অনুমতিতে Accessibility সেবা ব্যবহার করে। কোনো পাসওয়ার্ড পড়া বা সংরক্ষণ করা হয় না।"
                    } else {
                        "When Screen Share is active, Sathi uses Android Accessibility only to read active app names and visible on-screen text with your consent. Passwords are excluded."
                    }
                )
            },
            confirmButton = {
                Button(onClick = {
                    showAccessibilityDialog = false
                    try {
                        MainActivity.suppressNextAutoVirtualWindow()
                        context.startActivity(
                            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    } catch (_: Exception) {
                    }
                }) {
                    Text(if (language == SathiLanguage.BN) "Accessibility খুলুন" else "Open Accessibility")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAccessibilityDialog = false }) {
                    Text(if (language == SathiLanguage.BN) "বাতিল" else "Cancel")
                }
            }
        )
    }

    if (showOverlayDialog) {
        AlertDialog(
            onDismissRequest = { showOverlayDialog = false },
            icon = { Icon(Icons.Default.BubbleChart, contentDescription = null) },
            title = {
                Text(if (language == SathiLanguage.BN) "ভাসমান সাথী বাবল অনুমতি" else "Overlay Permission Needed")
            },
            text = {
                Text(
                    if (language == SathiLanguage.BN) {
                        "অ্যাপের বাইরেও পাশে গোল বাবল দেখাতে 'Display over other apps' অনুমতি চালু করুন।"
                    } else {
                        "Please allow 'Display over other apps' so Sathi's floating orb works outside the app."
                    }
                )
            },
            confirmButton = {
                Button(onClick = {
                    showOverlayDialog = false
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:${context.packageName}")
                    ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                    MainActivity.suppressNextAutoVirtualWindow()
                    context.startActivity(intent)
                }) {
                    Text(if (language == SathiLanguage.BN) "সেটিংস খুলুন" else "Open Settings")
                }
            },
            dismissButton = {
                TextButton(onClick = { showOverlayDialog = false }) {
                    Text(if (language == SathiLanguage.BN) "বাতিল" else "Cancel")
                }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            icon = { Icon(Icons.Default.Policy, contentDescription = null) },
            title = {
                Text(if (language == SathiLanguage.BN) "গোপনীয়তা নীতি (Privacy Policy)" else "Privacy Policy")
            },
            text = {
                Text(
                    if (language == SathiLanguage.BN) {
                        "১. আপনার স্মৃতি ও সেটিংস কেবল আপনার ফোনেই সুরক্ষিত থাকে, এবং ওয়েব সার্চ ও অনুবাদ এনক্রিপ্টেড HTTPS সংযোগে চলে।\n" +
                            "২. অ্যাপের ভেতরে কোনো API Key বা বাধ্যতামূলক লগইন রাখা হয়নি।\n" +
                            "৩. মাইক্রোফোন ও ক্যামেরা কেবল আপনার স্পষ্ট অনুমতি ও ব্যবহারের সময় চালু হয়।\n" +
                            "৪. কল বা মেসেজ করার আগে সবসময় আপনার অনুমতি নেওয়া হয়।\n" +
                            "৫. আপনি যেকোনো সময় 'স্মৃতি' পর্দা থেকে নিজের সব ডেটা মুছে ফেলতে পারেন।"
                    } else {
                        "1. Your memories and settings stay stored locally on your device, and web search/translation use encrypted HTTPS.\n" +
                            "2. Zero API keys and no mandatory login are used in the app.\n" +
                            "3. Microphone and camera are used only with your permission when you tap.\n" +
                            "4. Calls and messages always ask your confirmation first.\n" +
                            "5. You can delete all your memories and local data anytime from Memory."
                    }
                )
            },
            confirmButton = {
                Button(onClick = { showPrivacyDialog = false }) {
                    Text(if (language == SathiLanguage.BN) "বুঝেছি" else "Close")
                }
            }
        )
    }

    if (showVoiceElevenLabsGuideDialog) {
        Dialog(
            onDismissRequest = { showVoiceElevenLabsGuideDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.OndemandVideo,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (language == SathiLanguage.BN) "ElevenLabs ভয়েসওভার ভিডিও ও সেটআপ" else "ElevenLabs Voiceover Video & Setup",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 460.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ApiKeyVideoTutorialPlayer(
                            language = language,
                            initialChapter = VideoProviderChapter.ELEVENLABS,
                            compact = true,
                            onSpeakNarration = { narration -> viewModel.speakMessage(narration, SathiMood.WARM) },
                            cardTestTag = "voice_guide_video_card",
                            playButtonTestTag = "voice_guide_play_video_button"
                        )
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://elevenlabs.io/app/settings/api-keys"))
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (language == SathiLanguage.BN) "API Key নিয়ে আসুন (elevenlabs.io)" else "Get API Key (elevenlabs.io)")
                        }
                        OutlinedTextField(
                            value = elevenLabsKeyInput,
                            onValueChange = { elevenLabsKeyInput = SathiAiService.sanitizeElevenLabsKeyInput(it) },
                            label = { Text("ElevenLabs API Key (sk_...)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showVoiceElevenLabsGuideDialog = false }) {
                            Text(if (language == SathiLanguage.BN) "বন্ধ" else "Close")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = {
                            val cleaned = SathiAiService.sanitizeElevenLabsKeyInput(elevenLabsKeyInput)
                            elevenLabsKeyInput = cleaned
                            viewModel.saveAndVerifyElevenLabsApiKey(cleaned)
                            showVoiceElevenLabsGuideDialog = false
                        }) {
                            Text(if (language == SathiLanguage.BN) "সংরক্ষণ ও চালু" else "Save & Verify")
                        }
                    }
                }
            }
        }
    }

    val qLower = settingsQuery.trim().lowercase()
    fun matches(vararg keys: String): Boolean =
        qLower.isBlank() || keys.any { it.lowercase().contains(qLower) }

    val micReady = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    val notifReady = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    } else true
    val overlayReady = Settings.canDrawOverlays(context)
    val readinessCount = listOf(micReady, notifReady, overlayReady, screenReaderActive).count { it }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_main_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (language == SathiLanguage.BN) "সেটিংস ও প্ল্যান" else "Settings & Plans",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = settingsQuery,
                    onValueChange = { settingsQuery = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    placeholder = {
                        Text(if (language == SathiLanguage.BN) "সেটিংস খুঁজুন (যেমন: SOS, থিম, ব্যাকআপ)..." else "Search settings...")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_search_input")
                )
            }
        }

        // Setup readiness + Quick Access rows (Phone control & safety, Data & backup, Notification)
        if (matches("setup", "readiness", "phone", "safety", "sos", "lock", "permission", "backup", "restore", "notification", "নিরাপত্তা", "ব্যাকআপ", "ফোন", "নোটিফিকেশন")) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showPhoneSafety = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (language == SathiLanguage.BN) {
                                            "সেটআপ প্রস্তুতি ($readinessCount / 4 প্রস্তুত)"
                                        } else {
                                            "Setup readiness ($readinessCount of 4 ready)"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (language == SathiLanguage.BN) {
                                            "মাইক, নোটিফিকেশন, বাবল ও স্ক্রিন রিডার একসাথে দেখুন"
                                        } else {
                                            "Inspect microphone, notifications, overlay & accessibility"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                            }
                        }

                        // Phone control & safety row
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 56.dp)
                                .testTag("open_phone_safety_button")
                                .clickable { showPhoneSafety = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (language == SathiLanguage.BN) "ফোন কন্ট্রোল ও নিরাপত্তা (SOS ও লক)" else "Phone control & safety",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (language == SathiLanguage.BN) {
                                            "অনুমতি, স্ক্রল সীমা (${localSettings.scrollLimit}), অ্যাপ লক ও SOS (${localSettings.sosContacts.size}/5)"
                                        } else {
                                            "Permissions, scroll limit (${localSettings.scrollLimit}), app lock & SOS"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                            }
                        }

                        // Data & backup row
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 56.dp)
                                .testTag("open_data_backup_button")
                                .clickable { showDataBackup = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Backup, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (language == SathiLanguage.BN) "ডেটা ও ব্যাকআপ" else "Data & backup",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (language == SathiLanguage.BN) {
                                            "ব্যাকআপ এক্সপোর্ট/রিস্টোর ও এআই মডেল ডায়াগনস্টিকস"
                                        } else {
                                            "Backup, restore & re-detect AI models"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                            }
                        }

                        // Persistent Sathi notification toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (language == SathiLanguage.BN) "সাথী দ্রুত নোটিফিকেশন" else "Sathi notification",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (language == SathiLanguage.BN) {
                                        "স্ট্যাটাস বারে এক ট্যাপে সাথীকে ডাকার শর্টকাট রাখুন"
                                    } else {
                                        "Keep a persistent quick-launch tile in your notification shade"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = localSettings.persistentNotificationEnabled,
                                onCheckedChange = { viewModel.setPersistentNotificationEnabled(it) },
                                modifier = Modifier.testTag("sathi_notification_switch")
                            )
                        }
                    }
                }
            }
        }

        // 0. Appearance & Language (Look & feel, Orb style, Theme, Battery saver)
        if (matches("theme", "look", "orb", "color", "language", "battery", "day", "night", "থিম", "অর্ব", "ভাষা", "ব্যাটারি")) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (language == SathiLanguage.BN) "থিম ও লুক (Appearance & language)" else "Appearance & language",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    // Look & feel entry row
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 60.dp)
                            .testTag("open_look_and_feel_button")
                            .clickable {
                                openOrbPickerDirectly = false
                                showLookAndFeel = true
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (language == SathiLanguage.BN) "লুক ও থিমস (Look & feel)" else "Look & feel",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (language == SathiLanguage.BN) {
                                        "অর্ব স্টাইল, মোশন, অ্যানিমেশন, থিম"
                                    } else {
                                        "Orb style, motion, theme"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = if (language == SathiLanguage.BN) localSettings.orbStyle.titleBn else localSettings.orbStyle.titleEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Language quick row
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.56f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                            .clickable {
                                val nextLang = if (language == SathiLanguage.BN) SathiLanguage.EN else SathiLanguage.BN
                                viewModel.updateLanguageAndVoice(nextLang, voice, nameInput)
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Translate, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (language == SathiLanguage.BN) "ভাষা (Language)" else "Language",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (language == SathiLanguage.BN) "অ্যাপ ও কথোপকথনের ভাষা" else "App language",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = if (language == SathiLanguage.BN) "বাংলা" else "English",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Battery saver toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .clickable { viewModel.setBatterySaver(!localSettings.batterySaver) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.BatterySaver, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (language == SathiLanguage.BN) "ব্যাটারি সেভার (Battery saver)" else "Battery saver",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (language == SathiLanguage.BN) {
                                    "চার্জ বাঁচাতে অ্যানিমেশন শান্ত রাখুন"
                                } else {
                                    "Calmer animations to save power"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = localSettings.batterySaver,
                            onCheckedChange = { viewModel.setBatterySaver(it) },
                            modifier = Modifier.testTag("battery_saver_switch")
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (localSettings.themeMode == SathiThemeMode.NIGHT) Icons.Default.DarkMode else Icons.Default.LightMode,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (language == SathiLanguage.BN) "দ্রুত দিন / রাত ও থিম" else "Quick Day / Night & Theme",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SathiThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = localSettings.themeMode == mode,
                                onClick = { viewModel.setThemeMode(mode) },
                                label = { Text(if (language == SathiLanguage.BN) mode.labelBn else mode.labelEn) },
                                modifier = Modifier.testTag("settings_theme_${mode.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }
        }

        // 1. Profile, Language & Synthetic Voice Choice + Sample Preview
        if (matches("profile", "name", "voice", "language", "নাম", "কণ্ঠ", "ভয়েস")) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (language == SathiLanguage.BN) "নাম, ভাষা ও কণ্ঠস্বর" else "Profile, Language & Voice",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Switch(
                            checked = localSettings.userProfileEnabled,
                            onCheckedChange = { viewModel.setUserProfileEnabled(it) },
                            modifier = Modifier.testTag("settings_user_profile_enable_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (language == SathiLanguage.BN) "ব্যাকগ্রাউন্ড আপডেট ও অটো-রান এনাবল" else "Enable Background Updates",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = localSettings.backgroundAssistantEnabled,
                            onCheckedChange = { viewModel.setBackgroundAssistantEnabled(it) },
                            modifier = Modifier.testTag("settings_background_enable_switch")
                        )
                    }

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text(if (language == SathiLanguage.BN) "আপনার নাম" else "Your Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SathiLanguage.entries.forEach { langOption ->
                            FilterChip(
                                selected = language == langOption,
                                onClick = { viewModel.updateLanguageAndVoice(langOption, voice, nameInput) },
                                label = { Text(if (language == SathiLanguage.BN) langOption.labelBn else langOption.labelEn) }
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OndemandVideo,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (language == SathiLanguage.BN) {
                                        if (localSettings.elevenLabsKeyVerified) "ElevenLabs ভয়েসওভার সক্রিয় ✓" else "ElevenLabs থেকে ভয়েসওভার নিন (ভিডিও)"
                                    } else {
                                        if (localSettings.elevenLabsKeyVerified) "ElevenLabs Voice Active ✓" else "Get ElevenLabs Voiceover (Video)"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            TextButton(
                                onClick = { showVoiceElevenLabsGuideDialog = true },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("voice_section_elevenlabs_video_button")
                            ) {
                                Text(if (language == SathiLanguage.BN) "ভিডিও দেখুন" else "Watch Video")
                            }
                        }
                    }

                    Text(
                        text = if (language == SathiLanguage.BN) {
                            "কণ্ঠস্বর নির্বাচন (লাইসেন্সকৃত ও সিন্থেটিক কণ্ঠ):"
                        } else {
                            "Voice Choice (Licensed & Synthetic Voices):"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )

                    SathiVoiceProfile.entries.forEach { voiceOption ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            FilterChip(
                                selected = voice == voiceOption,
                                onClick = { viewModel.updateLanguageAndVoice(language, voiceOption, nameInput) },
                                label = {
                                    Text(if (language == SathiLanguage.BN) voiceOption.labelBn else voiceOption.labelEn)
                                }
                            )
                            TextButton(
                                onClick = { viewModel.previewVoiceSample(voiceOption) },
                                modifier = Modifier.testTag("preview_voice_${voiceOption.code}")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (language == SathiLanguage.BN) "নমুনা শুনুন" else "Preview")
                            }
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DancingVoiceOrb(
                                listening = voiceState.listening,
                                speaking = voiceState.speaking,
                                thinking = isThinking,
                                muted = voiceState.muted,
                                liveActive = voiceState.liveSessionActive,
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        viewModel.onMicButtonTapped()
                                    } else {
                                        MainActivity.suppressNextAutoVirtualWindow()
                                        settingsVoiceOrbMicLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                orbSize = 58.dp,
                                buttonTestTag = "settings_voice_chat_orb",
                                orbStyle = localSettings.orbStyle,
                                reduceMotion = localSettings.reduceMotion || localSettings.batterySaver,
                                animationStyle = localSettings.animationStyle
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (language == SathiLanguage.BN) "ভয়েস চ্যাট (হ্যান্ডস-ফ্রি গোল বাটন)" else "Voice Chat (Hands-Free Orb)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = when {
                                        voiceState.speaking -> if (language == SathiLanguage.BN) "সাথী বলছে — কথা বললেই থামবে" else "Sathi speaking (talk to interrupt)"
                                        voiceState.listening -> if (language == SathiLanguage.BN) "শুনছে — গোলাপি রঙে নাচছে..." else "Listening (Pink dance)"
                                        else -> if (language == SathiLanguage.BN) "একবার ট্যাপ করুন — অটোমেটিক কথা বলবে ও শুনবে" else "Tap once — hands-free turns automatically"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = when {
                                        voiceState.speaking -> SathiSpeakingOrbTeal
                                        voiceState.listening -> SathiListeningOrbPink
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { viewModel.updateLanguageAndVoice(language, voice, nameInput) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (language == SathiLanguage.BN) "নাম ও সেটিংস সংরক্ষণ করুন" else "Save Profile & Voice")
                    }
                }
            }
        }
        }

        // 2. Floating Gemini-Style Overlay Bubble
        if (matches("floating", "bubble", "overlay", "ভাসমান", "বাবল")) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BubbleChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (language == SathiLanguage.BN) "ভাসমান সাথী বাবল (Floating Window)" else "Floating Gemini-Style Orb",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = if (language == SathiLanguage.BN) {
                            "অ্যাপ থেকে বের হয়ে গেলেও ফোনের যেকোনো স্ক্রিনের পাশে সাথীর গোল বাবল থাকবে—ট্যাপ করলেই ছোট ভাসমান উইন্ডো খুলে কথা বলা যাবে।"
                        } else {
                            "Keeps a draggable Sathi orb on the edge of your screen over other apps, just like a quick floating assistant."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            toggleFloatingOverlay(
                                context = context,
                                currentlyRunning = floatingRunning,
                                onNeedPermission = { showOverlayDialog = true }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("toggle_floating_orb_button")
                    ) {
                        Text(
                            if (language == SathiLanguage.BN) {
                                if (floatingRunning) "ভাসমান বাবল বন্ধ করুন" else "ভাসমান বাবল চালু করুন"
                            } else {
                                if (floatingRunning) "Turn Off Floating Orb" else "Enable Floating Orb"
                            }
                        )
                    }
                }
            }
        }
        }

        // 2a. Offline/Online Triple-Sathi Wake Word & Full Screen Data Reader
        if (matches("wake", "screen", "accessibility", "ওয়েক", "স্ক্রিন")) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (language == SathiLanguage.BN) {
                                "ওয়েক-ওয়ার্ড ও সম্পূর্ণ স্ক্রিন ডাটা"
                            } else {
                                "Wake Word & Screen Reader"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (language == SathiLanguage.BN) {
                                    "\"সাথী সাথী সাথী\" ওয়েক-ওয়ার্ড (অফলাইন/অনলাইন)"
                                } else {
                                    "\"Sathi Sathi Sathi\" Wake Word (Offline & Online)"
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (language == SathiLanguage.BN) {
                                    "তিনবার সাথী বললেই ফোনে অ্যাপ সামনে এসে কথা শোনা শুরু করবে"
                                } else {
                                    "Say Sathi three times to wake the app and start listening"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = wakeRunning,
                            onCheckedChange = { enable ->
                                if (enable) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        viewModel.setWakeWordEnabled(true)
                                        SathiWakeWordService.startService(context)
                                    } else {
                                        MainActivity.suppressNextAutoVirtualWindow()
                                        wakeMicLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                } else {
                                    viewModel.setWakeWordEnabled(false)
                                    SathiWakeWordService.stopService(context)
                                }
                            },
                            modifier = Modifier.testTag("wake_word_switch")
                        )
                    }

                    OutlinedButton(
                        onClick = { showAccessibilityDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (language == SathiLanguage.BN) {
                                if (screenReaderActive) "স্ক্রিন ডাটা রিডার: চালু আছে ✓" else "স্ক্রিন ডাটা রিডার চালু করুন (Accessibility)"
                            } else {
                                if (screenReaderActive) "Screen Data Reader: Active ✓" else "Enable Screen Data Reader"
                            }
                        )
                    }
                }
            }
        }
        }

        // 2a-2. Boss Mode: Direct Auto-Execution & Editable System Prompt
        if (matches("auto", "action", "prompt", "boss", "whatsapp", "messenger", "প্রম্পট", "বস")) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (language == SathiLanguage.BN) {
                                "অটো অ্যাকশন ও এআই আচরণ (বস মোড)"
                            } else {
                                "Auto Actions & AI System Prompt"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (language == SathiLanguage.BN) {
                                    "অটো WhatsApp / Messenger ও অ্যাকশন"
                                } else {
                                    "Auto WhatsApp / Messenger Execution"
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (language == SathiLanguage.BN) {
                                    "চালু থাকলে পপআপ ছাড়াই সরাসরি অ্যাপ ওপেন ও মেসেজ টাইপ হবে"
                                } else {
                                    "Directly opens & executes social messages without confirmation popup"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = localSettings.autoExecuteActions,
                            onCheckedChange = { viewModel.setAutoExecuteActions(it) },
                            modifier = Modifier.testTag("auto_execute_actions_switch")
                        )
                    }

                    OutlinedTextField(
                        value = systemPromptInput,
                        onValueChange = { systemPromptInput = it },
                        label = {
                            Text(
                                if (language == SathiLanguage.BN) "Sathi AI সিস্টেম প্রম্পট (System Prompt)"
                                else "Sathi AI System Prompt"
                            )
                        },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_system_prompt_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { systemPromptInput = "" },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(0.95f)
                                .testTag("settings_clear_prompt_button")
                        ) {
                            Text(
                                text = if (language == SathiLanguage.BN) "সব মুছুন" else "Clear",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                systemPromptInput = SathiPreferences.DEFAULT_BOSS_SYSTEM_PROMPT
                                viewModel.saveCustomSystemPrompt(SathiPreferences.DEFAULT_BOSS_SYSTEM_PROMPT)
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(0.95f)
                        ) {
                            Text(
                                text = if (language == SathiLanguage.BN) "ডিফল্ট" else "Default",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = { viewModel.saveCustomSystemPrompt(systemPromptInput) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1.1f)
                                .testTag("settings_save_prompt_button")
                        ) {
                            Text(
                                text = if (language == SathiLanguage.BN) "সংরক্ষণ" else "Save",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
        }

        // 2a-3. Incoming Call & Message Handling Assistant + Boss Summaries
        if (matches("incoming", "call", "message", "summary", "কল", "মেসেজ")) {
        item {
            IncomingCommAssistantCard(
                autoHandleEnabled = localSettings.autoHandleIncomingComms,
                listenerConnected = notifListenerConnected,
                summaries = incomingSummaries,
                language = language,
                onToggleAutoHandle = { viewModel.setAutoHandleIncomingComms(it) },
                onClearSummaries = { viewModel.clearIncomingSummaries() }
            )
        }
        }

        // 2b. Unified Multi-Provider AI, Search & Voice API Key Hub (Video Guide + 3 Modes + Dual Backup Keys)
        if (matches("gemini", "openai", "elevenlabs", "api", "key", "google", "search", "video", "mode", "auto", "backup", "চাবি", "জেমিনি", "ওপেন", "ইলেভেন", "ভিডিও", "সার্চ", "মোড", "অটো", "ব্যাকআপ", "গুগল")) {
        fun openProviderUrl(url: String) {
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }

        fun readClipboardText(): String {
            val fromCompose = composeClipboard.getText()?.text.orEmpty()
            val fromSystem = runCatching {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
            }.getOrDefault("")
            return fromCompose.ifBlank { fromSystem }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (language == SathiLanguage.BN) {
                                "API Key সেটআপ (Google, OpenAI, সার্চ ও ElevenLabs)"
                            } else {
                                "API Key Setup (Google, OpenAI, Search & ElevenLabs)"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // TOP: Interactive In-App Video Tutorial Player (Google AI Studio, OpenAI, Search API, ElevenLabs Voiceover)
                    ApiKeyVideoTutorialPlayer(
                        language = language,
                        initialChapter = VideoProviderChapter.GOOGLE,
                        compact = false,
                        onSpeakNarration = { narration -> viewModel.speakMessage(narration, SathiMood.WARM) },
                        cardTestTag = "api_key_video_tutorial_card",
                        playButtonTestTag = "watch_api_key_video_button"
                    )
                }
            }
        }

        // 0b. 3 AI ROUTING MODES CARD (Auto Failover Mode, Google Only, OpenAI Only)
        item {
            val gCount = listOf(localSettings.customGeminiApiKey, localSettings.customGeminiApiKeyBackup).count { it.isNotBlank() }
            val oCount = listOf(localSettings.openAiApiKey, localSettings.openAiApiKeyBackup).count { it.isNotBlank() }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.testTag("api_mode_selector_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (language == SathiLanguage.BN) {
                            "এআই মোড (৩টি মোড ও অটো-লিমিট পরিবর্তন)"
                        } else {
                            "AI Routing Mode (3 Modes & Auto Failover)"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SathiAiProviderMode.entries.forEach { mode ->
                            val selected = localSettings.aiProviderMode == mode
                            val tag = when (mode) {
                                SathiAiProviderMode.AUTO -> "api_mode_auto_button"
                                SathiAiProviderMode.GOOGLE_ONLY -> "api_mode_google_button"
                                SathiAiProviderMode.OPENAI_ONLY -> "api_mode_openai_button"
                            }
                            Surface(
                                onClick = { viewModel.setAiProviderMode(mode) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 50.dp)
                                    .testTag(tag)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (language == SathiLanguage.BN) mode.labelBn else mode.labelEn,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = if (language == SathiLanguage.BN) {
                            localSettings.aiProviderMode.descBn
                        } else {
                            localSettings.aiProviderMode.descEn
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (language == SathiLanguage.BN) {
                            "যুক্ত চাবি: Google ($gCount/২) • OpenAI ($oCount/২) • সার্চ (${if (localSettings.searchApiKey.isNotBlank()) "১" else "অটো"})"
                        } else {
                            "Connected slots: Google ($gCount/2) • OpenAI ($oCount/2) • Search (${if (localSettings.searchApiKey.isNotBlank()) "1" else "Free Auto"})"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // 1. GOOGLE API KEY (Gemini AI Studio - Primary Key #1 + Backup Key #2)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (language == SathiLanguage.BN) "১. Google API Key (AI Studio)" else "1. Google API Key (AI Studio)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = { openProviderUrl("https://aistudio.google.com/app/apikey") },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("get_google_api_key_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (language == SathiLanguage.BN) "API Key নিয়ে আসুন" else "Get API Key",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                    OutlinedTextField(
                        value = geminiKeyInput,
                        onValueChange = { raw ->
                            geminiKeyInput = SathiAiService.sanitizeApiKeyInput(raw)
                            keyPasteNotice = null
                        },
                        label = { Text(if (language == SathiLanguage.BN) "Google চাবি #১ (AIza...)" else "Google Key #1 (AIza...)") },
                        placeholder = { Text("AIza...") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Ascii,
                            autoCorrectEnabled = false
                        ),
                        visualTransformation = if (showGeminiKey) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showGeminiKey = !showGeminiKey }) {
                                Icon(
                                    imageVector = if (showGeminiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showGeminiKey) "Hide API key" else "Show API key"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("optional_gemini_key_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val cleaned = SathiAiService.sanitizeApiKeyInput(readClipboardText())
                                if (cleaned.isBlank()) {
                                    keyPasteNotice = if (language == SathiLanguage.BN) "ক্লিপবোর্ডে কোনো চাবি কপি করা নেই।" else "Clipboard is empty."
                                } else {
                                    geminiKeyInput = cleaned
                                    keyPasteNotice = if (language == SathiLanguage.BN) "চাবি পেস্ট হয়েছে! এখন সংরক্ষণ ও যাচাই চাপুন।" else "Key pasted! Tap Save & Verify."
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("paste_gemini_key_button")
                        ) {
                            Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (language == SathiLanguage.BN) "পেস্ট" else "Paste", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = {
                                val cleaned = SathiAiService.sanitizeApiKeyInput(geminiKeyInput)
                                geminiKeyInput = cleaned
                                keyPasteNotice = null
                                viewModel.saveAndVerifyGoogleApiKey(cleaned)
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1.45f)
                                .testTag("save_gemini_key_button")
                        ) {
                            Text(if (language == SathiLanguage.BN) "সংরক্ষণ ও যাচাই" else "Save & Verify", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                        if (localSettings.customGeminiApiKey.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    geminiKeyInput = ""
                                    keyPasteNotice = null
                                    viewModel.saveAndVerifyGoogleApiKey("")
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = Modifier.weight(0.72f)
                            ) {
                                Text(if (language == SathiLanguage.BN) "মুছুন" else "Clear", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    if (!keyPasteNotice.isNullOrBlank()) {
                        Text(keyPasteNotice.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    when (val gs = googleKeyCheckState) {
                        is GoogleKeyCheckState.Verifying -> Text(if (language == SathiLanguage.BN) "Google চাবি #১ যাচাই হচ্ছে..." else "Verifying Google Key #1...", style = MaterialTheme.typography.bodySmall)
                        is GoogleKeyCheckState.Connected -> Text("✓ ${gs.message}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        is GoogleKeyCheckState.Failed -> Text(gs.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        GoogleKeyCheckState.Idle -> if (localSettings.googleKeyVerified && localSettings.customGeminiApiKey.isNotBlank()) {
                            Text(if (language == SathiLanguage.BN) "✓ Google চাবি #১ সংরক্ষিত ও সক্রিয়" else "✓ Google Key #1 active", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))

                    Text(
                        text = if (language == SathiLanguage.BN) "ব্যাকআপ Google চাবি #২ (প্রথমটির লিমিট শেষ হলে অটো চালু)" else "Backup Google Key #2 (Auto Failover)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = geminiBackupKeyInput,
                        onValueChange = { raw ->
                            geminiBackupKeyInput = SathiAiService.sanitizeApiKeyInput(raw)
                            geminiBackupPasteNotice = null
                        },
                        label = { Text(if (language == SathiLanguage.BN) "Google ব্যাকআপ চাবি #২ (AIza...)" else "Google Backup Key #2 (AIza...)") },
                        placeholder = { Text("AIza...") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Ascii,
                            autoCorrectEnabled = false
                        ),
                        visualTransformation = if (showGeminiBackupKey) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showGeminiBackupKey = !showGeminiBackupKey }) {
                                Icon(
                                    imageVector = if (showGeminiBackupKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showGeminiBackupKey) "Hide backup Google key" else "Show backup Google key"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("backup_gemini_key_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val cleaned = SathiAiService.sanitizeApiKeyInput(readClipboardText())
                                if (cleaned.isBlank()) {
                                    geminiBackupPasteNotice = if (language == SathiLanguage.BN) "ক্লিপবোর্ডে কোনো চাবি কপি করা নেই।" else "Clipboard is empty."
                                } else {
                                    geminiBackupKeyInput = cleaned
                                    geminiBackupPasteNotice = if (language == SathiLanguage.BN) "ব্যাকআপ চাবি পেস্ট হয়েছে! এখন সংরক্ষণ ও যাচাই চাপুন।" else "Backup key pasted! Tap Save & Verify."
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("paste_backup_gemini_key_button")
                        ) {
                            Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (language == SathiLanguage.BN) "পেস্ট" else "Paste", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = {
                                val cleaned = SathiAiService.sanitizeApiKeyInput(geminiBackupKeyInput)
                                geminiBackupKeyInput = cleaned
                                geminiBackupPasteNotice = null
                                viewModel.saveAndVerifyGoogleBackupApiKey(cleaned)
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1.45f)
                                .testTag("save_backup_gemini_key_button")
                        ) {
                            Text(if (language == SathiLanguage.BN) "ব্যাকআপ যাচাই" else "Save Backup", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                        if (localSettings.customGeminiApiKeyBackup.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    geminiBackupKeyInput = ""
                                    geminiBackupPasteNotice = null
                                    viewModel.saveAndVerifyGoogleBackupApiKey("")
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = Modifier.weight(0.72f)
                            ) {
                                Text(if (language == SathiLanguage.BN) "মুছুন" else "Clear", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    if (!geminiBackupPasteNotice.isNullOrBlank()) {
                        Text(geminiBackupPasteNotice.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    when (val gbs = googleBackupKeyCheckState) {
                        is GoogleKeyCheckState.Verifying -> Text(if (language == SathiLanguage.BN) "ব্যাকআপ চাবি #২ যাচাই হচ্ছে..." else "Verifying Backup Key #2...", style = MaterialTheme.typography.bodySmall)
                        is GoogleKeyCheckState.Connected -> Text("✓ ${gbs.message}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        is GoogleKeyCheckState.Failed -> Text(gbs.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        GoogleKeyCheckState.Idle -> if (localSettings.googleBackupKeyVerified && localSettings.customGeminiApiKeyBackup.isNotBlank()) {
                            Text(if (language == SathiLanguage.BN) "✓ Google ব্যাকআপ চাবি #২ সক্রিয়" else "✓ Google Backup Key #2 active", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // 2. OPENAI API KEY (ChatGPT / GPT-4o - Primary Key #1 + Backup Key #2)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (language == SathiLanguage.BN) "২. OpenAI API Key (ChatGPT)" else "2. OpenAI API Key (ChatGPT)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = { openProviderUrl("https://platform.openai.com/api-keys") },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("get_openai_api_key_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (language == SathiLanguage.BN) "API Key নিয়ে আসুন" else "Get API Key",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                    OutlinedTextField(
                        value = openAiKeyInput,
                        onValueChange = { raw ->
                            openAiKeyInput = SathiAiService.sanitizeOpenAiKeyInput(raw)
                            openAiPasteNotice = null
                        },
                        label = { Text(if (language == SathiLanguage.BN) "OpenAI চাবি #১ (sk-...)" else "OpenAI Key #1 (sk-...)") },
                        placeholder = { Text("sk-...") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Ascii,
                            autoCorrectEnabled = false
                        ),
                        visualTransformation = if (showOpenAiKey) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showOpenAiKey = !showOpenAiKey }) {
                                Icon(
                                    imageVector = if (showOpenAiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showOpenAiKey) "Hide OpenAI key" else "Show OpenAI key"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("openai_api_key_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val cleaned = SathiAiService.sanitizeOpenAiKeyInput(readClipboardText())
                                if (cleaned.isBlank()) {
                                    openAiPasteNotice = if (language == SathiLanguage.BN) "ক্লিপবোর্ডে কোনো OpenAI চাবি নেই।" else "Clipboard is empty."
                                } else {
                                    openAiKeyInput = cleaned
                                    openAiPasteNotice = if (language == SathiLanguage.BN) "চাবি পেস্ট হয়েছে! এখন সংরক্ষণ ও যাচাই চাপুন।" else "Key pasted! Tap Save & Verify."
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("paste_openai_key_button")
                        ) {
                            Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (language == SathiLanguage.BN) "পেস্ট" else "Paste", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = {
                                val cleaned = SathiAiService.sanitizeOpenAiKeyInput(openAiKeyInput)
                                openAiKeyInput = cleaned
                                openAiPasteNotice = null
                                viewModel.saveAndVerifyOpenAiApiKey(cleaned)
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1.45f)
                                .testTag("save_openai_key_button")
                        ) {
                            Text(if (language == SathiLanguage.BN) "সংরক্ষণ ও যাচাই" else "Save & Verify", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                        if (localSettings.openAiApiKey.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    openAiKeyInput = ""
                                    openAiPasteNotice = null
                                    viewModel.saveAndVerifyOpenAiApiKey("")
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = Modifier.weight(0.72f)
                            ) {
                                Text(if (language == SathiLanguage.BN) "মুছুন" else "Clear", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    if (!openAiPasteNotice.isNullOrBlank()) {
                        Text(openAiPasteNotice.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    when (val os = openAiKeyCheckState) {
                        is GoogleKeyCheckState.Verifying -> Text(if (language == SathiLanguage.BN) "OpenAI চাবি #১ যাচাই হচ্ছে..." else "Verifying OpenAI Key #1...", style = MaterialTheme.typography.bodySmall)
                        is GoogleKeyCheckState.Connected -> Text("✓ ${os.message}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        is GoogleKeyCheckState.Failed -> Text(os.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        GoogleKeyCheckState.Idle -> if (localSettings.openAiKeyVerified && localSettings.openAiApiKey.isNotBlank()) {
                            Text(if (language == SathiLanguage.BN) "✓ OpenAI চাবি #১ সংরক্ষিত ও সক্রিয়" else "✓ OpenAI Key #1 active", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))

                    Text(
                        text = if (language == SathiLanguage.BN) "ব্যাকআপ OpenAI চাবি #২ (লিমিট শেষ হলে অটো চালু)" else "Backup OpenAI Key #2 (Auto Failover)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = openAiBackupKeyInput,
                        onValueChange = { raw ->
                            openAiBackupKeyInput = SathiAiService.sanitizeOpenAiKeyInput(raw)
                            openAiBackupPasteNotice = null
                        },
                        label = { Text(if (language == SathiLanguage.BN) "OpenAI ব্যাকআপ চাবি #২ (sk-...)" else "OpenAI Backup Key #2 (sk-...)") },
                        placeholder = { Text("sk-...") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Ascii,
                            autoCorrectEnabled = false
                        ),
                        visualTransformation = if (showOpenAiBackupKey) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showOpenAiBackupKey = !showOpenAiBackupKey }) {
                                Icon(
                                    imageVector = if (showOpenAiBackupKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showOpenAiBackupKey) "Hide backup OpenAI key" else "Show backup OpenAI key"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("backup_openai_key_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val cleaned = SathiAiService.sanitizeOpenAiKeyInput(readClipboardText())
                                if (cleaned.isBlank()) {
                                    openAiBackupPasteNotice = if (language == SathiLanguage.BN) "ক্লিপবোর্ডে কোনো OpenAI চাবি নেই।" else "Clipboard is empty."
                                } else {
                                    openAiBackupKeyInput = cleaned
                                    openAiBackupPasteNotice = if (language == SathiLanguage.BN) "ব্যাকআপ চাবি পেস্ট হয়েছে! এখন সংরক্ষণ ও যাচাই চাপুন।" else "Backup key pasted! Tap Save Backup."
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("paste_backup_openai_key_button")
                        ) {
                            Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (language == SathiLanguage.BN) "পেস্ট" else "Paste", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = {
                                val cleaned = SathiAiService.sanitizeOpenAiKeyInput(openAiBackupKeyInput)
                                openAiBackupKeyInput = cleaned
                                openAiBackupPasteNotice = null
                                viewModel.saveAndVerifyOpenAiBackupApiKey(cleaned)
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1.45f)
                                .testTag("save_backup_openai_key_button")
                        ) {
                            Text(if (language == SathiLanguage.BN) "ব্যাকআপ যাচাই" else "Save Backup", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                        if (localSettings.openAiApiKeyBackup.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    openAiBackupKeyInput = ""
                                    openAiBackupPasteNotice = null
                                    viewModel.saveAndVerifyOpenAiBackupApiKey("")
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = Modifier.weight(0.72f)
                            ) {
                                Text(if (language == SathiLanguage.BN) "মুছুন" else "Clear", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    if (!openAiBackupPasteNotice.isNullOrBlank()) {
                        Text(openAiBackupPasteNotice.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    when (val obs = openAiBackupKeyCheckState) {
                        is GoogleKeyCheckState.Verifying -> Text(if (language == SathiLanguage.BN) "OpenAI ব্যাকআপ চাবি #২ যাচাই হচ্ছে..." else "Verifying OpenAI Backup #2...", style = MaterialTheme.typography.bodySmall)
                        is GoogleKeyCheckState.Connected -> Text("✓ ${obs.message}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        is GoogleKeyCheckState.Failed -> Text(obs.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        GoogleKeyCheckState.Idle -> if (localSettings.openAiBackupKeyVerified && localSettings.openAiApiKeyBackup.isNotBlank()) {
                            Text(if (language == SathiLanguage.BN) "✓ OpenAI ব্যাকআপ চাবি #২ সক্রিয়" else "✓ OpenAI Backup Key #2 active", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // 3. MIDDLE SECTION: SEARCH API KEY (Live Google/Web Search + Direct Portals Launcher)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.45f)),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (language == SathiLanguage.BN) "৩. সার্চ API Key (লাইভ গুগল সার্চ)" else "3. Search API Key (Live Web Search)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = { openProviderUrl("https://serper.dev/api-key") },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("get_search_api_key_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (language == SathiLanguage.BN) "API Key নিয়ে আসুন" else "Get API Key",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    Text(
                        text = if (language == SathiLanguage.BN) {
                            "সব পোর্টালে এক ক্লিকে ঢুকুন (অ্যাকাউন্ট ও চাবি নিতে):"
                        } else {
                            "Quick launch all API portals in 1 tap:"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("all_api_portals_row"),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val portals = listOf(
                            Triple("Google", "https://aistudio.google.com/app/apikey", Color(0xFF38BDF8)),
                            Triple("OpenAI", "https://platform.openai.com/api-keys", Color(0xFF10B981)),
                            Triple(if (language == SathiLanguage.BN) "সার্চ" else "Search", "https://serper.dev/api-key", Color(0xFFF59E0B)),
                            Triple("Voice", "https://elevenlabs.io/app/settings/api-keys", Color(0xFFA855F7))
                        )
                        portals.forEach { (label, url, accentColor) ->
                            Surface(
                                onClick = { openProviderUrl(url) },
                                shape = RoundedCornerShape(10.dp),
                                color = accentColor.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = searchKeyInput,
                        onValueChange = { raw ->
                            searchKeyInput = WebSearchService.sanitizeSearchApiKeyInput(raw)
                            searchPasteNotice = null
                        },
                        label = { Text(if (language == SathiLanguage.BN) "সার্চ API Key (Serper / tvly- / BSA)" else "Search API Key (Serper / tvly- / BSA)") },
                        placeholder = { Text("Serper / tvly-... / BSA...") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Ascii,
                            autoCorrectEnabled = false
                        ),
                        visualTransformation = if (showSearchKey) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showSearchKey = !showSearchKey }) {
                                Icon(
                                    imageVector = if (showSearchKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showSearchKey) "Hide Search API key" else "Show Search API key"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_api_key_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val cleaned = WebSearchService.sanitizeSearchApiKeyInput(readClipboardText())
                                if (cleaned.isBlank()) {
                                    searchPasteNotice = if (language == SathiLanguage.BN) "ক্লিপবোর্ডে কোনো সার্চ চাবি নেই।" else "Clipboard is empty."
                                } else {
                                    searchKeyInput = cleaned
                                    searchPasteNotice = if (language == SathiLanguage.BN) "সার্চ চাবি পেস্ট হয়েছে! এখন সংরক্ষণ ও যাচাই চাপুন।" else "Key pasted! Tap Save & Verify."
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("paste_search_key_button")
                        ) {
                            Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (language == SathiLanguage.BN) "পেস্ট" else "Paste", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = {
                                val cleaned = WebSearchService.sanitizeSearchApiKeyInput(searchKeyInput)
                                searchKeyInput = cleaned
                                searchPasteNotice = null
                                viewModel.saveAndVerifySearchApiKey(cleaned)
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1.45f)
                                .testTag("save_search_key_button")
                        ) {
                            Text(if (language == SathiLanguage.BN) "সংরক্ষণ ও যাচাই" else "Save & Verify", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                        if (localSettings.searchApiKey.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    searchKeyInput = ""
                                    searchPasteNotice = null
                                    viewModel.saveAndVerifySearchApiKey("")
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = Modifier.weight(0.72f)
                            ) {
                                Text(if (language == SathiLanguage.BN) "মুছুন" else "Clear", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    if (!searchPasteNotice.isNullOrBlank()) {
                        Text(searchPasteNotice.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    when (val ss = searchKeyCheckState) {
                        is GoogleKeyCheckState.Verifying -> Text(if (language == SathiLanguage.BN) "সার্চ চাবি যাচাই হচ্ছে..." else "Verifying Search key...", style = MaterialTheme.typography.bodySmall)
                        is GoogleKeyCheckState.Connected -> Text("✓ ${ss.message}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        is GoogleKeyCheckState.Failed -> Text(ss.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        GoogleKeyCheckState.Idle -> if (localSettings.searchKeyVerified && localSettings.searchApiKey.isNotBlank()) {
                            Text(if (language == SathiLanguage.BN) "✓ সার্চ API Key সংরক্ষিত ও সক্রিয়" else "✓ Search API Key active", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // 4. ELEVENLABS API KEY (Natural Voiceover TTS & Voice ID - Primary #1 + Backup #2)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (language == SathiLanguage.BN) "৪. ElevenLabs API Key (ভয়েসওভার)" else "4. ElevenLabs API Key (Voiceover)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = { openProviderUrl("https://elevenlabs.io/app/settings/api-keys") },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("get_elevenlabs_api_key_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (language == SathiLanguage.BN) "API Key নিয়ে আসুন" else "Get API Key",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                    OutlinedTextField(
                        value = elevenLabsKeyInput,
                        onValueChange = { raw ->
                            elevenLabsKeyInput = SathiAiService.sanitizeElevenLabsKeyInput(raw)
                            elevenLabsPasteNotice = null
                        },
                        label = { Text(if (language == SathiLanguage.BN) "ElevenLabs চাবি #১ (sk_...)" else "ElevenLabs Key #1 (sk_...)") },
                        placeholder = { Text("sk_...") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Ascii,
                            autoCorrectEnabled = false
                        ),
                        visualTransformation = if (showElevenLabsKey) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showElevenLabsKey = !showElevenLabsKey }) {
                                Icon(
                                    imageVector = if (showElevenLabsKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showElevenLabsKey) "Hide ElevenLabs key" else "Show ElevenLabs key"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("elevenlabs_api_key_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val cleaned = SathiAiService.sanitizeElevenLabsKeyInput(readClipboardText())
                                if (cleaned.isBlank()) {
                                    elevenLabsPasteNotice = if (language == SathiLanguage.BN) "ক্লিপবোর্ডে কোনো ElevenLabs চাবি নেই।" else "Clipboard is empty."
                                } else {
                                    elevenLabsKeyInput = cleaned
                                    elevenLabsPasteNotice = if (language == SathiLanguage.BN) "চাবি পেস্ট হয়েছে! এখন সংরক্ষণ ও যাচাই চাপুন।" else "Key pasted! Tap Save & Verify."
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("paste_elevenlabs_key_button")
                        ) {
                            Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (language == SathiLanguage.BN) "পেস্ট" else "Paste", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = {
                                val cleaned = SathiAiService.sanitizeElevenLabsKeyInput(elevenLabsKeyInput)
                                elevenLabsKeyInput = cleaned
                                elevenLabsPasteNotice = null
                                viewModel.saveAndVerifyElevenLabsApiKey(cleaned)
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1.45f)
                                .testTag("save_elevenlabs_key_button")
                        ) {
                            Text(if (language == SathiLanguage.BN) "সংরক্ষণ ও যাচাই" else "Save & Verify", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                        if (localSettings.elevenLabsApiKey.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    elevenLabsKeyInput = ""
                                    elevenLabsPasteNotice = null
                                    viewModel.saveAndVerifyElevenLabsApiKey("")
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = Modifier.weight(0.72f)
                            ) {
                                Text(if (language == SathiLanguage.BN) "মুছুন" else "Clear", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    if (!elevenLabsPasteNotice.isNullOrBlank()) {
                        Text(elevenLabsPasteNotice.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    when (val es = elevenLabsKeyCheckState) {
                        is GoogleKeyCheckState.Verifying -> Text(if (language == SathiLanguage.BN) "ElevenLabs চাবি #১ যাচাই হচ্ছে..." else "Verifying ElevenLabs Key #1...", style = MaterialTheme.typography.bodySmall)
                        is GoogleKeyCheckState.Connected -> Text("✓ ${es.message}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        is GoogleKeyCheckState.Failed -> Text(es.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        GoogleKeyCheckState.Idle -> if (localSettings.elevenLabsKeyVerified && localSettings.elevenLabsApiKey.isNotBlank()) {
                            Text(if (language == SathiLanguage.BN) "✓ ElevenLabs ভয়েস চাবি #১ সংরক্ষিত ও সক্রিয়" else "✓ ElevenLabs Key #1 active", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))

                    Text(
                        text = if (language == SathiLanguage.BN) "ব্যাকআপ ElevenLabs চাবি #২ (ক্রেডিট শেষ হলে অটো চালু)" else "Backup ElevenLabs Key #2 (Auto Failover)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = elevenLabsBackupKeyInput,
                        onValueChange = { raw ->
                            elevenLabsBackupKeyInput = SathiAiService.sanitizeElevenLabsKeyInput(raw)
                            elevenLabsBackupPasteNotice = null
                        },
                        label = { Text(if (language == SathiLanguage.BN) "ElevenLabs ব্যাকআপ চাবি #২ (sk_...)" else "ElevenLabs Backup Key #2 (sk_...)") },
                        placeholder = { Text("sk_...") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Ascii,
                            autoCorrectEnabled = false
                        ),
                        visualTransformation = if (showElevenLabsBackupKey) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showElevenLabsBackupKey = !showElevenLabsBackupKey }) {
                                Icon(
                                    imageVector = if (showElevenLabsBackupKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showElevenLabsBackupKey) "Hide backup ElevenLabs key" else "Show backup ElevenLabs key"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("backup_elevenlabs_key_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val cleaned = SathiAiService.sanitizeElevenLabsKeyInput(readClipboardText())
                                if (cleaned.isBlank()) {
                                    elevenLabsBackupPasteNotice = if (language == SathiLanguage.BN) "ক্লিপবোর্ডে কোনো ElevenLabs চাবি নেই।" else "Clipboard is empty."
                                } else {
                                    elevenLabsBackupKeyInput = cleaned
                                    elevenLabsBackupPasteNotice = if (language == SathiLanguage.BN) "ব্যাকআপ চাবি পেস্ট হয়েছে! এখন সংরক্ষণ ও যাচাই চাপুন।" else "Backup key pasted! Tap Save Backup."
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("paste_backup_elevenlabs_key_button")
                        ) {
                            Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (language == SathiLanguage.BN) "পেস্ট" else "Paste", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = {
                                val cleaned = SathiAiService.sanitizeElevenLabsKeyInput(elevenLabsBackupKeyInput)
                                elevenLabsBackupKeyInput = cleaned
                                elevenLabsBackupPasteNotice = null
                                viewModel.saveAndVerifyElevenLabsBackupApiKey(cleaned)
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1.45f)
                                .testTag("save_backup_elevenlabs_key_button")
                        ) {
                            Text(if (language == SathiLanguage.BN) "ব্যাকআপ যাচাই" else "Save Backup", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                        if (localSettings.elevenLabsApiKeyBackup.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    elevenLabsBackupKeyInput = ""
                                    elevenLabsBackupPasteNotice = null
                                    viewModel.saveAndVerifyElevenLabsBackupApiKey("")
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = Modifier.weight(0.72f)
                            ) {
                                Text(if (language == SathiLanguage.BN) "মুছুন" else "Clear", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    if (!elevenLabsBackupPasteNotice.isNullOrBlank()) {
                        Text(elevenLabsBackupPasteNotice.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    when (val ebs = elevenLabsBackupKeyCheckState) {
                        is GoogleKeyCheckState.Verifying -> Text(if (language == SathiLanguage.BN) "ElevenLabs ব্যাকআপ চাবি #২ যাচাই হচ্ছে..." else "Verifying ElevenLabs Backup #2...", style = MaterialTheme.typography.bodySmall)
                        is GoogleKeyCheckState.Connected -> Text("✓ ${ebs.message}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        is GoogleKeyCheckState.Failed -> Text(ebs.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        GoogleKeyCheckState.Idle -> if (localSettings.elevenLabsBackupKeyVerified && localSettings.elevenLabsApiKeyBackup.isNotBlank()) {
                            Text(if (language == SathiLanguage.BN) "✓ ElevenLabs ব্যাকআপ চাবি #২ সক্রিয়" else "✓ ElevenLabs Backup Key #2 active", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    // Optional ElevenLabs Voice ID / Voiceover preset
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = elevenLabsVoiceIdInput.isBlank(),
                            onClick = {
                                elevenLabsVoiceIdInput = ""
                                viewModel.saveElevenLabsVoiceId("")
                            },
                            label = { Text(if (language == SathiLanguage.BN) "অটো ভয়েস" else "Auto", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = elevenLabsVoiceIdInput == "EXAVITQu4vr4xnSDxMaL",
                            onClick = {
                                elevenLabsVoiceIdInput = "EXAVITQu4vr4xnSDxMaL"
                                viewModel.saveElevenLabsVoiceId("EXAVITQu4vr4xnSDxMaL")
                            },
                            label = { Text("Sarah (F)", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = elevenLabsVoiceIdInput == "pNInz6obpgDQGcFmaJgB",
                            onClick = {
                                elevenLabsVoiceIdInput = "pNInz6obpgDQGcFmaJgB"
                                viewModel.saveElevenLabsVoiceId("pNInz6obpgDQGcFmaJgB")
                            },
                            label = { Text("Adam (M)", fontSize = 11.sp) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = elevenLabsVoiceIdInput,
                            onValueChange = { elevenLabsVoiceIdInput = it.trim() },
                            label = {
                                Text(if (language == SathiLanguage.BN) "Voice ID (ঐচ্ছিক - খালি রাখলে অটো)" else "Custom Voice ID (Optional)")
                            },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("elevenlabs_voice_id_input")
                        )
                        OutlinedButton(
                            onClick = { viewModel.saveElevenLabsVoiceId(elevenLabsVoiceIdInput) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Text(if (language == SathiLanguage.BN) "সেভ" else "Save")
                        }
                    }
                }
            }
        }
        }

        // 3. Plan & Signed Code Verification
        if (matches("plan", "code", "premium", "owner", "প্ল্যান", "কোড")) {
        item {
            val plan = profile?.effectivePlan() ?: PlanTier.FREE
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (language == SathiLanguage.BN) {
                                "বর্তমান প্ল্যান: ${plan.labelBn}"
                            } else {
                                "Current Plan: ${plan.labelEn}"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = if (language == SathiLanguage.BN) {
                            "ফ্রি: আনলিমিটেড ভয়েস চ্যাট, ওয়েব সার্চ, ইউটিউব, ফোন অ্যাকশন ও অফলাইন প্যাক।\nপ্রিমিয়াম / অনার: ক্যামেরা ও ভিডিও বিশ্লেষণ, দীর্ঘমেয়াদি মেমোরি, দিনের পরিকল্পনা, সারসংক্ষেপ, অনুবাদ ও সকালের শুভেচ্ছা।"
                        } else {
                            "Free: Unlimited voice chat, web search, YouTube, phone actions & Offline Pack.\nPremium / Owner: Camera & video understanding, long-term memory, day planning, summaries, translation & morning greeting."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = codeInput,
                        onValueChange = { codeInput = it },
                        leadingIcon = { Icon(Icons.Default.VpnKey, contentDescription = null) },
                        label = {
                            Text(if (language == SathiLanguage.BN) "অ্যাডমিন থেকে প্রাপ্ত কোড লিখুন" else "Enter Activation or Owner Code")
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("redeem_code_input")
                    )

                    Button(
                        onClick = {
                            viewModel.redeemCode(codeInput)
                            codeInput = ""
                        },
                        enabled = codeInput.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("redeem_code_button")
                    ) {
                        Text(if (language == SathiLanguage.BN) "কোড যাচাই ও চালু করুন" else "Verify & Redeem Code")
                    }
                }
            }
        }
        }

        // 4. Real Offline Pack Manager + Android Offline Voice Setup
        if (matches("offline", "pack", "tts", "speech", "অফলাইন", "প্যাক")) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CloudDownload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (language == SathiLanguage.BN) "স্মার্ট জ্ঞান ভান্ডার ও অফলাইন প্যাক (সর্বোচ্চ ২ জিবি)" else "Smart Knowledge Brain (Up to 2 GB)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = if (language == SathiLanguage.BN) {
                            "Google চাবি সেট করলেই সাথী প্রয়োজনমতো Google ও এনসাইক্লোপিডিয়া থেকে তথ্য নিয়ে সর্বোচ্চ ২ জিবি পর্যন্ত নিজের মেধা সংরক্ষণ করে যাতে নেট ছাড়াও কথা ও উত্তর দিতে পারে।"
                        } else {
                            "Automatically collects and stores structured encyclopedic & Gemini-distilled knowledge on-device up to a strict 2 GB budget for rich offline voice answers."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = viewModel.getOfflineBrainBudgetSummary(language),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OfflinePackTier.entries.forEach { tier ->
                            FilterChip(
                                selected = localSettings.offlinePackTier == tier,
                                onClick = { viewModel.selectOfflinePackTier(tier) },
                                enabled = localSettings.offlinePackState == OfflinePackState.NOT_INSTALLED,
                                label = {
                                    Text(if (language == SathiLanguage.BN) tier.sizeLabelBn else tier.sizeLabelEn)
                                }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (language == SathiLanguage.BN) "শুধু ওয়াই-ফাই দিয়ে ডাউনলোড" else "Download on Wi-Fi Only",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Switch(
                            checked = localSettings.wifiOnlyDownload,
                            onCheckedChange = { viewModel.setWifiOnlyDownload(it) }
                        )
                    }

                    if (localSettings.offlinePackState == OfflinePackState.DOWNLOADING ||
                        localSettings.offlinePackState == OfflinePackState.PAUSED
                    ) {
                        val pct = (localSettings.offlineDownloadProgress * 100).toInt()
                        LinearProgressIndicator(
                            progress = { localSettings.offlineDownloadProgress },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = if (downloadStatus.isNotBlank()) "$downloadStatus ($pct%)"
                            else if (language == SathiLanguage.BN) "অগ্রগতি: $pct%" else "Progress: $pct%",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when (localSettings.offlinePackState) {
                            OfflinePackState.NOT_INSTALLED -> {
                                Button(
                                    onClick = { viewModel.startOrResumeOfflineDownload() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("download_offline_pack_button")
                                ) {
                                    Text(
                                        if (language == SathiLanguage.BN) {
                                            "অফলাইন প্যাক ডাউনলোড করুন"
                                        } else {
                                            "Download Offline Pack"
                                        }
                                    )
                                }
                            }
                            OfflinePackState.DOWNLOADING -> {
                                OutlinedButton(
                                    onClick = { viewModel.pauseOfflineDownload() },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Pause, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (language == SathiLanguage.BN) "বিরতি" else "Pause")
                                }
                                IconButton(onClick = { viewModel.deleteOfflinePack() }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete pack", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            OfflinePackState.PAUSED -> {
                                Button(
                                    onClick = { viewModel.startOrResumeOfflineDownload() },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (language == SathiLanguage.BN) "পুনরায় শুরু" else "Resume")
                                }
                                IconButton(onClick = { viewModel.deleteOfflinePack() }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete pack", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            OfflinePackState.INSTALLED -> {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (language == SathiLanguage.BN) "অফলাইন মোড চালু রাখুন" else "Use Offline Mode",
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = viewModel.getOfflinePackStorageSummary(),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Switch(
                                                checked = localSettings.offlineModeEnabled,
                                                onCheckedChange = { viewModel.setOfflineModeEnabled(it) }
                                            )
                                            IconButton(onClick = { viewModel.deleteOfflinePack() }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete offline pack", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = { viewModel.updateOfflinePack() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("update_offline_pack_button")
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            if (language == SathiLanguage.BN) "আপডেট ও নতুন তথ্য নিন (Update Pack)"
                                            else "Update & Expand Offline Pack"
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = customTopicInput,
                                            onValueChange = { customTopicInput = it },
                                            label = {
                                                Text(
                                                    if (language == SathiLanguage.BN) "নতুন বিষয় অফলাইনে যোগ করুন"
                                                    else "Add custom offline topic"
                                                )
                                            },
                                            placeholder = {
                                                Text(if (language == SathiLanguage.BN) "যেমন: জাপান, কম্পিউটার..." else "e.g., Japan, Physics")
                                            },
                                            singleLine = true,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("custom_offline_topic_input")
                                        )
                                        Button(
                                            onClick = {
                                                val topic = customTopicInput.trim()
                                                if (topic.isNotEmpty()) {
                                                    customTopicInput = ""
                                                    viewModel.downloadCustomOfflineTopic(topic)
                                                }
                                            },
                                            enabled = customTopicInput.isNotBlank(),
                                            modifier = Modifier.testTag("custom_offline_topic_button")
                                        ) {
                                            Text(if (language == SathiLanguage.BN) "যোগ" else "Add")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { viewModel.installOfflineBengaliTts() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (language == SathiLanguage.BN) "অফলাইন বাংলা কণ্ঠ (TTS Voice Data) ইনস্টল করুন"
                            else "Install Offline Bengali TTS Voice"
                        )
                    }

                    OutlinedButton(
                        onClick = { viewModel.openOfflineSpeechRecognitionSettings() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("offline_speech_settings_button")
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (language == SathiLanguage.BN) "অফলাইন ভয়েস রেকগনিশন (Speech Pack) ডাউনলোড করুন"
                            else "Download Offline Voice Recognition Pack"
                        )
                    }
                }
            }
        }
        }

        // 5. Owner-Only Admin Panel Entry
        if (isOwnerAdmin && matches("admin", "অ্যাডমিন")) {
            item {
                Button(
                    onClick = onOpenAdminPanel,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("open_admin_panel_button")
                ) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (language == SathiLanguage.BN) "অ্যাডমিন ড্যাশবোর্ড (শুধুমাত্র মালিক)"
                        else "Owner Admin Dashboard"
                    )
                }
            }
        }

        // 6. Privacy Policy
        if (matches("privacy", "policy", "গোপনীয়তা")) {
        item {
            OutlinedButton(
                onClick = { showPrivacyDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("privacy_policy_button")
            ) {
                Icon(Icons.Default.Policy, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (language == SathiLanguage.BN) "গোপনীয়তা নীতি" else "Privacy Policy")
            }
        }
        }
    }
}
