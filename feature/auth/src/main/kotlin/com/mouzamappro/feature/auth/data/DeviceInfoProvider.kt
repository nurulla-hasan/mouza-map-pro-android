package com.mouzamappro.feature.auth.data

import android.os.Build
import com.mouzamappro.core.offline.SessionStore
import javax.inject.Inject
import javax.inject.Singleton

data class DeviceMetadata(
    val deviceId: String,
    val deviceName: String,
    val deviceModel: String,
)

interface DeviceInfoProvider {
    suspend fun getDeviceMetadata(): DeviceMetadata
}

@Singleton
class AndroidDeviceInfoProvider @Inject constructor(
    private val sessionStore: SessionStore,
) : DeviceInfoProvider {

    override suspend fun getDeviceMetadata(): DeviceMetadata {
        val deviceId = sessionStore.getOrCreateDeviceId().trim().take(MAX_DEVICE_ID_LENGTH)
        val manufacturer = Build.MANUFACTURER.orEmpty().trim()
        val model = Build.MODEL.orEmpty().trim()

        val deviceModel = model.ifBlank { FALLBACK_DEVICE_MODEL }.take(MAX_DEVICE_META_LENGTH)
        val rawDeviceName = when {
            manufacturer.isNotBlank() && model.isNotBlank() -> {
                if (model.startsWith(manufacturer, ignoreCase = true)) {
                    model
                } else {
                    "$manufacturer $model"
                }
            }

            model.isNotBlank() -> model
            manufacturer.isNotBlank() -> manufacturer
            else -> FALLBACK_DEVICE_NAME
        }

        return DeviceMetadata(
            deviceId = deviceId,
            deviceName = rawDeviceName.take(MAX_DEVICE_META_LENGTH),
            deviceModel = deviceModel,
        )
    }

    private companion object {
        const val MAX_DEVICE_ID_LENGTH = 128
        const val MAX_DEVICE_META_LENGTH = 100
        const val FALLBACK_DEVICE_NAME = "Android Device"
        const val FALLBACK_DEVICE_MODEL = "Android"
    }
}
