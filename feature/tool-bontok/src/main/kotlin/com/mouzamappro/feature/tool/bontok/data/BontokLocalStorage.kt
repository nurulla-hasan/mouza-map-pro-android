package com.mouzamappro.feature.tool.bontok.data

import android.content.Context
import com.mouzamappro.core.common.DispatcherProvider
import com.mouzamappro.feature.tool.bontok.engine.BontokBackupCodec
import com.mouzamappro.feature.tool.bontok.engine.BontokSheetSnapshot
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/** Persistence contract for the Bontok/Chitha sheet JSON snapshot. */
interface BontokStorage {
    suspend fun loadSnapshot(): BontokSheetSnapshot?
    suspend fun saveSnapshot(snapshot: BontokSheetSnapshot): Result<Unit>
    suspend fun clear(): Result<Unit>
}

/**
 * Private-storage JSON persistence (`filesDir/bontok_sheet_v1.json`) backed by
 * [BontokBackupCodec] with atomic temp-file writes and safe error recovery.
 */
@Singleton
class BontokLocalStorage @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dispatchers: DispatcherProvider,
) : BontokStorage {

    private val storageFile: File
        get() = File(context.filesDir, FILE_NAME)

    private val tempFile: File
        get() = File(context.filesDir, "$FILE_NAME.tmp")

    override suspend fun loadSnapshot(): BontokSheetSnapshot? = withContext(dispatchers.io) {
        try {
            val file = storageFile
            if (!file.isFile) return@withContext null
            val raw = file.readText(Charsets.UTF_8)
            if (raw.isBlank()) return@withContext null
            BontokBackupCodec.decodeBackupJson(
                rawJson = raw,
                fallbackDate = "",
                forceRestored = null,
            ).getOrNull()
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun saveSnapshot(snapshot: BontokSheetSnapshot): Result<Unit> =
        withContext(dispatchers.io + NonCancellable) {
            try {
                val parent = storageFile.parentFile
                if (parent != null && !parent.exists()) {
                    parent.mkdirs()
                }
                val encoded = BontokBackupCodec.encodeBackupJson(
                    snapshot = snapshot,
                    exportedAtIso = Instant.now().toString(),
                )
                val tmp = tempFile
                tmp.writeText(encoded, Charsets.UTF_8)
                if (!tmp.renameTo(storageFile)) {
                    storageFile.writeText(encoded, Charsets.UTF_8)
                    tmp.delete()
                }
                Result.success(Unit)
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun clear(): Result<Unit> = withContext(dispatchers.io + NonCancellable) {
        try {
            if (tempFile.exists()) {
                tempFile.delete()
            }
            if (storageFile.exists()) {
                storageFile.delete()
            }
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private companion object {
        const val FILE_NAME = "bontok_sheet_v1.json"
    }
}

/** Hilt bindings for `:feature:tool-bontok` storage. */
@Module
@InstallIn(SingletonComponent::class)
abstract class BontokDataModule {

    @Binds
    @Singleton
    abstract fun bindBontokStorage(impl: BontokLocalStorage): BontokStorage
}
