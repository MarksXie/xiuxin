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
public final class ReportGenerationWorker_AssistedFactory_Impl implements ReportGenerationWorker_AssistedFactory {
  private final ReportGenerationWorker_Factory delegateFactory;

  ReportGenerationWorker_AssistedFactory_Impl(ReportGenerationWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public ReportGenerationWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<ReportGenerationWorker_AssistedFactory> create(
      ReportGenerationWorker_Factory delegateFactory) {
    return InstanceFactory.create(new ReportGenerationWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<ReportGenerationWorker_AssistedFactory> createFactoryProvider(
      ReportGenerationWorker_Factory delegateFactory) {
    return InstanceFactory.create(new ReportGenerationWorker_AssistedFactory_Impl(delegateFactory));
  }
}
