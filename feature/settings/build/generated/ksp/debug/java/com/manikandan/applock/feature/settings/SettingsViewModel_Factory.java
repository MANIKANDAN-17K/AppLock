package com.manikandan.applock.feature.settings;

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
public final class SettingsViewModel_Factory implements Factory<SettingsViewModel> {
  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<CredentialManager> credentialManagerProvider;

  private SettingsViewModel_Factory(Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<CredentialManager> credentialManagerProvider) {
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.credentialManagerProvider = credentialManagerProvider;
  }

  @Override
  public SettingsViewModel get() {
    return newInstance(settingsRepositoryProvider.get(), credentialManagerProvider.get());
  }

  public static SettingsViewModel_Factory create(
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<CredentialManager> credentialManagerProvider) {
    return new SettingsViewModel_Factory(settingsRepositoryProvider, credentialManagerProvider);
  }

  public static SettingsViewModel newInstance(SettingsRepository settingsRepository,
      CredentialManager credentialManager) {
    return new SettingsViewModel(settingsRepository, credentialManager);
  }
}
