package com.nymlens.app.core

import java.util.Locale

/** Which text reader to use. AUTO picks one from the phone's language. */
enum class Script(val label: String, val note: String) {
    AUTO("Auto", "Picks the reader that fits your phone's language."),
    LATIN("Latin", "English, Spanish, French, German and other languages written in Latin letters."),
    CHINESE("Chinese", "Chinese and Latin letters. Downloads once the first time you use it."),
    JAPANESE("Japanese", "Japanese and Latin letters. Downloads once the first time you use it."),
    KOREAN("Korean", "Korean and Latin letters. Downloads once the first time you use it."),
    DEVANAGARI("Hindi", "Hindi, Marathi, Nepali and other Devanagari text. Downloads once the first time you use it.");

    companion object {
        fun of(name: String?) = entries.firstOrNull { it.name == name } ?: AUTO

        /**
         * The reader AUTO uses for a phone language: the Chinese, Japanese, Korean and Devanagari
         * readers also read Latin letters, so a phone set to one of those languages gets that reader.
         */
        fun autoFor(language: String): Script = when (language.lowercase(Locale.ROOT)) {
            "zh" -> CHINESE
            "ja" -> JAPANESE
            "ko" -> KOREAN
            "hi", "mr", "ne", "sa" -> DEVANAGARI
            else -> LATIN
        }
    }
}

object Langs {
    const val AUTO = "auto"

    /** English name of a language code ("fr" -> "French"). */
    fun name(code: String): String = when (code) {
        AUTO -> "Auto-detect"
        "zh" -> "Chinese"
        "tl" -> "Filipino"
        else -> Locale.forLanguageTag(code).getDisplayLanguage(Locale.ENGLISH).ifBlank { code }
            .replaceFirstChar { it.titlecase(Locale.ENGLISH) }
    }

    /** Codes sorted by their English names. */
    fun sorted(codes: Collection<String>): List<String> = codes.distinct().sortedBy { name(it) }

    /** Default target: the phone's language when it is supported, otherwise English. */
    fun defaultTarget(phoneLanguage: String, supported: Collection<String>): String {
        val l = when (val p = phoneLanguage.lowercase(Locale.ROOT)) { "in" -> "id"; "iw" -> "he"; "ji" -> "yi"; else -> p }
        return if (l in supported) l else "en"
    }

    /** Language packs that still have to be downloaded to translate [source] -> [target] offline. English is built in. */
    fun missing(source: String, target: String, downloaded: Set<String>): List<String> =
        listOf(source, target).distinct().filter { it != "en" && it != AUTO && it !in downloaded }
}
