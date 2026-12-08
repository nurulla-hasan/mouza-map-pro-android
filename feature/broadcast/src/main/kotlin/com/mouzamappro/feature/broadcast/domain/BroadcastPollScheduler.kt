package com.mouzamappro.feature.broadcast.domain

/** Schedules and cancels periodic background broadcast polling. */
interface BroadcastPollScheduler {
    fun schedulePeriodicPolling()

    fun triggerImmediateCheck()

    fun cancelPolling()
}
