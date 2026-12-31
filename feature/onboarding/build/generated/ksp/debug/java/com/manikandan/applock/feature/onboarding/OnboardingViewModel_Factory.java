package com.manikandan.applock.feature.onboarding;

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
public final class OnboardingViewModel_Factory implements Factory<OnboardingViewModel> {
  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<CredentialManager> credentialManagerProvider;

  private OnboardingViewModel_Factory(Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<CredentialManager> credentialManagerProvider) {
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.credentialManagerProvider = credentialManagerProvider;
  }

  @Override
  public OnboardingViewModel get() {
    return newInstance(settingsRepositoryProvider.get(), credentialManagerProvider.get());
  }

  public static OnboardingViewModel_Factory create(
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<CredentialManager> credentialManagerProvider) {
    return new OnboardingViewModel_Factory(settingsRepositoryProvider, credentialManagerProvider);
  }

  public static OnboardingViewModel newInstance(SettingsRepository settingsRepository,
      CredentialManager credentialManager) {
    return new OnboardingViewModel(settingsRepository, credentialManager);
  }
}
