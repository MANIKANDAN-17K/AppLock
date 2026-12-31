package com.manikandan.applock.feature.applist;

import com.manikandan.applock.domain.InstalledAppsRepository;
import com.manikandan.applock.domain.LockedAppsRepository;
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
public final class AppListViewModel_Factory implements Factory<AppListViewModel> {
  private final Provider<InstalledAppsRepository> installedAppsRepositoryProvider;

  private final Provider<LockedAppsRepository> lockedAppsRepositoryProvider;

  private AppListViewModel_Factory(
      Provider<InstalledAppsRepository> installedAppsRepositoryProvider,
      Provider<LockedAppsRepository> lockedAppsRepositoryProvider) {
    this.installedAppsRepositoryProvider = installedAppsRepositoryProvider;
    this.lockedAppsRepositoryProvider = lockedAppsRepositoryProvider;
  }

  @Override
  public AppListViewModel get() {
    return newInstance(installedAppsRepositoryProvider.get(), lockedAppsRepositoryProvider.get());
  }

  public static AppListViewModel_Factory create(
      Provider<InstalledAppsRepository> installedAppsRepositoryProvider,
      Provider<LockedAppsRepository> lockedAppsRepositoryProvider) {
    return new AppListViewModel_Factory(installedAppsRepositoryProvider, lockedAppsRepositoryProvider);
  }

  public static AppListViewModel newInstance(InstalledAppsRepository installedAppsRepository,
      LockedAppsRepository lockedAppsRepository) {
    return new AppListViewModel(installedAppsRepository, lockedAppsRepository);
  }
}
