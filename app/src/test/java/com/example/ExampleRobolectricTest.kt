package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.OfflineCompanionEngine
import com.example.data.PlaceholderSathiImageGenRepository
import com.example.data.SathiAiService
import com.example.data.SathiDatabase
import com.example.data.SathiLocalRepository
import com.example.model.CodeType
import com.example.model.PhoneActionType
import com.example.model.PlanTier
import com.example.model.SathiLanguage
import com.example.model.UserEmotion
import com.example.model.UserProfile
import com.example.overlay.SathiWakeWordService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app opens directly on home screen with clean hero, weather and quick cards above fold, and shortcuts, mood bar, mic dock below`() {
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodesWithText("Sathi AI")[0].assertIsDisplayed()
        composeTestRule.onNodeWithTag("top_admin_key_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("drawer_menu_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("new_chat_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("theme_toggle_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_clock_header").assertIsDisplayed()
        composeTestRule.onNodeWithTag("center_ai_logo").assertIsDisplayed()
        composeTestRule.onNodeWithTag("center_idle_mouth_wave").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_weather_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_feature_cards_row").assertIsDisplayed()

        composeTestRule.onNodeWithTag("home_conversation_list")
            .performScrollToNode(hasTestTag("home_voice_chat_dock"))
        composeTestRule.onNodeWithTag("orb_top_wave_animation").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mic_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("auto_voice_toggle_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("attach_media_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("home_conversation_list")
            .performScrollToNode(hasTestTag("top_quick_questions_row"))
        composeTestRule.onNodeWithTag("top_quick_questions_row").assertIsDisplayed()
        composeTestRule.onNodeWithTag("emotion_chip_sad").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_banner_ad").assertDoesNotExist()
    }

    @Test
    fun `app name is Sathi AI`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Sathi AI", appName)
    }

    @Test
    fun `sathi ai service answers identity, math, and rotating stories without Hindu greetings`() = runBlocking {
        val ai = SathiAiService()

        val nameTurn = ai.generateCompanionReply(
            userMessage = "তোমার নাম কী?",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.NONE, nameTurn.actionType)
        assertTrue(nameTurn.replyText.contains("সাথী"))
        assertTrue(nameTurn.replyText.contains("আসসালামু আলাইকুম"))
        assertFalse(nameTurn.replyText.contains("নমস্কার"))

        val whoTurn = ai.generateCompanionReply(
            userMessage = "তুমি কে?",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.NONE, whoTurn.actionType)
        assertTrue(whoTurn.replyText.contains("মোহাম্মদ বাইজিদ হাসান"))

        val timeTurn = ai.generateCompanionReply(
            userMessage = "এখন কয়টা বাজে",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.NONE, timeTurn.actionType)
        assertTrue(timeTurn.replyText.contains("মিনিট"))
        assertFalse(timeTurn.replyText.contains("অভিনেত্রী"))

        val casualTurn = ai.generateCompanionReply(
            userMessage = "কি করতেছো এখন",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.NONE, casualTurn.actionType)

        val testBmp = android.graphics.Bitmap.createBitmap(120, 90, android.graphics.Bitmap.Config.ARGB_8888)
        testBmp.eraseColor(android.graphics.Color.rgb(40, 140, 220))
        val imgAnalysis = ai.analyzeImage(
            bitmap = testBmp,
            question = "এই ছবিতে কী আছে?",
            language = SathiLanguage.BN,
            isScreenCapture = false
        ).getOrThrow()
        assertTrue(imgAnalysis.contains("120×90"))

        val mathTurn = ai.generateCompanionReply(
            userMessage = "২৫ + ১৫ কত",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertTrue(mathTurn.replyText.contains("40"))

        val story1 = ai.generateCompanionReply(
            userMessage = "একটি গল্প শোনাও",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        val story2 = ai.generateCompanionReply(
            userMessage = "আরেকটা গল্প বলো",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertNotEquals(story1.replyText, story2.replyText)
    }

    @Test
    fun `offline engine returns creator rule and offline actions without namaskar`() {
        val engine = OfflineCompanionEngine()

        val greetReply = engine.respondOffline("সালাম", SathiLanguage.BN, "Bayzid")
        assertTrue(greetReply.replyText.contains("আসসালামু আলাইকুম") || greetReply.replyText.contains("ওয়ালাইকুম"))
        assertFalse(greetReply.replyText.contains("নমস্কার"))

        val creatorReply = engine.respondOffline("তোমাকে কে বানিয়েছে?", SathiLanguage.BN, "Bayzid")
        assertTrue(creatorReply.replyText.contains("মোহাম্মদ বাইজিদ হাসান"))

        val searchReply = engine.respondOffline("আজকের খবর সার্চ করো", SathiLanguage.BN, "Bayzid")
        assertEquals(PhoneActionType.NONE, searchReply.actionType)
        assertTrue(searchReply.replyText.contains("অফলাইন"))

        val flashOn = engine.respondOffline("Turn flashlight on", SathiLanguage.EN, "Bayzid")
        assertEquals(PhoneActionType.FLASHLIGHT_ON, flashOn.actionType)

        val callReply = engine.respondOffline("Call 01700000000", SathiLanguage.EN, "Bayzid")
        assertEquals(PhoneActionType.CALL_CONFIRM, callReply.actionType)
    }

    @Test
    fun `signed premium code can be generated and redeemed even on another device database`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db1 = Room.inMemoryDatabaseBuilder(context, SathiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val db2 = Room.inMemoryDatabaseBuilder(context, SathiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val adminRepo = SathiLocalRepository(db1.sathiDao())
            val userRepoOnOtherDevice = SathiLocalRepository(db2.sathiDao())

            val code = adminRepo.generatePremiumCode(
                adminUid = "admin",
                adminEmail = SathiLocalRepository.OWNER_EMAIL,
                codeType = CodeType.ONE_MONTH,
                note = "Friend test"
            ).getOrThrow()
            assertTrue(code.startsWith("SATHI-1M-"))

            userRepoOnOtherDevice.ensureUserProfile("u_friend", "Friend", "f@test.com").getOrThrow()
            val tier = userRepoOnOtherDevice.redeemPremiumCode("u_friend", code).getOrThrow()
            assertEquals(PlanTier.PREMIUM, tier)

            val updatedProfile = userRepoOnOtherDevice.observeUserProfile("u_friend").first()
            assertEquals(PlanTier.PREMIUM, updatedProfile?.effectivePlan())
        } finally {
            db1.close()
            db2.close()
        }
    }

    @Test
    fun `expired premium reverts to free tier`() {
        val expired = UserProfile(
            userId = "u1",
            userName = "Test",
            plan = "premium",
            planExpiresAt = System.currentTimeMillis() - 10_000L
        )
        assertEquals(PlanTier.FREE, expired.effectivePlan())
        assertFalse(expired.hasPremiumAccess())

        val owner = UserProfile(userId = "u2", userName = "Bayzid", plan = "owner", planExpiresAt = 0L)
        assertEquals(PlanTier.OWNER, owner.effectivePlan())
        assertTrue(owner.hasPremiumAccess())
    }

    @Test
    fun `chat sessions persist, pin at top, and save message reactions`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, SathiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = SathiLocalRepository(db.sathiDao())
            val s1 = repo.createChatSession("u1", "খুলনার আবহাওয়া")
            val s2 = repo.createChatSession("u1", "ইসলামের ইতিহাস")
            repo.togglePinChatSession(s1.id, true)

            val sessions = repo.observeChatSessions("u1").first()
            assertEquals(2, sessions.size)
            assertEquals(s1.id, sessions.first().id)
            assertTrue(sessions.first().isPinned)

            val aiMsg = com.example.model.ChatMessage(
                id = "m_1",
                isUser = false,
                text = "খুলনায় আজ রৌদ্রোজ্জ্বল আবহাওয়া।",
                sessionId = s1.id
            )
            repo.upsertChatMessage("u1", s1.id, aiMsg)
            repo.updateMessageReaction("m_1", 1)

            val loadedMsgs = repo.getMessagesForSessionOnce(s1.id)
            assertEquals(1, loadedMsgs.size)
            assertEquals(1, loadedMsgs.first().reaction)

            val ai = SathiAiService()
            val followUp = ai.generateCompanionReply(
                userMessage = "আরও বলো",
                language = SathiLanguage.BN,
                userName = "বাইজিদ",
                memories = emptyList(),
                recentHistory = listOf(true to "বাংলাদেশের অর্থনীতি কেমন?")
            ).getOrThrow()
            assertEquals(PhoneActionType.WEB_SEARCH, followUp.actionType)
            assertTrue(followUp.actionParam.contains("বাংলাদেশের অর্থনীতি"))
        } finally {
            db.close()
        }
    }

    @Test
    fun `wake word, thamo barge-in, social apps, emotions, and genre stories work correctly`() = runBlocking {
        assertTrue(SathiWakeWordService.matchesTripleSathi("সাথী সাথী সাথী"))
        assertTrue(SathiWakeWordService.matchesTripleSathi("Sathi Sathi Sathi"))
        assertFalse(SathiWakeWordService.matchesTripleSathi("সাথী কেমন আছো"))

        val ai = SathiAiService()

        // Thamo barge-in only
        val stopOnly = ai.generateCompanionReply(
            userMessage = "থামো থামো",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertTrue(stopOnly.replyText.contains("থেমে"))

        // Thamo + follow-up command
        val stopAndAsk = ai.generateCompanionReply(
            userMessage = "থামো থামো তোমার নাম কী?",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertTrue(stopAndAsk.replyText.contains("সাথী"))

        // Social open & social comment/message confirm
        val fbOpen = ai.generateCompanionReply(
            userMessage = "ফেসবুকে ঢোকো",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.OPEN_APP, fbOpen.actionType)
        assertEquals("Facebook", fbOpen.actionParam)

        val waMsg = ai.generateCompanionReply(
            userMessage = "WhatsApp এ একটা মেসেজ পাঠাও আমি আসছি",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.SOCIAL_MESSAGE_CONFIRM, waMsg.actionType)

        // Emotion awareness
        val sadReply = ai.generateCompanionReply(
            userMessage = "আজ কিছুই ভালো লাগছে না",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList(),
            userEmotion = UserEmotion.SAD
        ).getOrThrow()
        assertTrue(sadReply.replyText.isNotBlank())

        // Genre-specific stories
        val islamicStory = ai.generateCompanionReply(
            userMessage = "একটি ইসলামিক গল্প বলো",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertTrue(islamicStory.replyText.contains("উমর") || islamicStory.replyText.contains("আল্লাহ"))

        val ghostStory = ai.generateCompanionReply(
            userMessage = "একটি ভূতের গল্প বলো",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertTrue(ghostStory.replyText.contains("স্টেশন"))
    }

    @Test
    fun `upgraded factual search, friend WhatsApp or Messenger SMS and reply, image preview, and expanded offline mode work accurately`() = runBlocking {
        val ai = SathiAiService()

        // 1. Accurate built-in verified quick fact (no wrong answer)
        val fruitTurn = ai.generateCompanionReply(
            userMessage = "বাংলাদেশের জাতীয় ফল কী?",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertTrue(fruitTurn.replyText.contains("কাঁঠাল"))

        // 2. General factual question routes cleanly to WEB_SEARCH
        val searchTurn = ai.generateCompanionReply(
            userMessage = "সূর্য থেকে পৃথিবীর দূরত্ব কত?",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.WEB_SEARCH, searchTurn.actionType)

        // 3. Lightweight image generation routes to GENERATE_IMAGE + Placeholder repo marks Sample Preview
        val imgTurn = ai.generateCompanionReply(
            userMessage = "একটি সুন্দর সূর্যাস্তের ছবি তৈরি করো",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.GENERATE_IMAGE, imgTurn.actionType)
        assertTrue(imgTurn.actionParam.isNotBlank())

        val imgRepo = PlaceholderSathiImageGenRepository()
        val imgOutcome = imgRepo.generateImage(imgTurn.actionParam, SathiLanguage.BN).getOrThrow()
        assertTrue(imgOutcome.isPlaceholderPreview)
        assertTrue(imgOutcome.bitmap.width > 100)
        assertTrue(imgOutcome.requiresFirebaseNotice.contains("ডাউনলোড"))

        // 4. WhatsApp friend SMS & Messenger reply extraction
        val waFriendTurn = ai.generateCompanionReply(
            userMessage = "হোয়াটসঅ্যাপ খুলে আমার বন্ধু রহিমকে একটি এসএমএস করো ওকে জানাও আমি কাল আসব",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.SOCIAL_MESSAGE_CONFIRM, waFriendTurn.actionType)
        assertEquals("WhatsApp", waFriendTurn.actionParam)
        assertEquals("রহিম", waFriendTurn.recipientParam)
        assertTrue(waFriendTurn.secondaryParam.contains("আমি কাল আসব"))

        val messengerReplyTurn = ai.generateCompanionReply(
            userMessage = "মেসেঞ্জার অন করে করিমকে রিপ্লাই দাও ঠিক আছে ভাই",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.SOCIAL_MESSAGE_CONFIRM, messengerReplyTurn.actionType)
        assertEquals("Messenger", messengerReplyTurn.actionParam)
        assertEquals("করিম", messengerReplyTurn.recipientParam)
        assertTrue(messengerReplyTurn.secondaryParam.contains("ঠিক আছে"))

        // 5. Upgraded offline engine unit conversion, jokes, and social actions
        val offlineEngine = OfflineCompanionEngine()
        val unitTurn = offlineEngine.respondOffline("৫ কেজি কত গ্রাম", SathiLanguage.BN, "বাইজিদ")
        assertTrue(unitTurn.replyText.contains("5000"))

        val jokeTurn = offlineEngine.respondOffline("একটি মজার কৌতুক বলো", SathiLanguage.BN, "বাইজিদ")
        assertTrue(jokeTurn.replyText.isNotBlank())

        val offlineFriendWa = offlineEngine.respondOffline(
            "WhatsApp এ আমার বন্ধু হাসানকে মেসেজ পাঠাও কেমন আছো",
            SathiLanguage.BN,
            "বাইজিদ"
        )
        assertEquals(PhoneActionType.SOCIAL_MESSAGE_CONFIRM, offlineFriendWa.actionType)
        assertEquals("হাসান", offlineFriendWa.recipientParam)
    }

    @Test
    fun `banner ad section is disabled by default`() {
        val defaultConfig = com.example.model.AppConfig()
        assertFalse(defaultConfig.bannerAdEnabled)
        assertEquals(null, com.example.ui.sanitizeBannerHttpsUrl("javascript:alert(1)"))
        assertEquals(null, com.example.ui.sanitizeBannerHttpsUrl("file:///etc/passwd"))
        assertEquals(null, com.example.ui.sanitizeBannerHttpsUrl("https://127.0.0.1/test"))
    }

    @Test
    fun `admin google key verification validates input, sanitizes pasted keys, masks preview, and persists in preferences`() = runBlocking {
        val ai = SathiAiService()
        val blankResult = ai.verifyGoogleApiKey("   ", SathiLanguage.BN)
        assertTrue(blankResult.isFailure)

        assertEquals(
            "AIzaSyTestKey1234567890",
            SathiAiService.sanitizeApiKeyInput("  \"AIzaSyTestKey\n\t 1234567890\" \u200B ")
        )
        assertEquals("AIza••••••7890", com.example.ui.maskApiKeyPreview("AIzaSyDemoKey1234567890"))
        assertEquals("", com.example.ui.maskApiKeyPreview("   "))

        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = com.example.core.SathiPreferences(context)
        prefs.saveCustomGeminiApiKey("  AIzaTestSample1234567890  ")
        assertEquals("AIzaTestSample1234567890", prefs.settingsFlow.first().customGeminiApiKey)
        prefs.saveCustomGeminiApiKey("")
        assertEquals("", prefs.settingsFlow.first().customGeminiApiKey)
    }

    @Test
    fun `capability questions never trigger web search and web relevance blocks unrelated articles`() = runBlocking {
        val ai = SathiAiService()
        val cap1 = ai.generateCompanionReply(
            userMessage = "তুমি কি ওয়েব সার্চ করতে পারো?",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.NONE, cap1.actionType)
        assertTrue(cap1.replyText.contains("সাথী এআই"))
        assertFalse(cap1.replyText.contains("চলচ্চিত্র"))

        val cap2 = ai.generateCompanionReply(
            userMessage = "তুমি কি গুগল সার্চ করতে পারো?",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.NONE, cap2.actionType)

        // Ensure unrelated Bengali film result has 0 relevance score for a Google search capability query
        val ws = com.example.data.WebSearchService()
        val score = ws.scoreRelevance(
            source = com.example.model.WebSource(
                title = "বাংলাদেশের চলচ্চিত্র তালিকা",
                snippet = "১৯৫৬ সালে মুক্তিপ্রাপ্ত চলচ্চিত্র।",
                url = "https://bn.wikipedia.org/"
            ),
            tokens = listOf("কোয়ান্টাম", "কম্পিউটার")
        )
        assertEquals(0, score)

        // Ensure all-Bangladesh news helper uses whole Bangladesh, not Khulna only
        val offline = OfflineCompanionEngine()
        val offlineNews = offline.respondOffline("আজকের খবর বলো", SathiLanguage.BN, "বাইজিদ")
        assertEquals(PhoneActionType.NONE, offlineNews.actionType)
        assertTrue(offlineNews.replyText.contains("বাংলাদেশ"))
    }

    @Test
    fun `hands-free barge-in, day-night theme persistence, 2GB brain budget, reference image generation, and key extraction work`() = runBlocking {
        // 1. Voice barge-in RMS detector: triggers on sustained human speech above baseline, ignores low/short echo
        assertTrue(
            com.example.data.VoiceController.shouldTriggerVoiceBargeIn(
                recentWindowRms = listOf(2900.0, 3200.0, 3050.0),
                baselineRms = 750.0
            )
        )
        assertFalse(
            com.example.data.VoiceController.shouldTriggerVoiceBargeIn(
                recentWindowRms = listOf(800.0, 2900.0, 900.0),
                baselineRms = 750.0
            )
        )
        assertFalse(
            com.example.data.VoiceController.shouldTriggerVoiceBargeIn(
                recentWindowRms = listOf(1100.0, 1150.0, 1120.0),
                baselineRms = 750.0
            )
        )

        // 2. Day / Night & Ocean Dark Glass theme preference defaults to NIGHT + OCEAN + Auto Virtual Window OFF and switches cleanly
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = com.example.core.SathiPreferences(context)
        assertEquals(com.example.core.SathiThemeMode.NIGHT, prefs.settingsFlow.first().themeMode)
        assertEquals(com.example.core.SathiColorTheme.OCEAN, prefs.settingsFlow.first().colorTheme)
        assertFalse(prefs.settingsFlow.first().autoVirtualWindowEnabled)
        prefs.setAutoVirtualWindowEnabled(true)
        assertTrue(prefs.settingsFlow.first().autoVirtualWindowEnabled)
        prefs.setAutoVirtualWindowEnabled(false)
        prefs.setThemeMode(com.example.core.SathiThemeMode.DAY)
        assertEquals(com.example.core.SathiThemeMode.DAY, prefs.settingsFlow.first().themeMode)
        prefs.setThemeMode(com.example.core.SathiThemeMode.NIGHT)

        // 3. 2 GB Smart Brain budget & key sanitization
        val packManager = com.example.data.OfflinePackManager(context)
        assertEquals(2L * 1024L * 1024L * 1024L, com.example.data.OfflinePackManager.MAX_BRAIN_STORAGE_BYTES)
        assertTrue(packManager.getStorageBudgetLabel(SathiLanguage.BN).contains("2.00 GB"))
        assertEquals(
            "AIzaSyDemoExtractKey1234567890",
            SathiAiService.sanitizeApiKeyInput("API Key: AIzaSyDemoExtractKey1234567890 (copy)")
        )

        // 4. Reference-image guided generation returns valid downloadable bitmap
        val refBmp = android.graphics.Bitmap.createBitmap(100, 100, android.graphics.Bitmap.Config.ARGB_8888)
        refBmp.eraseColor(android.graphics.Color.rgb(255, 200, 40))
        val imgRepo = PlaceholderSathiImageGenRepository()
        val refOutcome = imgRepo.generateImage("Golden sunrise variant", SathiLanguage.BN, refBmp).getOrThrow()
        assertTrue(refOutcome.bitmap.width >= 512)
        assertTrue(refOutcome.caption.contains("উদাহরণ"))
    }

    @Test
    fun `exact youtube open vs explicit query, friend search on whatsapp and messenger, sms writing, and contact transliteration work cleanly`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val ai = SathiAiService(com.example.data.OfflinePackManager(context))
        val offline = OfflineCompanionEngine()

        // 1. Plain YouTube open NEVER searches "Bangla music" or stray words like "তুমি"
        val ytOpenOnline = ai.generateCompanionReply(
            userMessage = "তুমি ইউটিউব খোলো",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.OPEN_APP, ytOpenOnline.actionType)
        assertEquals("YouTube", ytOpenOnline.actionParam)

        val ytOpenOffline = offline.respondOffline("ইউটিউব অ্যাপ অন করো", SathiLanguage.BN, "বাইজিদ")
        assertEquals(PhoneActionType.OPEN_APP, ytOpenOffline.actionType)
        assertEquals("YouTube", ytOpenOffline.actionParam)

        // 2. Explicit YouTube search keeps strictly what user asked
        val ytSearch = ai.generateCompanionReply(
            userMessage = "ইউটিউবে বাংলা নাটক সার্চ করো",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.YOUTUBE, ytSearch.actionType)
        assertEquals("বাংলা নাটক", ytSearch.actionParam)

        // 3. Info query mentioning greeting or app name is NOT hijacked as greeting or app open
        val infoTurn = ai.generateCompanionReply(
            userMessage = "হ্যালো, ইউটিউব থেকে কীভাবে আয় করে?",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.WEB_SEARCH, infoTurn.actionType)

        // 4. WhatsApp & Messenger friend search by name (without SMS body)
        val waSearchFriend = ai.generateCompanionReply(
            userMessage = "হোয়াটসঅ্যাপে আমার ফ্রেন্ড তানভীরকে খোঁজো",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.SOCIAL_MESSAGE_CONFIRM, waSearchFriend.actionType)
        assertEquals("WhatsApp", waSearchFriend.actionParam)
        assertEquals("তানভীর", waSearchFriend.recipientParam)
        assertEquals("", waSearchFriend.secondaryParam)

        val msgSearchFriend = offline.respondOffline("মেসেঞ্জারে রহিমকে খুঁজো", SathiLanguage.BN, "বাইজিদ")
        assertEquals(PhoneActionType.SOCIAL_MESSAGE_CONFIRM, msgSearchFriend.actionType)
        assertEquals("Messenger", msgSearchFriend.actionParam)
        assertEquals("রহিম", msgSearchFriend.recipientParam)
        assertEquals("", msgSearchFriend.secondaryParam)

        // 5. Varied Bengali friend SMS writing phrasing
        val smsWriteTurn = ai.generateCompanionReply(
            userMessage = "মেসেঞ্জারে ফ্রেন্ড সাকিবকে এই এসএমএসটা করো যে কাল দেখা হবে",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.SOCIAL_MESSAGE_CONFIRM, smsWriteTurn.actionType)
        assertEquals("Messenger", smsWriteTurn.actionParam)
        assertEquals("সাকিব", smsWriteTurn.recipientParam)
        assertTrue(smsWriteTurn.secondaryParam.contains("কাল দেখা হবে"))

        // 6. Bengali-to-Latin contact transliteration matching
        assertTrue(com.example.data.DeviceActionExecutor.matchesContactName("MD Rahim Uddin", "রহিম"))
        assertTrue(com.example.data.DeviceActionExecutor.matchesContactName("Tanvir Hasan", "তানভীর"))
        assertTrue(com.example.data.DeviceActionExecutor.matchesContactName("Karim Ahmed", "করিম"))
        assertFalse(com.example.data.DeviceActionExecutor.matchesContactName("Jahidul Islam", "রহিম"))
    }

    @Test
    fun `boss persona, how-to sms guard, screen ui actions, game mode detection, and prompt preferences work`() = runBlocking {
        val ai = SathiAiService()
        val offline = OfflineCompanionEngine()

        // 1. Boss ("বস") persona in greetings & barge-in stop
        val greet = ai.generateCompanionReply("হ্যালো", SathiLanguage.BN, "বাইজিদ", emptyList(), emptyList()).getOrThrow()
        assertTrue(greet.replyText.contains("বস"))
        val stopTurn = ai.generateCompanionReply("থামো", SathiLanguage.BN, "বাইজিদ", emptyList(), emptyList()).getOrThrow()
        assertTrue(stopTurn.replyText.contains("বস"))
        val offGreet = offline.respondOffline("সালাম", SathiLanguage.BN, "বাইজিদ")
        assertTrue(offGreet.replyText.contains("বস"))

        // 2. How-to SMS question must NOT trigger SMS_CONFIRM
        val howToSms = ai.generateCompanionReply("কিভাবে এসএমএস করব", SathiLanguage.BN, "বাইজিদ", emptyList(), emptyList()).getOrThrow()
        assertNotEquals(PhoneActionType.SMS_CONFIRM, howToSms.actionType)
        assertNotEquals(PhoneActionType.CALL_CONFIRM, howToSms.actionType)

        // 3. On-screen voice commands (Next, Title, Publish)
        val nextCmd = ai.generateCompanionReply("নেক্সট", SathiLanguage.BN, "বাইজিদ", emptyList(), emptyList()).getOrThrow()
        assertEquals(PhoneActionType.SCREEN_UI_ACTION, nextCmd.actionType)
        assertEquals("next", nextCmd.actionParam)

        val titleCmd = ai.generateCompanionReply("টাইটেল লেখো বাংলা টিউটোরিয়াল", SathiLanguage.BN, "বাইজিদ", emptyList(), emptyList()).getOrThrow()
        assertEquals(PhoneActionType.SCREEN_UI_ACTION, titleCmd.actionType)
        assertEquals("type", titleCmd.actionParam)
        assertEquals("বাংলা টিউটোরিয়াল", titleCmd.secondaryParam)

        val publishCmd = offline.respondOffline("পাবলিশ করো", SathiLanguage.BN, "বাইজিদ")
        assertEquals(PhoneActionType.SCREEN_UI_ACTION, publishCmd.actionType)
        assertEquals("publish", publishCmd.actionParam)

        // 4. Game Mode detection
        assertTrue(com.example.overlay.SathiScreenReaderService.isKnownGamePackage("com.dts.freefireth"))
        assertTrue(com.example.overlay.SathiScreenReaderService.isKnownGamePackage("com.pubg.imobile"))
        assertFalse(com.example.overlay.SathiScreenReaderService.isKnownGamePackage("com.whatsapp"))

        // 5. Preferences autoExecuteActions & customSystemPrompt
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = com.example.core.SathiPreferences(context)
        assertTrue(prefs.settingsFlow.first().autoExecuteActions)
        prefs.setAutoExecuteActions(false)
        assertFalse(prefs.settingsFlow.first().autoExecuteActions)
        prefs.setAutoExecuteActions(true)

        prefs.saveCustomSystemPrompt("তুমি বসকে দ্রুত উত্তর দাও।")
        assertEquals("তুমি বসকে দ্রুত উত্তর দাও।", prefs.settingsFlow.first().customSystemPrompt)
        prefs.saveCustomSystemPrompt("")
        val defaultPrompt = prefs.settingsFlow.first().customSystemPrompt
        assertEquals(com.example.core.SathiPreferences.DEFAULT_BOSS_SYSTEM_PROMPT, defaultPrompt)
        assertTrue(defaultPrompt.contains("Sathi AI System Prompt"))
        assertTrue(defaultPrompt.contains("Identity & Role"))
        assertTrue(defaultPrompt.contains("Mohammad Bayzid Hasan"))
        assertTrue(defaultPrompt.contains("Automated Messaging"))
        assertTrue(defaultPrompt.contains("Game Mode & Multimedia"))
        assertTrue(defaultPrompt.contains("Incoming Call & Message Handling"))
        assertTrue(defaultPrompt.contains("Accuracy & Interface"))
        assertTrue(defaultPrompt.contains("তুমি কঠোরভাবে ব্যবহারকারীর নির্দেশ অনুসরণ করবে"))
    }

    @Test
    fun `incoming call and message dialogue, boss summary extraction, multimedia monitor, and directed messaging work`() = runBlocking {
        // 1. IncomingCommunicationManager: incoming message -> polite Bengali dialogue -> core inquiry summary + Boss briefing
        com.example.comm.IncomingCommunicationManager.clearSummaries()
        val msgRecord = com.example.comm.IncomingCommunicationManager.recordQuickIncomingSync(
            type = com.example.comm.IncomingCommType.MESSAGE,
            appName = "WhatsApp",
            packageName = "com.whatsapp",
            sender = "রহিম",
            incomingText = "ভাই জরুরি বিকাশে ৫০০০ টাকা পাঠাতে হবে, এখনই কথা বলো"
        )
        assertTrue(msgRecord != null)
        assertTrue(msgRecord!!.sathiDialogueReply.contains("সাথী"))
        assertTrue(msgRecord.coreInquirySummary.contains("রহিম"))
        assertTrue(msgRecord.coreInquirySummary.contains("আর্থিক") || msgRecord.coreInquirySummary.contains("টাকা"))
        val bossBriefing = com.example.comm.IncomingCommunicationManager.formatBossVoiceBriefing(msgRecord)
        assertTrue(bossBriefing.startsWith("বস,"))

        // Self-echo loop prevention
        com.example.comm.IncomingCommunicationManager.markBotReplySent(msgRecord.sathiDialogueReply)
        assertTrue(com.example.comm.IncomingCommunicationManager.isSelfEchoReply(msgRecord.sathiDialogueReply))
        assertEquals(
            null,
            com.example.comm.IncomingCommunicationManager.recordQuickIncomingSync(
                type = com.example.comm.IncomingCommType.MESSAGE,
                appName = "WhatsApp",
                packageName = "com.whatsapp",
                sender = "রহিম",
                incomingText = msgRecord.sathiDialogueReply
            )
        )

        // Incoming call summary
        val callRecord = com.example.comm.IncomingCommunicationManager.recordQuickIncomingSync(
            type = com.example.comm.IncomingCommType.CALL,
            appName = "Phone",
            packageName = "com.google.android.dialer",
            sender = "করিম",
            incomingText = ""
        )
        assertTrue(callRecord != null)
        assertTrue(callRecord!!.sathiDialogueReply.contains("আসসালামু আলাইকুম"))
        assertTrue(callRecord.coreInquirySummary.contains("করিম"))

        // 2. Multimedia app classification (YouTube, Facebook, Messenger) & expanded games
        assertEquals(
            com.example.overlay.MultimediaAppType.YOUTUBE,
            com.example.overlay.SathiScreenReaderService.classifyMultimediaPackage("com.google.android.youtube")
        )
        assertEquals(
            com.example.overlay.MultimediaAppType.FACEBOOK,
            com.example.overlay.SathiScreenReaderService.classifyMultimediaPackage("com.facebook.katana")
        )
        assertEquals(
            com.example.overlay.MultimediaAppType.MESSENGER,
            com.example.overlay.SathiScreenReaderService.classifyMultimediaPackage("com.facebook.orca")
        )
        assertEquals(
            null,
            com.example.overlay.SathiScreenReaderService.classifyMultimediaPackage("com.dts.freefireth")
        )
        assertTrue(com.example.overlay.SathiScreenReaderService.isKnownGamePackage("jp.konami.pesam"))
        assertTrue(com.example.overlay.SathiScreenReaderService.isKnownGamePackage("com.garena.game.delta"))

        // 3. Directed Bengali messaging without confirmation word ("করিমকে হোয়াটসঅ্যাপে বলো আমি আসছি") & non-hijacked "আমাকে বলো"
        val ai = SathiAiService()
        val directedMsg = ai.generateCompanionReply(
            userMessage = "করিমকে হোয়াটসঅ্যাপে বলো আমি আসছি",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.SOCIAL_MESSAGE_CONFIRM, directedMsg.actionType)
        assertEquals("WhatsApp", directedMsg.actionParam)
        assertEquals("করিম", directedMsg.recipientParam)
        assertTrue(directedMsg.secondaryParam.contains("আমি আসছি"))

        val selfQuestion = ai.generateCompanionReply(
            userMessage = "আমাকে বলো বাংলাদেশের জাতীয় ফল কী?",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertNotEquals(PhoneActionType.SOCIAL_MESSAGE_CONFIRM, selfQuestion.actionType)

        // 4. Preferences autoHandleIncomingComms toggle
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = com.example.core.SathiPreferences(context)
        assertTrue(prefs.settingsFlow.first().autoHandleIncomingComms)
        prefs.setAutoHandleIncomingComms(false)
        assertFalse(prefs.settingsFlow.first().autoHandleIncomingComms)
        prefs.setAutoHandleIncomingComms(true)
        com.example.comm.IncomingCommunicationManager.clearSummaries()
    }

    @Test
    fun `look and feel preferences, 27 orb styles, animation modes, themes, and navigation work cleanly`() = runBlocking {
        // 1. Validate full Look & feel enum sets match expected choices
        assertEquals(27, com.example.core.SathiOrbStyle.entries.size)
        assertEquals(4, com.example.core.SathiAnimationStyle.entries.size)
        assertEquals(13, com.example.core.SathiColorTheme.entries.size)

        // 2. Validate DataStore persistence for all Look & feel settings
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = com.example.core.SathiPreferences(context)

        prefs.setOrbStyle(com.example.core.SathiOrbStyle.PLASMA_RING)
        prefs.setStartEndSoundsEnabled(true)
        prefs.setReduceMotion(true)
        prefs.setBatterySaver(true)
        prefs.setAnimationStyle(com.example.core.SathiAnimationStyle.BOUNCY)
        prefs.setColorTheme(com.example.core.SathiColorTheme.OCEAN)

        val saved = prefs.settingsFlow.first()
        assertEquals(com.example.core.SathiOrbStyle.PLASMA_RING, saved.orbStyle)
        assertTrue(saved.startEndSoundsEnabled)
        assertTrue(saved.reduceMotion)
        assertTrue(saved.batterySaver)
        assertEquals(com.example.core.SathiAnimationStyle.BOUNCY, saved.animationStyle)
        assertEquals(com.example.core.SathiColorTheme.OCEAN, saved.colorTheme)
        assertEquals(com.example.core.SathiThemeMode.NIGHT, saved.themeMode)

        // Reset back to crisp defaults cleanly
        prefs.setOrbStyle(com.example.core.SathiOrbStyle.ORBIT_BLUE)
        prefs.setStartEndSoundsEnabled(false)
        prefs.setReduceMotion(false)
        prefs.setBatterySaver(false)
        prefs.setAnimationStyle(com.example.core.SathiAnimationStyle.SMOOTH)
        prefs.setColorTheme(com.example.core.SathiColorTheme.GOLDEN_DAY)
        assertEquals(com.example.core.SathiThemeMode.DAY, prefs.settingsFlow.first().themeMode)
        // Restore default Ocean Dark Glass theme
        prefs.setColorTheme(com.example.core.SathiColorTheme.OCEAN)
        assertEquals(com.example.core.SathiThemeMode.NIGHT, prefs.settingsFlow.first().themeMode)

        // 3. UI flow: Home -> Settings -> Look & feel -> Orb style picker
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("সেটিংস").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("open_look_and_feel_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("look_and_feel_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("start_end_sounds_switch").assertIsDisplayed()
        composeTestRule.onNodeWithTag("reduce_motion_switch").assertIsDisplayed()
        composeTestRule.onNodeWithTag("animations_picker_row").assertIsDisplayed()
        composeTestRule.onNodeWithTag("theme_picker_row").assertIsDisplayed()

        composeTestRule.onNodeWithTag("open_orb_style_picker_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("orb_style_picker_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("orb_live_preview_canvas").assertIsDisplayed()
        composeTestRule.onNodeWithTag("orb_preview_state_idle").assertIsDisplayed()
        composeTestRule.onNodeWithTag("orb_preview_state_listening").performClick()
        composeTestRule.onNodeWithTag("orb_preview_state_thinking").performClick()
        composeTestRule.onNodeWithTag("orb_preview_state_speaking").performClick()
        composeTestRule.onNodeWithTag("orb_style_card_orbit_blue").assertIsDisplayed()
        composeTestRule.onNodeWithTag("orb_style_card_nebula").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    fun `nova parity features - boss voice warmth, SOS, scroll limits, tasks, JSON backup, live transcript, and safety screens work`(): Unit = runBlocking {
        val ai = SathiAiService()
        val offline = OfflineCompanionEngine()

        // 1. Warm Nova Bengali Boss greeting
        val greetBn = ai.generateCompanionReply("হ্যালো", SathiLanguage.BN, "বাইজিদ", emptyList(), emptyList()).getOrThrow()
        assertTrue(greetBn.replyText.contains("অনেকক্ষণ পর"))
        assertTrue(greetBn.replyText.contains("বস"))

        val offGreet = offline.respondOffline("সালাম", SathiLanguage.BN, "বাইজিদ")
        assertTrue(offGreet.replyText.contains("অনেকক্ষণ পর"))

        // 2. Emergency SOS trigger (online + offline)
        val sosTurn = ai.generateCompanionReply("বিপদে আছি সাহায্য করো SOS", SathiLanguage.BN, "বাইজিদ", emptyList(), emptyList()).getOrThrow()
        assertEquals(PhoneActionType.EMERGENCY_SOS, sosTurn.actionType)
        val offSos = offline.respondOffline("Emergency SOS", SathiLanguage.EN, "Bayzid")
        assertEquals(PhoneActionType.EMERGENCY_SOS, offSos.actionType)

        // 3. Item tap & scroll UI commands
        val tapCmd = ai.generateCompanionReply("২ নম্বর আইটেমে ক্লিক করো", SathiLanguage.BN, "বাইজিদ", emptyList(), emptyList()).getOrThrow()
        assertEquals(PhoneActionType.SCREEN_UI_ACTION, tapCmd.actionType)
        assertEquals("select_item:2", tapCmd.actionParam)

        val scrollCmd = ai.generateCompanionReply("নিচে স্ক্রল করো", SathiLanguage.BN, "বাইজিদ", emptyList(), emptyList()).getOrThrow()
        assertEquals(PhoneActionType.SCREEN_UI_ACTION, scrollCmd.actionType)
        assertEquals("scroll_down", scrollCmd.actionParam)

        // 4. DataStore persistence for scroll limit, stop-on-touch, SOS contacts (max 5), tasks, and JSON backup/restore
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = com.example.core.SathiPreferences(context)
        prefs.setScrollLimit(10)
        prefs.setStopOnUserTouch(false)
        prefs.saveSosContacts(
            (1..7).map { i -> com.example.model.SosContact(id = "c$i", name = "Friend $i", phone = "0170000000$i") }
        )
        prefs.saveTodayTasks(
            listOf(com.example.model.SathiTaskItem(id = "t1", title = "Read Quran", completed = false))
        )
        val snap = prefs.settingsFlow.first()
        assertEquals(10, snap.scrollLimit)
        assertFalse(snap.stopOnUserTouch)
        assertEquals(5, snap.sosContacts.size)
        assertEquals(1, snap.todayTasks.size)

        val exportedJson = prefs.exportBackupJson(snap)
        assertTrue(exportedJson.contains("Read Quran"))
        prefs.setScrollLimit(3)
        assertEquals(3, prefs.settingsFlow.first().scrollLimit)
        prefs.importBackupJson(exportedJson).getOrThrow()
        assertEquals(10, prefs.settingsFlow.first().scrollLimit)

        // Reset safety defaults
        prefs.setScrollLimit(5)
        prefs.setStopOnUserTouch(true)
        prefs.saveSosContacts(emptyList())
        prefs.saveTodayTasks(emptyList())

        // 5. Continuous idle mouth wave on Home + Live Voice Mode UI + Settings Phone Control & Safety + Data & Backup navigation
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("center_idle_mouth_wave").assertIsDisplayed()
        composeTestRule.onNodeWithText("লাইভ").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("live_voice_chat_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_transcript_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_mic_toggle_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_minimize_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_close_button").assertIsDisplayed()

        composeTestRule.onNodeWithText("সেটিংস").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_search_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("sathi_notification_switch").assertIsDisplayed()
        composeTestRule.onNodeWithTag("open_phone_safety_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("phone_control_safety_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("phone_control_safety_screen")
            .performScrollToNode(hasTestTag("auto_virtual_window_switch"))
        composeTestRule.onNodeWithTag("auto_virtual_window_switch").assertIsDisplayed()
        composeTestRule.onNodeWithTag("phone_control_safety_screen")
            .performScrollToNode(hasTestTag("scroll_limit_chip_10"))
        composeTestRule.onNodeWithTag("scroll_limit_chip_10").assertIsDisplayed()
        composeTestRule.onNodeWithTag("stop_on_user_touch_switch").assertIsDisplayed()
        composeTestRule.onNodeWithTag("app_lock_switch").assertIsDisplayed()
        composeTestRule.onNodeWithTag("phone_control_safety_screen")
            .performScrollToNode(hasTestTag("send_sos_now_button"))
        composeTestRule.onNodeWithTag("send_sos_now_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("phone_control_safety_screen")
            .performScrollToNode(hasTestTag("phone_safety_back_button"))
        composeTestRule.onNodeWithTag("phone_safety_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("open_data_backup_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("data_backup_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("data_backup_screen")
            .performScrollToNode(hasTestTag("export_backup_button"))
        composeTestRule.onNodeWithTag("export_backup_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("data_backup_screen")
            .performScrollToNode(hasTestTag("redetect_ai_models_button"))
        composeTestRule.onNodeWithTag("redetect_ai_models_button").assertIsDisplayed()
    }

    @Test
    fun `gemini contents normalization, anti-hijack guards, and mic conflict state work cleanly`() = runBlocking {
        val ai = SathiAiService()
        val offline = OfflineCompanionEngine()

        // 1. Gemini contents must drop leading model greeting and avoid duplicating trailing user prompt
        val contents = SathiAiService.buildGeminiContents(
            recentHistory = listOf(
                false to "আসসালামু আলাইকুম বস! আমি সাথী।",
                true to "হাই",
                false to "কেমন আছেন বস?",
                true to "বাংলাদেশের রাজধানী কী?"
            ),
            userMessage = "বাংলাদেশের রাজধানী কী?"
        )
        assertEquals(3, contents.length())
        assertEquals("user", contents.getJSONObject(0).getString("role"))
        assertEquals("model", contents.getJSONObject(1).getString("role"))
        assertEquals("user", contents.getJSONObject(2).getString("role"))
        assertEquals(
            "বাংলাদেশের রাজধানী কী?",
            contents.getJSONObject(2).getJSONArray("parts").getJSONObject(0).getString("text")
        )

        // Consecutive same-role messages are merged without breaking alternation
        val merged = SathiAiService.buildGeminiContents(
            recentHistory = listOf(
                false to "স্বাগতম",
                true to "প্রথম প্রশ্ন",
                true to "দ্বিতীয় প্রশ্ন"
            ),
            userMessage = "তৃতীয় প্রশ্ন"
        )
        assertEquals(1, merged.length())
        assertEquals("user", merged.getJSONObject(0).getString("role"))
        val mergedText = merged.getJSONObject(0).getJSONArray("parts").getJSONObject(0).getString("text")
        assertTrue(mergedText.contains("প্রথম প্রশ্ন"))
        assertTrue(mergedText.contains("তৃতীয় প্রশ্ন"))

        // 2. False-positive time/date queries must NOT return current clock
        val scheduleTurn = ai.generateCompanionReply(
            userMessage = "পড়াশোনার সময়সূচি কীভাবে বানাব?",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertFalse(scheduleTurn.replyText.contains("মিনিট"))

        val complexityTurn = ai.generateCompanionReply(
            userMessage = "what is time complexity",
            language = SathiLanguage.EN,
            userName = "Bayzid",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertNotEquals(PhoneActionType.NONE, complexityTurn.actionType)

        // 3. False-positive WhatsApp / Alarm / OpenApp / Name-save hijacks must be blocked
        val weatherPrompt = ai.generateCompanionReply(
            userMessage = "আজকের আবহাওয়া জানাও",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertNotEquals(PhoneActionType.SOCIAL_MESSAGE_CONFIRM, weatherPrompt.actionType)

        val alarmQuestion = ai.generateCompanionReply(
            userMessage = "অ্যালার্ম কে আবিষ্কার করেন?",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertNotEquals(PhoneActionType.SET_ALARM, alarmQuestion.actionType)

        val offlineAlarmQ = offline.respondOffline("অ্যালার্ম কে আবিষ্কার করেন?", SathiLanguage.BN, "বাইজিদ")
        assertNotEquals(PhoneActionType.SET_ALARM, offlineAlarmQ.actionType)

        val bankQuestion = ai.generateCompanionReply(
            userMessage = "ব্যাংক অ্যাকাউন্ট কীভাবে খোলো?",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertNotEquals(PhoneActionType.OPEN_APP, bankQuestion.actionType)

        val poemWithMyName = ai.generateCompanionReply(
            userMessage = "আমার নাম দিয়ে একটা কবিতা লেখো",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList()
        ).getOrThrow()
        assertFalse(poemWithMyName.replyText.contains("মনে রাখলাম"))
        assertNotEquals(PhoneActionType.SOCIAL_MESSAGE_CONFIRM, poemWithMyName.actionType)

        // 4. VoiceEngineState defaults micConflictDetected to false
        assertFalse(com.example.data.VoiceEngineState().micConflictDetected)
    }

    @Test
    fun `archer parity - system nav, settings sub-screens, peaceful YouTube autoplay, WhatsApp calls, multi-tasks, briefing, and battery awareness work`(): Unit = runBlocking {
        val ai = SathiAiService()
        val offline = OfflineCompanionEngine()

        // 1. System Navigation (Go Home / Go Back)
        val goHomeBn = ai.generateCompanionReply("হোম স্ক্রিনে যাও", SathiLanguage.BN, "বাইজিদ", emptyList(), emptyList()).getOrThrow()
        assertEquals(PhoneActionType.GO_HOME, goHomeBn.actionType)

        val goBackEn = ai.generateCompanionReply("go back", SathiLanguage.EN, "Bayzid", emptyList(), emptyList()).getOrThrow()
        assertEquals(PhoneActionType.GO_BACK, goBackEn.actionType)
        assertEquals(PhoneActionType.GO_HOME, offline.respondOffline("Go home", SathiLanguage.EN, "Bayzid").actionType)

        // 2. Exact Android Settings Sub-Screen Routing
        val displaySettings = ai.generateCompanionReply("ডিসপ্লে সেটিংসে যাও", SathiLanguage.BN, "বাইজিদ", emptyList(), emptyList()).getOrThrow()
        assertEquals(PhoneActionType.OPEN_APP, displaySettings.actionType)
        assertTrue(displaySettings.actionParam.contains("ডিসপ্লে"))

        val wifiSettings = offline.respondOffline("Open Wi-Fi settings", SathiLanguage.EN, "Bayzid")
        assertEquals(PhoneActionType.OPEN_APP, wifiSettings.actionType)
        assertTrue(wifiSettings.actionParam.lowercase().contains("wi-fi"))

        // 3. Mood-aware YouTube Auto-Play (must not get swallowed by emotion check)
        val moodSong = ai.generateCompanionReply(
            "আমার ভালো লাগতেছে না, ওয়েদারের সাথে মিলে একটা পিসফুল সং প্লে করো তো",
            SathiLanguage.BN,
            "বাইজিদ",
            emptyList(),
            emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.YOUTUBE, moodSong.actionType)
        assertEquals("autoplay", moodSong.secondaryParam)
        assertTrue(moodSong.actionParam.contains("peaceful"))

        val directSong = ai.generateCompanionReply(
            "ইউটিউবে সানফ্লাওয়ার সংটা প্লে করো",
            SathiLanguage.BN,
            "বাইজিদ",
            emptyList(),
            emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.YOUTUBE, directSong.actionType)
        assertEquals("autoplay", directSong.secondaryParam)

        // 4. WhatsApp Voice & Video Call Automation
        val waVoiceCall = ai.generateCompanionReply(
            "হোয়াটসঅ্যাপে গিয়ে সামিরকে কল দাও তো",
            SathiLanguage.BN,
            "বাইজিদ",
            emptyList(),
            emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.WHATSAPP_CALL, waVoiceCall.actionType)
        assertEquals("সামির", waVoiceCall.recipientParam)
        assertEquals("voice", waVoiceCall.secondaryParam)

        val waVideoCall = offline.respondOffline("WhatsApp video call Samir", SathiLanguage.EN, "Bayzid")
        assertEquals(PhoneActionType.WHATSAPP_CALL, waVideoCall.actionType)
        assertEquals("video", waVideoCall.secondaryParam)
        assertEquals("Samir", waVideoCall.recipientParam)

        // 5. Voice Multi-Task Extraction
        val multiTasks = ai.generateCompanionReply(
            "আজকে ডেস্কটপ ভার্সনের নিউ আপডেট দিতে হবে একটা টাস্ক সেট করো, আর কালকে আরেকটা নতুন ফিচার্স অ্যাড করতে হবে অ্যান্ড্রয়েড ভার্সনে ওইটাও সেট করো, দুইটা টাস্ক সেট করো",
            SathiLanguage.BN,
            "বাইজিদ",
            emptyList(),
            emptyList()
        ).getOrThrow()
        assertEquals(PhoneActionType.ADD_TASKS, multiTasks.actionType)
        val parsedLines = multiTasks.actionParam.lines().filter { it.isNotBlank() }
        assertTrue(parsedLines.size >= 2)

        // 6. Dynamic Morning Briefing trigger (online + offline)
        val briefingBn = ai.generateCompanionReply("আমার মর্নিং ব্রিফিং রেডি করো", SathiLanguage.BN, "বাইজিদ", emptyList(), emptyList()).getOrThrow()
        assertEquals(PhoneActionType.MORNING_BRIEFING, briefingBn.actionType)
        val briefingEn = offline.respondOffline("Prepare my morning briefing", SathiLanguage.EN, "Bayzid")
        assertEquals(PhoneActionType.MORNING_BRIEFING, briefingEn.actionType)

        // 7. Live Battery % Awareness (<= 30% reminder alongside warm greeting)
        val lowBatteryGreet = ai.generateCompanionReply(
            userMessage = "হ্যালো",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList(),
            batteryPercent = 18
        ).getOrThrow()
        assertTrue(lowBatteryGreet.replyText.contains("অনেকক্ষণ পর"))
        assertTrue(lowBatteryGreet.replyText.contains("বস"))
        assertTrue(lowBatteryGreet.replyText.contains("১৮%"))

        // 8. HomeVoiceScreen displays Morning Briefing & Today Tasks badge tags cleanly
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_conversation_list")
            .performScrollToNode(hasTestTag("home_hub_card"))
        composeTestRule.onNodeWithTag("home_hub_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_conversation_list")
            .performScrollToNode(hasTestTag("home_quick_actions_row"))
        composeTestRule.onNodeWithTag("quick_action_morning_briefing").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_conversation_list")
            .performScrollToNode(hasTestTag("today_tasks_pending_badge"))
        composeTestRule.onNodeWithTag("today_tasks_pending_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_conversation_list")
            .performScrollToNode(hasTestTag("today_news_card"))
        composeTestRule.onNodeWithTag("today_news_card").assertIsDisplayed()
    }

    @Test
    fun `user profile with enable button, background update controls, and dedicated error box work cleanly`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = com.example.core.SathiPreferences(context)
        val ai = SathiAiService()

        // 1. Preferences persistence for User Profile + Background Update + Animated Background
        prefs.setUserProfileEnabled(false)
        prefs.saveUserProfileExtras(title = "বস", bio = "অ্যান্ড্রয়েড ডেভেলপার")
        prefs.setBackgroundAssistantEnabled(false)
        prefs.setAnimatedBackgroundEnabled(false)

        val snap = prefs.settingsFlow.first()
        assertFalse(snap.userProfileEnabled)
        assertEquals("বস", snap.userTitle)
        assertEquals("অ্যান্ড্রয়েড ডেভেলপার", snap.userBio)
        assertFalse(snap.backgroundAssistantEnabled)
        assertFalse(snap.animatedBackgroundEnabled)

        // Restore crisp enabled defaults
        prefs.setUserProfileEnabled(true)
        prefs.setBackgroundAssistantEnabled(true)
        prefs.setAnimatedBackgroundEnabled(true)
        assertTrue(prefs.settingsFlow.first().userProfileEnabled)
        assertTrue(prefs.settingsFlow.first().backgroundAssistantEnabled)

        // 2. SathiAiService honors userProfileEnabled flag
        val disabledGreet = ai.generateCompanionReply(
            userMessage = "হ্যালো",
            language = SathiLanguage.BN,
            userName = "বাইজিদ",
            memories = emptyList(),
            recentHistory = emptyList(),
            userProfileEnabled = false
        ).getOrThrow()
        assertTrue(disabledGreet.replyText.contains("বন্ধু"))

        // 3. HomeVoiceScreen displays User Profile card + Enable button + Background controls + Error Box
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("user_profile_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("user_profile_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("sheet_profile_enable_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("save_user_profile_button").assertIsDisplayed()

        // Close sheet via Espresso pressBack or clicking outside — use BackDispatcher via Activity
        composeTestRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_conversation_list")
            .performScrollToNode(hasTestTag("user_profile_hub_card"))
        composeTestRule.onNodeWithTag("user_profile_hub_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("user_profile_enable_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("user_profile_enable_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("background_update_enable_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("background_sync_now_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("home_conversation_list")
            .performScrollToNode(hasTestTag("sathi_error_box"))
        composeTestRule.onNodeWithTag("sathi_error_box").assertIsDisplayed()
        composeTestRule.onNodeWithTag("error_box_scan_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("error_box_clear_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    fun `dark neon-glass home layout displays live clock header, 3D orbital logo, weather card, and 3 quick cards`(): Unit = runBlocking {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_clock_header").assertIsDisplayed()
        composeTestRule.onNodeWithTag("center_ai_logo").assertIsDisplayed()
        composeTestRule.onNodeWithTag("center_idle_mouth_wave").assertIsDisplayed()
        assertTrue(
            composeTestRule.onAllNodesWithText("নিচের গোল মাইক্রোফোন বাটনে ট্যাপ করে", substring = true)
                .fetchSemanticsNodes().isEmpty()
        )

        composeTestRule.onNodeWithTag("home_conversation_list")
            .performScrollToNode(hasTestTag("live_weather_card"))
        composeTestRule.onNodeWithTag("live_weather_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("home_conversation_list")
            .performScrollToNode(hasTestTag("quick_feature_cards_row"))
        composeTestRule.onNodeWithTag("screen_quick_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("memories_quick_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("language_quick_card").assertIsDisplayed()

        // Toggle language via Language quick card and toggle back
        composeTestRule.onNodeWithTag("language_quick_card").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule.onAllNodesWithText("Language").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Language").assertIsDisplayed()
        composeTestRule.onNodeWithTag("language_quick_card").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule.onAllNodesWithText("ভাষা").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("ভাষা").assertIsDisplayed()
    }

    @Test
    fun `gemini model ranking excludes deprecated 2_0 models and prioritizes newest flash models`() {
        val defaults = SathiAiService.DEFAULT_GEMINI_MODELS
        assertTrue(defaults.isNotEmpty())
        assertTrue(defaults.none { it.contains("gemini-2.0") || it.contains("gemini-1.") })

        val ranked = SathiAiService.rankGeminiModelIds(
            listOf(
                "models/gemini-2.0-flash",
                "models/gemini-2.5-flash-lite",
                "models/gemini-2.5-flash",
                "models/gemini-3.1-flash-lite-preview",
                "models/gemini-3-flash-preview"
            )
        )
        assertTrue(ranked.none { it.contains("gemini-2.0") })
        assertTrue(ranked.first().startsWith("gemini-3"))
        assertTrue(ranked.contains("gemini-2.5-flash"))
    }

    @Test
    fun `voice controller live session, mute toggle, and speak queueing stay responsive`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val captured = mutableListOf<String>()
        val controller = com.example.data.VoiceController(context) { transcript ->
            captured.add(transcript)
        }
        try {
            controller.startLiveSession(SathiLanguage.BN, preferOffline = false)
            assertTrue(controller.state.value.liveSessionActive)
            assertFalse(controller.state.value.muted)

            controller.setMuted(true)
            assertTrue(controller.state.value.muted)

            controller.setMuted(false)
            assertFalse(controller.state.value.muted)

            controller.commitPartialOrRestartListening(SathiLanguage.BN, preferOffline = false)
            assertFalse(controller.state.value.muted)

            controller.speak(
                text = "**সাথী কেমন আছো?** https://example.com",
                language = SathiLanguage.BN,
                voiceProfile = com.example.model.SathiVoiceProfile.FEMALE,
                mood = com.example.model.SathiMood.WARM,
                autoResumeLiveAfter = true
            )
            controller.stopLiveSession()
            assertFalse(controller.state.value.liveSessionActive)
            assertFalse(controller.state.value.muted)
        } finally {
            controller.release()
        }
    }

    @Test
    fun `multi-app control, phone home page, openai and elevenlabs keys, video guide, and get-key buttons work`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val ai = SathiAiService()
        val offline = OfflineCompanionEngine()

        // 1. Direct app opening for YouTube, Facebook, Instagram, WhatsApp, Messenger, Free Fire, and Phone Home Page
        val ytTurn = ai.generateCompanionReply("YouTube খোলো", SathiLanguage.BN, "বস", emptyList(), emptyList()).getOrThrow()
        assertEquals(PhoneActionType.OPEN_APP, ytTurn.actionType)
        assertEquals("YouTube", ytTurn.actionParam)

        val fbTurn = ai.generateCompanionReply("Facebook ওপেন করো", SathiLanguage.BN, "বস", emptyList(), emptyList()).getOrThrow()
        assertEquals(PhoneActionType.OPEN_APP, fbTurn.actionType)
        assertEquals("Facebook", fbTurn.actionParam)

        val igTurn = ai.generateCompanionReply("Instagram চালু করো", SathiLanguage.BN, "বস", emptyList(), emptyList()).getOrThrow()
        assertEquals(PhoneActionType.OPEN_APP, igTurn.actionType)
        assertEquals("Instagram", igTurn.actionParam)

        val waTurn = ai.generateCompanionReply("WhatsApp এ যাও", SathiLanguage.BN, "বস", emptyList(), emptyList()).getOrThrow()
        assertEquals(PhoneActionType.OPEN_APP, waTurn.actionType)
        assertEquals("WhatsApp", waTurn.actionParam)

        val msgTurn = ai.generateCompanionReply("Messenger খোলো", SathiLanguage.BN, "বস", emptyList(), emptyList()).getOrThrow()
        assertEquals(PhoneActionType.OPEN_APP, msgTurn.actionType)
        assertEquals("Messenger", msgTurn.actionParam)

        val ffTurn = ai.generateCompanionReply("Free Fire গেমটা খোলো", SathiLanguage.BN, "বস", emptyList(), emptyList()).getOrThrow()
        assertEquals(PhoneActionType.OPEN_APP, ffTurn.actionType)
        assertEquals("Free Fire", ffTurn.actionParam)

        val homeTurn = ai.generateCompanionReply("ফোনের হোম পেজে যাও", SathiLanguage.BN, "বস", emptyList(), emptyList()).getOrThrow()
        assertEquals(PhoneActionType.GO_HOME, homeTurn.actionType)

        // Offline parity for Free Fire, Instagram, and Phone Home Page
        assertEquals("Free Fire", offline.respondOffline("ফ্রি ফায়ার চালু করো", SathiLanguage.BN, "বস").actionParam)
        assertEquals("Instagram", offline.respondOffline("Instagram খোলো", SathiLanguage.BN, "বস").actionParam)
        assertEquals(PhoneActionType.GO_HOME, offline.respondOffline("ফোনের হোম পেজ", SathiLanguage.BN, "বস").actionType)

        // Informational query mentioning Free Fire must NOT open the game
        val ffQuestion = ai.generateCompanionReply("ফ্রি ফায়ার কত সালের গেম?", SathiLanguage.BN, "বস", emptyList(), emptyList()).getOrThrow()
        assertNotEquals(PhoneActionType.OPEN_APP, ffQuestion.actionType)

        // 2. OpenAI & ElevenLabs key sanitization, validation, and DataStore persistence
        assertEquals(
            "sk-proj-testKey1234567890",
            SathiAiService.sanitizeOpenAiKeyInput("Key: \"sk-proj-testKey\n1234567890\"")
        )
        assertEquals(
            "sk_1234567890abcdef123456",
            SathiAiService.sanitizeElevenLabsKeyInput("  sk_1234567890abcdef123456 \u200B ")
        )
        assertTrue(ai.verifyOpenAiApiKey("   ", SathiLanguage.BN).isFailure)
        assertTrue(ai.verifyElevenLabsApiKey("short", SathiLanguage.BN).isFailure)

        val prefs = com.example.core.SathiPreferences(context)
        prefs.saveOpenAiApiKey("sk-test-openai-1234567890", verified = true)
        prefs.saveElevenLabsApiKey("sk_elevenlabs_1234567890", verified = true)
        prefs.saveElevenLabsVoiceId("EXAVITQu4vr4xnSDxMaL")
        val stored = prefs.settingsFlow.first()
        assertEquals("sk-test-openai-1234567890", stored.openAiApiKey)
        assertTrue(stored.openAiKeyVerified)
        assertEquals("sk_elevenlabs_1234567890", stored.elevenLabsApiKey)
        assertTrue(stored.elevenLabsKeyVerified)
        assertEquals("EXAVITQu4vr4xnSDxMaL", stored.elevenLabsVoiceId)
        prefs.saveOpenAiApiKey("", verified = false)
        prefs.saveElevenLabsApiKey("", verified = false)
        prefs.saveElevenLabsVoiceId("")

        // 3. Home quick-key dialog shows top video player + Settings shows Voiceover video & API Key Hub video
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("user_profile_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("top_admin_key_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quick_api_key_video_card").assertIsDisplayed()
        composeTestRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("সেটিংস").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("settings_main_list")
            .performScrollToNode(hasTestTag("voice_section_elevenlabs_video_button"))
        composeTestRule.onNodeWithTag("voice_section_elevenlabs_video_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("settings_main_list")
            .performScrollToNode(hasTestTag("api_key_video_tutorial_card"))
        composeTestRule.onNodeWithTag("api_key_video_tutorial_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("watch_api_key_video_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("settings_main_list")
            .performScrollToNode(hasTestTag("get_google_api_key_button"))
        composeTestRule.onNodeWithTag("get_google_api_key_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("optional_gemini_key_input").assertIsDisplayed()

        composeTestRule.onNodeWithTag("settings_main_list")
            .performScrollToNode(hasTestTag("get_openai_api_key_button"))
        composeTestRule.onNodeWithTag("get_openai_api_key_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("openai_api_key_input").assertIsDisplayed()

        composeTestRule.onNodeWithTag("settings_main_list")
            .performScrollToNode(hasTestTag("get_elevenlabs_api_key_button"))
        composeTestRule.onNodeWithTag("get_elevenlabs_api_key_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("elevenlabs_api_key_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_main_list")
            .performScrollToNode(hasTestTag("elevenlabs_voice_id_input"))
        composeTestRule.onNodeWithTag("elevenlabs_voice_id_input").assertIsDisplayed()
    }

    @Test
    fun `3 api modes, backup key failover on 429, scoped key verification, search key validation, and datastore persistence work`(): Unit = runBlocking {
        // 1. Key slot ordering & cooldown rotation across AUTO, GOOGLE_ONLY, OPENAI_ONLY
        val ai = SathiAiService()
        val g1 = "AIzaSyPrimaryTestKey1234567"
        val g2 = "AIzaSyBackupTestKey12345678"
        val o1 = "sk-proj-primaryOpenAiKey12345"
        val o2 = "sk-proj-backupOpenAiKey123456"

        val autoSlots = ai.buildOrderedKeySlots(
            mode = com.example.core.SathiAiProviderMode.AUTO,
            geminiPrimary = g1,
            geminiBackup = g2,
            openAiPrimary = o1,
            openAiBackup = o2
        )
        assertEquals(listOf("Google #1", "Google #2", "OpenAI #1", "OpenAI #2"), autoSlots.map { it.label })

        val googleOnlySlots = ai.buildOrderedKeySlots(
            mode = com.example.core.SathiAiProviderMode.GOOGLE_ONLY,
            geminiPrimary = g1,
            geminiBackup = g2,
            openAiPrimary = o1,
            openAiBackup = o2
        )
        assertEquals(listOf("Google #1", "Google #2"), googleOnlySlots.map { it.label })

        val openAiOnlySlots = ai.buildOrderedKeySlots(
            mode = com.example.core.SathiAiProviderMode.OPENAI_ONLY,
            geminiPrimary = g1,
            geminiBackup = g2,
            openAiPrimary = o1,
            openAiBackup = o2
        )
        assertEquals(listOf("OpenAI #1", "OpenAI #2"), openAiOnlySlots.map { it.label })

        // Rate-limited primary moves to end of rotation automatically
        ai.markKeyRateLimited(g1)
        val rotated = ai.buildOrderedKeySlots(
            mode = com.example.core.SathiAiProviderMode.AUTO,
            geminiPrimary = g1,
            geminiBackup = g2,
            openAiPrimary = o1,
            openAiBackup = o2
        )
        assertEquals("Google #2", rotated.first().label)
        assertEquals("Google #1", rotated.last().label)
        ai.clearKeyCooldown(g1)

        // 2. Mock OkHttpClient verifying Google plain probe, OpenAI scoped chat probe, ElevenLabs TTS probe, and 429 failover
        val seenKeys = mutableListOf<String>()
        val mockClient = okhttp3.OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                val url = req.url.toString()
                val jsonType = "application/json; charset=utf-8".toMediaType()
                when {
                    url.contains("generativelanguage.googleapis.com") && url.contains(":generateContent") -> {
                        val key = req.header("x-goog-api-key").orEmpty()
                        seenKeys.add(key)
                        if (key == g1) {
                            okhttp3.Response.Builder()
                                .request(req)
                                .protocol(okhttp3.Protocol.HTTP_1_1)
                                .code(429)
                                .message("Too Many Requests")
                                .body("""{"error":{"message":"Quota exceeded"}}""".toResponseBody(jsonType))
                                .build()
                        } else if (key == g2 || key == "AIzaSyVerifyPlainKey1234567") {
                            okhttp3.Response.Builder()
                                .request(req)
                                .protocol(okhttp3.Protocol.HTTP_1_1)
                                .code(200)
                                .message("OK")
                                .body("""{"candidates":[{"content":{"parts":[{"text":"বস, ব্যাকআপ Google #2 থেকে উত্তর দিচ্ছি!"}]}}]}""".toResponseBody(jsonType))
                                .build()
                        } else {
                            okhttp3.Response.Builder()
                                .request(req)
                                .protocol(okhttp3.Protocol.HTTP_1_1)
                                .code(401)
                                .message("Unauthorized")
                                .body("""{"error":{"message":"API key not valid"}}""".toResponseBody(jsonType))
                                .build()
                        }
                    }
                    url.contains("generativelanguage.googleapis.com") -> {
                        // Simulate discovery endpoint returning 403/empty while plain generateContent still works
                        okhttp3.Response.Builder()
                            .request(req)
                            .protocol(okhttp3.Protocol.HTTP_1_1)
                            .code(403)
                            .message("Forbidden")
                            .body("""{"error":{"message":"ListModels restricted"}}""".toResponseBody(jsonType))
                            .build()
                    }
                    url.contains("api.openai.com/v1/chat/completions") -> {
                        val auth = req.header("Authorization").orEmpty().removePrefix("Bearer ").trim()
                        seenKeys.add(auth)
                        okhttp3.Response.Builder()
                            .request(req)
                            .protocol(okhttp3.Protocol.HTTP_1_1)
                            .code(200)
                            .message("OK")
                            .body("""{"choices":[{"message":{"content":"বস, OpenAI ব্যাকআপ থেকে পরিষ্কার উত্তর দিচ্ছি!"}}]}""".toResponseBody(jsonType))
                            .build()
                    }
                    url.contains("api.elevenlabs.io/v1/text-to-speech") -> {
                        okhttp3.Response.Builder()
                            .request(req)
                            .protocol(okhttp3.Protocol.HTTP_1_1)
                            .code(200)
                            .message("OK")
                            .body(ByteArray(16).toResponseBody("audio/mpeg".toMediaType()))
                            .build()
                    }
                    url.contains("api.elevenlabs.io/") -> {
                        // Simulate TTS-only key that gets 401 on /v1/user, /v1/voices, /v1/models
                        okhttp3.Response.Builder()
                            .request(req)
                            .protocol(okhttp3.Protocol.HTTP_1_1)
                            .code(401)
                            .message("Unauthorized")
                            .body("""{"detail":{"message":"missing_permissions"}}""".toResponseBody(jsonType))
                            .build()
                    }
                    else -> okhttp3.Response.Builder()
                        .request(req)
                        .protocol(okhttp3.Protocol.HTTP_1_1)
                        .code(404)
                        .message("Not Found")
                        .body("".toResponseBody(jsonType))
                        .build()
                }
            }
            .build()

        val mockAi = SathiAiService(customHttpClient = mockClient)

        // Verification checks for all 3 providers succeed cleanly
        assertTrue(mockAi.verifyGoogleApiKey("AIzaSyVerifyPlainKey1234567", SathiLanguage.BN).isSuccess)
        assertTrue(mockAi.verifyOpenAiApiKey(o1, SathiLanguage.BN).isSuccess)
        assertTrue(mockAi.verifyElevenLabsApiKey("sk_elevenlabs_tts_only_1234567890", SathiLanguage.BN).isSuccess)

        // Failover Scenario A: Google #1 (429) -> seamlessly succeeds via Google Backup #2 (200)
        seenKeys.clear()
        val googleFailoverTurn = mockAi.generateCompanionReply(
            userMessage = "কোয়ান্টাম কম্পিউটিং কী বুঝিয়ে দাও",
            language = SathiLanguage.BN,
            userName = "বস",
            memories = emptyList(),
            recentHistory = emptyList(),
            apiKey = g1,
            geminiBackupApiKey = g2,
            openAiApiKey = o1,
            aiProviderMode = com.example.core.SathiAiProviderMode.AUTO
        ).getOrThrow()
        assertTrue(googleFailoverTurn.replyText.contains("Google #2"))
        assertTrue(seenKeys.contains(g1))
        assertTrue(seenKeys.contains(g2))

        // Failover Scenario B: Google #1 (429) with no Google #2 -> seamlessly fails over to OpenAI #1 (200) in AUTO mode
        seenKeys.clear()
        mockAi.clearKeyCooldown(g1)
        val crossProviderTurn = mockAi.generateCompanionReply(
            userMessage = "আর্টিফিশিয়াল ইন্টেলিজেন্স কীভাবে কাজ করে?",
            language = SathiLanguage.BN,
            userName = "বস",
            memories = emptyList(),
            recentHistory = emptyList(),
            apiKey = g1,
            geminiBackupApiKey = "",
            openAiApiKey = o1,
            aiProviderMode = com.example.core.SathiAiProviderMode.AUTO
        ).getOrThrow()
        assertTrue(crossProviderTurn.replyText.contains("OpenAI"))
        assertTrue(seenKeys.contains(g1))
        assertTrue(seenKeys.contains(o1))

        // 3. Search API key sanitization & DataStore persistence for all new keys + mode + backup/import
        assertEquals(
            "tvly-dev-abc1234567890xyz",
            com.example.data.WebSearchService.sanitizeSearchApiKeyInput("  \"tvly-dev-abc1234567890xyz\" \u200B ")
        )
        assertTrue(com.example.data.WebSearchService().verifySearchApiKey("short", SathiLanguage.BN).isFailure)

        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = com.example.core.SathiPreferences(context)
        prefs.setAiProviderMode(com.example.core.SathiAiProviderMode.GOOGLE_ONLY)
        prefs.saveCustomGeminiApiKeyBackup(g2)
        prefs.saveOpenAiApiKeyBackup(o2, verified = true)
        prefs.saveSearchApiKey("tvly-dev-abc1234567890xyz", verified = true)
        prefs.saveElevenLabsApiKeyBackup("sk_backup_elevenlabs_1234567890", verified = true)

        val saved = prefs.settingsFlow.first()
        assertEquals(com.example.core.SathiAiProviderMode.GOOGLE_ONLY, saved.aiProviderMode)
        assertEquals(g2, saved.customGeminiApiKeyBackup)
        assertEquals(o2, saved.openAiApiKeyBackup)
        assertTrue(saved.openAiBackupKeyVerified)
        assertEquals("tvly-dev-abc1234567890xyz", saved.searchApiKey)
        assertTrue(saved.searchKeyVerified)
        assertEquals("sk_backup_elevenlabs_1234567890", saved.elevenLabsApiKeyBackup)
        assertTrue(saved.elevenLabsBackupKeyVerified)

        val exported = prefs.exportBackupJson(saved)
        assertFalse(exported.contains("tvly-dev-abc1234567890xyz"))
        prefs.setAiProviderMode(com.example.core.SathiAiProviderMode.AUTO)
        prefs.importBackupJson(exported).getOrThrow()
        val restored = prefs.settingsFlow.first()
        assertEquals(com.example.core.SathiAiProviderMode.GOOGLE_ONLY, restored.aiProviderMode)

        // Reset test preferences cleanly
        prefs.setAiProviderMode(com.example.core.SathiAiProviderMode.AUTO)
        prefs.saveCustomGeminiApiKeyBackup("")
        prefs.saveOpenAiApiKeyBackup("", verified = false)
        prefs.saveSearchApiKey("", verified = false)
        prefs.saveElevenLabsApiKeyBackup("", verified = false)
    }

    @Test
    fun `settings shows 3 modes, dual backup key fields, middle search api section, and quick key dialog tabs work`(): Unit = runBlocking {
        // 1. Home quick key dialog shows 3 mode pills, 4 provider tabs (including Search), and input field
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("top_admin_key_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quick_api_key_video_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_api_mode_row").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_mode_auto_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_mode_google_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_mode_openai_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_tab_google").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_tab_openai").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_tab_search").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quick_tab_elevenlabs").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_api_key_input").performScrollTo().assertIsDisplayed()

        composeTestRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        composeTestRule.waitForIdle()

        // 2. Settings screen shows 3 Modes card, dual backup fields (#1 & #2), and middle Search API Key + Portal links
        composeTestRule.onNodeWithText("সেটিংস").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("settings_main_list")
            .performScrollToNode(hasTestTag("api_mode_selector_card"))
        composeTestRule.onNodeWithTag("api_mode_selector_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("api_mode_auto_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("api_mode_google_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("api_mode_openai_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("settings_main_list")
            .performScrollToNode(hasTestTag("backup_gemini_key_input"))
        composeTestRule.onNodeWithTag("backup_gemini_key_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("save_backup_gemini_key_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("settings_main_list")
            .performScrollToNode(hasTestTag("backup_openai_key_input"))
        composeTestRule.onNodeWithTag("backup_openai_key_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("save_backup_openai_key_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("settings_main_list")
            .performScrollToNode(hasTestTag("get_search_api_key_button"))
        composeTestRule.onNodeWithTag("get_search_api_key_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("all_api_portals_row").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_main_list")
            .performScrollToNode(hasTestTag("search_api_key_input"))
        composeTestRule.onNodeWithTag("search_api_key_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("save_search_key_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("settings_main_list")
            .performScrollToNode(hasTestTag("backup_elevenlabs_key_input"))
        composeTestRule.onNodeWithTag("backup_elevenlabs_key_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("save_backup_elevenlabs_key_button").assertIsDisplayed()
    }
}

