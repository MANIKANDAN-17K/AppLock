package com.manikandan.applock.engine.lock;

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
public final class LockScreenActivity_MembersInjector implements MembersInjector<LockScreenActivity> {
  private final Provider<UnlockSessions> unlockSessionsProvider;

  private LockScreenActivity_MembersInjector(Provider<UnlockSessions> unlockSessionsProvider) {
    this.unlockSessionsProvider = unlockSessionsProvider;
  }

  @Override
  public void injectMembers(LockScreenActivity instance) {
    injectUnlockSessions(instance, unlockSessionsProvider.get());
  }

  public static MembersInjector<LockScreenActivity> create(
      Provider<UnlockSessions> unlockSessionsProvider) {
    return new LockScreenActivity_MembersInjector(unlockSessionsProvider);
  }

  @InjectedFieldSignature("com.manikandan.applock.engine.lock.LockScreenActivity.unlockSessions")
  public static void injectUnlockSessions(LockScreenActivity instance,
      UnlockSessions unlockSessions) {
    instance.unlockSessions = unlockSessions;
  }
}
