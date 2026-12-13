package com.xiuxin.app.di;

import com.xiuxin.app.domain.repository.CultivationRepository;
import com.xiuxin.app.domain.time.LogicalClock;
import com.xiuxin.app.domain.usecase.StateEvaluator;
import com.xiuxin.app.domain.usecase.SubmitCheckInUseCase;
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
public final class AppModule_ProvideSubmitCheckInUseCaseFactory implements Factory<SubmitCheckInUseCase> {
  private final Provider<CultivationRepository> repoProvider;

  private final Provider<StateEvaluator> evaluatorProvider;

  private final Provider<LogicalClock> clockProvider;

  private AppModule_ProvideSubmitCheckInUseCaseFactory(Provider<CultivationRepository> repoProvider,
      Provider<StateEvaluator> evaluatorProvider, Provider<LogicalClock> clockProvider) {
    this.repoProvider = repoProvider;
    this.evaluatorProvider = evaluatorProvider;
    this.clockProvider = clockProvider;
  }

  @Override
  public SubmitCheckInUseCase get() {
    return provideSubmitCheckInUseCase(repoProvider.get(), evaluatorProvider.get(), clockProvider.get());
  }

  public static AppModule_ProvideSubmitCheckInUseCaseFactory create(
      Provider<CultivationRepository> repoProvider, Provider<StateEvaluator> evaluatorProvider,
      Provider<LogicalClock> clockProvider) {
    return new AppModule_ProvideSubmitCheckInUseCaseFactory(repoProvider, evaluatorProvider, clockProvider);
  }

  public static SubmitCheckInUseCase provideSubmitCheckInUseCase(CultivationRepository repo,
      StateEvaluator evaluator, LogicalClock clock) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideSubmitCheckInUseCase(repo, evaluator, clock));
  }
}
