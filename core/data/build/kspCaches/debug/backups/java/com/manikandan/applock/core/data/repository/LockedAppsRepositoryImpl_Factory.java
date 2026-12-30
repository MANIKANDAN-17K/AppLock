package com.manikandan.applock.core.data.repository;

import com.manikandan.applock.core.data.local.db.LockedAppsDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class LockedAppsRepositoryImpl_Factory implements Factory<LockedAppsRepositoryImpl> {
  private final Provider<LockedAppsDao> daoProvider;

  private LockedAppsRepositoryImpl_Factory(Provider<LockedAppsDao> daoProvider) {
    this.daoProvider = daoProvider;
  }

  @Override
  public LockedAppsRepositoryImpl get() {
    return newInstance(daoProvider.get());
  }

  public static LockedAppsRepositoryImpl_Factory create(Provider<LockedAppsDao> daoProvider) {
    return new LockedAppsRepositoryImpl_Factory(daoProvider);
  }

  public static LockedAppsRepositoryImpl newInstance(LockedAppsDao dao) {
    return new LockedAppsRepositoryImpl(dao);
  }
}
