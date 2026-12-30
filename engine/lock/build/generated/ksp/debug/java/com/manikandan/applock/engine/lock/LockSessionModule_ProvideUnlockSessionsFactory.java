package com.manikandan.applock.engine.lock;

import com.manikandan.applock.domain.UnlockSessions;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
  @Override
  public UnlockSessions get() {
    return provideUnlockSessions();
  }

  public static LockSessionModule_ProvideUnlockSessionsFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static UnlockSessions provideUnlockSessions() {
    return Preconditions.checkNotNullFromProvides(LockSessionModule.INSTANCE.provideUnlockSessions());
  }

  private static final class InstanceHolder {
    static final LockSessionModule_ProvideUnlockSessionsFactory INSTANCE = new LockSessionModule_ProvideUnlockSessionsFactory();
  }
}
