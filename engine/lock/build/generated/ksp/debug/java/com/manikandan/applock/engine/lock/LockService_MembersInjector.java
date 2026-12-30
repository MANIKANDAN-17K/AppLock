package com.manikandan.applock.engine.lock;

import com.manikandan.applock.domain.CredentialManager;
import com.manikandan.applock.domain.ForegroundAppDetector;
import com.manikandan.applock.domain.UnlockSessions;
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
public final class LockService_MembersInjector implements MembersInjector<LockService> {
  private final Provider<ForegroundAppDetector> detectorProvider;

  private final Provider<UnlockSessions> unlockSessionsProvider;

  private final Provider<CredentialManager> credentialManagerProvider;

  private LockService_MembersInjector(Provider<ForegroundAppDetector> detectorProvider,
      Provider<UnlockSessions> unlockSessionsProvider,
      Provider<CredentialManager> credentialManagerProvider) {
    this.detectorProvider = detectorProvider;
    this.unlockSessionsProvider = unlockSessionsProvider;
    this.credentialManagerProvider = credentialManagerProvider;
  }

  @Override
  public void injectMembers(LockService instance) {
    injectDetector(instance, detectorProvider.get());
    injectUnlockSessions(instance, unlockSessionsProvider.get());
    injectCredentialManager(instance, credentialManagerProvider.get());
  }

  public static MembersInjector<LockService> create(
      Provider<ForegroundAppDetector> detectorProvider,
      Provider<UnlockSessions> unlockSessionsProvider,
      Provider<CredentialManager> credentialManagerProvider) {
    return new LockService_MembersInjector(detectorProvider, unlockSessionsProvider, credentialManagerProvider);
  }

  @InjectedFieldSignature("com.manikandan.applock.engine.lock.LockService.detector")
  public static void injectDetector(LockService instance, ForegroundAppDetector detector) {
    instance.detector = detector;
  }

  @InjectedFieldSignature("com.manikandan.applock.engine.lock.LockService.unlockSessions")
  public static void injectUnlockSessions(LockService instance, UnlockSessions unlockSessions) {
    instance.unlockSessions = unlockSessions;
  }

  @InjectedFieldSignature("com.manikandan.applock.engine.lock.LockService.credentialManager")
  public static void injectCredentialManager(LockService instance,
      CredentialManager credentialManager) {
    instance.credentialManager = credentialManager;
  }
}
