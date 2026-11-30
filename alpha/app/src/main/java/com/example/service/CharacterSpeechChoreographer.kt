package com.example.service

import com.example.data.model.AppLanguage
import com.example.data.model.CharacterAnimationCatalog
import com.example.data.model.CharacterAnimationEntry

/**
 * Gemini API -> 159-Animation Choreography Engine.
 *
 * Continuously drives body gestures, teaching poses, reactions, counting, emotions,
 * thinking, listening, and idle variety across ALL 159 animations of `sample_boy_rigged.glb`
 * in sync with the active Gemini phrase, word, punctuation, and language (Arabic & English).
 */
object CharacterSpeechChoreographer {

    data class ChoreographyCue(
        val animation: CharacterAnimationEntry,
        val facialExpressionId: String,
        val reasonTag: String
    )

    private val IDLE_ROTATION = listOf(
        "Idle_Normal",
        "Idle_Relaxed",
        "Idle_Happy",
        "Idle_Curious",
        "Idle_WeightShift",
        "Idle_BreathingDeep",
        "Idle_LookAround",
        "Idle_Confident",
        "Idle_HandsBehindBack",
        "Idle_HandsOnHips",
        "Idle"
    )

    private val THINKING_ROTATION = listOf(
        "Think_HandOnChin",
        "Think_LookUp",
        "Think_HandToMouth",
        "Think_ScratchHead",
        "Think_LookSide",
        "Emotion_Thinking",
        "Think_Original",
        "Think"
    )

    private val LISTENING_ROTATION = listOf(
        "Listen_Attentive",
        "Listen_HeadTilt",
        "Listen_Curious",
        "Listen_Nodding",
        "Hand_To_Ear"
    )

    private val EXPLAIN_SPEAKING_ROTATION = listOf(
        "Present_Lesson",
        "Introduce_Topic",
        "Explain_OpenHands",
        "Explain_OneHandRight",
        "Explain_OneHandLeft",
        "Explain_Teacher",
        "Explain_Calm",
        "Point_AtBoard",
        "Point_TwoHands",
        "Hand_To_Chest",
        "Explain_Deep",
        "Lean_Forward"
    )

    fun pickIdleAnimation(catalog: CharacterAnimationCatalog, beatIndex: Int): ChoreographyCue {
        val id = IDLE_ROTATION[beatIndex.mod(IDLE_ROTATION.size)]
        val anim = catalog.findById(id) ?: catalog.animations.first()
        return ChoreographyCue(anim, anim.facialExpression, "idle")
    }

    fun pickThinkingAnimation(catalog: CharacterAnimationCatalog, beatIndex: Int): ChoreographyCue {
        val id = THINKING_ROTATION[beatIndex.mod(THINKING_ROTATION.size)]
        val anim = catalog.findById(id) ?: catalog.findById("Think_HandOnChin") ?: catalog.animations.first()
        return ChoreographyCue(anim, anim.facialExpression, "thinking")
    }

    fun pickListeningAnimation(catalog: CharacterAnimationCatalog, beatIndex: Int): ChoreographyCue {
        val id = LISTENING_ROTATION[beatIndex.mod(LISTENING_ROTATION.size)]
        val anim = catalog.findById(id) ?: catalog.findById("Listen_Attentive") ?: catalog.animations.first()
        return ChoreographyCue(anim, anim.facialExpression, "listening")
    }

