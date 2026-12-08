package com.mouzamappro.core.offline

import android.os.SystemClock
import javax.inject.Inject
import javax.inject.Singleton

/** Abstraction over wall-clock and monotonic elapsed-realtime clocks for tamper-resistant lease evaluation. */
interface SystemClockProvider {
    fun wallTimeMs(): Long
    fun elapsedRealtimeMs(): Long
}

@Singleton
class AndroidSystemClockProvider @Inject constructor() : SystemClockProvider {
    override fun wallTimeMs(): Long = System.currentTimeMillis()

    override fun elapsedRealtimeMs(): Long = SystemClock.elapsedRealtime()
}
