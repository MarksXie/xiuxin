package com.xiuxin.app.data.backup;

import android.content.Context;
import com.xiuxin.app.data.db.XiuxinDatabase;
import com.xiuxin.app.data.repo.SettingsRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class BackupManager_Factory implements Factory<BackupManager> {
  private final Provider<Context> contextProvider;

  private final Provider<XiuxinDatabase> dbProvider;

  private final Provider<SettingsRepository> settingsRepoProvider;

  private BackupManager_Factory(Provider<Context> contextProvider,
      Provider<XiuxinDatabase> dbProvider, Provider<SettingsRepository> settingsRepoProvider) {
    this.contextProvider = contextProvider;
    this.dbProvider = dbProvider;
    this.settingsRepoProvider = settingsRepoProvider;
  }

  @Override
  public BackupManager get() {
    return newInstance(contextProvider.get(), dbProvider.get(), settingsRepoProvider.get());
  }

  public static BackupManager_Factory create(Provider<Context> contextProvider,
      Provider<XiuxinDatabase> dbProvider, Provider<SettingsRepository> settingsRepoProvider) {
    return new BackupManager_Factory(contextProvider, dbProvider, settingsRepoProvider);
  }

  public static BackupManager newInstance(Context context, XiuxinDatabase db,
      SettingsRepository settingsRepo) {
    return new BackupManager(context, db, settingsRepo);
  }
}
