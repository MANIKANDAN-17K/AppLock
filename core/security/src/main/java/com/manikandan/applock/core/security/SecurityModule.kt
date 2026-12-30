package com.manikandan.applock.core.security

import android.content.Context
import com.manikandan.applock.domain.CredentialManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SecurityModule {

    @Provides
    @Singleton
    fun provideSecurityStorage(
        @ApplicationContext context: Context
    ): SecurityStorage {
        return SharedPreferencesSecurityStorage(context)
    }

    @Provides
    @Singleton
    fun provideHmacSigner(): @JvmSuppressWildcards (ByteArray) -> ByteArray {
        return KeystoreHmacSigner()
    }

    @Provides
    @Singleton
    fun provideCredentialManager(
        storage: SecurityStorage,
        hmacSigner: @JvmSuppressWildcards (ByteArray) -> ByteArray
    ): CredentialManager {
        return CredentialManagerImpl(
            storage = storage,
            hmacSigner = hmacSigner,
            clock = { System.currentTimeMillis() }
        )
    }
}
