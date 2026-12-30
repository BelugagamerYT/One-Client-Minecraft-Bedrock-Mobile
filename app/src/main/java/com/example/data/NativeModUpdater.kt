package com.example.data

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Fetches the latest published ONE CLIENT LeviLauncher package and stages it in app-private
 * storage. Installation into the game runtime is performed by the LeviLauncher host integration.
 */
object NativeModUpdater {
    private const val RELEASE_API =
        "https://api.github.com/repos/BelugagamerYT/One-Client-Minecraft-Bedrock-Mobile/releases/tags/native-latest"
    private const val ASSET_NAME = "ONE-CLIENT-Bedrock-ARM64.levipack"

    fun downloadLatest(context: Context): File? {
        val connection = (URL(RELEASE_API).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 20_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        }
        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) return null
            val release = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            val assets = release.getJSONArray("assets")
            var asset: JSONObject? = null
            for (i in 0 until assets.length()) {
                val candidate = assets.getJSONObject(i)
                if (candidate.optString("name") == ASSET_NAME) {
                    asset = candidate
                    break
                }
            }
            val selected = asset ?: return null
            val expectedSize = selected.optLong("size", -1L)
            val downloadUrl = selected.optString("browser_download_url")
            if (downloadUrl.isBlank()) return null

            val dir = File(context.filesDir, "levipacks").apply { mkdirs() }
            val destination = File(dir, ASSET_NAME)
            if (destination.isFile && expectedSize > 0 && destination.length() == expectedSize) {
                return destination
            }

            val download = (URL(downloadUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 60_000
                instanceFollowRedirects = true
            }
            try {
                if (download.responseCode != HttpURLConnection.HTTP_OK) return null
                val temporary = File(dir, "$ASSET_NAME.download")
                download.inputStream.use { input ->
                    temporary.outputStream().buffered().use { output -> input.copyTo(output) }
                }
                if (expectedSize > 0 && temporary.length() != expectedSize) {
                    temporary.delete()
                    return null
                }
                if (destination.exists()) destination.delete()
                if (!temporary.renameTo(destination)) {
                    temporary.copyTo(destination, overwrite = true)
                    temporary.delete()
                }
                return destination
            } finally {
                download.disconnect()
            }
        } finally {
            connection.disconnect()
        }
    }
}
