package com.manikandan.applock.core.security;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import kotlin.jvm.functions.Function1;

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
public final class SecurityModule_ProvideHmacSignerFactory implements Factory<Function1<byte[], byte[]>> {
  @Override
  public Function1<byte[], byte[]> get() {
    return provideHmacSigner();
  }

  public static SecurityModule_ProvideHmacSignerFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static Function1<byte[], byte[]> provideHmacSigner() {
    return Preconditions.checkNotNullFromProvides(SecurityModule.INSTANCE.provideHmacSigner());
  }

  private static final class InstanceHolder {
    static final SecurityModule_ProvideHmacSignerFactory INSTANCE = new SecurityModule_ProvideHmacSignerFactory();
  }
}
