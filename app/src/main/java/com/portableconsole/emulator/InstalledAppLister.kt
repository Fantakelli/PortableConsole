package com.portableconsole.emulator

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.portableconsole.domain.model.InstalledApp

/**
 * Reads the device's actually-installed, launchable apps via PackageManager.
 * This is the ONLY source of package IDs for emulator profiles added through
 * the "pick an installed app" flow — nothing here is guessed or hardcoded,
 * per the project's requirement not to invent package IDs.
 */
object InstalledAppLister {

    fun listLaunchableApps(context: Context): List<InstalledApp> {
        val pm = context.packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = pm.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
        return resolved
            .map { info ->
                InstalledApp(
                    label = info.loadLabel(pm).toString(),
                    packageId = info.activityInfo.packageName,
                )
            }
            .distinctBy { it.packageId }
            .sortedBy { it.label.lowercase() }
    }

    /** Used to show an "Installed" / "Not installed" badge on a profile. */
    fun isInstalled(context: Context, packageId: String): Boolean =
        try {
            context.packageManager.getApplicationInfo(packageId, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
}
