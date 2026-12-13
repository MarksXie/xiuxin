package com.xiuxin.app.data.repo;

import android.content.Context;
import com.xiuxin.app.core.crypto.KeystoreCrypto;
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
public final class SettingsRepository_Factory implements Factory<SettingsRepository> {
  private final Provider<Context> contextProvider;

  private final Provider<KeystoreCrypto> cryptoProvider;

  private SettingsRepository_Factory(Provider<Context> contextProvider,
      Provider<KeystoreCrypto> cryptoProvider) {
    this.contextProvider = contextProvider;
    this.cryptoProvider = cryptoProvider;
  }

  @Override
  public SettingsRepository get() {
    return newInstance(contextProvider.get(), cryptoProvider.get());
  }

  public static SettingsRepository_Factory create(Provider<Context> contextProvider,
      Provider<KeystoreCrypto> cryptoProvider) {
    return new SettingsRepository_Factory(contextProvider, cryptoProvider);
  }

  public static SettingsRepository newInstance(Context context, KeystoreCrypto crypto) {
    return new SettingsRepository(context, crypto);
  }
}
