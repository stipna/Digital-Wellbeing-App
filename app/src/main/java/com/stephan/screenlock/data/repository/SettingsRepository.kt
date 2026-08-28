package com.stephan.screenlock.data.repository

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.stephan.screenlock.ui.theme.ScreenLockPalette
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

/**
 * DataStore-Wrapper fuer alle App-Einstellungen. Konsolidiert gemaess
 * claude/project-setup.md: Countdown/Motivation/Onboarding/Streak +
 * Trial/Billing (firstInstallTimestamp statt trialStartTimestamp).
 *
 * TODO: Motivations-Text-Liste (editierbar) noch nicht implementiert.
 */
class SettingsRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val COUNTDOWN_SECONDS = intPreferencesKey("countdown_seconds")
        val BYPASS_ALLOWED = booleanPreferencesKey("bypass_allowed")
        val BYPASS_GRACE_MINUTES = intPreferencesKey("bypass_grace_minutes")
        val LAST_MOTIVATION_TEXT = stringPreferencesKey("last_motivation_text")
        val PALETTE_GROUND = intPreferencesKey("palette_ground")
        val PALETTE_SURFACE = intPreferencesKey("palette_surface")
        val PALETTE_TEXT = intPreferencesKey("palette_text")
        val PALETTE_ACCENT = intPreferencesKey("palette_accent")
        val PALETTE_WARN = intPreferencesKey("palette_warn")
        val BEST_STREAK_DAYS = intPreferencesKey("best_streak_days")
        val FIRST_INSTALL_TIMESTAMP = longPreferencesKey("first_install_timestamp")
        val LIFETIME_UNLOCKED = booleanPreferencesKey("lifetime_unlocked")
    }

    val onboardingCompleted: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.ONBOARDING_COMPLETED] ?: false }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    val countdownSeconds: Flow<Int> =
        context.dataStore.data.map { it[Keys.COUNTDOWN_SECONDS] ?: DEFAULT_COUNTDOWN_SECONDS }

    suspend fun setCountdownSeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.COUNTDOWN_SECONDS] = seconds.coerceIn(MIN_COUNTDOWN_SECONDS, MAX_COUNTDOWN_SECONDS) }
    }

    val bypassAllowed: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.BYPASS_ALLOWED] ?: true }

    suspend fun setBypassAllowed(allowed: Boolean) {
        context.dataStore.edit { it[Keys.BYPASS_ALLOWED] = allowed }
    }

    val bypassGraceMinutes: Flow<Int> =
        context.dataStore.data.map { it[Keys.BYPASS_GRACE_MINUTES] ?: DEFAULT_BYPASS_GRACE_MINUTES }

    suspend fun setBypassGraceMinutes(minutes: Int) {
        context.dataStore.edit {
            it[Keys.BYPASS_GRACE_MINUTES] = minutes.coerceIn(MIN_BYPASS_GRACE_MINUTES, MAX_BYPASS_GRACE_MINUTES)
        }
    }

    // Zuletzt gezeigter Motivationstext — verhindert, dass derselbe Satz
    // zweimal hintereinander im Reflexionsbildschirm auftaucht.
    val lastMotivationText: Flow<String?> =
        context.dataStore.data.map { it[Keys.LAST_MOTIVATION_TEXT] }

    suspend fun setLastMotivationText(text: String) {
        context.dataStore.edit { it[Keys.LAST_MOTIVATION_TEXT] = text }
    }

    val bestStreakDays: Flow<Int> =
        context.dataStore.data.map { it[Keys.BEST_STREAK_DAYS] ?: 0 }

    suspend fun setBestStreakDaysIfHigher(candidate: Int): Boolean {
        val current = bestStreakDays.first()
        if (candidate <= current) return false
        context.dataStore.edit { it[Keys.BEST_STREAK_DAYS] = candidate }
        return true
    }

    val firstInstallTimestamp: Flow<Long> =
        context.dataStore.data.map { it[Keys.FIRST_INSTALL_TIMESTAMP] ?: 0L }

    suspend fun setFirstInstallTimestampIfUnset(timestampMillis: Long) {
        context.dataStore.edit {
            if ((it[Keys.FIRST_INSTALL_TIMESTAMP] ?: 0L) <= 0L) {
                it[Keys.FIRST_INSTALL_TIMESTAMP] = timestampMillis
            }
        }
    }

    // Nutzergewaehlte "Glas"-Palette (design_handoff_screenlock_glas), 3j
    // (noch zu bauender Theme-Picker) schreibt hierhin — diese Stufe verdrahtet
    // nur Speicherung + Lesepfad, Standard ist Nocturne.
    val palette: Flow<ScreenLockPalette> = context.dataStore.data.map { prefs ->
        val ground = prefs[Keys.PALETTE_GROUND]
        val surface = prefs[Keys.PALETTE_SURFACE]
        val text = prefs[Keys.PALETTE_TEXT]
        val accent = prefs[Keys.PALETTE_ACCENT]
        val warn = prefs[Keys.PALETTE_WARN]
        if (ground == null || surface == null || text == null || accent == null || warn == null) {
            ScreenLockPalette.Nocturne
        } else {
            ScreenLockPalette(Color(ground), Color(surface), Color(text), Color(accent), Color(warn))
        }
    }

    suspend fun setPalette(palette: ScreenLockPalette) {
        context.dataStore.edit {
            it[Keys.PALETTE_GROUND] = palette.ground.toArgb()
            it[Keys.PALETTE_SURFACE] = palette.surface.toArgb()
            it[Keys.PALETTE_TEXT] = palette.text.toArgb()
            it[Keys.PALETTE_ACCENT] = palette.accent.toArgb()
            it[Keys.PALETTE_WARN] = palette.warn.toArgb()
        }
    }

    val isLifetimeUnlocked: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.LIFETIME_UNLOCKED] ?: false }

    suspend fun setLifetimeUnlocked(unlocked: Boolean) {
        context.dataStore.edit { it[Keys.LIFETIME_UNLOCKED] = unlocked }
    }

    companion object {
        const val DEFAULT_COUNTDOWN_SECONDS = 8
        const val MIN_COUNTDOWN_SECONDS = 3
        const val MAX_COUNTDOWN_SECONDS = 30
        const val DEFAULT_BYPASS_GRACE_MINUTES = 5
        const val MIN_BYPASS_GRACE_MINUTES = 1
        const val MAX_BYPASS_GRACE_MINUTES = 60
        val DEFAULT_MOTIVATION_TEXTS = listOf(
            "Ist das gerade wirklich das, was du tun willst?",
            "Ein Moment Pause, bevor du weiterscrollst.",
            "Was wolltest du eigentlich gerade tun, bevor du hier gelandet bist?",
            "Ein kurzer Atemzug, dann entscheide bewusst.",
            "Du musst hier nicht rein. Aber du darfst.",
            "Diese App wird auch in fünf Minuten noch da sein.",
            "Wonach suchst du gerade eigentlich?",
            "Nicht jede Öffnung braucht einen Grund — aber diese hier darf einen haben.",
            "Dieser Moment gehört dir, nicht dem Reflex.",
            "Was wäre der nächste Schritt, wenn du gleich wieder rauskommst?",
            "Manchmal reicht kurz innehalten schon.",
            "Wie fühlst du dich gerade — würde diese App das ändern?",
            "Vielleicht reicht heute schon, was du schon gesehen hast.",
            "Was würdest du in einer Stunde rückblickend gut finden?",
            "Ein Atemzug lang: Was brauchst du wirklich gerade?",
            "Du entscheidest, nicht der Reflex."
        )
    }
}
