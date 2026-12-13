package com.xiuxin.app.worker;

import android.content.Context;
import androidx.work.WorkerParameters;
import dagger.internal.DaggerGenerated;
import dagger.internal.InstanceFactory;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class CrackHealingSyncWorker_AssistedFactory_Impl implements CrackHealingSyncWorker_AssistedFactory {
  private final CrackHealingSyncWorker_Factory delegateFactory;

  CrackHealingSyncWorker_AssistedFactory_Impl(CrackHealingSyncWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public CrackHealingSyncWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<CrackHealingSyncWorker_AssistedFactory> create(
      CrackHealingSyncWorker_Factory delegateFactory) {
    return InstanceFactory.create(new CrackHealingSyncWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<CrackHealingSyncWorker_AssistedFactory> createFactoryProvider(
      CrackHealingSyncWorker_Factory delegateFactory) {
    return InstanceFactory.create(new CrackHealingSyncWorker_AssistedFactory_Impl(delegateFactory));
  }
}
