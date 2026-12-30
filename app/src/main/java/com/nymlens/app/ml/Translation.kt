package com.nymlens.app.ml

import android.content.Context
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import com.nymlens.app.core.Langs
import com.nymlens.app.core.Words
import kotlinx.coroutines.tasks.await

/**
 * On-device translation with ML Kit. Each language pack (about 30 MB) is downloaded once, after the
 * user agrees; translating itself never sends text anywhere.
 */
object Translator {
    /** Approximate size of one language pack, shown before downloading. */
    const val PACK_MB = 30

    val languages: List<String> by lazy { Langs.sorted(TranslateLanguage.getAllLanguages()) }

    private val manager get() = RemoteModelManager.getInstance()

    suspend fun downloaded(): Set<String> =
        manager.getDownloadedModels(TranslateRemoteModel::class.java).await().map { it.language }.toSet()

    suspend fun delete(code: String) {
        manager.deleteDownloadedModel(TranslateRemoteModel.Builder(code).build()).await()
    }

    /** Detects the language of [text] on the phone (Google Play services). Null when unsure or unavailable. */
    suspend fun identify(ctx: Context, text: String): String? {
        val client = LanguageIdentification.getClient()
        return try {
            Modules.ensure(ctx, "langid", client)
            val code = client.identifyLanguage(text.take(1000)).await()
            code.takeIf { it != "und" }?.let { TranslateLanguage.fromLanguageTag(it) }
        } catch (_: Exception) {
            null
        } finally {
            client.close()
        }
    }

    /** Downloads the packs needed for [source] -> [target] (any network). */
    suspend fun download(source: String, target: String) {
        val t = Translation.getClient(options(source, target))
        try {
            t.downloadModelIfNeeded(DownloadConditions.Builder().build()).await()
        } catch (e: Exception) {
            throw FriendlyException("The language pack couldn't be downloaded. Check your internet connection and try again.", e)
        } finally { t.close() }
    }

    /** Translates paragraph by paragraph so the layout of the text is kept. Packs must be downloaded. */
    suspend fun translate(text: String, source: String, target: String): String {
        if (source == target) return text
        val t = Translation.getClient(options(source, target))
        try {
            return Words.paragraphs(text).map { t.translate(it).await() }.joinToString("\n\n")
        } catch (e: Exception) {
            throw FriendlyException("The text couldn't be translated. Please try again.", e)
        } finally { t.close() }
    }

    private fun options(source: String, target: String) =
        TranslatorOptions.Builder().setSourceLanguage(source).setTargetLanguage(target).build()
}
