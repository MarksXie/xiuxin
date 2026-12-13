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
public final class HighRiskRecalcWorker_AssistedFactory_Impl implements HighRiskRecalcWorker_AssistedFactory {
  private final HighRiskRecalcWorker_Factory delegateFactory;

  HighRiskRecalcWorker_AssistedFactory_Impl(HighRiskRecalcWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public HighRiskRecalcWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<HighRiskRecalcWorker_AssistedFactory> create(
      HighRiskRecalcWorker_Factory delegateFactory) {
    return InstanceFactory.create(new HighRiskRecalcWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<HighRiskRecalcWorker_AssistedFactory> createFactoryProvider(
      HighRiskRecalcWorker_Factory delegateFactory) {
    return InstanceFactory.create(new HighRiskRecalcWorker_AssistedFactory_Impl(delegateFactory));
  }
}
