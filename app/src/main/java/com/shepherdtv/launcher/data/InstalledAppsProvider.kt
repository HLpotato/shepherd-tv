package com.shepherdtv.launcher.data

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable

data class InstalledApp(
    val packageName: String,
    val label: String,
    val icon: Drawable?,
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
        "org.jellyfin.androidtv"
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
                val label = info.loadLabel(pm)?.toString() ?: pkg
                val bannerOrIcon = info.activityInfo.loadBanner(pm) ?: info.loadIcon(pm)
                seen[pkg] = InstalledApp(
                    packageName = pkg,
                    label = label,
                    icon = bannerOrIcon,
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
}
