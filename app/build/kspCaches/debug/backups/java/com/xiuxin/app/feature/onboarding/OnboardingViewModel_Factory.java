package com.xiuxin.app.feature.onboarding;

import com.xiuxin.app.core.icon.AppIconManager;
import com.xiuxin.app.data.repo.SettingsRepository;
import com.xiuxin.app.domain.repository.CultivationRepository;
import com.xiuxin.app.domain.time.LogicalClock;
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
public final class OnboardingViewModel_Factory implements Factory<OnboardingViewModel> {
  private final Provider<CultivationRepository> repoProvider;

  private final Provider<SettingsRepository> settingsRepoProvider;

  private final Provider<StateEvaluator> evaluatorProvider;

  private final Provider<AppIconManager> appIconManagerProvider;

  private final Provider<LogicalClock> clockProvider;

  private OnboardingViewModel_Factory(Provider<CultivationRepository> repoProvider,
      Provider<SettingsRepository> settingsRepoProvider, Provider<StateEvaluator> evaluatorProvider,
      Provider<AppIconManager> appIconManagerProvider, Provider<LogicalClock> clockProvider) {
    this.repoProvider = repoProvider;
    this.settingsRepoProvider = settingsRepoProvider;
    this.evaluatorProvider = evaluatorProvider;
    this.appIconManagerProvider = appIconManagerProvider;
    this.clockProvider = clockProvider;
  }

  @Override
  public OnboardingViewModel get() {
    return newInstance(repoProvider.get(), settingsRepoProvider.get(), evaluatorProvider.get(), appIconManagerProvider.get(), clockProvider.get());
  }

  public static OnboardingViewModel_Factory create(Provider<CultivationRepository> repoProvider,
      Provider<SettingsRepository> settingsRepoProvider, Provider<StateEvaluator> evaluatorProvider,
      Provider<AppIconManager> appIconManagerProvider, Provider<LogicalClock> clockProvider) {
    return new OnboardingViewModel_Factory(repoProvider, settingsRepoProvider, evaluatorProvider, appIconManagerProvider, clockProvider);
  }

  public static OnboardingViewModel newInstance(CultivationRepository repo,
      SettingsRepository settingsRepo, StateEvaluator evaluator, AppIconManager appIconManager,
      LogicalClock clock) {
    return new OnboardingViewModel(repo, settingsRepo, evaluator, appIconManager, clock);
  }
}
