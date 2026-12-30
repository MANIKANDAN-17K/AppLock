package com.manikandan.applock.core.data.di;

import com.manikandan.applock.core.data.local.db.AppDatabase;
import com.manikandan.applock.core.data.local.db.LockedAppsDao;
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
public final class DataProvidersModule_ProvideLockedAppsDaoFactory implements Factory<LockedAppsDao> {
  private final Provider<AppDatabase> databaseProvider;

  private DataProvidersModule_ProvideLockedAppsDaoFactory(Provider<AppDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public LockedAppsDao get() {
    return provideLockedAppsDao(databaseProvider.get());
  }

  public static DataProvidersModule_ProvideLockedAppsDaoFactory create(
      Provider<AppDatabase> databaseProvider) {
    return new DataProvidersModule_ProvideLockedAppsDaoFactory(databaseProvider);
  }

  public static LockedAppsDao provideLockedAppsDao(AppDatabase database) {
    return Preconditions.checkNotNullFromProvides(DataProvidersModule.INSTANCE.provideLockedAppsDao(database));
  }
}
