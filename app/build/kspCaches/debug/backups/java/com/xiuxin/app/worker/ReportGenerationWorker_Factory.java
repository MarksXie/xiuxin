package com.xiuxin.app.worker;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.xiuxin.app.core.notification.XiuxinNotificationManager;
import com.xiuxin.app.data.qwen.QwenClient;
import com.xiuxin.app.data.repo.SettingsRepository;
import com.xiuxin.app.domain.repository.CultivationRepository;
import com.xiuxin.app.domain.time.LogicalClock;
import com.xiuxin.app.domain.usecase.ComputeReportStatsUseCase;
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
public final class ReportGenerationWorker_Factory {
  private final Provider<CultivationRepository> repoProvider;

  private final Provider<SettingsRepository> settingsRepoProvider;

  private final Provider<ComputeReportStatsUseCase> computeReportStatsProvider;

  private final Provider<QwenClient> qwenClientProvider;

  private final Provider<LogicalClock> clockProvider;

  private final Provider<XiuxinNotificationManager> notificationManagerProvider;

  private ReportGenerationWorker_Factory(Provider<CultivationRepository> repoProvider,
      Provider<SettingsRepository> settingsRepoProvider,
      Provider<ComputeReportStatsUseCase> computeReportStatsProvider,
      Provider<QwenClient> qwenClientProvider, Provider<LogicalClock> clockProvider,
      Provider<XiuxinNotificationManager> notificationManagerProvider) {
    this.repoProvider = repoProvider;
    this.settingsRepoProvider = settingsRepoProvider;
    this.computeReportStatsProvider = computeReportStatsProvider;
    this.qwenClientProvider = qwenClientProvider;
    this.clockProvider = clockProvider;
    this.notificationManagerProvider = notificationManagerProvider;
  }

  public ReportGenerationWorker get(Context appContext, WorkerParameters params) {
    return newInstance(appContext, params, repoProvider.get(), settingsRepoProvider.get(), computeReportStatsProvider.get(), qwenClientProvider.get(), clockProvider.get(), notificationManagerProvider.get());
  }

  public static ReportGenerationWorker_Factory create(Provider<CultivationRepository> repoProvider,
      Provider<SettingsRepository> settingsRepoProvider,
      Provider<ComputeReportStatsUseCase> computeReportStatsProvider,
      Provider<QwenClient> qwenClientProvider, Provider<LogicalClock> clockProvider,
      Provider<XiuxinNotificationManager> notificationManagerProvider) {
    return new ReportGenerationWorker_Factory(repoProvider, settingsRepoProvider, computeReportStatsProvider, qwenClientProvider, clockProvider, notificationManagerProvider);
  }

  public static ReportGenerationWorker newInstance(Context appContext, WorkerParameters params,
      CultivationRepository repo, SettingsRepository settingsRepo,
      ComputeReportStatsUseCase computeReportStats, QwenClient qwenClient, LogicalClock clock,
      XiuxinNotificationManager notificationManager) {
    return new ReportGenerationWorker(appContext, params, repo, settingsRepo, computeReportStats, qwenClient, clock, notificationManager);
  }
}
