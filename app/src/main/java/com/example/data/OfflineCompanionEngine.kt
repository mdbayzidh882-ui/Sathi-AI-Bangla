package com.example.data

import com.example.model.MemoryCategory
import com.example.model.PhoneActionType
import com.example.model.SathiLanguage
import com.example.model.SathiMood

class OfflineCompanionEngine(
    private val packManager: OfflinePackManager? = null
) {
    private var storyCursor = 0
    private var jokeCursor = 0
    private var chatCursor = 0

    fun respondOffline(
        input: String,
        language: SathiLanguage,
        userName: String
    ): SathiTurnResult {
        val text = input.trim()
        val lower = text.lowercase()

        if (lower.startsWith("থামো") || lower == "থাম" || lower.startsWith("stop")) {
            val reply = if (language == SathiLanguage.BN) {
                "জি বস, আমি থেমে গেলাম! বলুন এখন কী শুনতে বা করতে চান?"
            } else {
                "Okay Boss, I stopped! What would you like me to do next?"
            }
            return turn(reply, SathiMood.WARM)
        }

        // 1. Creator rule (scoped so 'ছবি তৈরি' etc. are not misrouted)
        if (lower.contains("বানিয়ে") || lower.contains("বানিয়ে") || lower.contains("বানাইছে") ||
            lower.contains("নির্মাতা") ||
            lower.contains("কে তৈরি") || lower.contains("কার তৈরি") || lower.contains("তোমাকে তৈরি") || lower.contains("তোমারে তৈরি") ||
            lower.contains("who made") || lower.contains("created you") || lower.contains("creator")
        ) {
            return turn(
                reply = "আমাকে বানিয়েছেন মোহাম্মদ বাইজিদ হাসান। অফলাইনেও আমি আপনার সাথে আছি!",
                mood = SathiMood.WARM
            )
        }

        // 2. Identity & Name
        if (lower.contains("তোমার নাম") || lower.contains("আপনার নাম") || lower.contains("what is your name") ||
            lower.contains("your name") || lower == "তুমি কে" || lower == "তুমি কে?" ||
            lower == "আপনি কে" || lower.contains("who are you")
        ) {
            val reply = if (language == SathiLanguage.BN) {
                "আসসালামু আলাইকুম! আমার নাম সাথী এআই (Sathi AI), আপনার ব্যক্তিগত এআই বন্ধু। আমাকে বানিয়েছেন মোহাম্মদ বাইজিদ হাসান।"
            } else {
                "Assalamu Alaikum! My name is Sathi AI (সাথী এআই), your personal AI companion created by Mohammad Bayzid Hasan."
            }
            return turn(reply, SathiMood.HAPPY)
        }

        // 2b. Offline self-capability answer
        SathiAiService.detectCapabilitySelfQuery(lower, language, hasApiKey = false)?.let { cap ->
            return turn(
                reply = if (language == SathiLanguage.BN) {
                    "$cap\n\n(নোট: এখন আপনি অফলাইন মোডে আছেন—ইন্টারনেট ছাড়াই ডাউনলোড করা বিষয়, সময়, গণিত, একক রূপান্তর, গল্প-কৌতুক ও ফোন কন্ট্রোল ব্যবহার করতে পারবেন।)"
                } else {
                    "$cap\n\n(Note: You are currently offline — saved pack articles, time, math, unit conversion, stories, and phone controls work without internet.)"
                },
                mood = SathiMood.HAPPY
            )
        }

        // 3. Time / Date / Day (works accurately 100% offline!)
        if (SathiAiService.isTimeOrDateQuery(lower)) {
            return turn(SathiAiService.formatCurrentTimeAndDate(language), SathiMood.WARM)
        }

        // 3b. Emergency SOS Trigger offline
        if (SathiAiService.isEmergencySosTrigger(lower)) {
            val reply = if (language == SathiLanguage.BN) {
                "জরুরি SOS চালু করছি বস! আপনার বিশ্বস্ত পরিচিতিদের কাছে সাহায্যের বার্তা পাঠানো হচ্ছে—ঘাবড়াবেন না।"
            } else {
                "Triggering Emergency SOS now, Boss! Preparing your alert for trusted contacts."
            }
            return turn(reply, SathiMood.COMFORTING, PhoneActionType.EMERGENCY_SOS)
        }

        // 4. Verified built-in facts, Downloaded Knowledge Pack, Unit Converter & Math
        SathiAiService.tryEvaluateMath(text, language)?.let { mathReply ->
            return turn(mathReply, SathiMood.SERIOUS)
        }
        SathiAiService.tryConvertUnits(text, language)?.let { unitReply ->
            return turn(unitReply, SathiMood.SERIOUS)
        }
        SathiAiService.matchVerifiedBuiltInFact(lower, language)?.let { factReply ->
            return turn(factReply, SathiMood.SERIOUS)
        }

        // Check offline pack BEFORE declining live search so stored encyclopedia facts always answer offline!
        packManager?.searchOfflineKnowledge(text, language)?.let { packHit ->
            return turn(packHit, SathiMood.SERIOUS)
        }

        // 5. Image generation preview routing (shows clear Sample Preview card even offline)
        SathiAiService.detectImageGenerationPrompt(text, lower)?.let { imgPrompt ->
            val reply = if (language == SathiLanguage.BN) {
                "\"$imgPrompt\"-এর জন্য নমুনা ছবি প্রিভিউ তৈরি করছি..."
            } else {
                "Creating a sample preview image for \"$imgPrompt\"..."
            }
            return turn(reply, SathiMood.HAPPY, PhoneActionType.GENERATE_IMAGE, imgPrompt)
        }

        // 5b. System Navigation (Home / Back), Morning Briefing & Multi-Task Creation
        SathiAiService.detectSystemNavAction(lower, language)?.let { return it }
        SathiAiService.detectMorningBriefing(lower, language)?.let { return it }
        SathiAiService.detectMultiTaskCommand(text, lower, language)?.let { return it }

        // 5c. Direct on-screen UI commands offline (Send, Next, Publish, Write Title)
        SathiAiService.detectScreenUiCommand(text, lower, language)?.let { screenTurn ->
            return screenTurn
        }

        // 5d. WhatsApp voice/video call intent
        SathiAiService.detectWhatsAppCall(text, lower, language)?.let { return it }

        // 6. Social Apps & Friend WhatsApp/Messenger Search / SMS / Comment / Reply offline
        SathiAiService.detectSocialActionOrOpen(text, lower, language)?.let { socialTurn ->
            return socialTurn
        }

        // Open or search YouTube accurately offline
        SathiAiService.detectYouTubeAction(text, lower, language)?.let { ytTurn ->
            return ytTurn
        }

        val isQuestion = SathiAiService.isInformationalQuestion(text, lower)

        val wantsSettingsSub = !isQuestion &&
            (lower.contains("সেটিংস") || lower.contains("সেটিংসে") || lower.contains("settings")) &&
            (lower.contains("যাও") || lower.contains("খোলো") || lower.contains("খুলো") ||
                lower.contains("ওপেন") || lower.contains("অন কর") ||
                lower.contains("open") || lower.contains("go to"))
        val directAppTarget = SathiAiService.detectDirectAppLaunchTarget(text, lower, isQuestion)
        // Open Settings or other phone apps offline
        if (!isQuestion && (wantsSettingsSub || directAppTarget != null ||
                lower.startsWith("open ") || lower.startsWith("launch ") ||
                lower.contains("খোলো") || lower.contains("খুলো") || lower.contains("খুলে") ||
                lower.contains("ওপেন") || lower.contains("চালু কর") || lower.contains("অন কর") ||
                lower.contains("ঢোকো") || lower.contains("ঢোকাও") || lower.contains("ঢুকো") ||
                lower.contains("নিয়ে যাও"))
        ) {
            val offlineAppTarget = directAppTarget ?: text
                .replace(Regex("(open|launch|start|go\\s+to)", RegexOption.IGNORE_CASE), "")
                .replace(Regex("(তুমি|আপনি|দয়া করে|দয়া করে|প্লিজ|একটু|আমাকে)"), "")
                .replace("খুলে দাও", "")
                .replace("খোলো", "")
                .replace("খুলো", "")
                .replace("ওপেন করো", "")
                .replace("ওপেন", "")
                .replace("চালু করো", "")
                .replace("অন করো", "")
                .replace("ঢোকো", "")
                .replace("ঢোকাও", "")
                .replace("ঢুকো", "")
                .replace("নিয়ে যাও", "")
                .replace("সেটিংসে যাও", "সেটিংস")
                .replace("যাও", "")
                .replace("অ্যাপে", "")
                .replace("অ্যাপ", "")
                .replace("গেম", "")
                .replace(Regex("\\s+"), " ")
                .trim()
            if (offlineAppTarget.isNotBlank()) {
                val reply = if (language == SathiLanguage.BN) {
                    "জি, ফোনে $offlineAppTarget অ্যাপটি খুলে দিচ্ছি।"
                } else {
                    "Opening $offlineAppTarget for you."
                }
                return turn(reply, SathiMood.WARM, PhoneActionType.OPEN_APP, offlineAppTarget)
            }
        }

        // 7. Flashlight ON / OFF & Volume
        if (!isQuestion && (lower.contains("flashlight on") || lower.contains("torch on") ||
                ((lower.contains("ফ্ল্যাশ") || lower.contains("টর্চ") || lower.contains("লাইট")) &&
                    (lower.contains("চালু") || lower.contains("জ্বালাও") || lower.contains("অন"))))
        ) {
            val reply = if (language == SathiLanguage.BN) "জি, আমি অফলাইনেই ফ্ল্যাশলাইট চালু করছি।"
            else "Sure, turning on the flashlight offline."
            return turn(reply, SathiMood.WARM, PhoneActionType.FLASHLIGHT_ON)
        }

        if (!isQuestion && (lower.contains("flashlight off") || lower.contains("torch off") ||
                ((lower.contains("ফ্ল্যাশ") || lower.contains("টর্চ") || lower.contains("লাইট")) &&
                    (lower.contains("বন্ধ") || lower.contains("অফ"))))
        ) {
            val reply = if (language == SathiLanguage.BN) "জি, ফ্ল্যাশলাইট বন্ধ করছি।"
            else "Turning off the flashlight."
            return turn(reply, SathiMood.WARM, PhoneActionType.FLASHLIGHT_OFF)
        }

        if (!isQuestion && (lower.contains("volume up") || (lower.contains("ভলিউম") && (lower.contains("বাড়া") || lower.contains("বাড়া") || lower.contains("বেশি"))))) {
            val reply = if (language == SathiLanguage.BN) "জি, অফলাইনে ভলিউম বাড়িয়ে দিচ্ছি।" else "Increasing media volume offline."
            return turn(reply, SathiMood.WARM, PhoneActionType.VOLUME_UP)
        }
        if (!isQuestion && (lower.contains("volume down") || (lower.contains("ভলিউম") && (lower.contains("কমা") || lower.contains("কম"))))) {
            val reply = if (language == SathiLanguage.BN) "জি, অফলাইনে ভলিউম কমিয়ে দিচ্ছি।" else "Lowering media volume offline."
            return turn(reply, SathiMood.WARM, PhoneActionType.VOLUME_DOWN)
        }

        // 8. Alarm / Timer / Call
        if (!isQuestion && (lower.contains("alarm") || lower.contains("অ্যালার্ম"))) {
            val timeMatch = Regex("(\\d{1,2})[:.](\\d{2})").find(lower)
            val hourOnly = Regex("(\\d{1,2})").find(lower)?.groupValues?.getOrNull(1)?.toIntOrNull()
            val param = timeMatch?.let { "${it.groupValues[1].padStart(2, '0')}:${it.groupValues[2]}" }
                ?: hourOnly?.let { "${it.coerceIn(0, 23).toString().padStart(2, '0')}:00" }
                ?: "07:00"
            val reply = if (language == SathiLanguage.BN) {
                "আমি অফলাইনে আপনার জন্য $param সময়ে অ্যালার্ম সেট করছি।"
            } else {
                "Setting an offline alarm for $param."
            }
            return turn(reply, SathiMood.WARM, PhoneActionType.SET_ALARM, param, "Sathi Alarm")
        }

        if (!isQuestion && (lower.contains("timer") || lower.contains("টাইমার"))) {
            val num = Regex("(\\d+)").find(lower)?.groupValues?.get(1)?.toIntOrNull() ?: 5
            val seconds = if (lower.contains("sec") || lower.contains("সেকেন্ড")) num else num * 60
            val reply = if (language == SathiLanguage.BN) {
                "আমি অফলাইনে $seconds সেকেন্ডের টাইমার চালু করছি।"
            } else {
                "Starting an offline timer for $seconds seconds."
            }
            return turn(reply, SathiMood.WARM, PhoneActionType.SET_TIMER, seconds.toString(), "Sathi Timer")
        }

        if (!isQuestion && (lower.startsWith("call ") || lower.contains("কল কর") || lower.contains("ফোন কর"))) {
            val digits = Regex("(\\+?\\d[\\d\\s-]{4,})").find(text)?.value?.trim() ?: ""
            val reply = if (language == SathiLanguage.BN) {
                "জি বস, অফলাইন কল করার আগে ডায়ালার প্রস্তুত করছি।"
            } else {
                "Boss, preparing the phone dialer offline."
            }
            return turn(reply, SathiMood.WARM, PhoneActionType.CALL_CONFIRM, digits)
        }

        // 9. Stories, Jokes, Poems offline (only creative entertainment, not research about named works)
        val asksResearchAboutTitle = lower.contains("সম্পর্কে") || lower.contains("লেখক") ||
            lower.contains("সারাংশ") || lower.contains("বিশ্লেষণ") || lower.contains("কার লেখা")
        if (!asksResearchAboutTitle) {
            if (lower.contains("গল্প") || lower.contains("কাহিনী") || lower.contains("কাহিনি") || lower.contains("story")) {
                val story = SathiAiService.nextStory(language, storyCursor++, text)
                return turn(story, SathiMood.HAPPY)
            }
            if (lower.contains("কৌতুক") || lower.contains("জোক") || lower.contains("joke") || lower.contains("ধাঁধা")) {
                return turn(SathiAiService.nextJoke(language, jokeCursor++), SathiMood.PLAYFUL)
            }
            if (lower.contains("কবিতা") || lower.contains("poem")) {
                return turn(SathiAiService.nextPoem(language, jokeCursor++), SathiMood.WARM)
            }
        }

        // 10. Sad / Comforting mood (short personal turns only)
        val wordCount = text.split(Regex("\\s+")).count { it.isNotBlank() }
        val isShortTurn = wordCount <= 5 && !text.contains("?") && !text.contains("কেন") && !text.contains("কীভাবে")
        if (isShortTurn && (lower.contains("sad") || lower.contains("মন খারাপ") || lower.contains("কষ্ট") ||
                lower.contains("একা") || lower.contains("lonely") || lower.contains("tired") || lower.contains("ক্লান্ত"))
        ) {
            val reply = if (language == SathiLanguage.BN) {
                "$userName, মন খারাপ করবেন না। আমি আপনার সাথী—সবসময় আপনার পাশেই আছি। গভীর শ্বাস নিন, কঠিন সময় পেরিয়ে আলো আসবেই।"
            } else {
                "$userName, please don't feel down. Even offline, I am right here with you. Take a slow breath — brighter moments are ahead."
            }
            return turn(reply, SathiMood.COMFORTING)
        }

        // 11. Happy / Greeting (short greeting turns only)
        if (isShortTurn && (lower.contains("hello") || lower.contains("hi") || lower.contains("হ্যালো") ||
                lower.contains("সালাম") || lower.contains("আসসালামু") || lower.contains("কেমন আছ") || lower.contains("good morning"))
        ) {
            val reply = if (language == SathiLanguage.BN) {
                "আসসালামু আলাইকুম বস! অনেকক্ষণ পর তোমার মিষ্টি আওয়াজ শুনলাম! আমি তোমার অফলাইন Sathi AI। গল্প, কৌতুক, একক রূপান্তর, সাধারণ জ্ঞান বা ফোন কন্ট্রোলের জন্য বলো বস!"
            } else {
                "Assalamu Alaikum Boss! Great hearing your voice again! I am Sathi AI in offline mode — ask me for stories, jokes, unit conversions, saved knowledge, or phone actions!"
            }
            return turn(reply, SathiMood.HAPPY)
        }

        // 12. Live news & web queries gracefully explained offline
        if (lower.contains("খবর") || lower.contains("সংবাদ") || lower.contains("news")) {
            val reply = if (language == SathiLanguage.BN) {
                "সারা বাংলাদেশের আজকের তাজা খবর ও শিরোনাম আনতে ইন্টারনেট (Wi-Fi বা মোবাইল ডাটা) প্রয়োজন। নেটওয়ার্ক চালু হলেই আমাকে বলুন 'আজকের খবর বলো'—আমি সাথে সাথে সারা বাংলাদেশের খবর পড়ে শোনাব। এখন অফলাইনে চাইলে যেকোনো জেলার সাধারণ তথ্য, ইতিহাস, ইসলাম, স্বাস্থ্য বা গল্প শুনতে পারেন!"
            } else {
                "Today's live nationwide news requires an internet connection. Once back online, ask 'Tell me today's news' and I will fetch live headlines. Right now offline, you can ask about any saved topic, stories, math, or phone controls!"
            }
            return turn(reply, SathiMood.WARM)
        }

        if (SathiAiService.shouldTriggerWebSearch(text, lower)) {
            val savedPreview = packManager?.getAvailableTopicsPreview(5).orEmpty()
            val previewHintBn = if (savedPreview.isNotEmpty()) {
                "\n\nবর্তমান অফলাইন প্যাকে সংরক্ষিত কিছু বিষয়: ${savedPreview.joinToString(", ")}। চাইলে সেটিংস থেকে আরও ১৫০+ পূর্ণ বিষয় ডাউনলোড করে রাখতে পারবেন!"
            } else {
                "\n\nসেটিংস → 'অফলাইন প্যাক ডাউনলোড/আপডেট' দিলে আরও ১৫০+ বিষয় অফলাইনেই জানতে পারবেন।"
            }
            val reply = if (language == SathiLanguage.BN) {
                "আমি এখন অফলাইন মোডে আছি, তাই লাইভ ওয়েব সার্চের জন্য ইন্টারনেট প্রয়োজন।$previewHintBn"
            } else {
                "I'm currently in Offline Mode, so live web search needs internet. Update the Deep Offline Pack in Settings to answer 150+ topics without internet!"
            }
            return turn(reply, SathiMood.WARM)
        }

        // Varied, informative offline replies
        val variedBn = listOf(
            "জি বস, আমি মন দিয়ে শুনছি। অফলাইনে আমাকে গল্প, কবিতা, কৌতুক, একক রূপান্তর (যেমন: ৫ কেজি কত গ্রাম), সাধারণ জ্ঞান বা অ্যালার্ম-ফ্ল্যাশলাইট চালাতে বলতে পারেন।",
            "দারুণ বলেছেন বস! আপনি চাইলে সেটিংস থেকে আপনার পছন্দের যেকোনো বিষয় অফলাইন প্যাকে যুক্ত করতে পারবেন—তাহলে ইন্টারনেট ছাড়াও আমি আরও বেশি বলতে পারব।",
            "জি বস, আমি বুঝেছি। আপনার কি একটু মজার গল্প শুনতে ভালো লাগবে, নাকি ডাউনলোড করা তথ্য বা সময় জানতে চান?"
        )
        val variedEn = listOf(
            "I hear you, Boss! Even offline, you can ask for stories, poems, jokes, unit conversions, quick math, alarms, or saved knowledge.",
            "Thanks for sharing that, Boss. You can add custom topics in Settings -> Offline Pack so I know even more without internet!",
            "I'm right here beside you offline, Boss. Ask me anything from your downloaded pack or ask for a fresh story!"
        )
        val idx = chatCursor++ % variedBn.size
        val reply = if (language == SathiLanguage.BN) variedBn[idx] else variedEn[idx]
        return turn(reply, SathiMood.WARM)
    }

    private fun turn(
        reply: String,
        mood: SathiMood,
        action: PhoneActionType = PhoneActionType.NONE,
        param: String = "",
        secondary: String = ""
    ) = SathiTurnResult(
        replyText = reply,
        mood = mood,
        actionType = action,
        actionParam = param,
        secondaryParam = secondary,
        shouldSaveMemory = false,
        memoryCategory = MemoryCategory.NOTE,
        memoryTitle = "",
        memoryContent = ""
    )
}
