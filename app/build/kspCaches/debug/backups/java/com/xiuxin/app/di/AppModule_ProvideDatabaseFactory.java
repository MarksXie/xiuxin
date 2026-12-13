package com.xiuxin.app.di;

import android.content.Context;
import com.xiuxin.app.core.crypto.KeystoreCrypto;
import com.xiuxin.app.data.db.XiuxinDatabase;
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
public final class AppModule_ProvideDatabaseFactory implements Factory<XiuxinDatabase> {
  private final Provider<Context> contextProvider;

  private final Provider<KeystoreCrypto> cryptoProvider;

  private AppModule_ProvideDatabaseFactory(Provider<Context> contextProvider,
      Provider<KeystoreCrypto> cryptoProvider) {
    this.contextProvider = contextProvider;
    this.cryptoProvider = cryptoProvider;
  }

  @Override
  public XiuxinDatabase get() {
    return provideDatabase(contextProvider.get(), cryptoProvider.get());
  }

  public static AppModule_ProvideDatabaseFactory create(Provider<Context> contextProvider,
      Provider<KeystoreCrypto> cryptoProvider) {
    return new AppModule_ProvideDatabaseFactory(contextProvider, cryptoProvider);
  }

  public static XiuxinDatabase provideDatabase(Context context, KeystoreCrypto crypto) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideDatabase(context, crypto));
  }
}
