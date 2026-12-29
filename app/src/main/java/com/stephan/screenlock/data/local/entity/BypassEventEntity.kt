package com.stephan.screenlock.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Ein Datensatz pro "Trotzdem öffnen" / "Weiter zur App" — jedes Mal, wenn
 * der Nutzer den Reflexionsbildschirm verlaesst und die App tatsaechlich
 * oeffnet (LockScreen.continueAction). Grundlage fuer die "Entsperrt"-
 * Statistik in 3i (Wochenbericht), siehe design_handoff_screenlock_glas/
 * README.md, Abschnitt "State".
 */
@Entity(tableName = "bypass_events", indices = [Index(value = ["timestamp"])])
data class BypassEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String,
    val timestamp: Long
)
