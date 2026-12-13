package com.xiuxin.app.feature.report;

import com.xiuxin.app.data.repo.SettingsRepository;
import com.xiuxin.app.domain.repository.CultivationRepository;
import com.xiuxin.app.domain.time.LogicalClock;
import com.xiuxin.app.domain.usecase.ComputeReportStatsUseCase;
import com.xiuxin.app.domain.usecase.StateEvaluator;
import com.xiuxin.app.worker.WorkScheduler;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
public final class ReportViewModel_Factory implements Factory<ReportViewModel> {
  private final Provider<CultivationRepository> repoProvider;

  private final Provider<SettingsRepository> settingsRepoProvider;

  private final Provider<ComputeReportStatsUseCase> computeReportStatsProvider;

  private final Provider<StateEvaluator> evaluatorProvider;

  private final Provider<WorkScheduler> workSchedulerProvider;

  private final Provider<LogicalClock> clockProvider;

  private ReportViewModel_Factory(Provider<CultivationRepository> repoProvider,
      Provider<SettingsRepository> settingsRepoProvider,
      Provider<ComputeReportStatsUseCase> computeReportStatsProvider,
      Provider<StateEvaluator> evaluatorProvider, Provider<WorkScheduler> workSchedulerProvider,
      Provider<LogicalClock> clockProvider) {
    this.repoProvider = repoProvider;
    this.settingsRepoProvider = settingsRepoProvider;
    this.computeReportStatsProvider = computeReportStatsProvider;
    this.evaluatorProvider = evaluatorProvider;
    this.workSchedulerProvider = workSchedulerProvider;
    this.clockProvider = clockProvider;
  }

  @Override
  public ReportViewModel get() {
    return newInstance(repoProvider.get(), settingsRepoProvider.get(), computeReportStatsProvider.get(), evaluatorProvider.get(), workSchedulerProvider.get(), clockProvider.get());
  }

  public static ReportViewModel_Factory create(Provider<CultivationRepository> repoProvider,
      Provider<SettingsRepository> settingsRepoProvider,
      Provider<ComputeReportStatsUseCase> computeReportStatsProvider,
      Provider<StateEvaluator> evaluatorProvider, Provider<WorkScheduler> workSchedulerProvider,
      Provider<LogicalClock> clockProvider) {
    return new ReportViewModel_Factory(repoProvider, settingsRepoProvider, computeReportStatsProvider, evaluatorProvider, workSchedulerProvider, clockProvider);
  }

  public static ReportViewModel newInstance(CultivationRepository repo,
      SettingsRepository settingsRepo, ComputeReportStatsUseCase computeReportStats,
      StateEvaluator evaluator, WorkScheduler workScheduler, LogicalClock clock) {
    return new ReportViewModel(repo, settingsRepo, computeReportStats, evaluator, workScheduler, clock);
  }
}
