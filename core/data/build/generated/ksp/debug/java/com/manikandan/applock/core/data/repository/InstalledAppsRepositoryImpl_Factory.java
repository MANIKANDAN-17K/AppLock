package com.manikandan.applock.core.data.repository;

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
public final class InstalledAppsRepositoryImpl_Factory implements Factory<InstalledAppsRepositoryImpl> {
  private final Provider<Context> contextProvider;

  private InstalledAppsRepositoryImpl_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public InstalledAppsRepositoryImpl get() {
    return newInstance(contextProvider.get());
  }

  public static InstalledAppsRepositoryImpl_Factory create(Provider<Context> contextProvider) {
    return new InstalledAppsRepositoryImpl_Factory(contextProvider);
  }

  public static InstalledAppsRepositoryImpl newInstance(Context context) {
    return new InstalledAppsRepositoryImpl(context);
  }
}
