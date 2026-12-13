package com.xiuxin.app.worker;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.xiuxin.app.core.alarm.AlarmScheduler;
import com.xiuxin.app.data.repo.SettingsRepository;
import com.xiuxin.app.domain.repository.CultivationRepository;
import com.xiuxin.app.domain.time.LogicalClock;
import dagger.internal.DaggerGenerated;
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
public final class HighRiskRecalcWorker_Factory {
  private final Provider<CultivationRepository> repoProvider;

  private final Provider<SettingsRepository> settingsRepoProvider;

  private final Provider<LogicalClock> clockProvider;

  private final Provider<AlarmScheduler> alarmSchedulerProvider;

  private HighRiskRecalcWorker_Factory(Provider<CultivationRepository> repoProvider,
      Provider<SettingsRepository> settingsRepoProvider, Provider<LogicalClock> clockProvider,
      Provider<AlarmScheduler> alarmSchedulerProvider) {
    this.repoProvider = repoProvider;
    this.settingsRepoProvider = settingsRepoProvider;
    this.clockProvider = clockProvider;
    this.alarmSchedulerProvider = alarmSchedulerProvider;
  }

  public HighRiskRecalcWorker get(Context appContext, WorkerParameters params) {
    return newInstance(appContext, params, repoProvider.get(), settingsRepoProvider.get(), clockProvider.get(), alarmSchedulerProvider.get());
  }

  public static HighRiskRecalcWorker_Factory create(Provider<CultivationRepository> repoProvider,
      Provider<SettingsRepository> settingsRepoProvider, Provider<LogicalClock> clockProvider,
      Provider<AlarmScheduler> alarmSchedulerProvider) {
    return new HighRiskRecalcWorker_Factory(repoProvider, settingsRepoProvider, clockProvider, alarmSchedulerProvider);
  }

  public static HighRiskRecalcWorker newInstance(Context appContext, WorkerParameters params,
      CultivationRepository repo, SettingsRepository settingsRepo, LogicalClock clock,
      AlarmScheduler alarmScheduler) {
    return new HighRiskRecalcWorker(appContext, params, repo, settingsRepo, clock, alarmScheduler);
  }
}
