package com.xiuxin.app.di;

import com.xiuxin.app.data.db.XiuxinDao;
import com.xiuxin.app.data.db.XiuxinDatabase;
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
public final class AppModule_ProvideDaoFactory implements Factory<XiuxinDao> {
  private final Provider<XiuxinDatabase> dbProvider;

  private AppModule_ProvideDaoFactory(Provider<XiuxinDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public XiuxinDao get() {
    return provideDao(dbProvider.get());
  }

  public static AppModule_ProvideDaoFactory create(Provider<XiuxinDatabase> dbProvider) {
    return new AppModule_ProvideDaoFactory(dbProvider);
  }

  public static XiuxinDao provideDao(XiuxinDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideDao(db));
  }
}
