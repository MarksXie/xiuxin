package com.xiuxin.app.feature.checkin;

import com.xiuxin.app.domain.repository.CultivationRepository;
import com.xiuxin.app.domain.time.LogicalClock;
import com.xiuxin.app.domain.usecase.SubmitCheckInUseCase;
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
public final class CheckInViewModel_Factory implements Factory<CheckInViewModel> {
  private final Provider<CultivationRepository> repoProvider;

  private final Provider<SubmitCheckInUseCase> submitCheckInProvider;

  private final Provider<LogicalClock> clockProvider;

  private CheckInViewModel_Factory(Provider<CultivationRepository> repoProvider,
      Provider<SubmitCheckInUseCase> submitCheckInProvider, Provider<LogicalClock> clockProvider) {
    this.repoProvider = repoProvider;
    this.submitCheckInProvider = submitCheckInProvider;
    this.clockProvider = clockProvider;
  }

  @Override
  public CheckInViewModel get() {
    return newInstance(repoProvider.get(), submitCheckInProvider.get(), clockProvider.get());
  }

  public static CheckInViewModel_Factory create(Provider<CultivationRepository> repoProvider,
      Provider<SubmitCheckInUseCase> submitCheckInProvider, Provider<LogicalClock> clockProvider) {
    return new CheckInViewModel_Factory(repoProvider, submitCheckInProvider, clockProvider);
  }

  public static CheckInViewModel newInstance(CultivationRepository repo,
      SubmitCheckInUseCase submitCheckIn, LogicalClock clock) {
    return new CheckInViewModel(repo, submitCheckIn, clock);
  }
}
