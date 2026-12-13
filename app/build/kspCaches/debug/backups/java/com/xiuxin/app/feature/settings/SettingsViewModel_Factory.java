package com.xiuxin.app.feature.settings;

import com.xiuxin.app.core.alarm.AlarmScheduler;
import com.xiuxin.app.core.icon.AppIconManager;
import com.xiuxin.app.data.backup.BackupManager;
import com.xiuxin.app.data.blocklist.BlocklistManager;
import com.xiuxin.app.data.db.XiuxinDao;
import com.xiuxin.app.data.repo.SettingsRepository;
import com.xiuxin.app.domain.repository.CultivationRepository;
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
public final class SettingsViewModel_Factory implements Factory<SettingsViewModel> {
  private final Provider<SettingsRepository> settingsRepoProvider;

  private final Provider<XiuxinDao> daoProvider;

  private final Provider<CultivationRepository> cultivationRepoProvider;

  private final Provider<BlocklistManager> blocklistManagerProvider;

  private final Provider<BackupManager> backupManagerProvider;

  private final Provider<AppIconManager> appIconManagerProvider;

  private final Provider<AlarmScheduler> alarmSchedulerProvider;

  private SettingsViewModel_Factory(Provider<SettingsRepository> settingsRepoProvider,
      Provider<XiuxinDao> daoProvider, Provider<CultivationRepository> cultivationRepoProvider,
      Provider<BlocklistManager> blocklistManagerProvider,
      Provider<BackupManager> backupManagerProvider,
      Provider<AppIconManager> appIconManagerProvider,
      Provider<AlarmScheduler> alarmSchedulerProvider) {
    this.settingsRepoProvider = settingsRepoProvider;
    this.daoProvider = daoProvider;
    this.cultivationRepoProvider = cultivationRepoProvider;
    this.blocklistManagerProvider = blocklistManagerProvider;
    this.backupManagerProvider = backupManagerProvider;
    this.appIconManagerProvider = appIconManagerProvider;
    this.alarmSchedulerProvider = alarmSchedulerProvider;
  }

  @Override
  public SettingsViewModel get() {
    return newInstance(settingsRepoProvider.get(), daoProvider.get(), cultivationRepoProvider.get(), blocklistManagerProvider.get(), backupManagerProvider.get(), appIconManagerProvider.get(), alarmSchedulerProvider.get());
  }

  public static SettingsViewModel_Factory create(Provider<SettingsRepository> settingsRepoProvider,
      Provider<XiuxinDao> daoProvider, Provider<CultivationRepository> cultivationRepoProvider,
      Provider<BlocklistManager> blocklistManagerProvider,
      Provider<BackupManager> backupManagerProvider,
      Provider<AppIconManager> appIconManagerProvider,
      Provider<AlarmScheduler> alarmSchedulerProvider) {
    return new SettingsViewModel_Factory(settingsRepoProvider, daoProvider, cultivationRepoProvider, blocklistManagerProvider, backupManagerProvider, appIconManagerProvider, alarmSchedulerProvider);
  }

  public static SettingsViewModel newInstance(SettingsRepository settingsRepo, XiuxinDao dao,
      CultivationRepository cultivationRepo, BlocklistManager blocklistManager,
      BackupManager backupManager, AppIconManager appIconManager, AlarmScheduler alarmScheduler) {
    return new SettingsViewModel(settingsRepo, dao, cultivationRepo, blocklistManager, backupManager, appIconManager, alarmScheduler);
  }
}
