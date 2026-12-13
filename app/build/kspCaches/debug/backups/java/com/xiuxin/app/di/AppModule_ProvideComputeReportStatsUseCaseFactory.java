package com.xiuxin.app.di;

import com.xiuxin.app.domain.repository.CultivationRepository;
import com.xiuxin.app.domain.time.LogicalClock;
import com.xiuxin.app.domain.usecase.ComputeReportStatsUseCase;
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
public final class AppModule_ProvideComputeReportStatsUseCaseFactory implements Factory<ComputeReportStatsUseCase> {
  private final Provider<CultivationRepository> repoProvider;

  private final Provider<LogicalClock> clockProvider;

  private AppModule_ProvideComputeReportStatsUseCaseFactory(
      Provider<CultivationRepository> repoProvider, Provider<LogicalClock> clockProvider) {
    this.repoProvider = repoProvider;
    this.clockProvider = clockProvider;
  }

  @Override
  public ComputeReportStatsUseCase get() {
    return provideComputeReportStatsUseCase(repoProvider.get(), clockProvider.get());
  }

  public static AppModule_ProvideComputeReportStatsUseCaseFactory create(
      Provider<CultivationRepository> repoProvider, Provider<LogicalClock> clockProvider) {
    return new AppModule_ProvideComputeReportStatsUseCaseFactory(repoProvider, clockProvider);
  }

  public static ComputeReportStatsUseCase provideComputeReportStatsUseCase(
      CultivationRepository repo, LogicalClock clock) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideComputeReportStatsUseCase(repo, clock));
  }
}
