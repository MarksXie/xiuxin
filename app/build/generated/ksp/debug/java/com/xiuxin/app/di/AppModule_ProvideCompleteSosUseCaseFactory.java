package com.xiuxin.app.di;

import com.xiuxin.app.domain.repository.CultivationRepository;
import com.xiuxin.app.domain.usecase.CompleteSosUseCase;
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
public final class AppModule_ProvideCompleteSosUseCaseFactory implements Factory<CompleteSosUseCase> {
  private final Provider<CultivationRepository> repoProvider;

  private final Provider<StateEvaluator> evaluatorProvider;

  private AppModule_ProvideCompleteSosUseCaseFactory(Provider<CultivationRepository> repoProvider,
      Provider<StateEvaluator> evaluatorProvider) {
    this.repoProvider = repoProvider;
    this.evaluatorProvider = evaluatorProvider;
  }

  @Override
  public CompleteSosUseCase get() {
    return provideCompleteSosUseCase(repoProvider.get(), evaluatorProvider.get());
  }

  public static AppModule_ProvideCompleteSosUseCaseFactory create(
      Provider<CultivationRepository> repoProvider, Provider<StateEvaluator> evaluatorProvider) {
    return new AppModule_ProvideCompleteSosUseCaseFactory(repoProvider, evaluatorProvider);
  }

  public static CompleteSosUseCase provideCompleteSosUseCase(CultivationRepository repo,
      StateEvaluator evaluator) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideCompleteSosUseCase(repo, evaluator));
  }
}
