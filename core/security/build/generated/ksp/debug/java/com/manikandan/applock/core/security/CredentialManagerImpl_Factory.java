package com.manikandan.applock.core.security;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class CredentialManagerImpl_Factory implements Factory<CredentialManagerImpl> {
  private final Provider<SecurityStorage> storageProvider;

  private final Provider<Function1<? super byte[], byte[]>> hmacSignerProvider;

  private final Provider<Function0<Long>> clockProvider;

  private CredentialManagerImpl_Factory(Provider<SecurityStorage> storageProvider,
      Provider<Function1<? super byte[], byte[]>> hmacSignerProvider,
      Provider<Function0<Long>> clockProvider) {
    this.storageProvider = storageProvider;
    this.hmacSignerProvider = hmacSignerProvider;
    this.clockProvider = clockProvider;
  }

  @Override
  public CredentialManagerImpl get() {
    return newInstance(storageProvider.get(), hmacSignerProvider.get(), clockProvider.get());
  }

  public static CredentialManagerImpl_Factory create(Provider<SecurityStorage> storageProvider,
      Provider<Function1<? super byte[], byte[]>> hmacSignerProvider,
      Provider<Function0<Long>> clockProvider) {
    return new CredentialManagerImpl_Factory(storageProvider, hmacSignerProvider, clockProvider);
  }

  public static CredentialManagerImpl newInstance(SecurityStorage storage,
      Function1<? super byte[], byte[]> hmacSigner, Function0<Long> clock) {
    return new CredentialManagerImpl(storage, hmacSigner, clock);
  }
}
