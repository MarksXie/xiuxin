package com.xiuxin.app.data.repo;

import com.xiuxin.app.data.db.XiuxinDao;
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
public final class CultivationRepositoryImpl_Factory implements Factory<CultivationRepositoryImpl> {
  private final Provider<XiuxinDao> daoProvider;

  private CultivationRepositoryImpl_Factory(Provider<XiuxinDao> daoProvider) {
    this.daoProvider = daoProvider;
  }

  @Override
  public CultivationRepositoryImpl get() {
    return newInstance(daoProvider.get());
  }

  public static CultivationRepositoryImpl_Factory create(Provider<XiuxinDao> daoProvider) {
    return new CultivationRepositoryImpl_Factory(daoProvider);
  }

  public static CultivationRepositoryImpl newInstance(XiuxinDao dao) {
    return new CultivationRepositoryImpl(dao);
  }
}
