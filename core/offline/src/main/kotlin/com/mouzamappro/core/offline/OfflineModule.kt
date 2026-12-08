package com.mouzamappro.core.offline

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds
import javax.inject.Singleton

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mmp_secure_session",
)

/** Hilt bindings and providers for `:core:offline`. */
@Module
@InstallIn(SingletonComponent::class)
abstract class OfflineModule {

    @Binds
    @Singleton
    abstract fun bindCryptoManager(impl: AndroidTinkCryptoManager): CryptoManager

    @Binds
    @Singleton
    abstract fun bindSessionStore(impl: DataStoreSessionStore): SessionStore

    @Binds
    @Singleton
    abstract fun bindNetworkMonitor(impl: ConnectivityNetworkMonitor): NetworkMonitor

    @Binds
    @Singleton
    abstract fun bindOfflineSyncScheduler(
        impl: WorkManagerOfflineSyncScheduler,
    ): OfflineSyncScheduler

    @Binds
    @Singleton
    abstract fun bindSystemClockProvider(
        impl: AndroidSystemClockProvider,
    ): SystemClockProvider

    @Multibinds
    abstract fun bindOfflineMutationSyncHandlers(): Set<OfflineMutationSyncHandler>

    companion object {
        @Provides
        @Singleton
        fun provideSessionDataStore(
            @ApplicationContext context: Context,
        ): DataStore<Preferences> = context.sessionDataStore
    }
}