    /**
     * Immediately picks a dynamic action from the 159-animation library when the user's
     * chat or voice prompt asks for an action, movement, greeting, or playful expression.
     */
    fun pickActionForUserPrompt(
        catalog: CharacterAnimationCatalog,
        userPrompt: String,
        beatIndex: Int
    ): ChoreographyCue? {
        val text = userPrompt.trim().lowercase()
        if (text.isBlank()) return null
        val tokens = tokenizeWords(text)

        val candidates: Pair<List<String>, String>? = when {
            hasTerm(text, tokens, text, tokens, "شقلبة", "شقلب", "اتشقلب", "backflip", "flip", "اكروبات") ->
                listOf("Backflip_Enhanced", "Backflip_Original", "Backflip") to "excited"
            hasTerm(text, tokens, text, tokens, "ارقص", "رقص", "رقصة", "dance", "party", "احتفال") ->
                listOf("Dance_Victory", "Dance_Loop", "Happy_DanceSmall", "Spin_Happy") to "excited"
            hasTerm(text, tokens, text, tokens, "قرد", "نط كالقرد", "monkey") ->
                listOf("Happy_Monkey", "Monkey_Enhanced", "Monkey_Jump", "Monkey") to "laughing"
            hasTerm(text, tokens, text, tokens, "روبوت", "آلي", "robot") ->
                listOf("Robot_Fun", "Explain_OpenHands") to "winking"
            hasTerm(text, tokens, text, tokens, "اقفز", "نط", "قفزة", "jump", "leap") ->
                listOf("Wave_DoubleJump", "Happy_DoubleJump", "Jump_High", "Happy_Jump") to "excited"
            hasTerm(text, tokens, text, tokens, "لف", "دور", "دوران", "spin", "turn around") ->
                listOf("Spin_Happy", "Happy_Spin", "Turn_Back") to "happy"
            hasTerm(text, tokens, text, tokens, "كفك", "هاي فايف", "high five", "highfive") ->
                listOf("React_HighFive", "Offer_Hand") to "excited"
            hasTerm(text, tokens, text, tokens, "صفق", "تصفيق", "سقف", "clap") ->
                listOf("Happy_ClapFast", "Happy_Clap", "Clap") to "excited"
            hasTerm(text, tokens, text, tokens, "بطل", "تحدي", "شجاع", "hero", "champion", "triumph") ->
                listOf("Hero_Confident", "Triumph_Pose", "Hero_Original", "HeroStance") to "proud"
            hasTerm(text, tokens, text, tokens, "تحية", "عظيم", "انحناء", "salute", "bow") ->
                listOf("Salute", "React_RespectfulBow") to "proud"
            hasTerm(text, tokens, text, tokens, "اضحك", "نكتة", "ضحك", "laugh", "haha", "joke") ->
                listOf("React_Laugh", "Happy_Bounce", "Playful_Bounce") to "laughing"
            hasTerm(text, tokens, text, tokens, "تمدد", "استعد", "توازن", "stretch", "balance") ->
                listOf("Stretch_Body", "Balance_Pose", "Idle_StretchArms") to "calm"
            hasTerm(text, tokens, text, tokens, "امشي", "اجري", "walk", "run") ->
                listOf("Walk_Happy", "Walk_Confident", "Run_Happy", "Run_Excited") to "happy"
            hasTerm(text, tokens, text, tokens, "شاور", "يمين", "يسار", "فوق", "point") ->
                listOf("Point_AtBoard", "Point_TwoHands", "Point_Up", "Point_Forward") to "explaining"
            hasTerm(text, tokens, text, tokens, "عرفني", "بنفسك", "عن نفسك", "انت مين", "مين انت", "اسمك ايه", "اسمك إيه", "تقدر تعمل", "introduce", "who are you") ->
                listOf("Wave_Hello", "Hero_Confident", "Present_Lesson") to "happy"
            hasTerm(text, tokens, text, tokens, "أهلا", "أهلاً", "مرحبا", "مرحباً", "السلام", "إزيك", "ازيك", "hello", "hi", "hey", "welcome") ->
                listOf("Wave_Hello", "Wave_Big", "Wave_Friendly") to "happy"
            hasTerm(text, tokens, text, tokens, "باي", "سلام", "وداعا", "goodbye", "bye") ->
                listOf("Wave_Goodbye", "React_RespectfulBow") to "happy"
            else -> null
        }

        val (pool, exprId) = candidates ?: return null
        val pickedId = pool[beatIndex.mod(pool.size)]
        val entry = catalog.findById(pickedId) ?: return null
        return ChoreographyCue(
            animation = entry,
            facialExpressionId = exprId,
            reasonTag = "user_action:$pickedId"
        )
    }

