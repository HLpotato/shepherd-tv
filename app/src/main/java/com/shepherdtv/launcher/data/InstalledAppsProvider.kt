package com.shepherdtv.launcher.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable

data class InstalledApp(
    val packageName: String,
    val label: String,
    val banner: Drawable?,
    val icon: Drawable?,
    val accentColor: Int,
    val launchIntent: Intent
)

object InstalledAppsProvider {
    private val priorityPackages = listOf(
        "com.liskovsoft.smarttubetv.beta",
        "com.teamsmart.videomanager.tv",
        "com.google.android.youtube.tv",
        "com.netflix.ninja",
        "com.disney.disneyplus",
        "com.amazon.amazonvideo.livingroom",
        "com.wbd.stream",
        "com.apple.atve.androidtv.appletv",
        "com.plexapp.android",
        "org.jellyfin.androidtv",
        "com.spotify.tv.android",
        "tv.twitch.android.app"
    )

    private val knownBrandColors = mapOf(
        "com.netflix.ninja" to 0xFFE50914.toInt(),
        "com.google.android.youtube.tv" to 0xFFFF1A1A.toInt(),
        "com.liskovsoft.smarttubetv.beta" to 0xFFE53935.toInt(),
        "com.teamsmart.videomanager.tv" to 0xFFE53935.toInt(),
        "com.disney.disneyplus" to 0xFF1A5CFF.toInt(),
        "com.amazon.amazonvideo.livingroom" to 0xFF00A8E1.toInt(),
        "com.wbd.stream" to 0xFF2962FF.toInt(),
        "com.apple.atve.androidtv.appletv" to 0xFF8E9AAF.toInt(),
        "com.plexapp.android" to 0xFFE5A00D.toInt(),
        "org.jellyfin.androidtv" to 0xFF7B61FF.toInt(),
        "com.spotify.tv.android" to 0xFF1DB954.toInt(),
        "tv.twitch.android.app" to 0xFF9146FF.toInt()
    )

    fun loadApps(context: Context): List<InstalledApp> {
        val pm = context.packageManager
        val seen = linkedMapOf<String, InstalledApp>()

        val categories = listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)
        for (category in categories) {
            val queryIntent = Intent(Intent.ACTION_MAIN).addCategory(category)
            val resolved = pm.queryIntentActivities(queryIntent, 0)
            for (info in resolved) {
                val pkg = info.activityInfo.packageName
                if (pkg == context.packageName || seen.containsKey(pkg)) continue
                val launch = pm.getLeanbackLaunchIntentForPackage(pkg)
                    ?: pm.getLaunchIntentForPackage(pkg)
                    ?: continue
                val label = info.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrEmpty() } ?: pkg
                val banner = runCatching { info.activityInfo.loadBanner(pm) }.getOrNull()
                    ?: runCatching { pm.getApplicationBanner(pkg) }.getOrNull()
                val icon = runCatching { info.loadIcon(pm) }.getOrNull()
                val accent = knownBrandColors[pkg] ?: extractDominantColor(banner ?: icon)
                seen[pkg] = InstalledApp(
                    packageName = pkg,
                    label = label,
                    banner = banner,
                    icon = icon,
                    accentColor = accent,
                    launchIntent = launch
                )
            }
        }

        return seen.values.sortedWith(
            compareBy<InstalledApp> { app ->
                val idx = priorityPackages.indexOf(app.packageName)
                if (idx == -1) Int.MAX_VALUE else idx
            }.thenBy { it.label.lowercase() }
        )
    }

    private fun extractDominantColor(drawable: Drawable?): Int {
        if (drawable == null) return 0xFFD4AF6A.toInt()
        val sample = toSampleBitmap(drawable) ?: return 0xFFD4AF6A.toInt()
        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var weightSum = 0L

        val w = sample.width
        val h = sample.height
        val hsv = FloatArray(3)
        for (y in 0 until h step 2) {
            for (x in 0 until w step 2) {
                val pixel = sample.getPixel(x, y)
                val alpha = Color.alpha(pixel)
                if (alpha < 140) continue
                val r = Color.red(pixel)
                val g = Color.green(pixel)
                val b = Color.blue(pixel)
                Color.RGBToHSV(r, g, b, hsv)
                val sat = hsv[1]
                val value = hsv[2]
                // Skip near-black and near-white pixels when possible; weight vibrant pixels higher
                if (value < 0.14f || (sat < 0.08f && value > 0.90f)) continue
                val weight = (1 + (sat * 6f).toInt()).toLong()
                rSum += r * weight
                gSum += g * weight
                bSum += b * weight
                weightSum += weight
            }
        }

        if (weightSum == 0L) return 0xFF6E85B7.toInt()
        val r = (rSum / weightSum).toInt().coerceIn(0, 255)
        val g = (gSum / weightSum).toInt().coerceIn(0, 255)
        val b = (bSum / weightSum).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    private fun toSampleBitmap(drawable: Drawable): Bitmap? {
        return try {
            if (drawable is BitmapDrawable && drawable.bitmap != null) {
                Bitmap.createScaledBitmap(drawable.bitmap, 24, 24, true)
            } else {
                val bmp = Bitmap.createBitmap(24, 24, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                drawable.setBounds(0, 0, 24, 24)
                drawable.draw(canvas)
                bmp
            }
        } catch (_: Exception) {
            null
        }
    }
}
