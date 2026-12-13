package com.xiuxin.app.di;

import com.xiuxin.app.domain.repository.CultivationRepository;
import com.xiuxin.app.domain.usecase.CompleteChainAnalysisUseCase;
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
public final class AppModule_ProvideCompleteChainAnalysisUseCaseFactory implements Factory<CompleteChainAnalysisUseCase> {
  private final Provider<CultivationRepository> repoProvider;

  private final Provider<StateEvaluator> evaluatorProvider;

  private AppModule_ProvideCompleteChainAnalysisUseCaseFactory(
      Provider<CultivationRepository> repoProvider, Provider<StateEvaluator> evaluatorProvider) {
    this.repoProvider = repoProvider;
    this.evaluatorProvider = evaluatorProvider;
  }

  @Override
  public CompleteChainAnalysisUseCase get() {
    return provideCompleteChainAnalysisUseCase(repoProvider.get(), evaluatorProvider.get());
  }

  public static AppModule_ProvideCompleteChainAnalysisUseCaseFactory create(
      Provider<CultivationRepository> repoProvider, Provider<StateEvaluator> evaluatorProvider) {
    return new AppModule_ProvideCompleteChainAnalysisUseCaseFactory(repoProvider, evaluatorProvider);
  }

  public static CompleteChainAnalysisUseCase provideCompleteChainAnalysisUseCase(
      CultivationRepository repo, StateEvaluator evaluator) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideCompleteChainAnalysisUseCase(repo, evaluator));
  }
}
