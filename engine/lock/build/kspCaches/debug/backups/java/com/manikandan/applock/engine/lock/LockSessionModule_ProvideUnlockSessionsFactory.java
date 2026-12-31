package com.manikandan.applock.engine.lock;

import com.manikandan.applock.domain.SettingsRepository;
import com.manikandan.applock.domain.UnlockSessions;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
public final class LockSessionModule_ProvideUnlockSessionsFactory implements Factory<UnlockSessions> {
  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private LockSessionModule_ProvideUnlockSessionsFactory(
      Provider<SettingsRepository> settingsRepositoryProvider) {
    this.settingsRepositoryProvider = settingsRepositoryProvider;
  }

  @Override
  public UnlockSessions get() {
    return provideUnlockSessions(settingsRepositoryProvider.get());
  }

  public static LockSessionModule_ProvideUnlockSessionsFactory create(
      Provider<SettingsRepository> settingsRepositoryProvider) {
    return new LockSessionModule_ProvideUnlockSessionsFactory(settingsRepositoryProvider);
  }

  public static UnlockSessions provideUnlockSessions(SettingsRepository settingsRepository) {
    return Preconditions.checkNotNullFromProvides(LockSessionModule.INSTANCE.provideUnlockSessions(settingsRepository));
  }
}
