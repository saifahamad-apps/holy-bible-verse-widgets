package com.holybibleversewidgets.app.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.widget.Toast
import androidx.core.content.FileProvider
import com.holybibleversewidgets.app.model.AppTheme
import com.holybibleversewidgets.app.model.Verse
import com.holybibleversewidgets.app.model.WallpaperAspectRatio
import com.holybibleversewidgets.app.model.WallpaperBackground
import com.holybibleversewidgets.app.wallpaper.WallpaperRenderer
import java.io.File
import java.io.FileOutputStream

object ShareHelper {

    fun formatVerse(verse: Verse): String =
        "“${verse.text}”\n— ${verse.reference} (KJV)"

    fun copyVerse(context: Context, verse: Verse) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(verse.reference, formatVerse(verse)))
        Toast.makeText(context, "Copied ${verse.reference}", Toast.LENGTH_SHORT).show()
    }

    fun shareVerse(context: Context, verse: Verse) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, verse.reference)
            putExtra(Intent.EXTRA_TEXT, formatVerse(verse))
        }
        val chooser = Intent.createChooser(sendIntent, "Share Bible Verse")
        context.startActivity(chooser)
    }

    /**
     * Renders a crisp 1440x1440 HD frameless verse image card into cacheDir and returns a ready
     * share-chooser Intent (call on Dispatchers.IO, then launch on Dispatchers.Main).
     */
    fun buildShareVerseImageIntent(
        context: Context,
        verse: Verse,
        theme: AppTheme,
        background: WallpaperBackground = WallpaperBackground.JESUS_SHEPHERD,
        aspectRatio: WallpaperAspectRatio = WallpaperAspectRatio.SQUARE_1_1,
        showAppName: Boolean = true
    ): Intent? {
        val bitmap = runCatching {
            WallpaperRenderer.renderWallpaper(
                context = context,
                verse = verse,
                theme = theme,
                aspectRatio = aspectRatio,
                background = background,
                showAppName = showAppName
            )
        }.getOrNull() ?: return null

        val shareFile = runCatching {
            val dir = File(context.cacheDir, "shared_verses").apply { mkdirs() }
            val file = File(dir, "holy_bible_verse_${verse.id}.jpg")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 94, out)
            }
            file
        }.getOrNull()
        bitmap.recycle()

        if (shareFile == null || !shareFile.exists()) return null

        val uri = runCatching {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                shareFile
            )
        }.getOrNull() ?: return null

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, verse.reference)
            putExtra(Intent.EXTRA_TEXT, formatVerse(verse))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = ClipData.newRawUri(verse.reference, uri)
        }
        return Intent.createChooser(sendIntent, "Share HD Verse Card")
    }

    fun shareVerseAsImage(
        context: Context,
        verse: Verse,
        theme: AppTheme,
        background: WallpaperBackground = WallpaperBackground.JESUS_SHEPHERD,
        aspectRatio: WallpaperAspectRatio = WallpaperAspectRatio.SQUARE_1_1,
        showAppName: Boolean = true
    ) {
        val chooser = buildShareVerseImageIntent(context, verse, theme, background, aspectRatio, showAppName)
        if (chooser != null) {
            context.startActivity(chooser)
        } else {
            shareVerse(context, verse)
        }
    }
}
