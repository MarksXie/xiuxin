package com.xiuxin.app.di;

import com.xiuxin.app.domain.repository.CultivationRepository;
import com.xiuxin.app.domain.repository.DomainSettingsGateway;
import com.xiuxin.app.domain.time.LogicalClock;
import com.xiuxin.app.domain.usecase.ObserveCultivationStateUseCase;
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
public final class AppModule_ProvideObserveCultivationStateUseCaseFactory implements Factory<ObserveCultivationStateUseCase> {
  private final Provider<CultivationRepository> repoProvider;

  private final Provider<DomainSettingsGateway> settingsProvider;

  private final Provider<LogicalClock> clockProvider;

  private AppModule_ProvideObserveCultivationStateUseCaseFactory(
      Provider<CultivationRepository> repoProvider,
      Provider<DomainSettingsGateway> settingsProvider, Provider<LogicalClock> clockProvider) {
    this.repoProvider = repoProvider;
    this.settingsProvider = settingsProvider;
    this.clockProvider = clockProvider;
  }

  @Override
  public ObserveCultivationStateUseCase get() {
    return provideObserveCultivationStateUseCase(repoProvider.get(), settingsProvider.get(), clockProvider.get());
  }

  public static AppModule_ProvideObserveCultivationStateUseCaseFactory create(
      Provider<CultivationRepository> repoProvider,
      Provider<DomainSettingsGateway> settingsProvider, Provider<LogicalClock> clockProvider) {
    return new AppModule_ProvideObserveCultivationStateUseCaseFactory(repoProvider, settingsProvider, clockProvider);
  }

  public static ObserveCultivationStateUseCase provideObserveCultivationStateUseCase(
      CultivationRepository repo, DomainSettingsGateway settings, LogicalClock clock) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideObserveCultivationStateUseCase(repo, settings, clock));
  }
}
