package com.stephan.screenlock.ui.screens.lock

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** Zaehlt im Sekundentakt von [seconds] bis 0. Erst bei 0 werden die Aktionen freigegeben. */
internal fun countdown(seconds: Int): Flow<Int> = flow {
    for (remaining in seconds downTo 1) {
        emit(remaining)
        delay(1_000)
    }
    emit(0)
}
