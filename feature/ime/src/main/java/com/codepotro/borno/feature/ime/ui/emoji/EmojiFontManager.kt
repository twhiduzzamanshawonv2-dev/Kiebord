package com.codepotro.borno.feature.ime.ui.emoji

import android.content.Context
import android.graphics.Typeface
import androidx.core.content.ContextCompat
import androidx.emoji2.text.DefaultEmojiCompatConfig
import androidx.emoji2.text.EmojiCompat
import androidx.emoji2.text.MetadataRepo
import java.io.File

/** One emoji design the user can pick. [assetPath] null = the phone's own emoji. */
data class EmojiStyleOption(val id: String, val name: String, val assetPath: String?, val credit: String)

/**
 * Manager for custom emoji fonts and EmojiCompat warm-up.
 *
 * Provides a clean abstraction for loading custom .ttf color emoji fonts
 * (e.g., Apple Color Emoji, Twemoji, Noto Color Emoji, Fluent) in the future,
 * while managing asynchronous EmojiCompat initialization for zero-lag emoji rendering.
 */
object EmojiFontManager {
    const val STYLE_SYSTEM = "system"

    val styles: List<EmojiStyleOption> = listOf(
        EmojiStyleOption(STYLE_SYSTEM, "Phone Default", null, "Uses your phone's own emoji"),
        EmojiStyleOption("noto", "Google Noto", "emoji_fonts/emoji_noto.ttf", "Noto Emoji by Google · OFL 1.1"),
        EmojiStyleOption("noto3d", "Google Noto 3D", "emoji_fonts/emoji_noto3d.ttf", "Noto 3D Emoji by Google · Apache 2.0")
    )

    /** The emoji style EmojiCompat is currently set up with. */
    @Volatile
    var activeStyle: String = STYLE_SYSTEM
        private set

    fun styleFor(id: String?): EmojiStyleOption = styles.firstOrNull { it.id == id } ?: styles.first()

    /**
     * EmojiCompat config that draws emoji from one of the bundled emoji fonts. Each font carries
     * the EmojiCompat metadata ("meta" table), so every emoji in the keyboard, including the
     * emoji panel, search and suggestions, is drawn in that style. Emoji the style doesn't
     * include fall back to the phone's own emoji.
     */
    private class AssetEmojiConfig(context: Context, assetPath: String) : EmojiCompat.Config(
        EmojiCompat.MetadataRepoLoader { callback ->
            val appContext = context.applicationContext ?: context
            Thread {
                try {
                    callback.onLoaded(MetadataRepo.create(appContext.assets, assetPath))
                } catch (t: Throwable) {
                    callback.onFailed(t)
                }
            }.apply { name = "kiebord-emoji-font"; isDaemon = true }.start()
        }
    )

    private fun configFor(context: Context, style: String): EmojiCompat.Config? {
        val option = styleFor(style)
        val path = option.assetPath
        return if (path == null) {
            DefaultEmojiCompatConfig.create(context)
        } else {
            AssetEmojiConfig(context, path)
        }?.setReplaceAll(true)
    }

    /** Switches the keyboard's emoji design. Takes effect the next time emoji are drawn. */
    @Suppress("RestrictedApi")
    fun applyStyle(context: Context, style: String) {
        val wanted = styleFor(style).id
        if (wanted == activeStyle && isInitialized) return
        if (!isInitialized) {
            initEmojiCompat(context, wanted)
            return
        }
        try {
            val config = configFor(context, wanted) ?: return
            // reset() builds a fresh EmojiCompat that starts loading the new font at once
            EmojiCompat.reset(config)
            activeStyle = wanted
        } catch (_: Throwable) {}
    }

    private var customEmojiFontFile: File? = null
    private var cachedTypeface: Typeface? = null
    private var isInitialized = false

    /**
     * Purges any cached AndroidX EmojiPicker files (both regular and device-protected storage)
     * and resets in-memory singletons so overridden raw CSV resources take effect immediately.
     */
    fun clearEmojiPickerCache(context: Context) {
        try {
            val dpsContext = ContextCompat.createDeviceProtectedStorageContext(context)
            val candidateDirs = listOfNotNull(
                File(context.cacheDir, "emoji_picker"),
                File(context.filesDir, "emoji_picker"),
                File(context.noBackupFilesDir, "emoji_picker"),
                dpsContext?.let { File(it.cacheDir, "emoji_picker") },
                dpsContext?.let { File(it.filesDir, "emoji_picker") },
                dpsContext?.let { File(it.noBackupFilesDir, "emoji_picker") }
            )
            candidateDirs.forEach { dir ->
                if (dir.exists()) {
                    dir.deleteRecursively()
                }
            }
        } catch (_: Exception) {}

        // Reset BundledEmojiListLoader in-memory caches if already loaded
        try {
            val loaderClass = Class.forName("androidx.emoji2.emojipicker.BundledEmojiListLoader")
            val catField = loaderClass.getDeclaredField("categorizedEmojiData").apply { isAccessible = true }
            catField.set(null, null)
            val mapField = loaderClass.getDeclaredField("emojiVariantsLookup").apply { isAccessible = true }
            mapField.set(null, null)
        } catch (_: Exception) {}
    }

    /**
     * Initializes EmojiCompat asynchronously in the background so font tables are warm
     * without bundling bulky font binaries or ballooning heap memory.
     */
    fun initEmojiCompat(context: Context, style: String = STYLE_SYSTEM) {
        if (isInitialized) return
        isInitialized = true
        clearEmojiPickerCache(context)
        EmojiSearchCatalog.init(context)
        try {
            val config = configFor(context, style)
            if (config != null) {
                EmojiCompat.init(config)
                activeStyle = styleFor(style).id
            }
        } catch (_: Exception) {}
    }

    /**
     * Returns the active custom emoji Typeface if a custom font is configured and exists.
     */
    fun getCustomEmojiTypeface(): Typeface? {
        val file = customEmojiFontFile ?: return null
        if (cachedTypeface != null) return cachedTypeface
        return if (file.exists()) {
            try {
                val tf = Typeface.createFromFile(file)
                cachedTypeface = tf
                tf
            } catch (_: Exception) {
                null
            }
        } else null
    }

    fun isCustomFontActive(): Boolean = customEmojiFontFile?.exists() == true

    fun setCustomFontFile(file: File?) {
        customEmojiFontFile = file
        cachedTypeface = null
    }
}

