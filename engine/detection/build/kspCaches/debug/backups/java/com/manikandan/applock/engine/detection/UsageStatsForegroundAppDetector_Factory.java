package com.manikandan.applock.engine.detection;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class UsageStatsForegroundAppDetector_Factory implements Factory<UsageStatsForegroundAppDetector> {
  private final Provider<Context> contextProvider;

  private UsageStatsForegroundAppDetector_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public UsageStatsForegroundAppDetector get() {
    return newInstance(contextProvider.get());
  }

  public static UsageStatsForegroundAppDetector_Factory create(Provider<Context> contextProvider) {
    return new UsageStatsForegroundAppDetector_Factory(contextProvider);
  }

  public static UsageStatsForegroundAppDetector newInstance(Context context) {
    return new UsageStatsForegroundAppDetector(context);
  }
}
