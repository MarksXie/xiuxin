package com.xiuxin.app.worker;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.xiuxin.app.data.backup.BackupManager;
import com.xiuxin.app.data.repo.SettingsRepository;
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
public final class AutoBackupWorker_Factory {
  private final Provider<SettingsRepository> settingsRepoProvider;

  private final Provider<BackupManager> backupManagerProvider;

  private AutoBackupWorker_Factory(Provider<SettingsRepository> settingsRepoProvider,
      Provider<BackupManager> backupManagerProvider) {
    this.settingsRepoProvider = settingsRepoProvider;
    this.backupManagerProvider = backupManagerProvider;
  }

  public AutoBackupWorker get(Context appContext, WorkerParameters params) {
    return newInstance(appContext, params, settingsRepoProvider.get(), backupManagerProvider.get());
  }

  public static AutoBackupWorker_Factory create(Provider<SettingsRepository> settingsRepoProvider,
      Provider<BackupManager> backupManagerProvider) {
    return new AutoBackupWorker_Factory(settingsRepoProvider, backupManagerProvider);
  }

  public static AutoBackupWorker newInstance(Context appContext, WorkerParameters params,
      SettingsRepository settingsRepo, BackupManager backupManager) {
    return new AutoBackupWorker(appContext, params, settingsRepo, backupManager);
  }
}
