package com.xiuxin.app.feature.sos;

import com.xiuxin.app.domain.repository.CultivationRepository;
import com.xiuxin.app.domain.time.LogicalClock;
import com.xiuxin.app.domain.usecase.CompleteSosUseCase;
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
public final class SosViewModel_Factory implements Factory<SosViewModel> {
  private final Provider<CultivationRepository> repoProvider;

  private final Provider<CompleteSosUseCase> completeSosProvider;

  private final Provider<LogicalClock> clockProvider;

  private SosViewModel_Factory(Provider<CultivationRepository> repoProvider,
      Provider<CompleteSosUseCase> completeSosProvider, Provider<LogicalClock> clockProvider) {
    this.repoProvider = repoProvider;
    this.completeSosProvider = completeSosProvider;
    this.clockProvider = clockProvider;
  }

  @Override
  public SosViewModel get() {
    return newInstance(repoProvider.get(), completeSosProvider.get(), clockProvider.get());
  }

  public static SosViewModel_Factory create(Provider<CultivationRepository> repoProvider,
      Provider<CompleteSosUseCase> completeSosProvider, Provider<LogicalClock> clockProvider) {
    return new SosViewModel_Factory(repoProvider, completeSosProvider, clockProvider);
  }

  public static SosViewModel newInstance(CultivationRepository repo, CompleteSosUseCase completeSos,
      LogicalClock clock) {
    return new SosViewModel(repo, completeSos, clock);
  }
}
