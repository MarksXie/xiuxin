package com.xiuxin.app.di;

import com.xiuxin.app.domain.repository.CultivationRepository;
import com.xiuxin.app.domain.repository.DomainSettingsGateway;
import com.xiuxin.app.domain.time.LogicalClock;
import com.xiuxin.app.domain.usecase.ReportRelapseUseCase;
import com.xiuxin.app.domain.usecase.StateEvaluator;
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
public final class AppModule_ProvideReportRelapseUseCaseFactory implements Factory<ReportRelapseUseCase> {
  private final Provider<CultivationRepository> repoProvider;

  private final Provider<DomainSettingsGateway> settingsProvider;

  private final Provider<StateEvaluator> evaluatorProvider;

  private final Provider<LogicalClock> clockProvider;

  private AppModule_ProvideReportRelapseUseCaseFactory(Provider<CultivationRepository> repoProvider,
      Provider<DomainSettingsGateway> settingsProvider, Provider<StateEvaluator> evaluatorProvider,
      Provider<LogicalClock> clockProvider) {
    this.repoProvider = repoProvider;
    this.settingsProvider = settingsProvider;
    this.evaluatorProvider = evaluatorProvider;
    this.clockProvider = clockProvider;
  }

  @Override
  public ReportRelapseUseCase get() {
    return provideReportRelapseUseCase(repoProvider.get(), settingsProvider.get(), evaluatorProvider.get(), clockProvider.get());
  }

  public static AppModule_ProvideReportRelapseUseCaseFactory create(
      Provider<CultivationRepository> repoProvider,
      Provider<DomainSettingsGateway> settingsProvider, Provider<StateEvaluator> evaluatorProvider,
      Provider<LogicalClock> clockProvider) {
    return new AppModule_ProvideReportRelapseUseCaseFactory(repoProvider, settingsProvider, evaluatorProvider, clockProvider);
  }

  public static ReportRelapseUseCase provideReportRelapseUseCase(CultivationRepository repo,
      DomainSettingsGateway settings, StateEvaluator evaluator, LogicalClock clock) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideReportRelapseUseCase(repo, settings, evaluator, clock));
  }
}
