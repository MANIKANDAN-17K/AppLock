package com.manikandan.applock.feature.auth;

import com.manikandan.applock.domain.CredentialManager;
import com.manikandan.applock.domain.SettingsRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
public final class AuthViewModel_Factory implements Factory<AuthViewModel> {
  private final Provider<CredentialManager> credentialManagerProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private AuthViewModel_Factory(Provider<CredentialManager> credentialManagerProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    this.credentialManagerProvider = credentialManagerProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
  }

  @Override
  public AuthViewModel get() {
    return newInstance(credentialManagerProvider.get(), settingsRepositoryProvider.get());
  }

  public static AuthViewModel_Factory create(Provider<CredentialManager> credentialManagerProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    return new AuthViewModel_Factory(credentialManagerProvider, settingsRepositoryProvider);
  }

  public static AuthViewModel newInstance(CredentialManager credentialManager,
      SettingsRepository settingsRepository) {
    return new AuthViewModel(credentialManager, settingsRepository);
  }
}
