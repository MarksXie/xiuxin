package com.xiuxin.app.feature.journal;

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
public final class JournalViewModel_Factory implements Factory<JournalViewModel> {
  private final Provider<CultivationRepository> repoProvider;

  private final Provider<StateEvaluator> evaluatorProvider;

  private final Provider<LogicalClock> clockProvider;

  private JournalViewModel_Factory(Provider<CultivationRepository> repoProvider,
      Provider<StateEvaluator> evaluatorProvider, Provider<LogicalClock> clockProvider) {
    this.repoProvider = repoProvider;
    this.evaluatorProvider = evaluatorProvider;
    this.clockProvider = clockProvider;
  }

  @Override
  public JournalViewModel get() {
    return newInstance(repoProvider.get(), evaluatorProvider.get(), clockProvider.get());
  }

  public static JournalViewModel_Factory create(Provider<CultivationRepository> repoProvider,
      Provider<StateEvaluator> evaluatorProvider, Provider<LogicalClock> clockProvider) {
    return new JournalViewModel_Factory(repoProvider, evaluatorProvider, clockProvider);
  }

  public static JournalViewModel newInstance(CultivationRepository repo, StateEvaluator evaluator,
      LogicalClock clock) {
    return new JournalViewModel(repo, evaluator, clock);
  }
}
