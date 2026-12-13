package com.xiuxin.app.worker;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.xiuxin.app.core.notification.XiuxinNotificationManager;
import com.xiuxin.app.data.repo.SettingsRepository;
import com.xiuxin.app.domain.usecase.StateEvaluator;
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
public final class CrackHealingSyncWorker_Factory {
  private final Provider<StateEvaluator> evaluatorProvider;

  private final Provider<SettingsRepository> settingsRepoProvider;

  private final Provider<XiuxinNotificationManager> notificationManagerProvider;

  private CrackHealingSyncWorker_Factory(Provider<StateEvaluator> evaluatorProvider,
      Provider<SettingsRepository> settingsRepoProvider,
      Provider<XiuxinNotificationManager> notificationManagerProvider) {
    this.evaluatorProvider = evaluatorProvider;
    this.settingsRepoProvider = settingsRepoProvider;
    this.notificationManagerProvider = notificationManagerProvider;
  }

  public CrackHealingSyncWorker get(Context appContext, WorkerParameters params) {
    return newInstance(appContext, params, evaluatorProvider.get(), settingsRepoProvider.get(), notificationManagerProvider.get());
  }

  public static CrackHealingSyncWorker_Factory create(Provider<StateEvaluator> evaluatorProvider,
      Provider<SettingsRepository> settingsRepoProvider,
      Provider<XiuxinNotificationManager> notificationManagerProvider) {
    return new CrackHealingSyncWorker_Factory(evaluatorProvider, settingsRepoProvider, notificationManagerProvider);
  }

  public static CrackHealingSyncWorker newInstance(Context appContext, WorkerParameters params,
      StateEvaluator evaluator, SettingsRepository settingsRepo,
      XiuxinNotificationManager notificationManager) {
    return new CrackHealingSyncWorker(appContext, params, evaluator, settingsRepo, notificationManager);
  }
}
