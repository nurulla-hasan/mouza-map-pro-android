package com.mouzamappro.feature.broadcast.domain

/** Classification of an active announcement broadcast. */
enum class BroadcastType {
    INFO,
    WARNING,
    PROMO,
    MAINTENANCE,
    ;

    companion object {
        /** Parses an API string safely, falling back to [INFO] for unknown or blank values. */
        fun fromApi(raw: String?): BroadcastType {
            val normalized = raw?.trim()?.uppercase() ?: return INFO
            return entries.firstOrNull { it.name == normalized } ?: INFO
        }
    }
}
