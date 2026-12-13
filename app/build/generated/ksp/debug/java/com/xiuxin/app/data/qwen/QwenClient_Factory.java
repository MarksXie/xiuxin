package com.xiuxin.app.data.qwen;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import okhttp3.OkHttpClient;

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
public final class QwenClient_Factory implements Factory<QwenClient> {
  private final Provider<OkHttpClient> okHttpClientProvider;

  private QwenClient_Factory(Provider<OkHttpClient> okHttpClientProvider) {
    this.okHttpClientProvider = okHttpClientProvider;
  }

  @Override
  public QwenClient get() {
    return newInstance(okHttpClientProvider.get());
  }

  public static QwenClient_Factory create(Provider<OkHttpClient> okHttpClientProvider) {
    return new QwenClient_Factory(okHttpClientProvider);
  }

  public static QwenClient newInstance(OkHttpClient okHttpClient) {
    return new QwenClient(okHttpClient);
  }
}
