package com.example.ui

import android.Manifest
import android.app.Activity
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.ScreenShare
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.StopScreenShare
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbDownOffAlt
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.ThumbUpOffAlt
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.MainActivity
import com.example.R
import com.example.core.BitmapUtils
import com.example.core.LocalSettingsState
import com.example.core.SathiAiProviderMode
import com.example.core.SathiAnimationStyle
import com.example.core.SathiOrbStyle
import com.example.core.SathiPreferences
import com.example.core.SathiThemeMode
import com.example.data.SathiAiService
import com.example.data.WebSearchService
import com.example.model.ChatMessage
import com.example.model.ChatSession
import com.example.model.LiveWeatherInfo
import com.example.model.PhoneActionType
import com.example.model.PlanTier
import com.example.model.SathiErrorEntry
import com.example.model.SathiLanguage
import com.example.model.SathiMood
import com.example.model.SathiTaskItem
import com.example.model.UserEmotion
import com.example.model.UserProfile
import com.example.model.WebSource
import com.example.overlay.SathiFloatingService
import com.example.overlay.SathiScreenReaderService
import com.example.overlay.SathiScreenShareService
import com.example.overlay.SathiWakeWordService
import com.example.ui.theme.MoodComfortGlow
import com.example.ui.theme.MoodHappyGlow
import com.example.ui.theme.MoodSeriousGlow
import com.example.ui.theme.MoodWarmGlow
import com.example.ui.theme.SathiIdleOrbRose
import com.example.ui.theme.SathiListeningOrbPink
import com.example.ui.theme.SathiSpeakingOrbTeal
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeVoiceScreen(
    viewModel: SathiViewModel,
    screenShareTriggerTick: Int = 0,
    onOpenAdminPanel: () -> Unit = {},
    onOpenThemes: () -> Unit = {},
    onOpenLive: () -> Unit = {},
    onOpenMemory: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val globalConfig by viewModel.globalConfig.collectAsStateWithLifecycle()
    val localSettings by viewModel.localSettings.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val chatSessions by viewModel.chatSessions.collectAsStateWithLifecycle()
    val activeSessionId by viewModel.activeSessionId.collectAsStateWithLifecycle()
    val streamingMessageId by viewModel.streamingMessageId.collectAsStateWithLifecycle()
    val streamingCharLimit by viewModel.streamingCharLimit.collectAsStateWithLifecycle()
    val isThinking by viewModel.isThinking.collectAsStateWithLifecycle()
    val activeMood by viewModel.activeMood.collectAsStateWithLifecycle()
    val selectedEmotion by viewModel.selectedUserEmotion.collectAsStateWithLifecycle()
    val pendingConfirmation by viewModel.pendingConfirmation.collectAsStateWithLifecycle()
    val banner by viewModel.bannerState.collectAsStateWithLifecycle()
    val morningGreeting by viewModel.morningGreeting.collectAsStateWithLifecycle()
    val googleKeyCheckState by viewModel.googleKeyCheckState.collectAsStateWithLifecycle()
    val googleBackupKeyCheckState by viewModel.googleBackupKeyCheckState.collectAsStateWithLifecycle()
    val openAiKeyCheckState by viewModel.openAiKeyCheckState.collectAsStateWithLifecycle()
    val openAiBackupKeyCheckState by viewModel.openAiBackupKeyCheckState.collectAsStateWithLifecycle()
    val searchKeyCheckState by viewModel.searchKeyCheckState.collectAsStateWithLifecycle()
    val elevenLabsKeyCheckState by viewModel.elevenLabsKeyCheckState.collectAsStateWithLifecycle()
    val elevenLabsBackupKeyCheckState by viewModel.elevenLabsBackupKeyCheckState.collectAsStateWithLifecycle()
    val isOwnerAdmin by viewModel.isOwnerAdmin.collectAsStateWithLifecycle()
    val floatingRunning by SathiFloatingService.isRunning.collectAsStateWithLifecycle()
    val screenSharing by SathiScreenShareService.isSharing.collectAsStateWithLifecycle()
    val wakeRunning by SathiWakeWordService.isRunning.collectAsStateWithLifecycle()
    val screenReaderActive by SathiScreenReaderService.isConnected.collectAsStateWithLifecycle()
    val gameModePaused by SathiScreenReaderService.isGameModePaused.collectAsStateWithLifecycle()
    val multimediaState by viewModel.multimediaMonitorState.collectAsStateWithLifecycle()
    val latestIncomingBriefing by viewModel.latestIncomingBriefing.collectAsStateWithLifecycle()
    val todayHeadlines by viewModel.todayHeadlines.collectAsStateWithLifecycle()
    val deepResearchSheetSources by viewModel.deepResearchSheetSources.collectAsStateWithLifecycle()
    val batteryPercent by viewModel.batteryPercent.collectAsStateWithLifecycle()
    val errorBoxEntries by viewModel.errorBoxEntries.collectAsStateWithLifecycle()
    val backgroundSyncBusy by viewModel.backgroundSyncBusy.collectAsStateWithLifecycle()
    val liveWeather by viewModel.liveWeather.collectAsStateWithLifecycle()
    val weatherLoading by viewModel.weatherLoading.collectAsStateWithLifecycle()

    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(30_000L)
        }
    }

    val language = SathiLanguage.fromCode(profile?.preferredLanguage)
    val isOffline = viewModel.isUsingOfflineMode()
    var typedInput by remember { mutableStateOf("") }
    var showMicRationale by remember { mutableStateOf(false) }
    var showMediaSheet by remember { mutableStateOf(false) }
    var showUserProfileSheet by remember { mutableStateOf(false) }
    var showImageCreateDialog by remember { mutableStateOf(false) }
    var imageCreatePrompt by remember { mutableStateOf("") }
    var homeReferenceBitmapForGen by remember { mutableStateOf<Bitmap?>(null) }
    var contactsPermGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var showOverlayDialog by remember { mutableStateOf(false) }
    var canDrawOverlays by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                canDrawOverlays = Settings.canDrawOverlays(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    var showAccessibilityDisclosure by remember { mutableStateOf(false) }
    var showQuickKeyAdminDialog by remember { mutableStateOf(false) }
    var quickKeyProvider by remember { mutableStateOf(VideoProviderChapter.GOOGLE) }
    var quickKeySlot by remember { mutableStateOf(1) }
    var quickKeyInput by remember { mutableStateOf(localSettings.customGeminiApiKey) }
    var quickGeminiBackupInput by remember { mutableStateOf(localSettings.customGeminiApiKeyBackup) }
    var quickOpenAiInput by remember { mutableStateOf(localSettings.openAiApiKey) }
    var quickOpenAiBackupInput by remember { mutableStateOf(localSettings.openAiApiKeyBackup) }
    var quickSearchInput by remember { mutableStateOf(localSettings.searchApiKey) }
    var quickElevenLabsInput by remember { mutableStateOf(localSettings.elevenLabsApiKey) }
    var quickElevenLabsBackupInput by remember { mutableStateOf(localSettings.elevenLabsApiKeyBackup) }
    var showQuickKeyText by remember { mutableStateOf(false) }
    var quickKeyPasteNotice by remember { mutableStateOf<String?>(null) }
    var showPromptDialog by remember { mutableStateOf(false) }
    var quickPromptInput by remember(localSettings.customSystemPrompt) {
        mutableStateOf(localSettings.customSystemPrompt)
    }
    var showFullHomeTranscript by remember(activeSessionId) { mutableStateOf(false) }

    LaunchedEffect(localSettings.customGeminiApiKey) {
        if (localSettings.customGeminiApiKey.isNotBlank() && quickKeyInput.isBlank()) {
            quickKeyInput = localSettings.customGeminiApiKey
        }
    }
    LaunchedEffect(localSettings.customGeminiApiKeyBackup) {
        if (localSettings.customGeminiApiKeyBackup.isNotBlank() && quickGeminiBackupInput.isBlank()) {
            quickGeminiBackupInput = localSettings.customGeminiApiKeyBackup
        }
    }
    LaunchedEffect(localSettings.openAiApiKey) {
        if (localSettings.openAiApiKey.isNotBlank() && quickOpenAiInput.isBlank()) {
            quickOpenAiInput = localSettings.openAiApiKey
        }
    }
    LaunchedEffect(localSettings.openAiApiKeyBackup) {
        if (localSettings.openAiApiKeyBackup.isNotBlank() && quickOpenAiBackupInput.isBlank()) {
            quickOpenAiBackupInput = localSettings.openAiApiKeyBackup
        }
    }
    LaunchedEffect(localSettings.searchApiKey) {
        if (localSettings.searchApiKey.isNotBlank() && quickSearchInput.isBlank()) {
            quickSearchInput = localSettings.searchApiKey
        }
    }
    LaunchedEffect(localSettings.elevenLabsApiKey) {
        if (localSettings.elevenLabsApiKey.isNotBlank() && quickElevenLabsInput.isBlank()) {
            quickElevenLabsInput = localSettings.elevenLabsApiKey
        }
    }
    LaunchedEffect(localSettings.elevenLabsApiKeyBackup) {
        if (localSettings.elevenLabsApiKeyBackup.isNotBlank() && quickElevenLabsBackupInput.isBlank()) {
            quickElevenLabsBackupInput = localSettings.elevenLabsApiKeyBackup
        }
    }

    val homeRefImagePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            homeReferenceBitmapForGen = BitmapUtils.decodeUriToSoftwareBitmap(context, uri)
        }
    }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        contactsPermGranted = granted
    }

    val screenShareLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == Activity.RESULT_OK && data != null) {
            SathiScreenShareService.startService(context, result.resultCode, data)
            if (localSettings.autoVirtualWindowEnabled && Settings.canDrawOverlays(context) && !floatingRunning) {
                toggleFloatingOverlay(context, currentlyRunning = false) {}
            }
            val msg = if (language == SathiLanguage.BN) {
                "স্ক্রিন শেয়ার চালু হয়েছে! এখন অন্য অ্যাপে গিয়ে বাবলের 'স্ক্রিন দেখো' চাপুন অথবা এখানে 'স্ক্রিন দেখো' চাপুন।"
            } else {
                "Screen Share is now active! Switch to any app and tap 'Look at Screen' in the floating bubble or right here."
            }
            viewModel.speakMessage(msg, SathiMood.HAPPY)
        }
    }

    LaunchedEffect(screenShareTriggerTick) {
        if (screenShareTriggerTick > 0) {
            val mgr = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager
            if (mgr != null) {
                MainActivity.suppressNextAutoVirtualWindow()
                screenShareLauncher.launch(mgr.createScreenCaptureIntent())
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.onMicButtonTapped()
        } else {
            val msg = if (language == SathiLanguage.BN) {
                "মাইক্রোফোন অনুমতি না দিলে কথা শোনা যাবে না। আপনি চাইলে নিচে লিখেও কথা বলতে পারেন।"
            } else {
                "Microphone permission was denied. You can still chat by typing below."
            }
            viewModel.speakMessage(msg, SathiMood.WARM)
        }
    }

    val wakeMicPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setWakeWordEnabled(true)
            SathiWakeWordService.startService(context)
        }
    }

    val homeCameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        if (bmp != null) {
            val q = typedInput.trim()
            typedInput = ""
            viewModel.analyzeHomePhoto(BitmapUtils.ensureSoftwareBitmap(bmp), q)
        }
    }

    val homeCameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            homeCameraLauncher.launch(null)
        }
    }

    val homePhotoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bmp = BitmapUtils.decodeUriToSoftwareBitmap(context, uri)
            if (bmp != null) {
                val q = typedInput.trim()
                typedInput = ""
                viewModel.analyzeHomePhoto(bmp, q)
            } else {
                val errMsg = if (language == SathiLanguage.BN) {
                    "দুঃখিত, এই ছবিটি ফোনের গ্যালারি থেকে পড়া যায়নি।"
                } else {
                    "Sorry, could not decode that photo from gallery."
                }
                viewModel.speakMessage(errMsg, SathiMood.WARM)
            }
        }
    }

    val homeVideoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val q = typedInput.trim()
            typedInput = ""
            viewModel.analyzeHomeVideo(context, uri, q)
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size, showFullHomeTranscript) {
        if (showFullHomeTranscript && messages.size > 1) {
            listState.animateScrollToItem(1)
        }
    }

    val handleMicTap = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            viewModel.onMicButtonTapped()
        } else {
            showMicRationale = true
        }
    }

    if (showMediaSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMediaSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (language == SathiLanguage.BN) "ছবি বা ভিডিও বিশ্লেষণ করুন" else "Analyze Photo or Video",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
                ListItem(
                    headlineContent = {
                        Text(if (language == SathiLanguage.BN) "ছবি তুলুন (ক্যামেরা)" else "Take Photo (Camera)")
                    },
                    supportingContent = {
                        Text(if (language == SathiLanguage.BN) "লাইভ ছবি তুলে সাথীকে দেখান" else "Capture a photo for Sathi to inspect")
                    },
                    leadingContent = {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            showMediaSheet = false
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            MainActivity.suppressNextAutoVirtualWindow()
                            if (granted) homeCameraLauncher.launch(null)
                            else homeCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                )
                ListItem(
                    headlineContent = {
                        Text(if (language == SathiLanguage.BN) "ছবি আপলোড করুন (গ্যালারি)" else "Upload Photo (Gallery)")
                    },
                    supportingContent = {
                        Text(if (language == SathiLanguage.BN) "ফোনের যেকোনো ছবি বিশ্লেষণ করুন" else "Pick an image from your gallery")
                    },
                    leadingContent = {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            showMediaSheet = false
                            MainActivity.suppressNextAutoVirtualWindow()
                            homePhotoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                )
                ListItem(
                    headlineContent = {
                        Text(if (language == SathiLanguage.BN) "ছবি তৈরি করুন (Sathi AI)" else "Create Image (Sathi AI)")
                    },
                    supportingContent = {
                        Text(
                            if (language == SathiLanguage.BN) "বর্ণনা লিখে ডাউনলোডযোগ্য এআই ছবি বা নমুনা প্রিভিউ তৈরি করুন"
                            else "Generate a downloadable AI image or sample preview card"
                        )
                    },
                    leadingContent = {
                        Icon(Icons.Default.Image, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .testTag("create_image_option")
                        .clickable {
                            showMediaSheet = false
                            imageCreatePrompt = typedInput.trim()
                            showImageCreateDialog = true
                        }
                )
                ListItem(
                    headlineContent = {
                        Text(if (language == SathiLanguage.BN) "ভিডিও আপলোড করুন" else "Upload Video")
                    },
                    supportingContent = {
                        Text(if (language == SathiLanguage.BN) "ভিডিওর দৃশ্য, সময়, আলো ও রঙ বিশ্লেষণ করুন" else "Inspect scenes, brightness, duration & frames")
                    },
                    leadingContent = {
                        Icon(Icons.Default.VideoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            showMediaSheet = false
                            MainActivity.suppressNextAutoVirtualWindow()
                            homeVideoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        }
                )
                ListItem(
                    headlineContent = {
                        Text(
                            if (language == SathiLanguage.BN) {
                                if (screenSharing) "স্ক্রিন শেয়ার বন্ধ করুন" else "ফোন স্ক্রিন শেয়ার করুন (Live)"
                            } else {
                                if (screenSharing) "Stop Screen Share" else "Share Phone Screen (Live)"
                            }
                        )
                    },
                    supportingContent = {
                        Text(
                            if (language == SathiLanguage.BN) {
                                "সাথীকে আপনার ফোনের স্ক্রিন দেখান যেন যেকোনো কিছু পড়ে ও বুঝিয়ে দিতে পারে"
                            } else {
                                "Let Sathi see your screen to read text and explain what is shown"
                            }
                        )
                    },
                    leadingContent = {
                        Icon(
                            imageVector = if (screenSharing) Icons.AutoMirrored.Filled.StopScreenShare else Icons.AutoMirrored.Filled.ScreenShare,
                            contentDescription = null,
                            tint = if (screenSharing) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary
                        )
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .testTag("share_screen_option")
                        .clickable {
                            showMediaSheet = false
                            if (screenSharing) {
                                SathiScreenShareService.stopService(context)
                            } else {
                                val mgr = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager
                                if (mgr != null) {
                                    MainActivity.suppressNextAutoVirtualWindow()
                                    screenShareLauncher.launch(mgr.createScreenCaptureIntent())
                                }
                            }
                        }
                )
                ListItem(
                    headlineContent = {
                        Text(
                            if (language == SathiLanguage.BN) {
                                if (screenReaderActive) "স্ক্রিন ডাটা রিডার: চালু আছে ✓" else "সম্পূর্ণ স্ক্রিন ডাটা রিডার চালু করুন"
                            } else {
                                if (screenReaderActive) "Screen Data Reader: Active ✓" else "Enable Full Screen Data Reader"
                            }
                        )
                    },
                    supportingContent = {
                        Text(
                            if (language == SathiLanguage.BN) {
                                "অন্য অ্যাপের লেখা ও নাম সরাসরি পড়ে সাথীকে জানাতে সাহায্য করে"
                            } else {
                                "Reads active app name and visible text cleanly during screen sharing"
                            }
                        )
                    },
                    leadingContent = {
                        Icon(Icons.Default.Visibility, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            showMediaSheet = false
                            showAccessibilityDisclosure = true
                        }
                )
                ListItem(
                    headlineContent = {
                        Text(
                            if (language == SathiLanguage.BN) {
                                if (wakeRunning) "ওয়েক-ওয়ার্ড (\"সাথী সাথী সাথী\"): চালু ✓" else "\"সাথী সাথী সাথী\" ওয়েক-ওয়ার্ড চালু করুন"
                            } else {
                                if (wakeRunning) "Wake Word (\"Sathi x3\"): Active ✓" else "Enable \"Sathi Sathi Sathi\" Wake Word"
                            }
                        )
                    },
                    supportingContent = {
                        Text(
                            if (language == SathiLanguage.BN) {
                                "অফলাইন বা অনলাইনে তিনবার সাথী ডাকলেই কথা শোনা শুরু করবে"
                            } else {
                                "Hands-free offline & online activation by saying Sathi three times"
                            }
                        )
                    },
                    leadingContent = {
                        Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            showMediaSheet = false
                            if (wakeRunning) {
                                viewModel.setWakeWordEnabled(false)
                                SathiWakeWordService.stopService(context)
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    viewModel.setWakeWordEnabled(true)
                                    SathiWakeWordService.startService(context)
                                } else {
                                    MainActivity.suppressNextAutoVirtualWindow()
                                    wakeMicPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        }
                )
                ListItem(
                    headlineContent = {
                        Text(
                            if (language == SathiLanguage.BN) "Sathi System Prompt (এআই নির্দেশনা)"
                            else "Sathi System Prompt"
                        )
                    },
                    supportingContent = {
                        Text(
                            if (language == SathiLanguage.BN) "সাথীর সিস্টেম প্রম্পট দেখুন বা পরিবর্তন করুন"
                            else "View or update Sathi AI system prompt"
                        )
                    },
                    leadingContent = {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .testTag("plus_system_prompt_option")
                        .clickable {
                            showMediaSheet = false
                            quickPromptInput = localSettings.customSystemPrompt
                            showPromptDialog = true
                        }
                )
                ListItem(
                    headlineContent = {
                        Text(
                            if (language == SathiLanguage.BN) "থিম ও অর্ব স্টাইল (Look & feel)"
                            else "Themes & Orb style"
                        )
                    },
                    supportingContent = {
                        Text(
                            if (language == SathiLanguage.BN) "অর্ব স্টাইল, অ্যানিমেশন ও কালার থিম পরিবর্তন করুন"
                            else "Customize orb style, motion cues, animations & colour theme"
                        )
                    },
                    leadingContent = {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .testTag("plus_themes_option")
                        .clickable {
                            showMediaSheet = false
                            onOpenThemes()
                        }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showAccessibilityDisclosure) {
        AlertDialog(
            onDismissRequest = { showAccessibilityDisclosure = false },
            icon = { Icon(Icons.Default.Visibility, contentDescription = null) },
            title = {
                Text(if (language == SathiLanguage.BN) "স্ক্রিন ডাটা রিডার (Accessibility)" else "Screen Data Reader Disclosure")
            },
            text = {
                Text(
                    if (language == SathiLanguage.BN) {
                        "আপনি যখন স্ক্রিন শেয়ার বা 'স্ক্রিন দেখো' ব্যবহার করবেন, তখন সাথী চলমান অ্যাপ ও স্ক্রিনের লেখা স্পষ্টভাবে পড়ার জন্য Android Accessibility সেবা ব্যবহার করে। পাসওয়ার্ড বা ব্যক্তিগত তথ্য কখনো সংরক্ষণ করা হয় না।"
                    } else {
                        "When you ask Sathi to read your screen, Sathi uses Android Accessibility only to read the active app title and visible on-screen text. Password fields and private data are excluded and never stored remotely."
                    }
                )
            },
            confirmButton = {
                Button(onClick = {
                    showAccessibilityDisclosure = false
                    try {
                        MainActivity.suppressNextAutoVirtualWindow()
                        context.startActivity(
                            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    } catch (_: Exception) {
                    }
                }) {
                    Text(if (language == SathiLanguage.BN) "সেটিংস খুলুন" else "Open Accessibility")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAccessibilityDisclosure = false }) {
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
                Text(if (language == SathiLanguage.BN) "ভাসমান সাথী বাবল অনুমতি" else "Floating Overlay Permission")
            },
            text = {
                Text(
                    if (language == SathiLanguage.BN) {
                        "অ্যাপ থেকে বের হয়ে গেলেও স্ক্রিনের পাশে সাথীর গোল বাবল রাখতে 'Display over other apps' অনুমতি চালু করুন।"
                    } else {
                        "Enable 'Display over other apps' so Sathi's floating Gemini-style orb stays ready on your screen."
                    }
                )
            },
            confirmButton = {
                Button(onClick = {
                    showOverlayDialog = false
                    MainActivity.suppressNextAutoVirtualWindow()
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:${context.packageName}")
                    ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                    context.startActivity(intent)
                }) {
                    Text(if (language == SathiLanguage.BN) "সেটিংসে যান" else "Open Settings")
                }
            },
            dismissButton = {
                TextButton(onClick = { showOverlayDialog = false }) {
                    Text(if (language == SathiLanguage.BN) "বাতিল" else "Cancel")
                }
            }
        )
    }

    if (showQuickKeyAdminDialog) {
        val activeQuickInput = when (quickKeyProvider) {
            VideoProviderChapter.GOOGLE -> if (quickKeySlot == 2) quickGeminiBackupInput else quickKeyInput
            VideoProviderChapter.OPENAI -> if (quickKeySlot == 2) quickOpenAiBackupInput else quickOpenAiInput
            VideoProviderChapter.SEARCH -> quickSearchInput
            VideoProviderChapter.ELEVENLABS -> if (quickKeySlot == 2) quickElevenLabsBackupInput else quickElevenLabsInput
        }
        val activeQuickUrl = when (quickKeyProvider) {
            VideoProviderChapter.GOOGLE -> "https://aistudio.google.com/app/apikey"
            VideoProviderChapter.OPENAI -> "https://platform.openai.com/api-keys"
            VideoProviderChapter.SEARCH -> "https://serper.dev/api-key"
            VideoProviderChapter.ELEVENLABS -> "https://elevenlabs.io/app/settings/api-keys"
        }
        val activeQuickCheckState = when (quickKeyProvider) {
            VideoProviderChapter.GOOGLE -> if (quickKeySlot == 2) googleBackupKeyCheckState else googleKeyCheckState
            VideoProviderChapter.OPENAI -> if (quickKeySlot == 2) openAiBackupKeyCheckState else openAiKeyCheckState
            VideoProviderChapter.SEARCH -> searchKeyCheckState
            VideoProviderChapter.ELEVENLABS -> if (quickKeySlot == 2) elevenLabsBackupKeyCheckState else elevenLabsKeyCheckState
        }
        Dialog(
            onDismissRequest = { showQuickKeyAdminDialog = false },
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
                            imageVector = Icons.Default.VpnKey,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (language == SathiLanguage.BN) "API Key গাইড ও ৩ মোড সেটআপ" else "API Key Guide & 3-Mode Setup",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 460.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // TOP: Interactive video guide (Account creation, Search API, Voiceover & API keys)
                        ApiKeyVideoTutorialPlayer(
                            language = language,
                            initialChapter = quickKeyProvider,
                            compact = true,
                            onSpeakNarration = { narration -> viewModel.speakMessage(narration, SathiMood.WARM) },
                            cardTestTag = "quick_api_key_video_card",
                            playButtonTestTag = "quick_watch_api_key_video_button"
                        )

                        // 3 API Modes selector bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_api_mode_row"),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SathiAiProviderMode.entries.forEach { mode ->
                                val selected = localSettings.aiProviderMode == mode
                                val tag = when (mode) {
                                    SathiAiProviderMode.AUTO -> "quick_mode_auto_button"
                                    SathiAiProviderMode.GOOGLE_ONLY -> "quick_mode_google_button"
                                    SathiAiProviderMode.OPENAI_ONLY -> "quick_mode_openai_button"
                                }
                                Surface(
                                    onClick = { viewModel.setAiProviderMode(mode) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    border = BorderStroke(
                                        width = if (selected) 1.3.dp else 0.8.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag(tag)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = if (language == SathiLanguage.BN) mode.labelBn else mode.labelEn,
                                            fontSize = 10.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        // 4 Provider tabs: Google, OpenAI, Search, ElevenLabs
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            VideoProviderChapter.entries.forEach { ch ->
                                val selected = quickKeyProvider == ch
                                val chColor = Color(ch.accentHex)
                                val tabTag = when (ch) {
                                    VideoProviderChapter.GOOGLE -> "quick_tab_google"
                                    VideoProviderChapter.OPENAI -> "quick_tab_openai"
                                    VideoProviderChapter.SEARCH -> "quick_tab_search"
                                    VideoProviderChapter.ELEVENLABS -> "quick_tab_elevenlabs"
                                }
                                Surface(
                                    onClick = {
                                        quickKeyProvider = ch
                                        quickKeyPasteNotice = null
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) chColor.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    border = BorderStroke(
                                        width = if (selected) 1.3.dp else 0.8.dp,
                                        color = if (selected) chColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag(tabTag)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = when (ch) {
                                                VideoProviderChapter.GOOGLE -> "Google"
                                                VideoProviderChapter.OPENAI -> "OpenAI"
                                                VideoProviderChapter.SEARCH -> if (language == SathiLanguage.BN) "সার্চ" else "Search"
                                                VideoProviderChapter.ELEVENLABS -> "ElevenLabs"
                                            },
                                            fontSize = 10.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        // Dual slot switcher (Key #1 vs Key #2 Backup) for Google, OpenAI & ElevenLabs
                        if (quickKeyProvider != VideoProviderChapter.SEARCH) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(1, 2).forEach { slot ->
                                    val selectedSlot = quickKeySlot == slot
                                    Surface(
                                        onClick = {
                                            quickKeySlot = slot
                                            quickKeyPasteNotice = null
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (selectedSlot) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selectedSlot) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = if (slot == 1) {
                                                    if (language == SathiLanguage.BN) "প্রাইমারি চাবি #১" else "Primary Key #1"
                                                } else {
                                                    if (language == SathiLanguage.BN) "ব্যাকআপ চাবি #২" else "Backup Key #2"
                                                },
                                                fontSize = 11.sp,
                                                fontWeight = if (selectedSlot) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = activeQuickInput,
                            onValueChange = { raw ->
                                when (quickKeyProvider) {
                                    VideoProviderChapter.GOOGLE -> {
                                        val clean = SathiAiService.sanitizeApiKeyInput(raw)
                                        if (quickKeySlot == 2) quickGeminiBackupInput = clean else quickKeyInput = clean
                                    }
                                    VideoProviderChapter.OPENAI -> {
                                        val clean = SathiAiService.sanitizeOpenAiKeyInput(raw)
                                        if (quickKeySlot == 2) quickOpenAiBackupInput = clean else quickOpenAiInput = clean
                                    }
                                    VideoProviderChapter.SEARCH -> {
                                        quickSearchInput = WebSearchService.sanitizeSearchApiKeyInput(raw)
                                    }
                                    VideoProviderChapter.ELEVENLABS -> {
                                        val clean = SathiAiService.sanitizeElevenLabsKeyInput(raw)
                                        if (quickKeySlot == 2) quickElevenLabsBackupInput = clean else quickElevenLabsInput = clean
                                    }
                                }
                                quickKeyPasteNotice = null
                            },
                            label = {
                                Text(
                                    when (quickKeyProvider) {
                                        VideoProviderChapter.GOOGLE -> if (quickKeySlot == 2) "Google Backup #2 (AIza...)" else "Google Key #1 (AIza...)"
                                        VideoProviderChapter.OPENAI -> if (quickKeySlot == 2) "OpenAI Backup #2 (sk-...)" else "OpenAI Key #1 (sk-...)"
                                        VideoProviderChapter.SEARCH -> if (language == SathiLanguage.BN) "সার্চ API Key (Serper/tvly/BSA)" else "Search API Key"
                                        VideoProviderChapter.ELEVENLABS -> if (quickKeySlot == 2) "ElevenLabs Backup #2 (sk_...)" else "ElevenLabs Key #1 (sk_...)"
                                    }
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Ascii,
                                autoCorrectEnabled = false
                            ),
                            visualTransformation = if (showQuickKeyText) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showQuickKeyText = !showQuickKeyText }) {
                                    Icon(
                                        imageVector = if (showQuickKeyText) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (showQuickKeyText) "Hide key" else "Show key"
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_api_key_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(activeQuickUrl))
                                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_get_google_key_button")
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val fromCompose = clipboard.getText()?.text.orEmpty()
                                    val fromSys = runCatching {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                                    }.getOrDefault("")
                                    val raw = fromCompose.ifBlank { fromSys }
                                    val cleaned = when (quickKeyProvider) {
                                        VideoProviderChapter.GOOGLE -> SathiAiService.sanitizeApiKeyInput(raw)
                                        VideoProviderChapter.OPENAI -> SathiAiService.sanitizeOpenAiKeyInput(raw)
                                        VideoProviderChapter.SEARCH -> WebSearchService.sanitizeSearchApiKeyInput(raw)
                                        VideoProviderChapter.ELEVENLABS -> SathiAiService.sanitizeElevenLabsKeyInput(raw)
                                    }
                                    if (cleaned.isNotBlank()) {
                                        when (quickKeyProvider) {
                                            VideoProviderChapter.GOOGLE -> if (quickKeySlot == 2) quickGeminiBackupInput = cleaned else quickKeyInput = cleaned
                                            VideoProviderChapter.OPENAI -> if (quickKeySlot == 2) quickOpenAiBackupInput = cleaned else quickOpenAiInput = cleaned
                                            VideoProviderChapter.SEARCH -> quickSearchInput = cleaned
                                            VideoProviderChapter.ELEVENLABS -> if (quickKeySlot == 2) quickElevenLabsBackupInput = cleaned else quickElevenLabsInput = cleaned
                                        }
                                        quickKeyPasteNotice = if (language == SathiLanguage.BN) "চাবি পেস্ট হয়েছে ✓" else "Key pasted ✓"
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (language == SathiLanguage.BN) "পেস্ট" else "Paste",
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isOwnerAdmin) {
                                OutlinedButton(
                                    onClick = {
                                        showQuickKeyAdminDialog = false
                                        onOpenAdminPanel()
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (language == SathiLanguage.BN) "অ্যাডমিন" else "Admin",
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                showQuickKeyAdminDialog = false
                                quickPromptInput = localSettings.customSystemPrompt
                                showPromptDialog = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_open_system_prompt_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (language == SathiLanguage.BN) "Sathi System Prompt দেখুন / পরিবর্তন করুন"
                                else "View / Edit Sathi System Prompt"
                            )
                        }
                        if (!quickKeyPasteNotice.isNullOrBlank()) {
                            Text(quickKeyPasteNotice.orEmpty(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        when (val ks = activeQuickCheckState) {
                            is GoogleKeyCheckState.Verifying -> Text(if (language == SathiLanguage.BN) "যাচাই হচ্ছে..." else "Verifying...", style = MaterialTheme.typography.labelMedium)
                            is GoogleKeyCheckState.Connected -> Text("✓ ${ks.message}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            is GoogleKeyCheckState.Failed -> Text(ks.message, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                            else -> Unit
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showQuickKeyAdminDialog = false }) {
                            Text(if (language == SathiLanguage.BN) "বন্ধ" else "Close")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = {
                            when (quickKeyProvider) {
                                VideoProviderChapter.GOOGLE -> if (quickKeySlot == 2) {
                                    viewModel.saveAndVerifyGoogleBackupApiKey(quickGeminiBackupInput)
                                } else {
                                    viewModel.saveAndVerifyGoogleApiKey(quickKeyInput)
                                }
                                VideoProviderChapter.OPENAI -> if (quickKeySlot == 2) {
                                    viewModel.saveAndVerifyOpenAiBackupApiKey(quickOpenAiBackupInput)
                                } else {
                                    viewModel.saveAndVerifyOpenAiApiKey(quickOpenAiInput)
                                }
                                VideoProviderChapter.SEARCH -> viewModel.saveAndVerifySearchApiKey(quickSearchInput)
                                VideoProviderChapter.ELEVENLABS -> if (quickKeySlot == 2) {
                                    viewModel.saveAndVerifyElevenLabsBackupApiKey(quickElevenLabsBackupInput)
                                } else {
                                    viewModel.saveAndVerifyElevenLabsApiKey(quickElevenLabsInput)
                                }
                            }
                        }) {
                            Text(if (language == SathiLanguage.BN) "সংরক্ষণ ও চালু" else "Save & Verify")
                        }
                    }
                }
            }
        }
    }

    if (showPromptDialog) {
        AlertDialog(
            onDismissRequest = { showPromptDialog = false },
            icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
            title = {
                Text(if (language == SathiLanguage.BN) "Sathi AI System Prompt" else "Sathi AI System Prompt")
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (language == SathiLanguage.BN) {
                            "বস, আপনার দেওয়া সিস্টেম প্রম্পটটি ইতিমধ্যেই সেভ করা আছে। প্রয়োজনে এখান থেকে আপডেট বা পেস্ট করতে পারেন:"
                        } else {
                            "Boss, your custom Sathi AI System Prompt is saved and active. Edit or paste updates below:"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = quickPromptInput,
                        onValueChange = { quickPromptInput = it },
                        label = { Text("Sathi AI System Prompt") },
                        minLines = 5,
                        maxLines = 10,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_system_prompt_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                val fromCompose = clipboard.getText()?.text.orEmpty()
                                val fromSys = runCatching {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                                }.getOrDefault("")
                                val clipText = fromCompose.ifBlank { fromSys }.trim()
                                if (clipText.isNotBlank()) {
                                    quickPromptInput = clipText
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (language == SathiLanguage.BN) "পেস্ট" else "Paste",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                quickPromptInput = ""
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dialog_clear_system_prompt_button")
                        ) {
                            Text(
                                text = if (language == SathiLanguage.BN) "মুছুন" else "Clear",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                quickPromptInput = SathiPreferences.DEFAULT_BOSS_SYSTEM_PROMPT
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (language == SathiLanguage.BN) "ডিফল্ট" else "Default",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveCustomSystemPrompt(quickPromptInput)
                        showPromptDialog = false
                    },
                    modifier = Modifier.testTag("dialog_save_system_prompt_button")
                ) {
                    Text(if (language == SathiLanguage.BN) "সংরক্ষণ" else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPromptDialog = false }) {
                    Text(if (language == SathiLanguage.BN) "বন্ধ" else "Close")
                }
            }
        )
    }

    if (showMicRationale) {
        AlertDialog(
            onDismissRequest = { showMicRationale = false },
            icon = { Icon(Icons.Default.Mic, contentDescription = null) },
            title = {
                Text(
                    if (language == SathiLanguage.BN) "মাইক্রোফোন অনুমতি প্রয়োজন"
                    else "Microphone Permission Needed"
                )
            },
            text = {
                Text(
                    if (language == SathiLanguage.BN) {
                        "সাথী আপনার কথা শুনে লাইভ বাংলা ও ইংরেজিতে উত্তর দেওয়ার জন্য মাইক্রোফোন ব্যবহার করে।"
                    } else {
                        "Sathi needs microphone access to hear your voice and reply live in Bengali or English."
                    }
                )
            },
            confirmButton = {
                Button(onClick = {
                    showMicRationale = false
                    MainActivity.suppressNextAutoVirtualWindow()
                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }) {
                    Text(if (language == SathiLanguage.BN) "অনুমতি দিন" else "Allow")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMicRationale = false }) {
                    Text(if (language == SathiLanguage.BN) "পরে দেব" else "Not Now")
                }
            }
        )
    }

    if (showImageCreateDialog) {
        AlertDialog(
            onDismissRequest = { showImageCreateDialog = false },
            icon = { Icon(Icons.Default.Image, contentDescription = null) },
            title = {
                Text(if (language == SathiLanguage.BN) "ছবি তৈরি করুন (সাথী এআই)" else "Create Image (Sathi AI)")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (language == SathiLanguage.BN) {
                            "বর্ণনা লিখুন অথবা চাইলে নিচে থেকে একটি উদাহরণ ছবি দিয়ে অনুরূপ নতুন ছবি তৈরি করুন।"
                        } else {
                            "Describe the image or optionally pick an example photo to guide generation."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = imageCreatePrompt,
                        onValueChange = { imageCreatePrompt = it },
                        label = { Text(if (language == SathiLanguage.BN) "ছবির বর্ণনা লিখুন" else "Image description") },
                        placeholder = { Text(if (language == SathiLanguage.BN) "যেমন: নদীর ধারে সূর্যাস্ত" else "e.g., Sunset over river") },
                        singleLine = false,
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_image_prompt_input")
                    )
                    OutlinedButton(
                        onClick = {
                            MainActivity.suppressNextAutoVirtualWindow()
                            homeRefImagePickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_pick_reference_image_button")
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (language == SathiLanguage.BN) "উদাহরণ ছবি যোগ করুন (ঐচ্ছিক)"
                            else "Add Example Photo (Optional)"
                        )
                    }
                    homeReferenceBitmapForGen?.let { refBmp ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                bitmap = refBmp.asImageBitmap(),
                                contentDescription = "Selected example photo",
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Text(
                                text = if (language == SathiLanguage.BN) "উদাহরণ ছবি যুক্ত হয়েছে ✓" else "Example photo attached ✓",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { homeReferenceBitmapForGen = null },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Remove example photo")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val p = imageCreatePrompt.trim()
                        val ref = homeReferenceBitmapForGen
                        showImageCreateDialog = false
                        imageCreatePrompt = ""
                        homeReferenceBitmapForGen = null
                        typedInput = ""
                        viewModel.generateImageFromPrompt(p, addToChat = true, referenceBitmap = ref)
                    },
                    enabled = imageCreatePrompt.isNotBlank() || homeReferenceBitmapForGen != null,
                    modifier = Modifier.testTag("home_image_generate_confirm")
                ) {
                    Text(if (language == SathiLanguage.BN) "তৈরি করুন" else "Generate")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showImageCreateDialog = false
                    homeReferenceBitmapForGen = null
                }) {
                    Text(if (language == SathiLanguage.BN) "বাতিল" else "Cancel")
                }
            }
        )
    }

    deepResearchSheetSources?.let { panelSources ->
        DeepResearchResultsSheet(
            sources = panelSources,
            language = language,
            onOpenUrl = { url ->
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                }
            },
            onAskMore = { topic ->
                viewModel.dismissDeepResearchPanel()
                viewModel.sendUserMessage(
                    if (language == SathiLanguage.BN) "$topic সম্পর্কে বিস্তারিত বলো"
                    else "Tell me more details about: $topic",
                    speakReply = true
                )
            },
            onDismiss = { viewModel.dismissDeepResearchPanel() }
        )
    }

    if (showUserProfileSheet) {
        UserProfileAndBackgroundSheet(
            profile = profile,
            localSettings = localSettings,
            language = language,
            batteryPercent = batteryPercent,
            errorBoxEntries = errorBoxEntries,
            backgroundSyncBusy = backgroundSyncBusy,
            onToggleProfileEnable = { viewModel.setUserProfileEnabled(it) },
            onSaveProfile = { name, title, bio -> viewModel.saveUserProfileDetails(name, title, bio) },
            onToggleBackgroundEnable = { viewModel.setBackgroundAssistantEnabled(it) },
            onToggleAnimatedBg = { viewModel.setAnimatedBackgroundEnabled(it) },
            onRunBackgroundUpdate = { viewModel.runBackgroundUpdateNow(context) },
            onScanErrors = { viewModel.runErrorBoxDiagnostics(context) },
            onClearErrors = { viewModel.clearErrorBox() },
            onDismissError = { viewModel.dismissErrorEntry(it) },
            onCopyError = { text ->
                clipboard.setText(AnnotatedString(text))
            },
            onDismiss = { showUserProfileSheet = false }
        )
    }

    pendingConfirmation?.let { confirm ->
        var editedTarget by remember(confirm) { mutableStateOf(confirm.target) }
        var editedRecipient by remember(confirm) { mutableStateOf(confirm.recipientName) }
        var editedMessage by remember(confirm) { mutableStateOf(confirm.messageBody) }

        AlertDialog(
            onDismissRequest = { viewModel.dismissPendingAction() },
            icon = {
                Icon(
                    imageVector = when (confirm.type) {
                        PhoneActionType.CALL_CONFIRM,
                        PhoneActionType.WHATSAPP_CALL -> Icons.Default.Phone
                        PhoneActionType.SOCIAL_MESSAGE_CONFIRM -> Icons.AutoMirrored.Filled.Send
                        else -> Icons.Default.Sms
                    },
                    contentDescription = null
                )
            },
            title = {
                Text(
                    if (language == SathiLanguage.BN) {
                        when (confirm.type) {
                            PhoneActionType.CALL_CONFIRM -> "কল করার অনুমতি দিন"
                            PhoneActionType.WHATSAPP_CALL -> "WhatsApp কল নিশ্চিত করুন"
                            PhoneActionType.SOCIAL_MESSAGE_CONFIRM ->
                                if (confirm.messageBody.isBlank() && confirm.recipientName.isNotBlank()) {
                                    "${confirm.target}-এ বন্ধু খুঁজুন"
                                } else {
                                    "${confirm.target}-এ লেখা ও প্রাপক যাচাই করুন"
                                }
                            else -> "মেসেজ পাঠানোর অনুমতি দিন"
                        }
                    } else {
                        when (confirm.type) {
                            PhoneActionType.CALL_CONFIRM -> "Confirm Phone Call"
                            PhoneActionType.WHATSAPP_CALL -> "Confirm WhatsApp Call"
                            PhoneActionType.SOCIAL_MESSAGE_CONFIRM ->
                                if (confirm.messageBody.isBlank() && confirm.recipientName.isNotBlank()) {
                                    "Find Friend on ${confirm.target}"
                                } else {
                                    "Review ${confirm.target} Message"
                                }
                            else -> "Confirm Message"
                        }
                    }
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (confirm.type) {
                        PhoneActionType.WHATSAPP_CALL -> {
                            Text(
                                text = if (language == SathiLanguage.BN) {
                                    "হোয়াটসঅ্যাপে ${if (editedMessage == "video") "ভিডিও কল" else "ভয়েস কল"} করার জন্য বন্ধুর নাম/নম্বর নিশ্চিত করুন:"
                                } else {
                                    "Confirm contact name/phone for WhatsApp ${if (editedMessage == "video") "video" else "voice"} call:"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            OutlinedTextField(
                                value = editedRecipient,
                                onValueChange = { editedRecipient = it },
                                label = {
                                    Text(if (language == SathiLanguage.BN) "বন্ধুর নাম বা নম্বর" else "Friend name or phone")
                                },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("confirm_recipient_input")
                            )
                        }
                        PhoneActionType.SOCIAL_MESSAGE_CONFIRM -> {
                            Text(
                                text = if (language == SathiLanguage.BN) {
                                    if (editedMessage.isBlank() && editedRecipient.isNotBlank()) {
                                        "প্ল্যাটফর্ম: ${confirm.target} (বন্ধু '$editedRecipient' খুঁজতে খোলা হবে)"
                                    } else {
                                        "প্ল্যাটফর্ম: ${confirm.target} (লেখা প্রস্তুত হয়ে অ্যাপ খুলবে)"
                                    }
                                } else {
                                    if (editedMessage.isBlank() && editedRecipient.isNotBlank()) {
                                        "Platform: ${confirm.target} (opens to search '$editedRecipient')"
                                    } else {
                                        "Platform: ${confirm.target} (message ready when opened)"
                                    }
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            OutlinedTextField(
                                value = editedRecipient,
                                onValueChange = { editedRecipient = it },
                                label = {
                                    Text(
                                        if (language == SathiLanguage.BN) "বন্ধুর নাম বা ফোন নম্বর (ঐচ্ছিক)"
                                        else "Friend name or phone (optional)"
                                    )
                                },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("confirm_recipient_input")
                            )
                            OutlinedTextField(
                                value = editedMessage,
                                onValueChange = { editedMessage = it },
                                label = {
                                    Text(
                                        if (language == SathiLanguage.BN) {
                                            if (confirm.messageBody.isBlank()) "এসএমএস / মেসেজ লিখতে চাইলে দিন (ঐচ্ছিক)"
                                            else "এসএমএস / কমেন্ট / রিপ্লাই লেখা"
                                        } else {
                                            if (confirm.messageBody.isBlank()) "Message to write (optional)"
                                            else "Message / Comment / Reply text"
                                        }
                                    )
                                },
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("confirm_message_input")
                            )
                            if (!contactsPermGranted && editedRecipient.any { !it.isDigit() && it != '+' } &&
                                confirm.target.equals("WhatsApp", ignoreCase = true)
                            ) {
                                TextButton(
                                    onClick = {
                                        MainActivity.suppressNextAutoVirtualWindow()
                                        contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                                    }
                                ) {
                                    Text(
                                        if (language == SathiLanguage.BN) "ফোনবুক থেকে বন্ধুর নম্বর খুঁজতে অনুমতি দিন"
                                        else "Allow Contacts to look up friend's number"
                                    )
                                }
                            }
                        }
                        PhoneActionType.SMS_CONFIRM -> {
                            OutlinedTextField(
                                value = editedTarget,
                                onValueChange = { editedTarget = it },
                                label = { Text(if (language == SathiLanguage.BN) "প্রাপকের নম্বর" else "Recipient number") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = editedMessage,
                                onValueChange = { editedMessage = it },
                                label = { Text(if (language == SathiLanguage.BN) "বার্তা" else "Message") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        else -> {
                            OutlinedTextField(
                                value = editedTarget,
                                onValueChange = { editedTarget = it },
                                label = { Text(if (language == SathiLanguage.BN) "ফোন নম্বর" else "Phone number") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.confirmPendingAction(
                            editedTarget = editedTarget,
                            editedMessage = editedMessage,
                            editedRecipient = editedRecipient
                        )
                    },
                    modifier = Modifier.testTag("confirm_action_button")
                ) {
                    Text(
                        if (confirm.type == PhoneActionType.SOCIAL_MESSAGE_CONFIRM &&
                            editedMessage.isBlank() &&
                            editedRecipient.isNotBlank()
                        ) {
                            if (language == SathiLanguage.BN) "নিশ্চিত করুন ও খুঁজুন" else "Confirm & Search"
                        } else {
                            if (language == SathiLanguage.BN) "নিশ্চিত করুন ও খুলুন" else "Confirm & Open"
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissPendingAction() }) {
                    Text(if (language == SathiLanguage.BN) "বাতিল" else "Cancel")
                }
            }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SathiHistoryDrawerSheet(
                sessions = chatSessions,
                activeSessionId = activeSessionId,
                language = language,
                floatingRunning = floatingRunning,
                onNewChat = {
                    viewModel.startNewChat()
                    scope.launch { drawerState.close() }
                },
                onSelectSession = { session ->
                    viewModel.selectChatSession(session.id)
                    scope.launch { drawerState.close() }
                },
                onTogglePin = { session -> viewModel.togglePinChatSession(session) },
                onDeleteSession = { session -> viewModel.deleteChatSession(session) },
                onToggleFloating = {
                    scope.launch { drawerState.close() }
                    toggleFloatingOverlay(
                        context = context,
                        currentlyRunning = floatingRunning,
                        onNeedPermission = { showOverlayDialog = true }
                    )
                }
            )
        }
    ) {
        Column(
            modifier = modifier.fillMaxSize()
        ) {
            val isNightNow = localSettings.themeMode == SathiThemeMode.NIGHT || localSettings.colorTheme.isDarkPalette
            val neonGlassFill = if (isNightNow) Color(0xCC061124) else MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
            val neonBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.58f)

            // Clean Symmetric Neon-Glass Header Row (Left: Drawer | Center: Sathi AI Pill | Right: Settings, +, Theme)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = { scope.launch { drawerState.open() } },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("drawer_menu_button")
                    ) {
                        Surface(
                            shape = RoundedCornerShape(13.dp),
                            color = neonGlassFill,
                            border = BorderStroke(1.2.dp, neonBorder),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.ChatBubbleOutline,
                                    contentDescription = if (language == SathiLanguage.BN) "কথোপকথন তালিকা খুলুন" else "Open conversation history",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    if (isOffline) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Icon(
                                Icons.Default.CloudOff,
                                contentDescription = "Offline Mode",
                                modifier = Modifier
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                    .size(15.dp),
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .testTag("user_profile_button")
                        .clickable { showUserProfileSheet = true },
                    contentAlignment = Alignment.Center
                ) {
                    val latestSpokenSnippet = messages
                        .lastOrNull { !it.isUser && it.text.isNotBlank() }
                        ?.text
                        ?.replace("\n", " ")
                        ?.trim()
                    val slimCaptionText = when {
                        voiceState.listening -> voiceState.partialTranscript.trim().ifBlank {
                            if (language == SathiLanguage.BN) "শুনছে..." else "Listening..."
                        }
                        isThinking -> if (language == SathiLanguage.BN) "ভাবছে..." else "Thinking..."
                        voiceState.speaking -> latestSpokenSnippet ?: if (language == SathiLanguage.BN) "বলছে..." else "Speaking..."
                        else -> "Sathi AI"
                    }
                    val slimAccentColor = when {
                        voiceState.listening -> SathiListeningOrbPink
                        voiceState.speaking -> SathiSpeakingOrbTeal
                        isThinking -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isNightNow) Color(0xD90A2548) else neonGlassFill,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (voiceState.listening || voiceState.speaking || isThinking) {
                                slimAccentColor.copy(alpha = 0.85f)
                            } else {
                                neonBorder.copy(alpha = 0.72f)
                            }
                        ),
                        shadowElevation = 4.dp,
                        modifier = Modifier.height(30.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_sathi_companion),
                                contentDescription = "Sathi Avatar",
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, slimAccentColor, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = slimCaptionText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = slimAccentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 148.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = { showQuickKeyAdminDialog = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("top_admin_key_button")
                    ) {
                        Surface(
                            shape = RoundedCornerShape(13.dp),
                            color = neonGlassFill,
                            border = BorderStroke(1.2.dp, neonBorder),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = if (language == SathiLanguage.BN) "Google চাবি ও অ্যাডমিন" else "Google Key & Admin",
                                    tint = if (localSettings.googleKeyVerified ||
                                        localSettings.customGeminiApiKey.isNotBlank() ||
                                        localSettings.customGeminiApiKeyBackup.isNotBlank() ||
                                        localSettings.openAiApiKey.isNotBlank() ||
                                        localSettings.openAiApiKeyBackup.isNotBlank()
                                    ) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.secondary
                                    },
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = { viewModel.startNewChat() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("new_chat_button")
                    ) {
                        Surface(
                            shape = RoundedCornerShape(13.dp),
                            color = neonGlassFill,
                            border = BorderStroke(1.2.dp, neonBorder),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = if (language == SathiLanguage.BN) "নতুন কথোপকথন" else "New chat",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = { viewModel.toggleDayNightTheme() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("theme_toggle_button")
                    ) {
                        Surface(
                            shape = RoundedCornerShape(13.dp),
                            color = neonGlassFill,
                            border = BorderStroke(1.2.dp, neonBorder),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (localSettings.themeMode == SathiThemeMode.NIGHT) Icons.Default.DarkMode else Icons.Default.LightMode,
                                    contentDescription = if (language == SathiLanguage.BN) "দিন বা রাতের কালার পরিবর্তন করুন" else "Switch Day or Night theme",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Centered Live Greeting, Crisp Digital Clock & Cyan Date Line (Screenshot Header Block)
            val cal = remember(nowMillis) { Calendar.getInstance().apply { timeInMillis = nowMillis } }
            val hourOfDay = cal.get(Calendar.HOUR_OF_DAY)
            val displayGreetingName = if (localSettings.userProfileEnabled) {
                localSettings.userTitle.ifBlank { profile?.userName.orEmpty().ifBlank { "বস" } }
            } else {
                if (language == SathiLanguage.BN) "বন্ধু" else "Friend"
            }
            val timeGreeting = if (language == SathiLanguage.BN) {
                when (hourOfDay) {
                    in 5..11 -> "শুভ সকাল, $displayGreetingName"
                    in 12..16 -> "শুভ অপরাহ্ণ, $displayGreetingName"
                    in 17..20 -> "শুভ সন্ধ্যা, $displayGreetingName"
                    else -> "শুভ রাত্রি, $displayGreetingName"
                }
            } else {
                when (hourOfDay) {
                    in 5..11 -> "Good morning, $displayGreetingName"
                    in 12..16 -> "Good afternoon, $displayGreetingName"
                    in 17..20 -> "Good evening, $displayGreetingName"
                    else -> "Good night, $displayGreetingName"
                }
            }
            val clockText = remember(nowMillis) {
                SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Date(nowMillis))
            }
            val dateText = remember(nowMillis) {
                SimpleDateFormat("EEE, d MMM", Locale.ENGLISH).format(Date(nowMillis))
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("home_clock_header"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = timeGreeting,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = clockText,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .width(46.dp)
                        .height(2.5.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.80f))
                )
            }

        // Announcement Banner from Admin Panel
        AnimatedVisibility(visible = globalConfig.announcementActive && globalConfig.announcementText.isNotBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Campaign,
                        contentDescription = "Announcement",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = globalConfig.announcementText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // Game Mode Auto-Pause Chip
        AnimatedVisibility(visible = gameModePaused) {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.SportsEsports,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        text = if (language == SathiLanguage.BN) {
                            "গেম মোড চালু: খেলার সময় ভাসমান বাবল অটো-পজ রয়েছে"
                        } else {
                            "Game Mode active: Floating orb auto-paused while gaming"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }

        // Silent Multimedia Monitoring Banner (YouTube / Facebook / Messenger)
        MultimediaMonitorBanner(
            state = multimediaState,
            language = language
        )

        // Incoming Call & Message Boss Summary Alert Card
        IncomingSummaryAlertCard(
            briefing = latestIncomingBriefing,
            language = language,
            onSpeak = { summaryText -> viewModel.speakMessage(summaryText, SathiMood.WARM) },
            onDismiss = { viewModel.dismissIncomingBriefing() }
        )

        // Auto Virtual Window 1-tap Overlay Permission Banner (so it opens automatically on app exit)
        AnimatedVisibility(visible = localSettings.autoVirtualWindowEnabled && !canDrawOverlays) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.84f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("virtual_window_permission_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.BubbleChart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == SathiLanguage.BN) {
                                "অটো ভার্চুয়াল উইন্ডো চালু রাখুন"
                            } else {
                                "Enable Auto Virtual Window"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (language == SathiLanguage.BN) {
                                "অ্যাপ থেকে বের হলেই ভাসমান উইন্ডো অটো চালু হতে অনুমতি দিন"
                            } else {
                                "Allow overlay so Virtual Window pops up when you exit"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = {
                            try {
                                MainActivity.suppressNextAutoVirtualWindow()
                                val intent = Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:${context.packageName}")
                                ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                showOverlayDialog = true
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("grant_virtual_window_permission_button")
                    ) {
                        Text(
                            text = if (language == SathiLanguage.BN) "অনুমতি দিন" else "Allow",
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Dedicated Active Error Box or Info Banner
        val activeError = voiceState.speechErrorMessage ?: (banner as? UiBannerState.Error)?.message
        val activeInfo = (banner as? UiBannerState.Info)?.message
        AnimatedVisibility(visible = !activeError.isNullOrBlank()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("sathi_error_box_active")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = "Error",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (language == SathiLanguage.BN) "এরর বক্স (Error Box)" else "Error Box",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            IconButton(
                                onClick = { clipboard.setText(AnnotatedString(activeError.orEmpty())) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = "Copy error",
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(
                                onClick = { viewModel.clearBanner() },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Close error",
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = activeError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
        AnimatedVisibility(visible = activeError.isNullOrBlank() && !activeInfo.isNullOrBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clickable { viewModel.clearBanner() }
            ) {
                Text(
                    text = activeInfo.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        val showActiveDock = messages.size > 1 ||
            voiceState.listening ||
            voiceState.speaking ||
            voiceState.liveSessionActive ||
            isThinking

        val topQuickQuestions = if (language == SathiLanguage.BN) {
            listOf(
                "তোমার নাম কী?",
                "তোমাকে কে বানিয়েছে?",
                "আজকের খবর বলো",
                "তুমি কি গুগল সার্চ করতে পারো?",
                "এখন কয়টা বাজে?",
                "একটি ইসলামিক গল্প শোনাও",
                "৫ কেজি কত গ্রাম?"
            )
        } else {
            listOf(
                "What is your name?",
                "Who created you?",
                "Tell me today's news",
                "Can you search Google?",
                "What time is it?",
                "Tell me a short story",
                "5 kg to grams"
            )
        }

        // Conversation List with Luminous 3D Orbital Hero Orb Centered Unobstructed in Middle of Screen
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val heroOrbState = when {
                voiceState.speaking -> OrbPreviewState.SPEAKING
                voiceState.listening -> OrbPreviewState.LISTENING
                isThinking -> OrbPreviewState.THINKING
                else -> OrbPreviewState.IDLE
            }
            val heroStageHeight = (maxHeight - 178.dp).coerceIn(196.dp, 490.dp)
            val latestAssistantMsg = messages.lastOrNull { !it.isUser }
            val latestHasMedia = messages.lastOrNull()?.mediaThumbnail != null
            val miniLiveCaption = when {
                voiceState.listening && voiceState.partialTranscript.isNotBlank() ->
                    voiceState.partialTranscript.trim()
                isThinking ->
                    if (language == SathiLanguage.BN) "সাথী উত্তর ভাবছে..." else "Thinking..."
                messages.size > 1 && latestAssistantMsg != null ->
                    latestAssistantMsg.text.replace("\n", " ").trim()
                morningGreeting.isNotBlank() ->
                    morningGreeting.replace("\n", " ").trim()
                else -> ""
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("home_conversation_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "center_hero_orb_stage") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(heroStageHeight)
                    ) {
                        CenterSathiAiLogo(
                            isProminent = true,
                            isActive = voiceState.listening || voiceState.speaking || isThinking,
                            orbStyle = localSettings.orbStyle,
                            orbState = heroOrbState,
                            reduceMotion = localSettings.reduceMotion || localSettings.batterySaver,
                            language = language,
                            availableHeight = heroStageHeight,
                            onOrbClick = handleMicTap,
                            modifier = Modifier.align(Alignment.Center)
                        )

                        if (miniLiveCaption.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        if (messages.size > 1) {
                                            showFullHomeTranscript = !showFullHomeTranscript
                                        }
                                    }
                                    .padding(bottom = 4.dp)
                                    .testTag("home_mini_caption_pill"),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = neonGlassFill.copy(alpha = 0.78f),
                                    border = BorderStroke(0.9.dp, neonBorder.copy(alpha = 0.45f)),
                                    modifier = Modifier.widthIn(max = 310.dp)
                                ) {
                                    Text(
                                        text = miniLiveCaption,
                                        fontSize = 11.sp,
                                        lineHeight = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.90f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if ((showFullHomeTranscript || latestHasMedia) && messages.size > 1) {
                    items(messages.drop(1), key = { it.id }) { msg ->
                        val displayedText = if (msg.id == streamingMessageId && streamingCharLimit < msg.text.length) {
                            msg.text.take(streamingCharLimit)
                        } else {
                            msg.text
                        }
                        ChatBubbleCard(
                            message = msg,
                            displayedText = displayedText,
                            language = language,
                            onSpeak = { viewModel.speakMessage(msg.text, msg.mood) },
                            onCopy = {
                                clipboard.setText(AnnotatedString(msg.text))
                            },
                            onReact = { reaction ->
                                viewModel.reactToMessage(msg.id, reaction)
                            },
                            onOpenUrl = { url ->
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                } catch (_: Exception) {
                                }
                            },
                            onOpenDeepResearch = { sourcesList ->
                                viewModel.openDeepResearchPanel(sourcesList)
                            },
                            onSaveImage = { bmp ->
                                viewModel.saveBitmapToGallery(context, bmp)
                            },
                            onShareImage = { bmp ->
                                viewModel.shareBitmap(context, bmp, "Sathi AI")
                            }
                        )
                    }
                }

                // Screenshot-inspired Live Weather Glass Card + 3 Quick Feature Cards (Screen, Memories, Language)
                item(key = "weather_and_quick_cards") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SathiLiveWeatherGlassCard(
                            weather = liveWeather,
                            isLoading = weatherLoading,
                            isOffline = isOffline,
                            language = language,
                            onRefresh = { viewModel.refreshLiveWeather() }
                        )
                        SathiThreeQuickCardsRow(
                            language = language,
                            screenSharing = screenSharing,
                            onScreenCardClick = {
                                if (screenSharing) {
                                    SathiScreenShareService.stopService(context)
                                } else {
                                    val mgr = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager
                                    if (mgr != null) {
                                        MainActivity.suppressNextAutoVirtualWindow()
                                        screenShareLauncher.launch(mgr.createScreenCaptureIntent())
                                    } else {
                                        showMediaSheet = true
                                    }
                                }
                            },
                            onMemoriesCardClick = onOpenMemory,
                            onLanguageCardClick = {
                                val next = if (language == SathiLanguage.BN) SathiLanguage.EN else SathiLanguage.BN
                                viewModel.updateLanguageAndVoice(next, viewModel.currentVoice())
                            }
                        )
                    }
                }

                // When idle on Home, tuck Voice/Chat Controls, Quick Questions & Emotion Chips cleanly below the cards
                if (!showActiveDock) {
                    item(key = "home_voice_chat_dock") {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = neonGlassFill,
                            border = BorderStroke(1.dp, neonBorder.copy(alpha = 0.48f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_voice_chat_dock")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SathiVoiceOrbBar(
                                    listening = voiceState.listening,
                                    speaking = voiceState.speaking,
                                    liveActive = voiceState.liveSessionActive,
                                    muted = voiceState.muted,
                                    thinking = isThinking,
                                    micConflictDetected = voiceState.micConflictDetected,
                                    autoVoiceEnabled = localSettings.autoVoiceEnabled,
                                    mood = activeMood,
                                    language = language,
                                    orbStyle = localSettings.orbStyle,
                                    reduceMotion = localSettings.reduceMotion || localSettings.batterySaver,
                                    animationStyle = localSettings.animationStyle,
                                    onOrbClick = handleMicTap,
                                    onToggleAutoVoice = { viewModel.setAutoVoiceEnabled(!localSettings.autoVoiceEnabled) },
                                    onInterruptAndSpeak = { viewModel.interruptSpeakingAndListen() },
                                    onToggleMute = { viewModel.toggleLiveMute() },
                                    onOpenMedia = { showMediaSheet = true },
                                    onQuickCamera = {
                                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                                        MainActivity.suppressNextAutoVirtualWindow()
                                        if (granted) homeCameraLauncher.launch(null)
                                        else homeCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                    },
                                    onStopLive = { viewModel.stopLiveVoiceSession() }
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FilledTonalIconButton(
                                        onClick = { showMediaSheet = true },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("attach_media_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = if (language == SathiLanguage.BN) "ছবি বা ভিডিও আপলোড করুন" else "Upload photo or video"
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    OutlinedTextField(
                                        value = typedInput,
                                        onValueChange = { typedInput = it },
                                        placeholder = {
                                            Text(
                                                if (language == SathiLanguage.BN) "সাথীকে জিজ্ঞাসা করুন..."
                                                else "Ask Sathi..."
                                            )
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(24.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("chat_text_input")
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    FilledIconButton(
                                        onClick = {
                                            val toSend = typedInput.trim()
                                            if (toSend.isNotEmpty()) {
                                                typedInput = ""
                                                viewModel.sendUserMessage(toSend, speakReply = true)
                                            }
                                        },
                                        enabled = typedInput.isNotBlank() && !isThinking,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("send_text_button")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message")
                                    }
                                }
                            }
                        }
                    }

                    item(key = "home_quick_shortcuts_and_mood") {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("top_quick_questions_row")
                            ) {
                                items(topQuickQuestions) { prompt ->
                                    AssistChip(
                                        onClick = { viewModel.sendUserMessage(prompt, speakReply = true) },
                                        label = { Text(prompt, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = neonGlassFill,
                                            labelColor = MaterialTheme.colorScheme.onSurface
                                        ),
                                        border = AssistChipDefaults.assistChipBorder(
                                            enabled = true,
                                            borderColor = neonBorder.copy(alpha = 0.45f)
                                        )
                                    )
                                }
                            }

                            SathiEmojiMoodBar(
                                selectedEmotion = selectedEmotion,
                                language = language,
                                onSelectEmotion = { emotion -> viewModel.selectUserEmotion(emotion) }
                            )
                        }
                    }
                }

                // Scrollable Companion Hub, Quick Actions, Tasks, News & Daily Challenge
                item(key = "home_companion_hub") {
                    SathiCompanionHubSection(
                        language = language,
                        userProfile = profile,
                        localSettings = localSettings,
                        todayTasks = localSettings.todayTasks,
                        todayHeadlines = todayHeadlines,
                        batteryPercent = batteryPercent,
                        errorBoxEntries = errorBoxEntries,
                        backgroundSyncBusy = backgroundSyncBusy,
                        dailyStreak = localSettings.dailyStreakCount,
                        persistentNotif = localSettings.persistentNotificationEnabled,
                        onOpenLive = onOpenLive,
                        onOpenMemory = onOpenMemory,
                        onOpenHistory = { scope.launch { drawerState.open() } },
                        onOpenSettings = onOpenSettings,
                        onOpenThemes = onOpenThemes,
                        onToggleNotif = { viewModel.setPersistentNotificationEnabled(!localSettings.persistentNotificationEnabled) },
                        onRunPrompt = { prompt -> viewModel.sendUserMessage(prompt, speakReply = true) },
                        onOpenDeepResearch = { viewModel.openDeepResearchPanel(todayHeadlines) },
                        onTriggerSos = { viewModel.triggerEmergencySos() },
                        onAddTask = { viewModel.addTodayTask(it) },
                        onToggleTask = { viewModel.toggleTodayTask(it) },
                        onDeleteTask = { viewModel.deleteTodayTask(it) },
                        onToggleProfileEnable = { viewModel.setUserProfileEnabled(it) },
                        onOpenProfileSheet = { showUserProfileSheet = true },
                        onToggleBackgroundEnable = { viewModel.setBackgroundAssistantEnabled(it) },
                        onToggleAnimatedBg = { viewModel.setAnimatedBackgroundEnabled(it) },
                        onRunBackgroundUpdate = { viewModel.runBackgroundUpdateNow(context) },
                        onScanErrors = { viewModel.runErrorBoxDiagnostics(context) },
                        onClearErrors = { viewModel.clearErrorBox() },
                        onDismissError = { viewModel.dismissErrorEntry(it) },
                        onCopyError = { errTxt -> clipboard.setText(AnnotatedString(errTxt)) }
                    )
                }
            }
        }

        // Active Screen Share Control Pill
        AnimatedVisibility(visible = screenSharing || screenReaderActive) {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            Icons.AutoMirrored.Filled.ScreenShare,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (language == SathiLanguage.BN) {
                                if (screenSharing) "লাইভ স্ক্রিন শেয়ার চালু" else "স্ক্রিন ডাটা রিডার চালু"
                            } else {
                                if (screenSharing) "Screen Share Active" else "Screen Reader Active"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    AssistChip(
                        onClick = {
                            val q = typedInput.trim()
                            typedInput = ""
                            viewModel.analyzeSharedScreen(q)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(if (language == SathiLanguage.BN) "স্ক্রিন দেখো" else "Inspect") },
                        modifier = Modifier.testTag("analyze_screen_button")
                    )
                    if (screenSharing) {
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = { SathiScreenShareService.stopService(context) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Stop Screen Share",
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }
        }

        // Pin Voice Orb + Chat Input at Bottom ONLY during active conversation / live voice / thinking
        if (showActiveDock) {
            SathiVoiceOrbBar(
                listening = voiceState.listening,
                speaking = voiceState.speaking,
                liveActive = voiceState.liveSessionActive,
                muted = voiceState.muted,
                thinking = isThinking,
                micConflictDetected = voiceState.micConflictDetected,
                autoVoiceEnabled = localSettings.autoVoiceEnabled,
                mood = activeMood,
                language = language,
                orbStyle = localSettings.orbStyle,
                reduceMotion = localSettings.reduceMotion || localSettings.batterySaver,
                animationStyle = localSettings.animationStyle,
                onOrbClick = handleMicTap,
                onToggleAutoVoice = { viewModel.setAutoVoiceEnabled(!localSettings.autoVoiceEnabled) },
                onInterruptAndSpeak = { viewModel.interruptSpeakingAndListen() },
                onToggleMute = { viewModel.toggleLiveMute() },
                onOpenMedia = { showMediaSheet = true },
                onQuickCamera = {
                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                    MainActivity.suppressNextAutoVirtualWindow()
                    if (granted) homeCameraLauncher.launch(null)
                    else homeCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                },
                onStopLive = { viewModel.stopLiveVoiceSession() }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = { showMediaSheet = true },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("attach_media_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = if (language == SathiLanguage.BN) "ছবি বা ভিডিও আপলোড করুন" else "Upload photo or video"
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = typedInput,
                    onValueChange = { typedInput = it },
                    placeholder = {
                        Text(
                            if (language == SathiLanguage.BN) "সাথীকে জিজ্ঞাসা করুন..."
                            else "Ask Sathi..."
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_text_input")
                )
                Spacer(modifier = Modifier.width(8.dp))
                FilledIconButton(
                    onClick = {
                        val toSend = typedInput.trim()
                        if (toSend.isNotEmpty()) {
                            typedInput = ""
                            viewModel.sendUserMessage(toSend, speakReply = true)
                        }
                    },
                    enabled = typedInput.isNotBlank() && !isThinking,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("send_text_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message")
                }
            }
        }
        }
    }
}

fun toggleFloatingOverlay(
    context: Context,
    currentlyRunning: Boolean,
    onNeedPermission: () -> Unit
) {
    if (currentlyRunning) {
        context.startService(
            Intent(context, SathiFloatingService::class.java).apply {
                action = SathiFloatingService.ACTION_STOP
            }
        )
    } else if (!Settings.canDrawOverlays(context)) {
        onNeedPermission()
    } else {
        val intent = Intent(context, SathiFloatingService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }
}

@Composable
private fun SathiHistoryDrawerSheet(
    sessions: List<ChatSession>,
    activeSessionId: String?,
    language: SathiLanguage,
    floatingRunning: Boolean,
    onNewChat: () -> Unit,
    onSelectSession: (ChatSession) -> Unit,
    onTogglePin: (ChatSession) -> Unit,
    onDeleteSession: (ChatSession) -> Unit,
    onToggleFloating: () -> Unit
) {
    val pinned = sessions.filter { it.isPinned }
    val recent = sessions.filter { !it.isPinned }

    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (language == SathiLanguage.BN) "সাথী এআই • কথোপকথন" else "Sathi AI Chats",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onNewChat,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("drawer_new_chat_button")
            ) {
                Icon(Icons.Default.EditNote, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (language == SathiLanguage.BN) "নতুন কথোপকথন শুরু করুন" else "Start New Chat")
            }

            OutlinedButton(
                onClick = onToggleFloating,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.BubbleChart, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (language == SathiLanguage.BN) {
                        if (floatingRunning) "ভাসমান বাবল বন্ধ করুন" else "ভাসমান বাবল চালু করুন"
                    } else {
                        if (floatingRunning) "Turn Off Floating Orb" else "Enable Floating Orb"
                    }
                )
            }
        }

        HorizontalDivider()

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (pinned.isNotEmpty()) {
                item {
                    Text(
                        text = if (language == SathiLanguage.BN) "চিহ্নিত কথোপকথন" else "Pinned Chats",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                items(pinned, key = { "pin_${it.id}" }) { session ->
                    DrawerSessionRow(
                        session = session,
                        selected = session.id == activeSessionId,
                        onSelect = { onSelectSession(session) },
                        onTogglePin = { onTogglePin(session) },
                        onDelete = { onDeleteSession(session) }
                    )
                }
            }

            item {
                Text(
                    text = if (language == SathiLanguage.BN) "সাম্প্রতিক চ্যাট" else "Recent Chats",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }

            if (recent.isEmpty() && pinned.isEmpty()) {
                item {
                    Text(
                        text = if (language == SathiLanguage.BN) {
                            "এখনও কোনো সংরক্ষিত চ্যাট নেই। কথা বললেই এখানে যুক্ত হবে।"
                        } else {
                            "No saved chats yet. Start talking to save conversations here."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                items(recent, key = { "rec_${it.id}" }) { session ->
                    DrawerSessionRow(
                        session = session,
                        selected = session.id == activeSessionId,
                        onSelect = { onSelectSession(session) },
                        onTogglePin = { onTogglePin(session) },
                        onDelete = { onDeleteSession(session) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerSessionRow(
    session: ChatSession,
    selected: Boolean,
    onSelect: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit
) {
    NavigationDrawerItem(
        selected = selected,
        onClick = onSelect,
        icon = {
            Icon(
                imageVector = if (session.isPinned) Icons.Default.Bookmark else Icons.Default.ChatBubbleOutline,
                contentDescription = null
            )
        },
        label = {
            Text(
                text = session.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        badge = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onTogglePin,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (session.isPinned) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Pin chat",
                        modifier = Modifier.size(18.dp),
                        tint = if (session.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete chat",
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
        )
    )
}

@Composable
private fun SathiEmojiMoodBar(
    selectedEmotion: UserEmotion?,
    language: SathiLanguage,
    onSelectEmotion: (UserEmotion) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(UserEmotion.entries, key = { it.code }) { emotion ->
            val selected = selectedEmotion == emotion
            FilterChip(
                selected = selected,
                onClick = { onSelectEmotion(emotion) },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("emotion_chip_${emotion.code}"),
                label = {
                    val labelText = if (language == SathiLanguage.BN) emotion.labelBn else emotion.labelEn
                    Text("${emotion.emoji} $labelText", maxLines = 1)
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}

@Composable
private fun SathiVoiceOrbBar(
    listening: Boolean,
    speaking: Boolean,
    liveActive: Boolean,
    muted: Boolean,
    thinking: Boolean,
    micConflictDetected: Boolean,
    autoVoiceEnabled: Boolean,
    mood: SathiMood,
    language: SathiLanguage,
    orbStyle: SathiOrbStyle,
    reduceMotion: Boolean,
    animationStyle: SathiAnimationStyle,
    onOrbClick: () -> Unit,
    onToggleAutoVoice: () -> Unit,
    onInterruptAndSpeak: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenMedia: () -> Unit,
    onQuickCamera: () -> Unit,
    onStopLive: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "orb_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if ((listening && !muted) || speaking || liveActive) 1.24f else 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (listening || speaking) 620 else 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val statusAccentColor = when {
        muted -> MaterialTheme.colorScheme.outline
        speaking -> SathiSpeakingOrbTeal
        listening -> SathiListeningOrbPink
        else -> SathiIdleOrbRose
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (liveActive) {
            // Gemini-Live Style Floating Pill Control Bar with Circular Dancing Orb
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                tonalElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    FilledTonalIconButton(
                        onClick = onOpenMedia,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Share media or screen")
                    }

                    FilterChip(
                        selected = autoVoiceEnabled,
                        onClick = onToggleAutoVoice,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("auto_voice_toggle_button"),
                        label = {
                            Text(
                                if (language == SathiLanguage.BN) {
                                    if (autoVoiceEnabled) "অটো ON" else "অটো OFF"
                                } else {
                                    if (autoVoiceEnabled) "Auto ON" else "Auto OFF"
                                },
                                maxLines = 1
                            )
                        }
                    )

                    DancingVoiceOrb(
                        listening = listening,
                        speaking = speaking,
                        thinking = thinking,
                        muted = muted,
                        liveActive = liveActive,
                        onClick = onOrbClick,
                        orbSize = 54.dp,
                        buttonTestTag = "mic_button",
                        orbStyle = orbStyle,
                        reduceMotion = reduceMotion,
                        animationStyle = animationStyle
                    )

                    FilledTonalIconButton(
                        onClick = onToggleMute,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("mute_live_mic_button"),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = if (muted) {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            }
                        )
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (muted) Icons.Default.Mic else Icons.Default.MicOff,
                                contentDescription = if (muted) "Unmute microphone" else "Mute microphone",
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (muted) {
                                    if (language == SathiLanguage.BN) "চালু" else "Unmute"
                                } else {
                                    if (language == SathiLanguage.BN) "মিউট" else "Mute"
                                },
                                fontSize = 9.sp,
                                lineHeight = 10.sp,
                                maxLines = 1
                            )
                        }
                    }

                    FilledIconButton(
                        onClick = onStopLive,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("end_live_button"),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "End Live")
                    }
                }
            }
        } else {
            // Center Circular Dancing Voice Orb + Side Auto-Voice ON/OFF Toggle + Instant Thamo Interrupt / Quick Camera
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (speaking) {
                    AssistChip(
                        onClick = onInterruptAndSpeak,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("interrupt_speaking_button"),
                        leadingIcon = {
                            Icon(
                                Icons.Default.Stop,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = {
                            Text(
                                if (language == SathiLanguage.BN) "থামো" else "Stop",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    )
                } else {
                    FilledTonalIconButton(
                        onClick = onQuickCamera,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Default.CameraAlt,
                            contentDescription = if (language == SathiLanguage.BN) "ক্যামেরা" else "Camera"
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                DancingVoiceOrb(
                    listening = listening,
                    speaking = speaking,
                    thinking = thinking,
                    muted = muted,
                    liveActive = liveActive,
                    onClick = onOrbClick,
                    orbSize = 64.dp,
                    buttonTestTag = "mic_button",
                    orbStyle = orbStyle,
                    reduceMotion = reduceMotion,
                    animationStyle = animationStyle
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Prominent Auto-Voice ON / OFF Toggle right beside the center button
                FilterChip(
                    selected = autoVoiceEnabled,
                    onClick = onToggleAutoVoice,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("auto_voice_toggle_button"),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.RecordVoiceOver,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            if (language == SathiLanguage.BN) {
                                if (autoVoiceEnabled) "অটো ভয়েস ON" else "অটো ভয়েস OFF"
                            } else {
                                if (autoVoiceEnabled) "Auto Voice ON" else "Auto Voice OFF"
                            },
                            maxLines = 1
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }

        val statusLabel = when {
            micConflictDetected -> if (language == SathiLanguage.BN) {
                "স্ক্রিন রেকর্ডার মাইক ধরে রেখেছে — আবার চেষ্টা করছি, বা নিচে লিখুন"
            } else {
                "Screen Recorder holds the mic — retrying, or type below"
            }
            thinking -> if (language == SathiLanguage.BN) "সাথী ভাবছে..." else "Sathi is thinking..."
            muted && liveActive -> if (language == SathiLanguage.BN) "মাইক মিউট আছে • চালু করতে মাইক চাপুন" else "Mic muted • Tap mic to unmute"
            speaking && liveActive -> if (language == SathiLanguage.BN) "বলছে — কথা বললেই থেমে শুনবে" else "Speaking — talk anytime to interrupt"
            speaking -> if (language == SathiLanguage.BN) "সাথী এআই বলছে — 'থামো' চাপুন বা নতুন কথা বলুন" else "Sathi AI speaking — tap Stop to interrupt"
            listening && autoVoiceEnabled -> if (language == SathiLanguage.BN) "হ্যান্ডস-ফ্রি শুনছে... অনর্গল বলুন" else "Hands-free listening... speak freely"
            listening -> if (language == SathiLanguage.BN) "শুনছি... বলুন" else "Listening... speak now"
            else -> if (language == SathiLanguage.BN) {
                if (autoVoiceEnabled) "মাঝের গোল বাটনে একবার চাপুন — অটোমেটিক চলবে"
                else "অটো ভয়েস OFF — প্রতিবার ট্যাপে শুনবে"
            } else {
                if (autoVoiceEnabled) "Tap center orb once — conversation flows automatically"
                else "Auto Voice OFF — tap orb for single turn"
            }
        }

        Text(
            text = statusLabel,
            style = MaterialTheme.typography.labelMedium,
            color = statusAccentColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ChatBubbleCard(
    message: ChatMessage,
    displayedText: String,
    language: SathiLanguage,
    onSpeak: () -> Unit,
    onCopy: () -> Unit,
    onReact: (Int) -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenDeepResearch: (List<WebSource>) -> Unit = {},
    onSaveImage: (android.graphics.Bitmap) -> Unit = {},
    onShareImage: (android.graphics.Bitmap) -> Unit = {}
) {
    val isUser = message.isUser
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Card(
            modifier = Modifier.widthIn(max = 336.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = if (isUser) 0.dp else 2.dp),
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (isUser) 20.dp else 6.dp,
                bottomEnd = if (isUser) 6.dp else 20.dp
            )
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                if (!isUser) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val moodLabel = if (language == SathiLanguage.BN) message.mood.labelBn else message.mood.labelEn
                        Text(
                            text = if (message.isOfflineReply) "সাথী এআই • অফলাইন" else "সাথী এআই • $moodLabel",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        IconButton(
                            onClick = onSpeak,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Replay voice",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                message.mediaThumbnail?.let { thumb ->
                    Column(modifier = Modifier.padding(bottom = 8.dp)) {
                        Box {
                            Image(
                                bitmap = thumb.asImageBitmap(),
                                contentDescription = message.mediaBadge ?: "Attached media",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(165.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                            if (!message.mediaBadge.isNullOrBlank()) {
                                Surface(
                                    color = Color.Black.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = message.mediaBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onSaveImage(thumb) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("save_image_button")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (language == SathiLanguage.BN) "ডাউনলোড করুন" else "Download",
                                    maxLines = 1
                                )
                            }
                            OutlinedButton(
                                onClick = { onShareImage(thumb) },
                                modifier = Modifier.testTag("share_image_button")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (language == SathiLanguage.BN) "শেয়ার" else "Share")
                            }
                        }
                    }
                }

                Text(
                    text = displayedText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )

                if (!message.actionLabel.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "✓ ${message.actionLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (message.sources.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (language == SathiLanguage.BN) "তথ্যসূত্র:" else "Sources:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        AssistChip(
                            onClick = { onOpenDeepResearch(message.sources) },
                            leadingIcon = {
                                Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(15.dp))
                            },
                            label = {
                                Text(
                                    text = if (language == SathiLanguage.BN) {
                                        "ডিপ রিসার্চ (${message.sources.size})"
                                    } else {
                                        "Deep Research (${message.sources.size})"
                                    },
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.testTag("open_deep_research_button")
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    message.sources.forEach { src ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable { onOpenUrl(src.url) }
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = src.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (src.snippet.isNotBlank()) {
                                        Text(
                                            text = src.snippet,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = "Open source link",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                if (!isUser) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onReact(1) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (message.reaction == 1) Icons.Default.ThumbUp else Icons.Default.ThumbUpOffAlt,
                                contentDescription = "Like response",
                                modifier = Modifier.size(18.dp),
                                tint = if (message.reaction == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { onReact(-1) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (message.reaction == -1) Icons.Default.ThumbDown else Icons.Default.ThumbDownOffAlt,
                                contentDescription = "Dislike response",
                                modifier = Modifier.size(18.dp),
                                tint = if (message.reaction == -1) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onCopy,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy response",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onSpeak,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Speak aloud",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CenterSathiAiLogo(
    isProminent: Boolean,
    isActive: Boolean,
    orbStyle: com.example.core.SathiOrbStyle = com.example.core.SathiOrbStyle.ORBIT_BLUE,
    orbState: OrbPreviewState = OrbPreviewState.IDLE,
    reduceMotion: Boolean,
    language: SathiLanguage,
    availableHeight: androidx.compose.ui.unit.Dp = 240.dp,
    onOrbClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val targetAlpha = if (isProminent) 0.99f else 0.16f
    val animatedAlpha by animateFloatAsState(
        targetValue = targetAlpha,
        animationSpec = tween(durationMillis = 450),
        label = "center_logo_alpha"
    )
    val transition = rememberInfiniteTransition(label = "center_logo_pulse")
    val pulseScale by transition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isActive) 1.06f else 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActive) 950 else 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "center_logo_scale"
    )

    val outerSize = when {
        availableHeight < 150.dp -> 108.dp
        availableHeight < 210.dp -> 154.dp
        else -> 208.dp
    }
    val innerSize = outerSize * 0.44f
    val showSubtitle = isProminent && availableHeight >= 160.dp

    Column(
        modifier = modifier
            .alpha(animatedAlpha)
            .testTag("center_ai_logo"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(outerSize)
                .graphicsLayer {
                    val s = if (reduceMotion) 1f else pulseScale
                    scaleX = s
                    scaleY = s
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .clickable(enabled = isProminent, onClick = onOrbClick),
                contentAlignment = Alignment.Center
            ) {
                SathiStyledOrbCanvas(
                    style = orbStyle,
                    orbState = orbState,
                    reduceMotion = reduceMotion,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // User's preserved Sathi AI character badge harmonized inside selected theme orb
            Surface(
                modifier = Modifier
                    .size(innerSize)
                    .border(
                        width = 1.8.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(orbStyle.primaryColorHex),
                                Color.White.copy(alpha = 0.85f),
                                Color(orbStyle.accentColorHex)
                            )
                        ),
                        shape = CircleShape
                    ),
                shape = CircleShape,
                shadowElevation = if (isProminent) 10.dp else 0.dp,
                color = Color.Transparent
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_sathi_ai_logo),
                    contentDescription = if (language == SathiLanguage.BN) "সাথী এআই লোগো" else "Sathi AI Logo",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .alpha(0.88f),
                    contentScale = ContentScale.Crop
                )
            }

            // Voice mouth engine remains active without showing a mouth bar over the selected theme orb
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(2.dp)
                    .alpha(0.01f)
                    .testTag("center_idle_mouth_wave")
            )
        }
    }
}

@Composable
private fun SathiLiveWeatherGlassCard(
    weather: LiveWeatherInfo?,
    isLoading: Boolean,
    isOffline: Boolean,
    language: SathiLanguage,
    onRefresh: () -> Unit
) {
    val neonBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.52f)
    val cardBg = MaterialTheme.colorScheme.surface.copy(alpha = 0.84f)
    val weatherIcon = when (weather?.weatherCode) {
        0 -> Icons.Default.WbSunny
        1, 2, 3, 45, 48 -> Icons.Default.WbCloudy
        51, 53, 55, 61, 63, 65, 80, 81, 82 -> Icons.Default.WaterDrop
        95, 96, 99 -> Icons.Default.Thunderstorm
        71, 73, 75 -> Icons.Default.AcUnit
        else -> Icons.Default.WbSunny
    }

    Card(
        onClick = onRefresh,
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.2.dp, neonBorder),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("live_weather_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Text(
                text = if (weather != null) "${weather.tempCelsius.toInt()}°C" else "--°C",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = if (weather != null) {
                        val cond = if (language == SathiLanguage.BN) weather.conditionBn else weather.conditionEn
                        "$cond • ${weather.cityDisplay}"
                    } else if (isLoading) {
                        if (language == SathiLanguage.BN) "লাইভ আবহাওয়া লোড হচ্ছে..." else "Fetching live weather..."
                    } else if (isOffline) {
                        if (language == SathiLanguage.BN) "অফলাইন • আবহাওয়া আপডেটে ট্যাপ করুন" else "Offline • Tap to refresh weather"
                    } else {
                        if (language == SathiLanguage.BN) "লাইভ আবহাওয়া জানতে ট্যাপ করুন" else "Tap to load live weather"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (weather != null) {
                        val feels = weather.feelsLikeCelsius.toInt()
                        val hi = weather.tempMaxCelsius?.toInt()?.let { " • H $it°" }.orEmpty()
                        val lo = weather.tempMinCelsius?.toInt()?.let { " L $it°" }.orEmpty()
                        if (language == SathiLanguage.BN) {
                            "অনুভূত $feels°$hi$lo • আর্দ্রতা ${weather.humidityPercent}%"
                        } else {
                            "Feels $feels°$hi$lo • ${weather.humidityPercent}% humidity"
                        }
                    } else {
                        if (language == SathiLanguage.BN) "ঢাকা, বাংলাদেশ • Open-Meteo লাইভ" else "Dhaka, Bangladesh • Open-Meteo Live"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Icon(
                    imageVector = weatherIcon,
                    contentDescription = "Weather status",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun SathiThreeQuickCardsRow(
    language: SathiLanguage,
    screenSharing: Boolean,
    onScreenCardClick: () -> Unit,
    onMemoriesCardClick: () -> Unit,
    onLanguageCardClick: () -> Unit
) {
    val neonBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.48f)
    val cardBg = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quick_feature_cards_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            onClick = onScreenCardClick,
            shape = RoundedCornerShape(16.dp),
            color = cardBg,
            border = BorderStroke(1.dp, if (screenSharing) MaterialTheme.colorScheme.tertiary else neonBorder),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 60.dp)
                .testTag("screen_quick_card")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (screenSharing) Icons.AutoMirrored.Filled.StopScreenShare else Icons.AutoMirrored.Filled.ScreenShare,
                    contentDescription = "Screen share",
                    tint = if (screenSharing) MaterialTheme.colorScheme.error else Color(0xFF34D399),
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = if (language == SathiLanguage.BN) "স্ক্রিন" else "Screen",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = if (screenSharing) {
                            if (language == SathiLanguage.BN) "চালু আছে" else "Sharing"
                        } else {
                            if (language == SathiLanguage.BN) "শেয়ার" else "Share screen"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Surface(
            onClick = onMemoriesCardClick,
            shape = RoundedCornerShape(16.dp),
            color = cardBg,
            border = BorderStroke(1.dp, neonBorder),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 60.dp)
                .testTag("memories_quick_card")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Psychology,
                    contentDescription = "Memories",
                    tint = Color(0xFF2DD4BF),
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = if (language == SathiLanguage.BN) "স্মৃতি" else "Memories",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = if (language == SathiLanguage.BN) "রিকল কোর" else "Recall Core",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Surface(
            onClick = onLanguageCardClick,
            shape = RoundedCornerShape(16.dp),
            color = cardBg,
            border = BorderStroke(1.dp, neonBorder),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 60.dp)
                .testTag("language_quick_card")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Public,
                    contentDescription = "Language",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = if (language == SathiLanguage.BN) "ভাষা" else "Language",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = if (language == SathiLanguage.BN) "বাংলা • EN" else "English • অটো",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SathiCompanionHubSection(
    language: SathiLanguage,
    userProfile: UserProfile?,
    localSettings: LocalSettingsState,
    todayTasks: List<SathiTaskItem>,
    todayHeadlines: List<WebSource>,
    batteryPercent: Int?,
    errorBoxEntries: List<SathiErrorEntry>,
    backgroundSyncBusy: Boolean,
    dailyStreak: Int,
    persistentNotif: Boolean,
    onOpenLive: () -> Unit,
    onOpenMemory: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenThemes: () -> Unit,
    onToggleNotif: () -> Unit,
    onRunPrompt: (String) -> Unit,
    onOpenDeepResearch: () -> Unit,
    onTriggerSos: () -> Unit,
    onAddTask: (String) -> Unit,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onToggleProfileEnable: (Boolean) -> Unit,
    onOpenProfileSheet: () -> Unit,
    onToggleBackgroundEnable: (Boolean) -> Unit,
    onToggleAnimatedBg: (Boolean) -> Unit,
    onRunBackgroundUpdate: () -> Unit,
    onScanErrors: () -> Unit,
    onClearErrors: () -> Unit,
    onDismissError: (String) -> Unit,
    onCopyError: (String) -> Unit
) {
    var taskInput by remember { mutableStateOf("") }
    val pendingTasksCount = todayTasks.count { !it.completed }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Interactive Companion Hub Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.76f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.40f)),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_hub_card")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                val glowLineColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                ) {
                    val midX = size.width / 2f
                    val path = Path().apply {
                        moveTo(midX, 0f)
                        quadraticTo(size.width * 0.25f, size.height * 0.45f, size.width * 0.14f, size.height * 0.72f)
                        moveTo(midX, 0f)
                        quadraticTo(size.width * 0.75f, size.height * 0.45f, size.width * 0.86f, size.height * 0.72f)
                    }
                    drawPath(path, color = glowLineColor, style = Stroke(width = 3f))
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (language == SathiLanguage.BN) "সাথী কম্প্যানিয়ন হাব" else "Sathi Companion Hub",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                if (batteryPercent != null) {
                                    val isLowBat = batteryPercent <= 30
                                    Surface(
                                        color = if (isLowBat) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.testTag("hub_battery_badge")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.BatteryStd,
                                                contentDescription = null,
                                                modifier = Modifier.size(12.dp),
                                                tint = if (isLowBat) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                            Text(
                                                text = "$batteryPercent%",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isLowBat) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = if (language == SathiLanguage.BN) {
                                    "স্ট্রিক 🔥 $dailyStreak দিন • কথা বলতে অরবে ট্যাপ করুন"
                                } else {
                                    "Streak 🔥 ${dailyStreak}d • Tap the orb to talk to Sathi"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        AssistChip(
                            onClick = onToggleNotif,
                            leadingIcon = {
                                Icon(
                                    imageVector = if (persistentNotif) Icons.Default.Notifications else Icons.Default.NotificationsOff,
                                    contentDescription = "Quick Notification Toggle",
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = if (persistentNotif) {
                                        if (language == SathiLanguage.BN) "প্যানেল চালু" else "Pin ON"
                                    } else {
                                        if (language == SathiLanguage.BN) "পিন" else "Pin"
                                    },
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.testTag("hub_notification_toggle")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HubShortcutPill(
                            label = if (language == SathiLanguage.BN) "লাইভ চ্যাট" else "Live",
                            icon = Icons.Default.GraphicEq,
                            onClick = onOpenLive,
                            modifier = Modifier.weight(1f)
                        )
                        HubShortcutPill(
                            label = if (language == SathiLanguage.BN) "স্মৃতি" else "Memory",
                            icon = Icons.Default.Psychology,
                            onClick = onOpenMemory,
                            modifier = Modifier.weight(1f)
                        )
                        HubShortcutPill(
                            label = if (language == SathiLanguage.BN) "হিস্ট্রি" else "History",
                            icon = Icons.Default.History,
                            onClick = onOpenHistory,
                            modifier = Modifier.weight(1f)
                        )
                        HubShortcutPill(
                            label = if (language == SathiLanguage.BN) "কন্ট্রোল" else "Controls",
                            icon = Icons.Default.Settings,
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hub_controls_pill")
                        )
                    }
                }
            }
        }

        // 2. Quick Actions Row
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = if (language == SathiLanguage.BN) "দ্রুত কাজ (Quick actions)" else "Quick actions",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("home_quick_actions_row")
            ) {
                item {
                    AssistChip(
                        onClick = onOpenLive,
                        leadingIcon = { Icon(Icons.Default.GraphicEq, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(if (language == SathiLanguage.BN) "লাইভ কথা" else "Live Voice") }
                    )
                }
                item {
                    AssistChip(
                        onClick = { onRunPrompt(if (language == SathiLanguage.BN) "আমার মর্নিং ব্রিফিং রেডি করো" else "Prepare my morning briefing") },
                        leadingIcon = { Icon(Icons.Default.WbSunny, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(if (language == SathiLanguage.BN) "মর্নিং ব্রিফিং" else "Morning Briefing") },
                        modifier = Modifier.testTag("quick_action_morning_briefing")
                    )
                }
                item {
                    AssistChip(
                        onClick = { onRunPrompt(if (language == SathiLanguage.BN) "সকাল ৭টায় অ্যালার্ম দাও" else "Set alarm for 7:00") },
                        leadingIcon = { Icon(Icons.Default.Alarm, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(if (language == SathiLanguage.BN) "অ্যালার্ম" else "Set Alarm") }
                    )
                }
                item {
                    AssistChip(
                        onClick = { onRunPrompt(if (language == SathiLanguage.BN) "ইউটিউব খোলো" else "Open YouTube") },
                        leadingIcon = { Icon(Icons.Default.VideoLibrary, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("YouTube") }
                    )
                }
                item {
                    AssistChip(
                        onClick = { onRunPrompt(if (language == SathiLanguage.BN) "হোয়াটসঅ্যাপ খোলো" else "Open WhatsApp") },
                        leadingIcon = { Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("WhatsApp") }
                    )
                }
                item {
                    AssistChip(
                        onClick = onOpenThemes,
                        leadingIcon = { Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(if (language == SathiLanguage.BN) "থিম ও অর্ব" else "Themes & Orb") }
                    )
                }
                item {
                    AssistChip(
                        onClick = onTriggerSos,
                        leadingIcon = {
                            Icon(
                                Icons.Default.Emergency,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("SOS", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("quick_action_sos")
                    )
                }
            }
        }

        // 3. Today Tasks Card with live remaining count
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("today_tasks_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.TaskAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (language == SathiLanguage.BN) "আজকের কাজ (Today Tasks)" else "Today Tasks",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        color = if (pendingTasksCount > 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("today_tasks_pending_badge")
                    ) {
                        Text(
                            text = if (pendingTasksCount > 0) {
                                if (language == SathiLanguage.BN) "$pendingTasksCount বাকি 🔥" else "$pendingTasksCount left 🔥"
                            } else {
                                if (language == SathiLanguage.BN) "সব সম্পন্ন ✓" else "All clear ✓"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (pendingTasksCount > 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = taskInput,
                        onValueChange = { taskInput = it },
                        placeholder = {
                            Text(if (language == SathiLanguage.BN) "নতুন কাজ লিখুন..." else "Add a task for today...")
                        },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("today_task_input")
                    )
                    Button(
                        onClick = {
                            if (taskInput.isNotBlank()) {
                                onAddTask(taskInput)
                                taskInput = ""
                            }
                        },
                        enabled = taskInput.isNotBlank(),
                        modifier = Modifier.testTag("add_today_task_button")
                    ) {
                        Text(if (language == SathiLanguage.BN) "যোগ" else "Add")
                    }
                }
                if (todayTasks.isEmpty()) {
                    Text(
                        text = if (language == SathiLanguage.BN) "আজকের কোনো কাজ যুক্ত নেই—নতুন কাজ যোগ করুন বস!" else "No tasks yet — add your plan for today!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    todayTasks.take(6).forEach { task ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = task.completed,
                                onCheckedChange = { onToggleTask(task.id) }
                            )
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (task.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onDeleteTask(task.id) },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete task", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // 4. Today's Headlines (Deep Research) & Daily Challenge Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                onClick = {
                    if (todayHeadlines.isNotEmpty()) {
                        onOpenDeepResearch()
                    } else {
                        onRunPrompt(if (language == SathiLanguage.BN) "আমাকে কিছু টপ নিউজ দাও" else "Give me today's top news")
                    }
                },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("today_news_card")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Newspaper, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (language == SathiLanguage.BN) "আজকের শিরোনাম" else "Today Headlines",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (todayHeadlines.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    onRunPrompt(if (language == SathiLanguage.BN) "আমাকে কিছু টপ নিউজ দাও" else "Give me today's top news")
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    Icons.Default.Refresh,
                                    contentDescription = "Refresh Headlines",
                                    modifier = Modifier.size(15.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    if (todayHeadlines.isNotEmpty()) {
                        todayHeadlines.take(2).forEach { headline ->
                            Text(
                                text = "• ${headline.title}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = if (language == SathiLanguage.BN) "ডিপ রিসার্চ প্যানেল খুলুন →" else "Open Deep Research →",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Text(
                            text = if (language == SathiLanguage.BN) "বাংলাদেশ ও বিশ্বের তাজা সংবাদ শুনতে ট্যাপ করুন" else "Tap for live news headlines",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                }
            }

            Card(
                onClick = {
                    onRunPrompt(
                        if (language == SathiLanguage.BN) "আজকের একটি মজার ধাঁধা ও নতুন ইংরেজি শব্দ শেখাও"
                        else "Give me today's word of the day and a short riddle"
                    )
                },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("daily_challenge_card")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (language == SathiLanguage.BN) "ডেইলি চ্যালেঞ্জ" else "Daily Challenge",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = if (language == SathiLanguage.BN) "আজকের শব্দ ও ব্রেইন ধাঁধা জানতে ট্যাপ করুন" else "Tap for Word of the Day & riddle",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
            }
        }

        // 5. User Profile with Enable Button + Background Update Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.80f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.34f)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("user_profile_hub_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenProfileSheet() }
                            .padding(vertical = 2.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "User Profile",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Column {
                            Text(
                                text = if (language == SathiLanguage.BN) "ইউজার প্রোফাইল" else "User Profile",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            val displayTitle = "${userProfile?.userName?.ifBlank { "বাইজিদ" } ?: "বাইজিদ"} (${localSettings.userTitle})"
                            Text(
                                text = if (localSettings.userBio.isNotBlank()) {
                                    "$displayTitle • ${localSettings.userBio}"
                                } else {
                                    displayTitle
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Button(
                        onClick = { onToggleProfileEnable(!localSettings.userProfileEnabled) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("user_profile_enable_button")
                    ) {
                        Text(
                            text = if (localSettings.userProfileEnabled) {
                                if (language == SathiLanguage.BN) "এনাবল ✓" else "Enabled ✓"
                            } else {
                                if (language == SathiLanguage.BN) "এনাবল" else "Enable"
                            },
                            maxLines = 1
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f))

                // Background Assistant & Live Background Update controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudSync,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = if (language == SathiLanguage.BN) "ব্যাকগ্রাউন্ড আপডেট ও অটো-রান" else "Background Update & Auto-Run",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (localSettings.backgroundAssistantEnabled) {
                                    if (language == SathiLanguage.BN) "চালু আছে • ভার্চুয়াল বাবল ও সিঙ্ক সক্রিয়" else "Active • Virtual orb & live sync ready"
                                } else {
                                    if (language == SathiLanguage.BN) "বন্ধ রয়েছে" else "Paused"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = localSettings.backgroundAssistantEnabled,
                        onCheckedChange = onToggleBackgroundEnable,
                        modifier = Modifier.testTag("background_update_enable_button")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = localSettings.animatedBackgroundEnabled,
                        onClick = { onToggleAnimatedBg(!localSettings.animatedBackgroundEnabled) },
                        leadingIcon = {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                        },
                        label = {
                            Text(if (language == SathiLanguage.BN) "অ্যানিমেটেড ব্যাকগ্রাউন্ড" else "Animated BG")
                        },
                        modifier = Modifier.testTag("animated_background_switch")
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    OutlinedButton(
                        onClick = onRunBackgroundUpdate,
                        enabled = !backgroundSyncBusy,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("background_sync_now_button")
                    ) {
                        if (backgroundSyncBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (language == SathiLanguage.BN) "আপডেট" else "Update")
                    }
                    TextButton(
                        onClick = onOpenProfileSheet,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("open_user_profile_sheet_button")
                    ) {
                        Text(if (language == SathiLanguage.BN) "এডিট" else "Edit")
                    }
                }
            }
        }

        // 6. Dedicated Error Box Card (Always accessible alongside Profile & Background)
        val hasErrors = errorBoxEntries.isNotEmpty()
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (hasErrors) {
                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.88f)
                } else {
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
                }
            ),
            border = BorderStroke(
                width = 1.dp,
                color = if (hasErrors) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            ),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sathi_error_box")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (hasErrors) Icons.Default.ErrorOutline else Icons.Default.CheckCircle,
                            contentDescription = "Error Box",
                            tint = if (hasErrors) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (language == SathiLanguage.BN) {
                                if (hasErrors) "এরর বক্স (${errorBoxEntries.size})" else "এরর বক্স (Error Box)"
                            } else {
                                if (hasErrors) "Error Box (${errorBoxEntries.size})" else "Error Box"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (hasErrors) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(
                            onClick = onScanErrors,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .testTag("error_box_scan_button")
                        ) {
                            Text(if (language == SathiLanguage.BN) "চেক করুন" else "Scan")
                        }
                        if (hasErrors) {
                            TextButton(
                                onClick = onClearErrors,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .testTag("error_box_clear_button")
                            ) {
                                Text(if (language == SathiLanguage.BN) "মুছুন" else "Clear")
                            }
                        }
                    }
                }

                if (!hasErrors) {
                    Text(
                        text = if (language == SathiLanguage.BN) {
                            "কোনো ত্রুটি নেই — সব সিস্টেম স্বাভাবিকভাবে চলছে ✓"
                        } else {
                            "No errors detected — all systems operating smoothly ✓"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    errorBoxEntries.take(3).forEach { entry ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.68f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${entry.title} • ${entry.source}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    Text(
                                        text = entry.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (entry.actionHint.isNotBlank()) {
                                        Text(
                                            text = entry.actionHint,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onCopyError("${entry.title}: ${entry.message}") },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = { onDismissError(entry.id) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Dismiss", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UserProfileAndBackgroundSheet(
    profile: UserProfile?,
    localSettings: LocalSettingsState,
    language: SathiLanguage,
    batteryPercent: Int?,
    errorBoxEntries: List<SathiErrorEntry>,
    backgroundSyncBusy: Boolean,
    onToggleProfileEnable: (Boolean) -> Unit,
    onSaveProfile: (String, String, String) -> Unit,
    onToggleBackgroundEnable: (Boolean) -> Unit,
    onToggleAnimatedBg: (Boolean) -> Unit,
    onRunBackgroundUpdate: () -> Unit,
    onScanErrors: () -> Unit,
    onClearErrors: () -> Unit,
    onDismissError: (String) -> Unit,
    onCopyError: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var editName by remember(profile?.userName) { mutableStateOf(profile?.userName.orEmpty()) }
    var editTitle by remember(localSettings.userTitle) { mutableStateOf(localSettings.userTitle) }
    var editBio by remember(localSettings.userBio) { mutableStateOf(localSettings.userBio) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("user_profile_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text(
                            text = if (language == SathiLanguage.BN) "ইউজার প্রোফাইল ও ব্যাকগ্রাউন্ড" else "User Profile & Background",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${profile?.email?.ifBlank { "Sathi User" } ?: "Sathi User"}${if (batteryPercent != null) " • 🔋 $batteryPercent%" else ""}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Button(
                    onClick = { onToggleProfileEnable(!localSettings.userProfileEnabled) },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("sheet_profile_enable_button")
                ) {
                    Text(
                        if (localSettings.userProfileEnabled) {
                            if (language == SathiLanguage.BN) "এনাবল ✓" else "Enabled ✓"
                        } else {
                            if (language == SathiLanguage.BN) "এনাবল করুন" else "Enable"
                        }
                    )
                }
            }

            OutlinedTextField(
                value = editName,
                onValueChange = { editName = it },
                label = { Text(if (language == SathiLanguage.BN) "আপনার নাম" else "Your Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = editTitle,
                onValueChange = { editTitle = it },
                label = { Text(if (language == SathiLanguage.BN) "ডাকনাম / উপাধি (যেমন: বস)" else "Preferred Title (e.g. Boss)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = editBio,
                onValueChange = { editBio = it },
                label = { Text(if (language == SathiLanguage.BN) "আপনার কাজ / পরিচিতি" else "Bio / Role") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { onSaveProfile(editName, editTitle, editBio) },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("save_user_profile_button")
            ) {
                Text(if (language == SathiLanguage.BN) "প্রোফাইল সংরক্ষণ করুন" else "Save Profile")
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (language == SathiLanguage.BN) "ব্যাকগ্রাউন্ড অ্যাসিস্ট্যান্ট এনাবল" else "Enable Background Assistant",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (language == SathiLanguage.BN) "ব্যাকগ্রাউন্ডে ভার্চুয়াল বাবল ও অটো সিঙ্ক চালু রাখুন" else "Keep virtual orb and live background sync active",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = localSettings.backgroundAssistantEnabled,
                    onCheckedChange = onToggleBackgroundEnable
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (language == SathiLanguage.BN) "অ্যানিমেটেড কসমিক ব্যাকগ্রাউন্ড" else "Animated Cosmic Background",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (language == SathiLanguage.BN) "অ্যাপের পেছনে আধুনিক অরোরা ও তারার আবহ" else "Ambient aurora glow and starfield behind UI",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = localSettings.animatedBackgroundEnabled,
                    onCheckedChange = onToggleAnimatedBg
                )
            }

            OutlinedButton(
                onClick = onRunBackgroundUpdate,
                enabled = !backgroundSyncBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Default.CloudSync, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (language == SathiLanguage.BN) "ব্যাকগ্রাউন্ড এখনই আপডেট করুন" else "Run Background Update Now")
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (language == SathiLanguage.BN) "এরর বক্স (${errorBoxEntries.size})" else "Error Box (${errorBoxEntries.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (errorBoxEntries.isNotEmpty()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = onScanErrors) {
                        Text(if (language == SathiLanguage.BN) "সিস্টেম চেক" else "Scan")
                    }
                    if (errorBoxEntries.isNotEmpty()) {
                        TextButton(onClick = onClearErrors) {
                            Text(if (language == SathiLanguage.BN) "সব মুছুন" else "Clear")
                        }
                    }
                }
            }
            if (errorBoxEntries.isEmpty()) {
                Text(
                    text = if (language == SathiLanguage.BN) "কোনো এরর নেই ✓" else "No errors ✓",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                errorBoxEntries.take(5).forEach { entry ->
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                                Text(entry.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                            IconButton(onClick = { onCopyError("${entry.title}: ${entry.message}") }, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(16.dp))
                            }
                            IconButton(onClick = { onDismissError(entry.id) }, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeepResearchResultsSheet(
    sources: List<WebSource>,
    language: SathiLanguage,
    onOpenUrl: (String) -> Unit,
    onAskMore: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("deep_research_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = if (language == SathiLanguage.BN) "Deep Research ফলাফল" else "Deep Research Results",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (language == SathiLanguage.BN) {
                                "লাইভ সার্চ থেকে ${sources.size}টি বিশ্বস্ত উৎস"
                            } else {
                                "${sources.size} verified live sources"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("close_deep_research_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close Deep Research")
                }
            }

            HorizontalDivider()

            sources.forEach { src ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = src.url.isNotBlank()) { onOpenUrl(src.url) }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = src.title.ifBlank { src.url },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (src.snippet.isNotBlank()) {
                            Text(
                                text = src.snippet,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (src.url.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = src.url,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF10B981),
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = "Open link",
                                    modifier = Modifier.size(14.dp),
                                    tint = Color(0xFF10B981)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = { onAskMore(src.title.ifBlank { src.url }) },
                                modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                            ) {
                                Text(
                                    text = if (language == SathiLanguage.BN) "সাথীকে বিস্তারিত জিজ্ঞাসা করো" else "Ask Sathi more",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HubShortcutPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}


