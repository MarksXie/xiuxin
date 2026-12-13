package com.xiuxin.app.di;

import com.xiuxin.app.domain.repository.CultivationRepository;
import com.xiuxin.app.domain.repository.DomainSettingsGateway;
import com.xiuxin.app.domain.time.LogicalClock;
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
public final class AppModule_ProvideStateEvaluatorFactory implements Factory<StateEvaluator> {
  private final Provider<CultivationRepository> repoProvider;

  private final Provider<DomainSettingsGateway> settingsProvider;

  private final Provider<LogicalClock> clockProvider;

  private AppModule_ProvideStateEvaluatorFactory(Provider<CultivationRepository> repoProvider,
      Provider<DomainSettingsGateway> settingsProvider, Provider<LogicalClock> clockProvider) {
    this.repoProvider = repoProvider;
    this.settingsProvider = settingsProvider;
    this.clockProvider = clockProvider;
  }

  @Override
  public StateEvaluator get() {
    return provideStateEvaluator(repoProvider.get(), settingsProvider.get(), clockProvider.get());
  }

  public static AppModule_ProvideStateEvaluatorFactory create(
      Provider<CultivationRepository> repoProvider,
      Provider<DomainSettingsGateway> settingsProvider, Provider<LogicalClock> clockProvider) {
    return new AppModule_ProvideStateEvaluatorFactory(repoProvider, settingsProvider, clockProvider);
  }

  public static StateEvaluator provideStateEvaluator(CultivationRepository repo,
      DomainSettingsGateway settings, LogicalClock clock) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideStateEvaluator(repo, settings, clock));
  }
}
