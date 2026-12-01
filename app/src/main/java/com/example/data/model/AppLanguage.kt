package com.example.data.model

enum class AppLanguage(val code: String, val displayName: String, val flag: String) {
    ARABIC("ar", "العربية", "🇪🇬"),
    ENGLISH("en", "English", "🇬🇧")
}

object AppStrings {
    fun appName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "ألفا جو"
        AppLanguage.ENGLISH -> "Alpha Go"
    }

    fun homeWelcome(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "ألفا جو، أهلاً بك"
        AppLanguage.ENGLISH -> "Alpha Go, Welcome"
    }

    fun appSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "مساعدك التعليمي من الكتب الموثقة"
        AppLanguage.ENGLISH -> "Book-Grounded Learning Assistant"
    }

    fun inputPlaceholder(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "...اسأل ألفا جو من محتوى الكتب"
        AppLanguage.ENGLISH -> "Ask Alpha Go from the books..."
    }

    fun personalKeyActive(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "مفتاحك الشخصي نشط • 1.5M توكن"
        AppLanguage.ENGLISH -> "Personal Key Active • 1.5M Tokens"
    }

    fun freeTokensNotice(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "لكل مستخدم 1.5 مليون توكن مجاناً"
        AppLanguage.ENGLISH -> "1.5 Million Free Tokens per User"
    }

    fun liveCallTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "مكالمة ألفا جو المباشرة"
        AppLanguage.ENGLISH -> "Alpha Go Live Call"
    }

    fun liveStatusListening(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "يستمع إليك الآن... اسأل من الكتب"
        AppLanguage.ENGLISH -> "Listening now... Ask from your books"
    }

    fun liveStatusThinking(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "ألفا جو يبحث في الكتب..."
        AppLanguage.ENGLISH -> "Alpha Go is searching the books..."
    }

    fun liveStatusSpeaking(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "ألفا جو يتحدث إليك مباشرة..."
        AppLanguage.ENGLISH -> "Alpha Go is speaking to you..."
    }

    fun liveStatusIdle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "انقر على الميكروفون للتحدث مع ألفا جو"
        AppLanguage.ENGLISH -> "Tap the microphone to speak with Alpha Go"
    }

    fun liveCallHint(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "تحدث معي بصوتك حول موضوعات الكتب في المكتبة، وسأجيبك مباشرة من المراجع."
        AppLanguage.ENGLISH -> "Ask by voice about any topic covered in your Library books."
    }

    fun searchGroundingEnabled(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "البحث الموسّع داخل الكتب نشط"
        AppLanguage.ENGLISH -> "Deep Book Grounding Active"
    }

    fun searchGroundingDisabled(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "البحث الصارم من الكتب فقط نشط"
        AppLanguage.ENGLISH -> "Strict Book-Only Mode Active"
    }

    fun thinkingMessage(lang: AppLanguage, withSearch: Boolean): String = when (lang) {
        AppLanguage.ARABIC -> if (withSearch) "ألفا جو يراجع فصول الكتب..." else "ألفا جو يبحث في الكتب..."
        AppLanguage.ENGLISH -> if (withSearch) "Alpha Go is reviewing book chapters..." else "Alpha Go is searching the books..."
    }

    fun retryButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "إعادة المحاولة"
        AppLanguage.ENGLISH -> "Retry"
    }

    fun changeApiKey(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "تغيير المفتاح"
        AppLanguage.ENGLISH -> "Change API Key"
    }

    fun openAiStudio(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "فتح AI Studio"
        AppLanguage.ENGLISH -> "Open AI Studio"
    }

    fun copyText(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "نسخ"
        AppLanguage.ENGLISH -> "Copy"
    }

    fun speakText(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "استماع"
        AppLanguage.ENGLISH -> "Listen"
    }

    fun newSession(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "محادثة جديدة"
        AppLanguage.ENGLISH -> "New Chat"
    }

    fun drawerKnowledge(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "مكتبة الكتب والمناهج"
        AppLanguage.ENGLISH -> "Curriculum & Books Library"
    }

    fun drawerKey(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "مفتاح الذكاء الاصطناعي الخاص"
        AppLanguage.ENGLISH -> "Personal AI API Key"
    }

    fun drawerAccount(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "حسابي"
        AppLanguage.ENGLISH -> "My Account"
    }

    fun drawerVoiceCall(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "مكالمة ألفا جو الصوتية"
        AppLanguage.ENGLISH -> "Interactive Voice Call (Alpha Go)"
    }

    fun clearAllChats(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "مسح كافة المحادثات"
        AppLanguage.ENGLISH -> "Clear All Conversations"
    }

    fun endCall(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "إنهاء المكالمة"
        AppLanguage.ENGLISH -> "End Call"
    }

    fun muteSpeaker(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "كتم الصوت"
        AppLanguage.ENGLISH -> "Mute Audio"
    }

    fun switchLanguage(lang: AppLanguage): String = when (lang) {
        AppLanguage.ARABIC -> "English"
        AppLanguage.ENGLISH -> "العربية"
    }
}
