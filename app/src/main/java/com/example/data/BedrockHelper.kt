package com.example.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat

object BedrockHelper {
    const val MINECRAFT_PACKAGE = "com.mojang.minecraftpe"

    fun inspectBedrock(context: Context): BedrockStatus {
        val pm = context.packageManager
        return try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(MINECRAFT_PACKAGE, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(MINECRAFT_PACKAGE, 0)
            }
            val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
            BedrockStatus(
                isInstalled = true,
                packageName = MINECRAFT_PACKAGE,
                versionName = info.versionName ?: "Installed",
                versionCode = versionCode,
            )
        } catch (_: PackageManager.NameNotFoundException) {
            BedrockStatus(
                isInstalled = false,
                packageName = MINECRAFT_PACKAGE,
                versionName = null,
                versionCode = 0L,
            )
        }
    }

    fun launchBedrock(context: Context, mode: LaunchMode): Boolean {
        val intent = when (mode) {
            LaunchMode.DIRECT -> {
                context.packageManager.getLaunchIntentForPackage(MINECRAFT_PACKAGE)?.apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                }
            }
            LaunchMode.DEEP_LINK -> {
                Intent(Intent.ACTION_VIEW, Uri.parse("minecraft://")).apply {
                    setPackage(MINECRAFT_PACKAGE)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
        }
        return if (intent != null) {
            try {
                context.startActivity(intent)
                true
            } catch (_: ActivityNotFoundException) {
                false
            } catch (_: SecurityException) {
                false
            }
        } else {
            false
        }
    }

    fun launchMultiplayerServer(context: Context, name: String, host: String, port: Int): Boolean {
        val serverUri = Uri.parse(OneConfigNative.buildServerJoinUri(name, host, port))
        val serverIntent = Intent(Intent.ACTION_VIEW, serverUri).apply {
            setPackage(MINECRAFT_PACKAGE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(serverIntent)
            true
        } catch (_: Exception) {
            try {
                val baseUri = Intent(Intent.ACTION_VIEW, Uri.parse("minecraft://")).apply {
                    setPackage(MINECRAFT_PACKAGE)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(baseUri)
                true
            } catch (_: Exception) {
                launchBedrock(context, LaunchMode.DIRECT)
            }
        }
    }

    fun openPlayStore(context: Context) {
        val marketIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://details?id=$MINECRAFT_PACKAGE")
        ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }

        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=$MINECRAFT_PACKAGE")
        ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }

        try {
            context.startActivity(marketIntent)
        } catch (_: ActivityNotFoundException) {
            runCatching { context.startActivity(webIntent) }
        }
    }

    fun canDrawOverlays(context: Context): Boolean = Settings.canDrawOverlays(context)

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun createOverlayPermissionIntent(context: Context): Intent {
        return Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        )
    }

    fun isRightShiftServiceEnabled(context: Context): Boolean {
        return try {
            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            ) ?: return false
            val target = "${context.packageName}/${com.example.overlay.OneConfigKeyAccessibilityService::class.java.name}"
            val shortTarget = "${context.packageName}/.overlay.OneConfigKeyAccessibilityService"
            enabledServices.split(':').any {
                it.equals(target, ignoreCase = true) || it.equals(shortTarget, ignoreCase = true)
            }
        } catch (_: Exception) {
            false
        }
    }

    fun createAccessibilitySettingsIntent(): Intent {
        return Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
}
