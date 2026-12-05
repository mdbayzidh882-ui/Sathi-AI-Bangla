package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.SathiLanguage
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

enum class VideoProviderChapter(
    val shortLabelBn: String,
    val shortLabelEn: String,
    val accentHex: Long,
    val domainHint: String
) {
    GOOGLE("Google AI Studio", "Google AI Studio", 0xFF38BDF8, "aistudio.google.com"),
    OPENAI("OpenAI", "OpenAI", 0xFF10B981, "platform.openai.com"),
    SEARCH("সার্চ API", "Search API", 0xFFF59E0B, "serper.dev"),
    ELEVENLABS("ElevenLabs (Voice)", "ElevenLabs (Voice)", 0xFFA855F7, "elevenlabs.io")
}

private data class VideoWalkthroughScene(
    val chapter: VideoProviderChapter,
    val stepIndexInChapter: Int,
    val headlineBn: String,
    val headlineEn: String,
    val captionBn: String,
    val captionEn: String,
    val screenActionLabel: String,
    val sampleTokenLabel: String,
    val tapTargetX: Float,
    val tapTargetY: Float
)

private val ALL_WALKTHROUGH_SCENES = listOf(
    // Chapter 1: Google AI Studio
    VideoWalkthroughScene(
        chapter = VideoProviderChapter.GOOGLE,
        stepIndexInChapter = 0,
        headlineBn = "১/৪ • অ্যাকাউন্ট না থাকলে: Sign in with Google",
        headlineEn = "1/4 • No account yet? Sign in with Google",
        captionBn = "aistudio.google.com খুলে আপনার Gmail দিয়ে ১ ক্লিকে ফ্রি অ্যাকাউন্ট লগইন করুন",
        captionEn = "Open aistudio.google.com and sign in free with your Google account in 1 tap",
        screenActionLabel = "Continue with Google  ✓",
        sampleTokenLabel = "Google Account Ready",
        tapTargetX = 0.50f,
        tapTargetY = 0.56f
    ),
    VideoWalkthroughScene(
        chapter = VideoProviderChapter.GOOGLE,
        stepIndexInChapter = 1,
        headlineBn = "২/৪ • মেনু থেকে 'Get API key' চাপুন",
        headlineEn = "2/4 • Tap 'Get API key' from menu",
        captionBn = "বাম পাশের মেনু বা ড্যাশবোর্ডে থাকা 'Get API key' বাটনে ট্যাপ করুন",
        captionEn = "Tap 'Get API key' on the Google AI Studio dashboard",
        screenActionLabel = "Get API key  →",
        sampleTokenLabel = "API Keys Page",
        tapTargetX = 0.34f,
        tapTargetY = 0.38f
    ),
    VideoWalkthroughScene(
        chapter = VideoProviderChapter.GOOGLE,
        stepIndexInChapter = 2,
        headlineBn = "৩/৪ • '+ Create API key' তৈরি ও Copy করুন",
        headlineEn = "3/4 • Tap '+ Create API key' & Copy",
        captionBn = "Create API key চেপে নতুন প্রজেক্ট বাছাই করুন, তারপর AIza... চাবিটি Copy করুন",
        captionEn = "Tap Create API key, select project, and copy your AIza... key",
        screenActionLabel = "+ Create API key  •  Copy ✓",
        sampleTokenLabel = "AIzaSy••••••••••••8xQ",
        tapTargetX = 0.68f,
        tapTargetY = 0.60f
    ),
    VideoWalkthroughScene(
        chapter = VideoProviderChapter.GOOGLE,
        stepIndexInChapter = 3,
        headlineBn = "৪/৪ • Sathi AI-তে পেস্ট ও যাচাই করুন",
        headlineEn = "4/4 • Paste & Verify inside Sathi AI",
        captionBn = "অ্যাপে ফিরে Google বক্সে 'পেস্ট' এবং 'সংরক্ষণ ও যাচাই' চাপলেই চালু হবে",
        captionEn = "Return to Sathi AI, tap Paste and Save & Verify to activate",
        screenActionLabel = "পেস্ট  →  সংরক্ষণ ও যাচাই ✓",
        sampleTokenLabel = "Google Gemini সক্রিয় ✓",
        tapTargetX = 0.65f,
        tapTargetY = 0.72f
    ),

    // Chapter 2: OpenAI
    VideoWalkthroughScene(
        chapter = VideoProviderChapter.OPENAI,
        stepIndexInChapter = 0,
        headlineBn = "১/৪ • OpenAI অ্যাকাউন্ট না থাকলে Sign Up করুন",
        headlineEn = "1/4 • No OpenAI account? Sign Up",
        captionBn = "platform.openai.com-এ গিয়ে Sign Up / Continue with Google দিয়ে ফ্রি অ্যাকাউন্ট খুলুন",
        captionEn = "Go to platform.openai.com and Sign Up with Google or email",
        screenActionLabel = "Sign Up / Continue with Google",
        sampleTokenLabel = "OpenAI Account Ready",
        tapTargetX = 0.50f,
        tapTargetY = 0.56f
    ),
    VideoWalkthroughScene(
        chapter = VideoProviderChapter.OPENAI,
        stepIndexInChapter = 1,
        headlineBn = "২/৪ • Dashboard থেকে 'API keys' খুলুন",
        headlineEn = "2/4 • Open 'API keys' in Dashboard",
        captionBn = "উপরের সেটিংস বা মেনু থেকে 'API keys' অপশনে প্রবেশ করুন",
        captionEn = "Open Settings / Dashboard menu and tap 'API keys'",
        screenActionLabel = "⚙ Settings  →  API keys",
        sampleTokenLabel = "OpenAI API Keys",
        tapTargetX = 0.38f,
        tapTargetY = 0.42f
    ),
    VideoWalkthroughScene(
        chapter = VideoProviderChapter.OPENAI,
        stepIndexInChapter = 2,
        headlineBn = "৩/৪ • '+ Create new secret key' করে Copy করুন",
        headlineEn = "3/4 • Create new secret key & Copy",
        captionBn = "নতুন চাবি বানিয়ে সাথে সাথে sk-... চাবিটি Copy করুন (পরে আর দেখাবে না)",
        captionEn = "Create secret key and Copy the sk-... token immediately",
        screenActionLabel = "+ Create new secret key  •  Copy ✓",
        sampleTokenLabel = "sk-proj-••••••••••K9",
        tapTargetX = 0.68f,
        tapTargetY = 0.60f
    ),
    VideoWalkthroughScene(
        chapter = VideoProviderChapter.OPENAI,
        stepIndexInChapter = 3,
        headlineBn = "৪/৪ • Sathi AI-তে OpenAI বক্সে পেস্ট করুন",
        headlineEn = "4/4 • Paste in Sathi AI OpenAI field",
        captionBn = "অ্যাপে ফিরে OpenAI ঘরে 'পেস্ট' ও 'সংরক্ষণ ও যাচাই' চাপুন",
        captionEn = "Return here, tap Paste then Save & Verify in OpenAI section",
        screenActionLabel = "পেস্ট  →  সংরক্ষণ ও যাচাই ✓",
        sampleTokenLabel = "OpenAI GPT সক্রিয় ✓",
        tapTargetX = 0.65f,
        tapTargetY = 0.72f
    ),

    // Chapter 3: Search API (Serper / Tavily / Brave)
    VideoWalkthroughScene(
        chapter = VideoProviderChapter.SEARCH,
        stepIndexInChapter = 0,
        headlineBn = "১/৪ • Serper.dev-এ ফ্রি অ্যাকাউন্ট খুলুন",
        headlineEn = "1/4 • Sign Up free at serper.dev",
        captionBn = "serper.dev-এ Google দিয়ে লগইন করলে ২,৫০০টি ফ্রি Google সার্চ ক্রেডিট পাবেন",
        captionEn = "Visit serper.dev and sign in with Google to get 2,500 free Search queries",
        screenActionLabel = "Sign in with Google (Free 2,500) ✓",
        sampleTokenLabel = "Search Account Ready",
        tapTargetX = 0.50f,
        tapTargetY = 0.56f
    ),
    VideoWalkthroughScene(
        chapter = VideoProviderChapter.SEARCH,
        stepIndexInChapter = 1,
        headlineBn = "২/৪ • Dashboard থেকে 'API Key' ট্যাব খুলুন",
        headlineEn = "2/4 • Open 'API Key' in Dashboard",
        captionBn = "বামের মেনু থেকে 'API Key' অপশনে ক্লিক করলে আপনার লাইভ সার্চ চাবি দেখাবে",
        captionEn = "Tap 'API Key' on the left dashboard menu to view your Search key",
        screenActionLabel = "Dashboard  →  API Key",
        sampleTokenLabel = "Serper API Key Page",
        tapTargetX = 0.36f,
        tapTargetY = 0.40f
    ),
    VideoWalkthroughScene(
        chapter = VideoProviderChapter.SEARCH,
        stepIndexInChapter = 2,
        headlineBn = "৩/৪ • সার্চ API Key-টি Copy করুন",
        headlineEn = "3/4 • Copy your Search API Key",
        captionBn = "বক্সের পাশে থাকা 'Copy Key' বাটনে ট্যাপ করে চাবিটি কপি করে নিন",
        captionEn = "Tap 'Copy Key' next to your Serper, Tavily (tvly-), or Brave (BSA) token",
        screenActionLabel = "Copy Search API Key ✓",
        sampleTokenLabel = "8f4a9c••••••••••••72b",
        tapTargetX = 0.68f,
        tapTargetY = 0.60f
    ),
    VideoWalkthroughScene(
        chapter = VideoProviderChapter.SEARCH,
        stepIndexInChapter = 3,
        headlineBn = "৪/৪ • মাঝখানের 'সার্চ API Key' ঘরে পেস্ট করুন",
        headlineEn = "4/4 • Paste in Sathi AI 'Search API Key'",
        captionBn = "অ্যাপের 'সার্চ API Key' ঘরে পেস্ট ও যাচাই করলেই রিয়েল-টাইম গুগল সার্চ সক্রিয় হবে",
        captionEn = "Paste & Save & Verify in the middle Search API section for real-time Google results",
        screenActionLabel = "পেস্ট  →  লাইভ সার্চ চালু ✓",
        sampleTokenLabel = "Search API সক্রিয় ✓",
        tapTargetX = 0.65f,
        tapTargetY = 0.72f
    ),

    // Chapter 4: ElevenLabs Voiceover
    VideoWalkthroughScene(
        chapter = VideoProviderChapter.ELEVENLABS,
        stepIndexInChapter = 0,
        headlineBn = "১/৪ • ElevenLabs অ্যাকাউন্ট না থাকলে খুলুন",
        headlineEn = "1/4 • No ElevenLabs account? Sign Up",
        captionBn = "elevenlabs.io-তে 'Get Started Free' চেপে Google দিয়ে ফ্রি অ্যাকাউন্ট তৈরি করুন",
        captionEn = "Visit elevenlabs.io, tap Get Started Free and sign in with Google",
        screenActionLabel = "Get Started Free (Google)",
        sampleTokenLabel = "Free Voice Account Ready",
        tapTargetX = 0.50f,
        tapTargetY = 0.56f
    ),
    VideoWalkthroughScene(
        chapter = VideoProviderChapter.ELEVENLABS,
        stepIndexInChapter = 1,
        headlineBn = "২/৪ • কীভাবে ভয়েসওভার ও Voice ID নেবেন",
        headlineEn = "2/4 • How to pick a Voiceover & Voice ID",
        captionBn = "'Voices' থেকে পছন্দের কণ্ঠ (Sarah / Adam) শুনুন—চাইলে তার Voice ID কপি করতে পারেন",
        captionEn = "Open 'Voices' to preview natural voices and optionally copy a Voice ID",
        screenActionLabel = "Voices  →  Sarah / Adam  ▶",
        sampleTokenLabel = "EXAVITQu4vr4xnSDxMaL",
        tapTargetX = 0.46f,
        tapTargetY = 0.44f
    ),
    VideoWalkthroughScene(
        chapter = VideoProviderChapter.ELEVENLABS,
        stepIndexInChapter = 2,
        headlineBn = "৩/৪ • Profile → API Keys থেকে sk_ চাবি নিন",
        headlineEn = "3/4 • Profile → API Keys → Create Key",
        captionBn = "নিচে বামের Profile/Settings থেকে 'API Keys' → '+ Create API Key' চেপে sk_ কপি করুন",
        captionEn = "Tap Profile → API Keys → + Create API Key and copy sk_...",
        screenActionLabel = "Profile → API Keys → Copy ✓",
        sampleTokenLabel = "sk_••••••••••••••4f",
        tapTargetX = 0.68f,
        tapTargetY = 0.62f
    ),
    VideoWalkthroughScene(
        chapter = VideoProviderChapter.ELEVENLABS,
        stepIndexInChapter = 3,
        headlineBn = "৪/৪ • অ্যাপে পেস্ট করলেই ভয়েসওভার চালু!",
        headlineEn = "4/4 • Paste in Sathi AI for Natural Voice!",
        captionBn = "ElevenLabs ঘরে চাবি পেস্ট করে যাচাই করুন—সাথী প্রাকৃতিক ভয়েসওভারে কথা বলবে",
        captionEn = "Paste key & Save & Verify—Sathi speaks with natural ElevenLabs voiceover",
        screenActionLabel = "পেস্ট  →  প্রাকৃতিক ভয়েস চালু ✓",
        sampleTokenLabel = "ElevenLabs ভয়েসওভার সক্রিয় ✓",
        tapTargetX = 0.65f,
        tapTargetY = 0.72f
    )
)

