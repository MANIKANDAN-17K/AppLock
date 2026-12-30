package com.manikandan.applock.core.security;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class SecurityModule_ProvideSecurityStorageFactory implements Factory<SecurityStorage> {
  private final Provider<Context> contextProvider;

  private SecurityModule_ProvideSecurityStorageFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public SecurityStorage get() {
    return provideSecurityStorage(contextProvider.get());
  }

  public static SecurityModule_ProvideSecurityStorageFactory create(
      Provider<Context> contextProvider) {
    return new SecurityModule_ProvideSecurityStorageFactory(contextProvider);
  }

  public static SecurityStorage provideSecurityStorage(Context context) {
    return Preconditions.checkNotNullFromProvides(SecurityModule.INSTANCE.provideSecurityStorage(context));
  }
}
