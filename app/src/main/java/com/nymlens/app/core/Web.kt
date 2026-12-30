package com.nymlens.app.core

import java.net.URLEncoder

/** Web search sites the user can pick once in Settings. */
enum class SearchEngine(val title: String, val domain: String) {
    GOOGLE("Google", "google.com"),
    BING("Bing", "bing.com"),
    DUCKDUCKGO("DuckDuckGo", "duckduckgo.com");

    fun url(query: String): String {
        val q = Web.enc(Web.cleanQuery(query)).replace("%20", "+")
        return when (this) {
            GOOGLE -> "https://www.google.com/search?q=$q"
            BING -> "https://www.bing.com/search?q=$q"
            DUCKDUCKGO -> "https://duckduckgo.com/?q=$q"
        }
    }

    companion object {
        fun of(name: String?) = entries.firstOrNull { it.name == name } ?: GOOGLE
    }
}

object Web {
    const val MAX_QUERY = 300
    const val MAX_WEB_TRANSLATE = 5000

    fun enc(s: String): String = URLEncoder.encode(s, "UTF-8").replace("+", "%20")

    /** One line, trimmed, at most [MAX_QUERY] characters. */
    fun cleanQuery(s: String) = s.replace(Regex("\\s+"), " ").trim().take(MAX_QUERY)

    /** Google Translate on the web. [source] "auto" lets Google detect the language. */
    fun translateUrl(text: String, source: String, target: String): String =
        "https://translate.google.com/?sl=${enc(source.ifBlank { "auto" })}&tl=${enc(target.ifBlank { "en" })}&op=translate&text=${enc(text.take(MAX_WEB_TRANSLATE))}"
}