    /**
     * Selects the exact matching animation from all 159 animations for the current
     * Gemini sentence/phrase + active spoken word + language.
     */
    fun pickForSpokenSegment(
        catalog: CharacterAnimationCatalog,
        phrase: String,
        word: String,
        fullText: String,
        segmentIndex: Int,
        appLanguage: AppLanguage
    ): ChoreographyCue {
        val phraseTrim = phrase.trim()
        val wordTrim = word.trim()
        val activeChunk = (if (phraseTrim.isNotEmpty()) phraseTrim else fullText).lowercase()
        val activeWord = wordTrim.lowercase()
        val chunkTokens = tokenizeWords(activeChunk)
        val wordTokens = tokenizeWords(activeWord)

        // Detect effective language of the spoken text itself
        val arabicCount = activeChunk.count { it in '\u0600'..'\u06FF' }
        val latinCount = activeChunk.count { it in 'a'..'z' }
        val isArabicSpeech = when {
            arabicCount > latinCount -> true
            latinCount > arabicCount -> false
            else -> appLanguage == AppLanguage.ARABIC
        }

        val candidates: Pair<List<String>, String?> = when {
            // 1. Counting / Enumerating points (1..5)
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "أولا", "أولاً", "1.", "1)", "first", "one", "واحد") ->
                listOf("Explain_Count_One", "Point_Up") to "explaining"
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "ثانيا", "ثانياً", "2.", "2)", "second", "two", "اثنان", "اتنين") ->
                listOf("Explain_Count_Two", "Explain_Compare") to "explaining"
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "ثالثا", "ثالثاً", "3.", "3)", "third", "three", "ثلاثة", "تلاتة") ->
                listOf("Explain_Count_Three", "Explain_StepByStep") to "explaining"
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "رابعا", "رابعاً", "4.", "4)", "fourth", "four", "أربعة") ->
                listOf("Explain_Count_Four") to "explaining"
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "خامسا", "خامساً", "5.", "5)", "fifth", "five", "خمسة") ->
                listOf("Explain_Count_Five", "Explain_OpenHands") to "explaining"

            // 2. Greetings & Welcome
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "أهلا", "أهلاً", "مرحبا", "مرحباً", "السلام", "إزيك", "صباح", "مساء", "hello", "hi", "welcome", "greetings") ->
                listOf("Wave_Hello", "Wave_Friendly", "Wave_Big", "Wave") to "happy"

            // 3. Farewell
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "مع السلامة", "وداعا", "وداعاً", "إلى اللقاء", "باي", "goodbye", "bye", "see you") ->
                listOf("Wave_Goodbye", "React_RespectfulBow") to "happy"

            // 4. Special energetic moves / self-intro / playful topics
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "ألفا جو", "alpha go", "اسمي", "صاحبك") ->
                listOf("Wave_Hello", "Hero_Confident", "Hand_To_Chest") to "happy"
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "رقص", "احتفال", "نحتفل", "dance", "party") ->
                listOf("Dance_Victory", "Dance_Loop", "Happy_DanceSmall", "Spin_Happy") to "excited"
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "دوران", "لف", "spin") ->
                listOf("Spin_Happy", "Happy_Spin") to "happy"
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "قرد", "monkey") ->
                listOf("Happy_Monkey", "Monkey_Enhanced", "Monkey_Jump", "Monkey") to "laughing"
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "روبوت", "آلي", "robot", "ذكاء اصطناعي") ->
                listOf("Robot_Fun", "Explain_OpenHands") to "happy"
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "بطل", "شجاع", "قوة", "نصر", "انتصار", "hero", "champion", "victory", "triumph") ->
                listOf("Hero_Confident", "Triumph_Pose", "Hero_Original", "HeroStance") to "proud"
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "قفز", "اقفز", "اطلع", "jump", "leap") ->
                listOf("Jump_High", "Jump_Normal", "Happy_Jump", "Happy_DoubleJump", "Wave_DoubleJump") to "excited"
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "ضحك", "مضحك", "نكتة", "laugh", "funny", "haha") ->
                listOf("React_Laugh", "Playful_Bounce", "Happy_Bounce") to "laughing"
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "كفك", "ممتاز يا بطل", "high five") ->
                listOf("React_HighFive", "Happy_FistPump") to "excited"

            // 5. Praise, Correct answers, Congratulations
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "أحسنت", "ممتاز", "برافو", "صحيح", "إجابة صحيحة", "مبروك", "نجاح", "رائع", "bravo", "excellent", "correct", "great", "awesome", "congratulations", "perfect") ->
                listOf("Celebrate_Correct_Answer", "React_Bravo", "React_CorrectAnswer", "Happy_ThumbsUpBoth", "Happy_Clap", "Happy_Cheer", "Happy_VictoryPose") to "excited"
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "تصفيق", "صفق", "clap") ->
                listOf("Happy_Clap", "Happy_ClapFast", "Happy_ClapSlow", "Clap") to "excited"
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "تحية", "salute", "تشرف") ->
                listOf("Salute", "React_RespectfulBow") to "proud"

            // 6. Surprise / Aha / Discovery
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "مدهش", "عجيب", "اكتشاف", "فكرة", "مفاجأة", "رائعة", "amazing", "wow", "idea", "surprise", "incredible", "eureka") || activeChunk.contains("!!") ->
                listOf("Think_IdeaExcited", "Think_Idea", "React_Surprised", "Emotion_Surprised", "React_Shocked") to "surprised"

            // 7. Questions & Inquiry
            activeChunk.contains('؟') || activeChunk.contains('?') ||
                hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "سؤال", "هل", "لماذا", "كيف", "ماذا", "أين", "متى", "فكر", "تخيل", "question", "what", "why", "how", "where", "when", "imagine") ->
                listOf("Ask_Student", "React_GoodQuestion", "Emotion_Curious", "Listen_Curious", "Shrug_BothHands", "Think_HandOnChin", "Think_LookUp") to "curious"

            // 8. Empathy / Disappointment / Sadness / Hardship
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "للأسف", "حزين", "أعتذر", "آسف", "خسارة", "صعب", "sad", "sorry", "unfortunately", "alas") ->
                listOf("Emotion_Sad", "Emotion_Disappointed_Soft", "Hand_To_Chest") to "sad"

            // 9. Confusion / Uncertainty
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "مرتبك", "غير واضح", "غامض", "احتمال", "ربما", "confused", "unclear", "maybe", "perhaps") ->
                listOf("React_Confused", "Emotion_Confused", "Think_ScratchHead", "Shrug_BothHands") to "confused"

            // 10. Negation / Warning / Stop
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "انتبه", "احذر", "خطأ", "توقف", "ممنوع", "لا تفعل", "warning", "careful", "stop", "incorrect", "avoid") ->
                listOf("Stop_Gesture", "React_Disagree", "Explain_Emphasize") to "explaining"

            // 11. Agreement / Confirmation
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "نعم", "بالتأكيد", "بالطبع", "تمام", "فعلاً", "أوافق", "yes", "definitely", "certainly", "agreed", "of course") ->
                listOf("React_StrongAgree", "React_Agree", "React_SmileNod", "Happy_ThumbsUpBoth") to "happy"

            // 12. Encouragement
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "تستطيع", "تقدر", "حاول", "استمر", "بالتوفيق", "شجع", "encourage", "try again", "you can", "keep going", "good luck") ->
                listOf("Encourage_Student", "React_Encourage", "React_TryAgain", "Offer_Hand", "Happy_FistPump") to "encouraging"

            // 13. Comparison & Contrast (discourse intent checked before background topic nouns)
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "مقارنة", "بينما", "في المقابل", "الفرق", "تختلف", "compare", "difference", "whereas", "while", "contrast", "unlike") ->
                listOf("Explain_Compare", "Point_TwoHands", "Explain_OneHandRight", "Explain_OneHandLeft") to "explaining"

            // 14. Step-by-step instructions
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "خطوة", "مراحل", "طريقة", "رتب", "تسلسل", "step", "process", "method", "stages", "sequence") ->
                listOf("Explain_StepByStep", "Explain_Count_One", "Explain_Teacher", "Point_AtBoard") to "explaining"

            // 15. Summarizing & Wrapping up
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "الخلاصة", "ملخص", "باختصار", "ختام", "أخيراً", "في النهاية", "summary", "conclude", "conclusion", "in short", "finally", "overall") ->
                listOf("Explain_Summarize", "Hands_Together", "Hand_To_Chest", "React_RespectfulBow") to "proud"

            // 16. Storytelling & History
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "تاريخ", "قصة", "حكاية", "فرعون", "رمسيس", "مصر", "حرب", "معركة", "عصر", "قرن", "ملوك", "story", "history", "pharaoh", "egypt", "ancient", "king", "battle") ->
                listOf("Explain_Storytelling", "Explain_Deep", "Point_AtBoard", "Hero_Confident", "Present_Lesson") to "explaining"

            // 17. Emphasis & Highlighting key terms
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "مهم", "أساسي", "لاحظ", "تذكر", "ملحوظة", "يجب", "important", "crucial", "remember", "note", "must", "highlight") || activeChunk.contains('!') ->
                listOf("Explain_Emphasize", "Explain_Highlight", "Point_Up", "Point_Forward") to "encouraging"

            // 18. Directional / Board / Visual reference
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "يمين", "right") -> listOf("Point_Right", "Explain_OneHandRight") to "explaining"
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "يسار", "شمال", "left") -> listOf("Point_Left", "Explain_OneHandLeft") to "explaining"
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "أعلى", "فوق", "سماء", "up", "above", "sky") -> listOf("Point_Up") to "explaining"
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "انظر", "الكتاب", "الصفحة", "السبورة", "المصدر", "look", "page", "book", "board", "source") ->
                listOf("Point_AtBoard", "Point_Forward", "Point_TwoHands") to "explaining"

            // 19. Listening / Attention cue
            hasTerm(activeWord, wordTokens, activeChunk, chunkTokens, "اسمع", "استمع", "انتظر", "لحظة", "listen", "hear", "wait", "moment") ->
                listOf("Hand_To_Ear", "React_WaitAMoment", "Listen_Attentive") to "listening"

            // 20. Natural academic/conversational speaking cadence across core explaining animations
            else -> {
                val baseId = EXPLAIN_SPEAKING_ROTATION[segmentIndex.mod(EXPLAIN_SPEAKING_ROTATION.size)]
                val expr = if (isArabicSpeech) "explaining" else "encouraging"
                listOf(baseId) to expr
            }
        }

        val pool = candidates.first
        val pickedId = pool[segmentIndex.mod(pool.size)]
        val entry = catalog.findById(pickedId)
            ?: catalog.findById("Present_Lesson")
            ?: catalog.animations.first()

        // Ensure facial expression adapts to language/emotion smoothly
        val exprId = candidates.second ?: entry.facialExpression
        return ChoreographyCue(
            animation = entry,
            facialExpressionId = exprId,
            reasonTag = pickedId
        )
    }

    private val WORD_SPLIT_REGEX = Regex("[\\s،,;:.!?؟\"'()\\[\\]{}]+")

    private fun tokenizeWords(text: String): Set<String> {
        if (text.isBlank()) return emptySet()
        return text.split(WORD_SPLIT_REGEX)
            .filter { it.isNotBlank() }
            .toSet()
    }

    private fun hasTerm(
        activeWord: String,
        wordTokens: Set<String>,
        activeChunk: String,
        chunkTokens: Set<String>,
        vararg needles: String
    ): Boolean {
        for (n in needles) {
            val isAsciiSingleWord = n.all { it in 'a'..'z' }
            val matched = when {
                isAsciiSingleWord -> (n in wordTokens) || (n in chunkTokens)
                n.length <= 3 && !n.contains('.') && !n.contains(')') -> (n in wordTokens) || (n in chunkTokens)
                else -> activeWord.contains(n) || activeChunk.contains(n)
            }
            if (matched) return true
        }
        return false
    }
}
