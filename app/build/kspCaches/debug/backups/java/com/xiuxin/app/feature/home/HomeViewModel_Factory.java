package com.xiuxin.app.feature.home;

import com.xiuxin.app.data.repo.SettingsRepository;
import com.xiuxin.app.domain.repository.CultivationRepository;
import com.xiuxin.app.domain.time.LogicalClock;
import com.xiuxin.app.domain.usecase.ObserveCultivationStateUseCase;
import com.xiuxin.app.domain.usecase.StateEvaluator;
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
public final class HomeViewModel_Factory implements Factory<HomeViewModel> {
  private final Provider<ObserveCultivationStateUseCase> observeCultivationStateProvider;

  private final Provider<CultivationRepository> repoProvider;

  private final Provider<SettingsRepository> settingsRepoProvider;

  private final Provider<StateEvaluator> evaluatorProvider;

  private final Provider<LogicalClock> clockProvider;

  private HomeViewModel_Factory(
      Provider<ObserveCultivationStateUseCase> observeCultivationStateProvider,
      Provider<CultivationRepository> repoProvider,
      Provider<SettingsRepository> settingsRepoProvider, Provider<StateEvaluator> evaluatorProvider,
      Provider<LogicalClock> clockProvider) {
    this.observeCultivationStateProvider = observeCultivationStateProvider;
    this.repoProvider = repoProvider;
    this.settingsRepoProvider = settingsRepoProvider;
    this.evaluatorProvider = evaluatorProvider;
    this.clockProvider = clockProvider;
  }

  @Override
  public HomeViewModel get() {
    return newInstance(observeCultivationStateProvider.get(), repoProvider.get(), settingsRepoProvider.get(), evaluatorProvider.get(), clockProvider.get());
  }

  public static HomeViewModel_Factory create(
      Provider<ObserveCultivationStateUseCase> observeCultivationStateProvider,
      Provider<CultivationRepository> repoProvider,
      Provider<SettingsRepository> settingsRepoProvider, Provider<StateEvaluator> evaluatorProvider,
      Provider<LogicalClock> clockProvider) {
    return new HomeViewModel_Factory(observeCultivationStateProvider, repoProvider, settingsRepoProvider, evaluatorProvider, clockProvider);
  }

  public static HomeViewModel newInstance(ObserveCultivationStateUseCase observeCultivationState,
      CultivationRepository repo, SettingsRepository settingsRepo, StateEvaluator evaluator,
      LogicalClock clock) {
    return new HomeViewModel(observeCultivationState, repo, settingsRepo, evaluator, clock);
  }
}
