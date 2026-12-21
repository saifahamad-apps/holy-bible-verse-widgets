package com.holybibleversewidgets.app.wallpaper

import android.app.WallpaperManager
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream

enum class WallpaperTarget(val label: String) {
    HOME_SCREEN("Home Screen"),
    LOCK_SCREEN("Lock Screen"),
    BOTH("Home & Lock Screen")
}

object WallpaperHelper {

    fun applyWallpaper(context: Context, bitmap: Bitmap, target: WallpaperTarget): Result<Unit> {
        return runCatching {
            val manager = WallpaperManager.getInstance(context.applicationContext)
            val flags = when (target) {
                WallpaperTarget.HOME_SCREEN -> WallpaperManager.FLAG_SYSTEM
                WallpaperTarget.LOCK_SCREEN -> WallpaperManager.FLAG_LOCK
                WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
            }
            // Show the screen-sized centre of the bitmap. The renderer lays
            // the verse text inside exactly this region, so the launcher
            // displays the text in full instead of zooming the whole bitmap
            // up to the parallax width and cutting its edges off.
            val metrics = context.resources.displayMetrics
            val cropW = minOf(bitmap.width, metrics.widthPixels)
            val cropH = minOf(bitmap.height, metrics.heightPixels)
            val left = (bitmap.width - cropW) / 2
            val top = (bitmap.height - cropH) / 2
            val visibleCrop = Rect(left, top, left + cropW, top + cropH)
            manager.setBitmap(bitmap, visibleCrop, true, flags)
        }
    }

    fun saveToGallery(context: Context, bitmap: Bitmap, fileNamePrefix: String): Result<String> {
        return runCatching {
            val cleanPrefix = fileNamePrefix.replace(Regex("[^A-Za-z0-9_-]"), "_")
            val fileName = "${cleanPrefix}_${System.currentTimeMillis()}.png"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(
                        MediaStore.Images.Media.RELATIVE_PATH,
                        Environment.DIRECTORY_PICTURES + "/HolyBibleVerseWidgets"
                    )
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("Could not create MediaStore entry")
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                } ?: error("Could not open output stream")

                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                fileName
            } else {
                @Suppress("DEPRECATION")
                val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                val appDir = File(picturesDir, "HolyBibleVerseWidgets").apply { mkdirs() }
                val outFile = File(appDir, fileName)
                FileOutputStream(outFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                outFile.name
            }
        }
    }
}
