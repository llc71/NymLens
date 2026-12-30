package com.nymlens.app

import com.nymlens.app.core.CropMath
import com.nymlens.app.core.Langs
import com.nymlens.app.core.Script
import com.nymlens.app.core.SearchEngine
import com.nymlens.app.core.Web
import com.nymlens.app.core.Word
import com.nymlens.app.core.Words
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CropMathTest {
    @Test fun fitCenters() {
        val (ox, oy, s) = CropMath.fit(200, 100, 400f, 400f)
        assertEquals(2f, s, 1e-5f); assertEquals(0f, ox, 1e-5f); assertEquals(100f, oy, 1e-5f)
    }
    @Test fun fitBadSize() = assertEquals(Triple(0f, 0f, 1f), CropMath.fit(0, 10, 100f, 100f))
    @Test fun downscale() { assertEquals(1f, CropMath.downscale(100, 50, 200)); assertEquals(0.5f, CropMath.downscale(4000, 1000, 2000), 1e-5f) }
}

class WordsTest {
    private val words = listOf(
        Word("World", 60, 0, 110, 20, 0), Word("Hello", 0, 0, 50, 20, 0),
        Word("Good", 0, 30, 40, 50, 1), Word("morning", 45, 30, 90, 50, 1),
    )
    @Test fun joinsInReadingOrder() {
        assertEquals("Hello World\nGood morning", Words.join(words, setOf(0, 1, 2, 3)))
        assertEquals("World", Words.join(words, setOf(0)))
        assertEquals("", Words.join(words, emptySet()))
        assertEquals("World", Words.join(words, setOf(0, 99)))
    }
    @Test fun hitPicksWord() {
        assertEquals(1, Words.hit(words, 10f, 10f, 0f)); assertEquals(3, Words.hit(words, 60f, 40f, 0f)); assertNull(Words.hit(words, 200f, 200f, 0f))
    }
    @Test fun paragraphsJoinWrappedLines() {
        assertEquals(listOf("The quick brown fox jumps", "Second block"), Words.paragraphs("The quick brown\nfox jumps\n\nSecond block\n"))
    }
    @Test fun paragraphsRejoinHyphens() = assertEquals(listOf("translation works"), Words.paragraphs("trans-\nlation works"))
    @Test fun paragraphsDropEmpty() = assertEquals(emptyList<String>(), Words.paragraphs("\n \n\n"))
    @Test fun paragraphsKeepCjk() = assertEquals(listOf("你好 世界"), Words.paragraphs("你好\n世界"))
}

class WebTest {
    @Test fun searchUrlsEncode() {
        assertEquals("https://www.google.com/search?q=cat+%26+dog", SearchEngine.GOOGLE.url("cat & dog"))
        assertEquals("https://www.bing.com/search?q=a+b", SearchEngine.BING.url("a\nb"))
        assertEquals("https://duckduckgo.com/?q=x%3Fy", SearchEngine.DUCKDUCKGO.url("  x?y "))
    }
    @Test fun searchQueryIsCapped() {
        assertEquals(Web.MAX_QUERY, Web.cleanQuery("a ".repeat(1000)).length)
    }
    @Test fun engineFallsBackToGoogle() {
        assertEquals(SearchEngine.GOOGLE, SearchEngine.of(null)); assertEquals(SearchEngine.GOOGLE, SearchEngine.of("YANDEX"))
        assertEquals(SearchEngine.BING, SearchEngine.of("BING"))
    }
    @Test fun translateUrl() {
        val u = Web.translateUrl("Hello world & more\nok", "auto", "fr")
        assertTrue(u, u.startsWith("https://translate.google.com/?sl=auto&tl=fr&op=translate&text="))
        assertTrue(u, u.contains("Hello%20world%20%26%20more%0Aok"))
        assertFalse(u, u.contains(" "))
    }
    @Test fun translateUrlIsCapped() = assertTrue(Web.translateUrl("a".repeat(20000), "en", "de").length < Web.MAX_WEB_TRANSLATE + 200)
    @Test fun noHttpLinks() = SearchEngine.entries.forEach { assertTrue(it.url("x").startsWith("https://")) }
}

class LangsTest {
    private val supported = listOf("en", "fr", "de", "ja", "zh", "id", "he")
    @Test fun defaultTargetUsesPhoneLanguage() {
        assertEquals("fr", Langs.defaultTarget("fr", supported))
        assertEquals("en", Langs.defaultTarget("xx", supported))
        assertEquals("id", Langs.defaultTarget("in", supported)) // old Java code for Indonesian
        assertEquals("he", Langs.defaultTarget("iw", supported))
    }
    @Test fun missingPacks() {
        assertEquals(listOf("fr"), Langs.missing("fr", "en", emptySet()))
        assertEquals(listOf("fr", "de"), Langs.missing("fr", "de", emptySet()))
        assertEquals(listOf("de"), Langs.missing("fr", "de", setOf("fr")))
        assertEquals(emptyList<String>(), Langs.missing("fr", "fr", setOf("fr")))
        assertEquals(emptyList<String>(), Langs.missing("en", "en", emptySet()))
    }
    @Test fun names() {
        assertEquals("French", Langs.name("fr")); assertEquals("Chinese", Langs.name("zh")); assertEquals("Auto-detect", Langs.name(Langs.AUTO))
        assertEquals(listOf("fr", "de", "ja"), Langs.sorted(listOf("ja", "fr", "de", "fr"))) // French, German, Japanese
    }
    @Test fun autoScriptFollowsPhone() {
        assertEquals(Script.LATIN, Script.autoFor("en")); assertEquals(Script.LATIN, Script.autoFor("es"))
        assertEquals(Script.JAPANESE, Script.autoFor("ja")); assertEquals(Script.CHINESE, Script.autoFor("ZH"))
        assertEquals(Script.KOREAN, Script.autoFor("ko")); assertEquals(Script.DEVANAGARI, Script.autoFor("hi"))
        assertEquals(Script.AUTO, Script.of("BENGALI")) // removed reader falls back to Auto
    }
}