@Composable
fun ApiKeyVideoTutorialPlayer(
    language: SathiLanguage,
    initialChapter: VideoProviderChapter = VideoProviderChapter.GOOGLE,
    compact: Boolean = true,
    onSpeakNarration: ((String) -> Unit)? = null,
    cardTestTag: String = "api_key_video_tutorial_card",
    playButtonTestTag: String = "watch_api_key_video_button",
    modifier: Modifier = Modifier
) {
    var selectedChapter by remember(initialChapter) { mutableStateOf(initialChapter) }
    var globalSceneIndex by remember(initialChapter) {
        mutableIntStateOf(ALL_WALKTHROUGH_SCENES.indexOfFirst { it.chapter == initialChapter }.coerceAtLeast(0))
    }
    var isPlaying by remember { mutableStateOf(false) }
    var fullScreenOpen by remember { mutableStateOf(false) }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (isActive) {
                delay(3600L)
                val nextIdx = (globalSceneIndex + 1) % ALL_WALKTHROUGH_SCENES.size
                globalSceneIndex = nextIdx
                selectedChapter = ALL_WALKTHROUGH_SCENES[nextIdx].chapter
            }
        }
    }

    val currentScene = ALL_WALKTHROUGH_SCENES[globalSceneIndex.coerceIn(ALL_WALKTHROUGH_SCENES.indices)]

    if (fullScreenOpen) {
        Dialog(
            onDismissRequest = { fullScreenOpen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.2.dp, Color(currentScene.chapter.accentHex).copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 20.dp)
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.OndemandVideo,
                                contentDescription = null,
                                tint = Color(currentScene.chapter.accentHex)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (language == SathiLanguage.BN) {
                                    "সম্পূর্ণ ভিডিও গাইড (অ্যাকাউন্ট, ভয়েস ও API Key)"
                                } else {
                                    "Complete Video Guide (Account, Voice & Keys)"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(onClick = { fullScreenOpen = false }) {
                            Text(if (language == SathiLanguage.BN) "বন্ধ" else "Close")
                        }
                    }

                    VideoPlayerBody(
                        language = language,
                        scene = currentScene,
                        globalSceneIndex = globalSceneIndex,
                        isPlaying = isPlaying,
                        canvasHeight = 230.dp,
                        onSelectChapter = { ch ->
                            selectedChapter = ch
                            globalSceneIndex = ALL_WALKTHROUGH_SCENES.indexOfFirst { it.chapter == ch }.coerceAtLeast(0)
                            isPlaying = true
                        },
                        onTogglePlay = { isPlaying = !isPlaying },
                        onPrevScene = {
                            val prev = if (globalSceneIndex <= 0) ALL_WALKTHROUGH_SCENES.lastIndex else globalSceneIndex - 1
                            globalSceneIndex = prev
                            selectedChapter = ALL_WALKTHROUGH_SCENES[prev].chapter
                        },
                        onNextScene = {
                            val next = (globalSceneIndex + 1) % ALL_WALKTHROUGH_SCENES.size
                            globalSceneIndex = next
                            selectedChapter = ALL_WALKTHROUGH_SCENES[next].chapter
                        },
                        onReplayAll = {
                            globalSceneIndex = 0
                            selectedChapter = ALL_WALKTHROUGH_SCENES.first().chapter
                            isPlaying = true
                        },
                        onSpeakStep = {
                            val narration = if (language == SathiLanguage.BN) {
                                "${currentScene.headlineBn}। ${currentScene.captionBn}"
                            } else {
                                "${currentScene.headlineEn}. ${currentScene.captionEn}"
                            }
                            onSpeakNarration?.invoke(narration)
                        },
                        onOpenFullScreen = null,
                        playButtonTestTag = "fullscreen_video_play_button"
                    )
                }
            }
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.56f),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, Color(currentScene.chapter.accentHex).copy(alpha = 0.52f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag(cardTestTag)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                        tint = Color(currentScene.chapter.accentHex),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == SathiLanguage.BN) {
                            "ভিডিও গাইড: অ্যাকাউন্ট খোলা, ভয়েস ও API Key"
                        } else {
                            "Video Guide: Account, Voiceover & API Keys"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = { fullScreenOpen = true },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Fullscreen,
                        contentDescription = if (language == SathiLanguage.BN) "বড় স্ক্রিনে দেখুন" else "Fullscreen video",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            VideoPlayerBody(
                language = language,
                scene = currentScene,
                globalSceneIndex = globalSceneIndex,
                isPlaying = isPlaying,
                canvasHeight = if (compact) 146.dp else 188.dp,
                onSelectChapter = { ch ->
                    selectedChapter = ch
                    globalSceneIndex = ALL_WALKTHROUGH_SCENES.indexOfFirst { it.chapter == ch }.coerceAtLeast(0)
                    isPlaying = true
                },
                onTogglePlay = { isPlaying = !isPlaying },
                onPrevScene = {
                    val prev = if (globalSceneIndex <= 0) ALL_WALKTHROUGH_SCENES.lastIndex else globalSceneIndex - 1
                    globalSceneIndex = prev
                    selectedChapter = ALL_WALKTHROUGH_SCENES[prev].chapter
                },
                onNextScene = {
                    val next = (globalSceneIndex + 1) % ALL_WALKTHROUGH_SCENES.size
                    globalSceneIndex = next
                    selectedChapter = ALL_WALKTHROUGH_SCENES[next].chapter
                },
                onReplayAll = {
                    globalSceneIndex = 0
                    selectedChapter = ALL_WALKTHROUGH_SCENES.first().chapter
                    isPlaying = true
                },
                onSpeakStep = if (onSpeakNarration != null) {
                    {
                        val narration = if (language == SathiLanguage.BN) {
                            "${currentScene.headlineBn}। ${currentScene.captionBn}"
                        } else {
                            "${currentScene.headlineEn}. ${currentScene.captionEn}"
                        }
                        onSpeakNarration.invoke(narration)
                    }
                } else null,
                onOpenFullScreen = { fullScreenOpen = true },
                playButtonTestTag = playButtonTestTag
            )
        }
    }
}

