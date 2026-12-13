package com.xiuxin.app.feature.relapse;

import com.xiuxin.app.domain.repository.CultivationRepository;
import com.xiuxin.app.domain.time.LogicalClock;
import com.xiuxin.app.domain.usecase.CompleteChainAnalysisUseCase;
import com.xiuxin.app.domain.usecase.ReportRelapseUseCase;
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
public final class RelapseViewModel_Factory implements Factory<RelapseViewModel> {
  private final Provider<CultivationRepository> repoProvider;

  private final Provider<ReportRelapseUseCase> reportRelapseProvider;

  private final Provider<CompleteChainAnalysisUseCase> completeChainAnalysisProvider;

  private final Provider<LogicalClock> clockProvider;

  private RelapseViewModel_Factory(Provider<CultivationRepository> repoProvider,
      Provider<ReportRelapseUseCase> reportRelapseProvider,
      Provider<CompleteChainAnalysisUseCase> completeChainAnalysisProvider,
      Provider<LogicalClock> clockProvider) {
    this.repoProvider = repoProvider;
    this.reportRelapseProvider = reportRelapseProvider;
    this.completeChainAnalysisProvider = completeChainAnalysisProvider;
    this.clockProvider = clockProvider;
  }

  @Override
  public RelapseViewModel get() {
    return newInstance(repoProvider.get(), reportRelapseProvider.get(), completeChainAnalysisProvider.get(), clockProvider.get());
  }

  public static RelapseViewModel_Factory create(Provider<CultivationRepository> repoProvider,
      Provider<ReportRelapseUseCase> reportRelapseProvider,
      Provider<CompleteChainAnalysisUseCase> completeChainAnalysisProvider,
      Provider<LogicalClock> clockProvider) {
    return new RelapseViewModel_Factory(repoProvider, reportRelapseProvider, completeChainAnalysisProvider, clockProvider);
  }

  public static RelapseViewModel newInstance(CultivationRepository repo,
      ReportRelapseUseCase reportRelapse, CompleteChainAnalysisUseCase completeChainAnalysis,
      LogicalClock clock) {
    return new RelapseViewModel(repo, reportRelapse, completeChainAnalysis, clock);
  }
}
