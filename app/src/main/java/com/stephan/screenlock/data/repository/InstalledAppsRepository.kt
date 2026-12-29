package com.stephan.screenlock.data.repository

import android.content.Context
import android.content.Intent
import android.graphics.drawable.BitmapDrawable
import android.provider.Settings
import android.telecom.TelecomManager
import androidx.core.graphics.drawable.toBitmap
import com.stephan.screenlock.domain.model.InstalledApp
import java.text.Collator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

/**
 * Query aller Launcher-Apps via PackageManager.queryIntentActivities
 * (ACTION_MAIN / CATEGORY_LAUNCHER). Erfordert das <queries>-Element im
 * Manifest (bereits enthalten), sonst leere Liste ab targetSdk 30.
 *
 * Startbildschirm, Telefon und Systemeinstellungen fehlen bewusst: Notrufe
 * muessen moeglich bleiben, und laut Play-Richtlinie darf die Bedienungshilfe
 * nicht verhindern, dass man sie abschaltet oder die App deinstalliert.
 */
class InstalledAppsRepository(private val context: Context) {

    /** Laedt im Hintergrund. Die leere Liste vorab haelt abhaengige Screens sofort bedienbar. */
    val apps: Flow<List<InstalledApp>> = flow {
        emit(emptyList())
        emit(getInstalledApps())
    }.flowOn(Dispatchers.IO)

    val appsByPackage: Flow<Map<String, InstalledApp>> = apps.map { list -> list.associateBy { it.packageName } }

    private fun getInstalledApps(): List<InstalledApp> {
        val pm = context.packageManager
        val excluded = excludedPackages()
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(intent, 0)
            .asSequence()
            .map { it.activityInfo }
            .filter { it.packageName !in excluded }
            .distinctBy { it.packageName }
            .map { info ->
                val drawable = info.loadIcon(pm)
                val bitmap = (drawable as? BitmapDrawable)?.bitmap ?: drawable.toBitmap(ICON_PX, ICON_PX)
                InstalledApp(
                    packageName = info.packageName,
                    label = info.loadLabel(pm).toString(),
                    icon = bitmap
                )
            }
            .sortedWith(compareBy(Collator.getInstance()) { it.label })
            .toList()
    }

    private fun excludedPackages(): Set<String> = buildSet {
        add(context.packageName)
        val pm = context.packageManager
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        pm.queryIntentActivities(home, 0).mapTo(this) { it.activityInfo.packageName }
        listOf(Intent(Settings.ACTION_SETTINGS), Intent(Intent.ACTION_DIAL)).forEach { intent ->
            intent.resolveActivity(pm)?.let { add(it.packageName) }
        }
        context.getSystemService(TelecomManager::class.java)?.defaultDialerPackage?.let(::add)
    }

    private companion object {
        const val ICON_PX = 96
    }
}
