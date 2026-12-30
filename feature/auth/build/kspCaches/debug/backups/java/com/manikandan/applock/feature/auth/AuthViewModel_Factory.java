package com.manikandan.applock.feature.auth;

import com.manikandan.applock.domain.CredentialManager;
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
public final class AuthViewModel_Factory implements Factory<AuthViewModel> {
  private final Provider<CredentialManager> credentialManagerProvider;

  private AuthViewModel_Factory(Provider<CredentialManager> credentialManagerProvider) {
    this.credentialManagerProvider = credentialManagerProvider;
  }

  @Override
  public AuthViewModel get() {
    return newInstance(credentialManagerProvider.get());
  }

  public static AuthViewModel_Factory create(
      Provider<CredentialManager> credentialManagerProvider) {
    return new AuthViewModel_Factory(credentialManagerProvider);
  }

  public static AuthViewModel newInstance(CredentialManager credentialManager) {
    return new AuthViewModel(credentialManager);
  }
}