@Composable
private fun VideoPlayerBody(
    language: SathiLanguage,
    scene: VideoWalkthroughScene,
    globalSceneIndex: Int,
    isPlaying: Boolean,
    canvasHeight: androidx.compose.ui.unit.Dp,
    onSelectChapter: (VideoProviderChapter) -> Unit,
    onTogglePlay: () -> Unit,
    onPrevScene: () -> Unit,
    onNextScene: () -> Unit,
    onReplayAll: () -> Unit,
    onSpeakStep: (() -> Unit)?,
    onOpenFullScreen: (() -> Unit)?,
    playButtonTestTag: String
) {
    val accent = Color(scene.chapter.accentHex)
    val pulse: Float = if (isPlaying) {
        val transition = rememberInfiniteTransition(label = "video_walkthrough_anim")
        val animatedPulse by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "tap_cursor_pulse"
        )
        animatedPulse
    } else {
        0.35f
    }

    // Chapter tabs (Google, OpenAI, Search API, ElevenLabs)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        VideoProviderChapter.entries.forEach { chapter ->
            val selected = scene.chapter == chapter
            val chapterAccent = Color(chapter.accentHex)
            Surface(
                onClick = { onSelectChapter(chapter) },
                shape = RoundedCornerShape(10.dp),
                color = if (selected) chapterAccent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                border = BorderStroke(
                    width = if (selected) 1.3.dp else 0.8.dp,
                    color = if (selected) chapterAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = when (chapter) {
                            VideoProviderChapter.GOOGLE -> "Google"
                            VideoProviderChapter.OPENAI -> "OpenAI"
                            VideoProviderChapter.SEARCH -> if (language == SathiLanguage.BN) "সার্চ" else "Search"
                            VideoProviderChapter.ELEVENLABS -> "ElevenLabs"
                        },
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    // Simulated Screen-Recording Video Frame
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF07111F),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(canvasHeight)
            .clickable { onTogglePlay() }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Studio gradient backdrop
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF09182D), Color(0xFF040A14))
                    )
                )

                // Mock browser window frame inside video
                val padX = w * 0.08f
                val padY = h * 0.10f
                val boxW = w - padX * 2f
                val boxH = h - padY * 2f
                drawRoundRect(
                    color = Color(0xFF0F223D),
                    topLeft = Offset(padX, padY),
                    size = Size(boxW, boxH),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    color = accent.copy(alpha = 0.45f),
                    topLeft = Offset(padX, padY),
                    size = Size(boxW, boxH),
                    cornerRadius = CornerRadius(14f, 14f),
                    style = Stroke(width = 2f)
                )

                // Browser top URL bar
                drawRoundRect(
                    color = Color(0xFF152D4F),
                    topLeft = Offset(padX + 12f, padY + 10f),
                    size = Size(boxW - 24f, h * 0.15f),
                    cornerRadius = CornerRadius(8f, 8f)
                )

                // Highlighted clickable target card inside video screen
                val cx = w * scene.tapTargetX
                val cy = h * scene.tapTargetY
                val btnW = boxW * 0.66f
                val btnH = h * 0.21f
                drawRoundRect(
                    color = accent.copy(alpha = 0.24f),
                    topLeft = Offset((w - btnW) / 2f, cy - btnH / 2f),
                    size = Size(btnW, btnH),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawRoundRect(
                    color = accent.copy(alpha = 0.9f),
                    topLeft = Offset((w - btnW) / 2f, cy - btnH / 2f),
                    size = Size(btnW, btnH),
                    cornerRadius = CornerRadius(12f, 12f),
                    style = Stroke(width = 2.5f)
                )

                // Animated tap ripple ring + cursor dot
                val ringRadius = (12f + pulse * 26f)
                val ringAlpha = (1f - pulse).coerceIn(0f, 1f)
                drawCircle(
                    color = accent.copy(alpha = ringAlpha * 0.85f),
                    radius = ringRadius,
                    center = Offset(cx, cy),
                    style = Stroke(width = 3f)
                )
                drawCircle(
                    color = Color.White,
                    radius = 7f,
                    center = Offset(cx, cy)
                )
            }

            // Video overlay: Browser URL + Step Badge + Action Button + Token Preview
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "https://${scene.chapter.domainHint}",
                        fontSize = 10.sp,
                        color = Color(0xFFCBD5E1),
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        color = accent.copy(alpha = 0.24f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${globalSceneIndex + 1}/${ALL_WALKTHROUGH_SCENES.size}",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = scene.screenActionLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Surface(
                        color = Color(0xCC0F172A),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = scene.sampleTokenLabel,
                            fontSize = 10.sp,
                            color = accent,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }

    // Video Timeline Progress + Scene Step Text
    LinearProgressIndicator(
        progress = { (globalSceneIndex + 1).toFloat() / ALL_WALKTHROUGH_SCENES.size.toFloat() },
        color = accent,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(CircleShape)
    )

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = if (language == SathiLanguage.BN) scene.headlineBn else scene.headlineEn,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
            text = if (language == SathiLanguage.BN) scene.captionBn else scene.captionEn,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f)
        )
    }

    // Video Playback Controls (48dp accessible touch targets, 2 clean rows so nothing truncates)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        IconButton(
            onClick = onPrevScene,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.Default.SkipPrevious,
                contentDescription = if (language == SathiLanguage.BN) "আগের ধাপ" else "Previous step",
                modifier = Modifier.size(20.dp)
            )
        }
        Button(
            onClick = onTogglePlay,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
                .testTag(playButtonTestTag)
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (isPlaying) {
                    if (language == SathiLanguage.BN) "থামান" else "Pause"
                } else {
                    if (language == SathiLanguage.BN) "ভিডিও চালান" else "Play Video"
                },
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                fontSize = 12.sp
            )
        }
        IconButton(
            onClick = onNextScene,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.Default.SkipNext,
                contentDescription = if (language == SathiLanguage.BN) "পরের ধাপ" else "Next step",
                modifier = Modifier.size(20.dp)
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        OutlinedButton(
            onClick = onReplayAll,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
        ) {
            Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (language == SathiLanguage.BN) "শুরু থেকে" else "Replay",
                fontSize = 11.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (onSpeakStep != null) {
            OutlinedButton(
                onClick = onSpeakStep,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (language == SathiLanguage.BN) "ভয়েসে শুনুন" else "Narrate",
                    fontSize = 11.sp,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (onOpenFullScreen != null) {
            IconButton(
                onClick = onOpenFullScreen,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Fullscreen,
                    contentDescription = if (language == SathiLanguage.BN) "বড় ভিডিও" else "Expand video",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
