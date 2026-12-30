package com.example.ui.screens

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import java.io.File

/**
 * Loads the original OneLauncher artwork and Poppins font files bundled in assets.
 * The upstream binary assets are stored as base64 text so they can be maintained
 * through the repository's text-file workflow; they are decoded once and cached.
 */
internal object OneLauncherAssets {
    @Volatile private var backgroundCache: ImageBitmap? = null
    @Volatile private var fontCache: FontFamily? = null
    @Volatile private var avatarCache: ImageBitmap? = null

    fun background(context: Context): ImageBitmap? {
        backgroundCache?.let { return it }
        return runCatching {
            val bytes = readBinaryAsset(context, "polyfrost/onelauncher/CavesAndCliffs.jpg.b64")
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()?.also { backgroundCache = it }
    }

    fun avatar(context: Context): ImageBitmap? {
        avatarCache?.let { return it }
        return runCatching {
            val bytes = readBinaryAsset(context, "polyfrost/onelauncher/alex.png.b64")
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()?.also { avatarCache = it }
    }

    fun poppins(context: Context): FontFamily {
        fontCache?.let { return it }
        synchronized(this) {
            fontCache?.let { return it }
            val regular = typeface(context, "Poppins-Regular.ttf")
            val medium = typeface(context, "Poppins-Medium.ttf")
            val semibold = typeface(context, "Poppins-SemiBold.ttf")
            val bold = typeface(context, "Poppins-Bold.ttf")
            return FontFamily(
                Font(typeface = regular, weight = FontWeight.Normal),
                Font(typeface = medium, weight = FontWeight.Medium),
                Font(typeface = semibold, weight = FontWeight.SemiBold),
                Font(typeface = bold, weight = FontWeight.Bold),
            ).also { fontCache = it }
        }
    }

    private fun typeface(context: Context, name: String): Typeface {
        val file = File(context.cacheDir, "oneclient-$name")
        if (!file.exists() || file.length() == 0L) {
            val bytes = readBinaryAsset(context, "polyfrost/onelauncher/$name.b64")
            file.writeBytes(bytes)
        }
        return Typeface.createFromFile(file)
    }

    private fun readBinaryAsset(context: Context, path: String): ByteArray {
        val encoded = context.assets.open(path).bufferedReader().use { it.readText() }
        return Base64.decode(encoded, Base64.DEFAULT)
    }
}
