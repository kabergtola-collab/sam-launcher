package org.sam.launcher

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.graphics.drawable.toBitmap

data class AppEntry(val label: String, val icon: Bitmap, val intent: Intent)

fun loadApps(context: Context): List<AppEntry> {
    val pm = context.packageManager
    return listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)
        .flatMap { pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(it), 0) }
        .distinctBy { it.activityInfo.packageName }
        .filter { it.activityInfo.packageName != context.packageName }
        .map {
            val intent = Intent(Intent.ACTION_MAIN)
                .setClassName(it.activityInfo.packageName, it.activityInfo.name)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            AppEntry(it.loadLabel(pm).toString(), it.loadIcon(pm).toBitmap(144, 144), intent)
        }
        .sortedBy { it.label.lowercase() }
}
