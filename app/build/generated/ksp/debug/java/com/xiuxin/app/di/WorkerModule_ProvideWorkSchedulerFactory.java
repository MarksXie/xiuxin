package com.xiuxin.app.di;

import android.content.Context;
import com.xiuxin.app.worker.WorkScheduler;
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
public final class WorkerModule_ProvideWorkSchedulerFactory implements Factory<WorkScheduler> {
  private final Provider<Context> contextProvider;

  private WorkerModule_ProvideWorkSchedulerFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public WorkScheduler get() {
    return provideWorkScheduler(contextProvider.get());
  }

  public static WorkerModule_ProvideWorkSchedulerFactory create(Provider<Context> contextProvider) {
    return new WorkerModule_ProvideWorkSchedulerFactory(contextProvider);
  }

  public static WorkScheduler provideWorkScheduler(Context context) {
    return Preconditions.checkNotNullFromProvides(WorkerModule.INSTANCE.provideWorkScheduler(context));
  }
}
