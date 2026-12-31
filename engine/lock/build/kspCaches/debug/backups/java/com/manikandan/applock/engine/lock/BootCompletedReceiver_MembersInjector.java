package com.manikandan.applock.engine.lock;

import com.manikandan.applock.domain.CredentialManager;
import com.manikandan.applock.domain.SettingsRepository;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;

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
public final class BootCompletedReceiver_MembersInjector implements MembersInjector<BootCompletedReceiver> {
  private final Provider<CredentialManager> credentialManagerProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private BootCompletedReceiver_MembersInjector(
      Provider<CredentialManager> credentialManagerProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    this.credentialManagerProvider = credentialManagerProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
  }

  @Override
  public void injectMembers(BootCompletedReceiver instance) {
    injectCredentialManager(instance, credentialManagerProvider.get());
    injectSettingsRepository(instance, settingsRepositoryProvider.get());
  }

  public static MembersInjector<BootCompletedReceiver> create(
      Provider<CredentialManager> credentialManagerProvider,
      Provider<SettingsRepository> settingsRepositoryProvider) {
    return new BootCompletedReceiver_MembersInjector(credentialManagerProvider, settingsRepositoryProvider);
  }

  @InjectedFieldSignature("com.manikandan.applock.engine.lock.BootCompletedReceiver.credentialManager")
  public static void injectCredentialManager(BootCompletedReceiver instance,
      CredentialManager credentialManager) {
    instance.credentialManager = credentialManager;
  }

  @InjectedFieldSignature("com.manikandan.applock.engine.lock.BootCompletedReceiver.settingsRepository")
  public static void injectSettingsRepository(BootCompletedReceiver instance,
      SettingsRepository settingsRepository) {
    instance.settingsRepository = settingsRepository;
  }
}
