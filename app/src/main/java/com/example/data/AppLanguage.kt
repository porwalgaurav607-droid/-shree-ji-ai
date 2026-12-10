package com.example.data

import java.util.Locale

data class AppLanguageOption(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val ttsLocale: Locale,
    val speechLocaleTag: String,
    val aiInstructionName: String
)

data class NaturalVoicePersona(
    val id: String,
    val voiceName: String,
    val label: String,
    val description: String
)

val NATURAL_AI_VOICES = listOf(
    NaturalVoicePersona("natural_kore", "Kore", "Kore (Female • Studio HD)", "Warm, clear & natural Gemini flagship voice"),
    NaturalVoicePersona("natural_aoede", "Aoede", "Aoede (Female • Expressive)", "Friendly, melodic & conversational tone"),
    NaturalVoicePersona("natural_zephyr", "Zephyr", "Zephyr (Female • Calm)", "Soft, smooth & soothing Gemini Live voice"),
    NaturalVoicePersona("natural_leda", "Leda", "Leda (Female • Youthful)", "Bright, gentle & crisp human-like delivery"),
    NaturalVoicePersona("natural_puck", "Puck", "Puck (Male • Upbeat)", "Energetic, friendly & approachable tone"),
    NaturalVoicePersona("natural_charon", "Charon", "Charon (Male • Deep)", "Calm, authoritative & clear voice"),
    NaturalVoicePersona("natural_orus", "Orus", "Orus (Male • Warm)", "Balanced, firm & natural conversational voice"),
    NaturalVoicePersona("natural_fenrir", "Fenrir", "Fenrir (Male • Bold)", "Confident, crisp & resonant voice")
)

val SUPPORTED_APP_LANGUAGES = listOf(
    AppLanguageOption("en", "English", "English", Locale.US, "en-US", "English"),
    AppLanguageOption("hi", "Hindi", "हिन्दी", Locale.forLanguageTag("hi-IN"), "hi-IN", "Hindi (हिन्दी)"),
    AppLanguageOption("hinglish", "Hinglish", "Hinglish (Hindi + English)", Locale.forLanguageTag("en-IN"), "en-IN", "Hinglish (natural mix of Hindi and English)"),
    AppLanguageOption("bn", "Bengali", "বাংলা", Locale.forLanguageTag("bn-IN"), "bn-IN", "Bengali (বাংলা)"),
    AppLanguageOption("mr", "Marathi", "मराठी", Locale.forLanguageTag("mr-IN"), "mr-IN", "Marathi (मराठी)"),
    AppLanguageOption("ta", "Tamil", "தமிழ்", Locale.forLanguageTag("ta-IN"), "ta-IN", "Tamil (தமிழ்)"),
    AppLanguageOption("te", "Telugu", "తెలుగు", Locale.forLanguageTag("te-IN"), "te-IN", "Telugu (తెలుగు)"),
    AppLanguageOption("gu", "Gujarati", "ગુજરાતી", Locale.forLanguageTag("gu-IN"), "gu-IN", "Gujarati (ગુજરાતી)"),
    AppLanguageOption("es", "Spanish", "Español", Locale.forLanguageTag("es-ES"), "es-ES", "Spanish (Español)"),
    AppLanguageOption("fr", "French", "Français", Locale.FRANCE, "fr-FR", "French (Français)"),
    AppLanguageOption("ar", "Arabic", "العربية", Locale.forLanguageTag("ar-SA"), "ar-SA", "Arabic (العربية)")
)

fun findAppLanguage(code: String): AppLanguageOption {
    return SUPPORTED_APP_LANGUAGES.firstOrNull { it.code == code } ?: SUPPORTED_APP_LANGUAGES.first()
}

data class LocalizedUiStrings(
    val welcomeTitle: String,
    val welcomeSubtitle: String,
    val spokenLaunchGreeting: String,
    val chatTab: String,
    val tasksTab: String,
    val notebookTab: String,
    val imagesTab: String,
    val adminTab: String,
    val messageHint: String,
    val settingsTitle: String,
    val newChat: String,
    val chatHistory: String
)

