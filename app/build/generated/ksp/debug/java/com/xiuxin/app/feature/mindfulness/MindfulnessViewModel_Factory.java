package com.xiuxin.app.feature.mindfulness;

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
public final class MindfulnessViewModel_Factory implements Factory<MindfulnessViewModel> {
  private final Provider<StateEvaluator> evaluatorProvider;

  private final Provider<LogicalClock> clockProvider;

  private MindfulnessViewModel_Factory(Provider<StateEvaluator> evaluatorProvider,
      Provider<LogicalClock> clockProvider) {
    this.evaluatorProvider = evaluatorProvider;
    this.clockProvider = clockProvider;
  }

  @Override
  public MindfulnessViewModel get() {
    return newInstance(evaluatorProvider.get(), clockProvider.get());
  }

  public static MindfulnessViewModel_Factory create(Provider<StateEvaluator> evaluatorProvider,
      Provider<LogicalClock> clockProvider) {
    return new MindfulnessViewModel_Factory(evaluatorProvider, clockProvider);
  }

  public static MindfulnessViewModel newInstance(StateEvaluator evaluator, LogicalClock clock) {
    return new MindfulnessViewModel(evaluator, clock);
  }
}
