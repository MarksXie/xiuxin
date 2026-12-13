package com.xiuxin.app.feature.cbt;

import com.xiuxin.app.core.alarm.AlarmScheduler;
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
public final class CbtViewModel_Factory implements Factory<CbtViewModel> {
  private final Provider<CultivationRepository> repoProvider;

  private final Provider<StateEvaluator> evaluatorProvider;

  private final Provider<AlarmScheduler> alarmSchedulerProvider;

  private final Provider<LogicalClock> clockProvider;

  private CbtViewModel_Factory(Provider<CultivationRepository> repoProvider,
      Provider<StateEvaluator> evaluatorProvider, Provider<AlarmScheduler> alarmSchedulerProvider,
      Provider<LogicalClock> clockProvider) {
    this.repoProvider = repoProvider;
    this.evaluatorProvider = evaluatorProvider;
    this.alarmSchedulerProvider = alarmSchedulerProvider;
    this.clockProvider = clockProvider;
  }

  @Override
  public CbtViewModel get() {
    return newInstance(repoProvider.get(), evaluatorProvider.get(), alarmSchedulerProvider.get(), clockProvider.get());
  }

  public static CbtViewModel_Factory create(Provider<CultivationRepository> repoProvider,
      Provider<StateEvaluator> evaluatorProvider, Provider<AlarmScheduler> alarmSchedulerProvider,
      Provider<LogicalClock> clockProvider) {
    return new CbtViewModel_Factory(repoProvider, evaluatorProvider, alarmSchedulerProvider, clockProvider);
  }

  public static CbtViewModel newInstance(CultivationRepository repo, StateEvaluator evaluator,
      AlarmScheduler alarmScheduler, LogicalClock clock) {
    return new CbtViewModel(repo, evaluator, alarmScheduler, clock);
  }
}