fun getLocalizedStrings(
    langCode: String,
    userName: String? = null,
    appBrandName: String = ""
): LocalizedUiStrings {
    val hasName = !userName.isNullOrBlank() && userName != "Friend" && userName != "Guest"
    val customBrand = appBrandName.trim().takeIf { it.isNotBlank() }
    val base = when (langCode) {
        "hi" -> LocalizedUiStrings(
            welcomeTitle = if (hasName) "नमस्ते $userName! श्री जी एआई में आपका स्वागत है" else "नमस्ते! श्री जी एआई में आपका स्वागत है",
            welcomeSubtitle = "कुछ भी पूछें, बिज़नेस आइडिया सोचें, पढ़ाई के नोट्स बनाएं या ऊपर ⋮ मेनू से मोड बदलें।",
            spokenLaunchGreeting = if (hasName) "नमस्ते $userName! श्री जी एआई में आपका स्वागत है।" else "नमस्ते! श्री जी एआई में आपका स्वागत है।",
            chatTab = "चैट",
            tasksTab = "टास्क",
            notebookTab = "नोटबुक",
            imagesTab = "इमेज",
            adminTab = "एडमिन",
            messageHint = "श्री जी एआई से पूछें...",
            settingsTitle = "सेटिंग्स",
            newChat = "नई चैट",
            chatHistory = "चैट इतिहास"
        )
        "hinglish" -> LocalizedUiStrings(
            welcomeTitle = if (hasName) "Namaste $userName! Welcome to Shree Ji AI" else "Namaste! Welcome to Shree Ji AI",
            welcomeSubtitle = "Kuch bhi poochein, business ideas sochein, notes banayein ya upar ⋮ menu se mode select karein.",
            spokenLaunchGreeting = if (hasName) "Namaste $userName! Shree Ji AI mein aapka swagat hai." else "Namaste! Shree Ji AI mein aapka swagat hai.",
            chatTab = "Chat",
            tasksTab = "Tasks",
            notebookTab = "Notebook",
            imagesTab = "Images",
            adminTab = "Admin",
            messageHint = "Shree Ji AI ko message likhein...",
            settingsTitle = "Settings",
            newChat = "New Chat",
            chatHistory = "Chat History"
        )
        "bn" -> LocalizedUiStrings(
            welcomeTitle = if (hasName) "নমস্কার $userName! শ্রী জি এআই-তে স্বাগতম" else "নমস্কার! শ্রী জি এআই-তে স্বাগতম",
            welcomeSubtitle = "যেকোনো প্রশ্ন করুন, নোট লিখুন বা উপরের ⋮ মেনু থেকে মোড পরিবর্তন করুন।",
            spokenLaunchGreeting = if (hasName) "নমস্কার $userName! শ্রী জি এআই-তে আপনাকে স্বাগতম।" else "নমস্কার! শ্রী জি এআই-তে আপনাকে স্বাগতম।",
            chatTab = "চ্যাট",
            tasksTab = "কাজ",
            notebookTab = "নোটবুক",
            imagesTab = "ছবি",
            adminTab = "অ্যাডমিন",
            messageHint = "শ্রী জি এআই-কে লিখুন...",
            settingsTitle = "সেটিংস",
            newChat = "নতুন চ্যাট",
            chatHistory = "চ্যাট ইতিহাস"
        )
        "mr" -> LocalizedUiStrings(
            welcomeTitle = if (hasName) "नमस्कार $userName! श्री जी एआय मध्ये स्वागत आहे" else "नमस्कार! श्री जी एआय मध्ये स्वागत आहे",
            welcomeSubtitle = "काहीही विचारा, नोट्स तयार करा किंवा वरील ⋮ मेनूमधून मोड निवडा.",
            spokenLaunchGreeting = if (hasName) "नमस्कार $userName! श्री जी एआय मध्ये तुमचे स्वागत आहे." else "नमस्कार! श्री जी एआय मध्ये तुमचे स्वागत आहे.",
            chatTab = "चॅट",
            tasksTab = "कामे",
            notebookTab = "नोटबुक",
            imagesTab = "इमेज",
            adminTab = "अ‍ॅडमिन",
            messageHint = "श्री जी एआय ला विचारा...",
            settingsTitle = "सेटिंग्ज",
            newChat = "नवीन चॅट",
            chatHistory = "चॅट इतिहास"
        )
        "ta" -> LocalizedUiStrings(
            welcomeTitle = if (hasName) "வணக்கம் $userName! ஸ்ரீ ஜி ஏஐ-க்கு வரவேற்கிறோம்" else "வணக்கம்! ஸ்ரீ ஜி ஏஐ-க்கு வரவேற்கிறோம்",
            welcomeSubtitle = "எதையும் கேளுங்கள், குறிப்புகளை உருவாக்குங்கள் அல்லது ⋮ மெனுவிலிருந்து பயன்முறையை மாற்றுங்கள்.",
            spokenLaunchGreeting = if (hasName) "வணக்கம் $userName! ஸ்ரீ ஜி ஏஐ-க்கு உங்களை வரவேற்கிறோம்." else "வணக்கம்! ஸ்ரீ ஜி ஏஐ-க்கு உங்களை வரவேற்கிறோம்.",
            chatTab = "அரட்டை",
            tasksTab = "பணிகள்",
            notebookTab = "நோட்புக்",
            imagesTab = "படங்கள்",
            adminTab = "நிர்வாகம்",
            messageHint = "ஸ்ரீ ஜி ஏஐ-யிடம் கேளுங்கள்...",
            settingsTitle = "அமைப்புகள்",
            newChat = "புதிய அரட்டை",
            chatHistory = "வரலாறு"
        )
        "te" -> LocalizedUiStrings(
            welcomeTitle = if (hasName) "నమస్కారం $userName! శ్రీ జీ ఏఐకి స్వాగతం" else "నమస్కారం! శ్రీ జీ ఏఐకి స్వాగతం",
            welcomeSubtitle = "ఏదైనా అడగండి, నోట్స్ రాయండి లేదా పై ⋮ మెనూ నుండి మోడ్‌ని ఎంచుకోండి.",
            spokenLaunchGreeting = if (hasName) "నమస్కారం $userName! శ్రీ జీ ఏఐకి స్వాగతం." else "నమస్కారం! శ్రీ జీ ఏఐకి స్వాగతం.",
            chatTab = "చాట్",
            tasksTab = "పనులు",
            notebookTab = "నోట్‌బుక్",
            imagesTab = "చిత్రాలు",
            adminTab = "అడ్మిన్",
            messageHint = "శ్రీ జీ ఏఐకు సందేశం పంపండి...",
            settingsTitle = "సెట్టింగ్‌లు",
            newChat = "కొత్త చాట్",
            chatHistory = "చాట్ చరిత్ర"
        )
        "gu" -> LocalizedUiStrings(
            welcomeTitle = if (hasName) "નમસ્તે $userName! શ્રી જી એઆઈમાં આપનું સ્વાગત છે" else "નમસ્તે! શ્રી જી એઆઈમાં આપનું સ્વાગત છે",
            welcomeSubtitle = "કંઈપણ પૂછો, નોટ્સ બનાવો અથવા ઉપરના ⋮ મેનૂમાંથી મોડ બદલો.",
            spokenLaunchGreeting = if (hasName) "નમસ્તે $userName! શ્રી જી એઆઈમાં આપનું સ્વાગત છે." else "નમસ્તે! શ્રી જી એઆઈમાં આપનું સ્વાગત છે.",
            chatTab = "ચેટ",
            tasksTab = "કાર્યો",
            notebookTab = "નોટબુક",
            imagesTab = "છબીઓ",
            adminTab = "એડમિન",
            messageHint = "શ્રી જી એઆઈને પૂછો...",
            settingsTitle = "સેટિંગ્સ",
            newChat = "નવી ચેટ",
            chatHistory = "ચેટ ઇતિહાસ"
        )
        "es" -> LocalizedUiStrings(
            welcomeTitle = if (hasName) "¡Hola $userName! Bienvenido a Shree Ji AI" else "¡Hola! Bienvenido a Shree Ji AI",
            welcomeSubtitle = "Pregunta lo que quieras, crea notas o cambia de modo desde el menú ⋮.",
            spokenLaunchGreeting = if (hasName) "¡Hola $userName! Bienvenido a Shree Ji AI." else "¡Hola! Bienvenido a Shree Ji AI.",
            chatTab = "Chat",
            tasksTab = "Tareas",
            notebookTab = "Cuaderno",
            imagesTab = "Imágenes",
            adminTab = "Admin",
            messageHint = "Mensaje a Shree Ji AI...",
            settingsTitle = "Ajustes",
            newChat = "Nuevo Chat",
            chatHistory = "Historial"
        )
        "fr" -> LocalizedUiStrings(
            welcomeTitle = if (hasName) "Bonjour $userName ! Bienvenue sur Shree Ji AI" else "Bonjour ! Bienvenue sur Shree Ji AI",
            welcomeSubtitle = "Posez vos questions, rédigez des notes ou changez de mode via le menu ⋮.",
            spokenLaunchGreeting = if (hasName) "Bonjour $userName ! Bienvenue sur Shree Ji AI." else "Bonjour ! Bienvenue sur Shree Ji AI.",
            chatTab = "Chat",
            tasksTab = "Tâches",
            notebookTab = "Carnet",
            imagesTab = "Images",
            adminTab = "Admin",
            messageHint = "Message à Shree Ji AI...",
            settingsTitle = "Paramètres",
            newChat = "Nouveau Chat",
            chatHistory = "Historique"
        )
        "ar" -> LocalizedUiStrings(
            welcomeTitle = if (hasName) "مرحباً $userName! أهلاً بك في شري جي إيه آي" else "مرحباً! أهلاً بك في شري جي إيه آي",
            welcomeSubtitle = "اسأل أي شيء، أنشئ ملاحظاتك أو بدّل الوضع من القائمة ⋮ في الأعلى.",
            spokenLaunchGreeting = if (hasName) "مرحباً $userName! أهلاً بك في شري جي إيه آي." else "مرحباً! أهلاً بك في شري جي إيه آي.",
            chatTab = "دردشة",
            tasksTab = "المهام",
            notebookTab = "المفكرة",
            imagesTab = "الصور",
            adminTab = "المشرف",
            messageHint = "راسل شري جي إيه آي...",
            settingsTitle = "الإعدادات",
            newChat = "محادثة جديدة",
            chatHistory = "السجل"
        )
        else -> LocalizedUiStrings(
            welcomeTitle = if (hasName) "Welcome to Shree Ji AI, $userName" else "Welcome to Shree Ji AI",
            welcomeSubtitle = "Ask anything, brainstorm business strategy, draft study notes, or switch modes from the ⋮ menu above.",
            spokenLaunchGreeting = if (hasName) "Welcome to Shree Ji AI, $userName" else "Welcome to Shree Ji AI",
            chatTab = "Chat",
            tasksTab = "Tasks",
            notebookTab = "Notebook",
            imagesTab = "Images",
            adminTab = "Admin",
            messageHint = "Message Shree Ji AI...",
            settingsTitle = "Settings",
            newChat = "New Chat",
            chatHistory = "Chat History"
        )
    }
    return if (customBrand == null) {
        base
    } else {
        base.copy(
            welcomeTitle = base.welcomeTitle.replace("Shree Ji AI", customBrand).replace("श्री जी एआई", customBrand),
            spokenLaunchGreeting = base.spokenLaunchGreeting.replace("Shree Ji AI", customBrand).replace("श्री जी एआई", customBrand),
            messageHint = base.messageHint.replace("Shree Ji AI", customBrand).replace("श्री जी एआई", customBrand)
        )
    }
}

