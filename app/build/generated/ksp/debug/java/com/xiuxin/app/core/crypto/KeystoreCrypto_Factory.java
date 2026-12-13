package com.xiuxin.app.core.crypto;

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
public final class KeystoreCrypto_Factory implements Factory<KeystoreCrypto> {
  private final Provider<Context> contextProvider;

  private KeystoreCrypto_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public KeystoreCrypto get() {
    return newInstance(contextProvider.get());
  }

  public static KeystoreCrypto_Factory create(Provider<Context> contextProvider) {
    return new KeystoreCrypto_Factory(contextProvider);
  }

  public static KeystoreCrypto newInstance(Context context) {
    return new KeystoreCrypto(context);
  }
}
