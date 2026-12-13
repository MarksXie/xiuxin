package com.xiuxin.app.core.icon;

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
public final class AppIconManager_Factory implements Factory<AppIconManager> {
  private final Provider<Context> contextProvider;

  private AppIconManager_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public AppIconManager get() {
    return newInstance(contextProvider.get());
  }

  public static AppIconManager_Factory create(Provider<Context> contextProvider) {
    return new AppIconManager_Factory(contextProvider);
  }

  public static AppIconManager newInstance(Context context) {
    return new AppIconManager(context);
  }
}