fun getQuickModeSpokenGreeting(
    langCode: String,
    modeTitle: String,
    userName: String?,
    appBrandName: String = ""
): String {
    val name = userName?.takeIf { it.isNotBlank() && it != "Friend" && it != "Guest" }
    val customBrand = appBrandName.trim().takeIf { it.isNotBlank() }
    val raw = when (langCode) {
        "hi" -> if (name != null) "नमस्ते $name, श्री जी एआई के $modeTitle में आपका स्वागत है।"
        else "नमस्ते, श्री जी एआई के $modeTitle में आपका स्वागत है।"
        "hinglish" -> if (name != null) "Namaste $name, Shree Ji AI ke $modeTitle mein aapka swagat hai."
        else "Namaste, Shree Ji AI ke $modeTitle mein aapka swagat hai."
        "bn" -> if (name != null) "নমস্কার $name, শ্রী জি এআই-এর $modeTitle-এ আপনাকে স্বাগতম।"
        else "নমস্কার, শ্রী জি এআই-এর $modeTitle-এ আপনাকে স্বাগতম।"
        "mr" -> if (name != null) "नमस्कार $name, श्री जी एआय च्या $modeTitle मध्ये तुमचे स्वागत आहे."
        else "नमस्कार, श्री जी एआय च्या $modeTitle मध्ये तुमचे स्वागत आहे."
        "ta" -> if (name != null) "வணக்கம் $name, ஸ்ரீ ஜி ஏஐ $modeTitle-க்கு வரவேற்கிறோம்."
        else "வணக்கம், ஸ்ரீ ஜி ஏஐ $modeTitle-க்கு வரவேற்கிறோம்."
        "te" -> if (name != null) "నమస్కారం $name, శ్రీ జీ ఏఐ ${modeTitle}కి స్వాగతం."
        else "నమస్కారం, శ్రీ జీ ఏఐ ${modeTitle}కి స్వాగతం."
        "gu" -> if (name != null) "નમસ્તે $name, શ્રી જી એઆઈના ${modeTitle}માં આપનું સ્વાગત છે."
        else "નમસ્તે, શ્રી જી એઆઈના ${modeTitle}માં આપનું સ્વાગત છે."
        "es" -> if (name != null) "Hola $name, bienvenido a $modeTitle en Shree Ji AI."
        else "Hola, bienvenido a $modeTitle en Shree Ji AI."
        "fr" -> if (name != null) "Bonjour $name, bienvenue dans $modeTitle sur Shree Ji AI."
        else "Bonjour, bienvenue dans $modeTitle sur Shree Ji AI."
        "ar" -> if (name != null) "مرحباً $name، أهلاً بك في $modeTitle على شري جي إيه آي."
        else "مرحباً، أهلاً بك في $modeTitle على شري جي إيه آي."
        else -> if (name != null) "Hello $name, welcome to $modeTitle in Shree Ji AI. How can I help you?"
        else "Welcome to $modeTitle in Shree Ji AI. Please sign in to continue."
    }
    return if (customBrand == null) {
        raw
    } else {
        raw.replace("Shree Ji AI", customBrand).replace("श्री जी एआई", customBrand)
    }
}
