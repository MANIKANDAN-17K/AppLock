package com.manikandan.applock.core.security;

import com.manikandan.applock.domain.CredentialManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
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
public final class SecurityModule_ProvideCredentialManagerFactory implements Factory<CredentialManager> {
  private final Provider<SecurityStorage> storageProvider;

  private final Provider<Function1<? super byte[], byte[]>> hmacSignerProvider;

  private SecurityModule_ProvideCredentialManagerFactory(Provider<SecurityStorage> storageProvider,
      Provider<Function1<? super byte[], byte[]>> hmacSignerProvider) {
    this.storageProvider = storageProvider;
    this.hmacSignerProvider = hmacSignerProvider;
  }

  @Override
  public CredentialManager get() {
    return provideCredentialManager(storageProvider.get(), hmacSignerProvider.get());
  }

  public static SecurityModule_ProvideCredentialManagerFactory create(
      Provider<SecurityStorage> storageProvider,
      Provider<Function1<? super byte[], byte[]>> hmacSignerProvider) {
    return new SecurityModule_ProvideCredentialManagerFactory(storageProvider, hmacSignerProvider);
  }

  public static CredentialManager provideCredentialManager(SecurityStorage storage,
      Function1<? super byte[], byte[]> hmacSigner) {
    return Preconditions.checkNotNullFromProvides(SecurityModule.INSTANCE.provideCredentialManager(storage, hmacSigner));
  }
}
