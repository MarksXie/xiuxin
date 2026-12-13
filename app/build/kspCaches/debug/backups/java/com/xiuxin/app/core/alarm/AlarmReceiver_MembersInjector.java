package com.xiuxin.app.core.alarm;

import com.xiuxin.app.core.notification.XiuxinNotificationManager;
import com.xiuxin.app.data.repo.SettingsRepository;
import com.xiuxin.app.domain.repository.CultivationRepository;
import com.xiuxin.app.domain.time.LogicalClock;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;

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
public final class AlarmReceiver_MembersInjector implements MembersInjector<AlarmReceiver> {
  private final Provider<XiuxinNotificationManager> notificationManagerProvider;

  private final Provider<SettingsRepository> settingsRepoProvider;

  private final Provider<CultivationRepository> cultivationRepoProvider;

  private final Provider<AlarmScheduler> schedulerProvider;

  private final Provider<LogicalClock> clockProvider;

  private AlarmReceiver_MembersInjector(
      Provider<XiuxinNotificationManager> notificationManagerProvider,
      Provider<SettingsRepository> settingsRepoProvider,
      Provider<CultivationRepository> cultivationRepoProvider,
      Provider<AlarmScheduler> schedulerProvider, Provider<LogicalClock> clockProvider) {
    this.notificationManagerProvider = notificationManagerProvider;
    this.settingsRepoProvider = settingsRepoProvider;
    this.cultivationRepoProvider = cultivationRepoProvider;
    this.schedulerProvider = schedulerProvider;
    this.clockProvider = clockProvider;
  }

  @Override
  public void injectMembers(AlarmReceiver instance) {
    injectNotificationManager(instance, notificationManagerProvider.get());
    injectSettingsRepo(instance, settingsRepoProvider.get());
    injectCultivationRepo(instance, cultivationRepoProvider.get());
    injectScheduler(instance, schedulerProvider.get());
    injectClock(instance, clockProvider.get());
  }

  public static MembersInjector<AlarmReceiver> create(
      Provider<XiuxinNotificationManager> notificationManagerProvider,
      Provider<SettingsRepository> settingsRepoProvider,
      Provider<CultivationRepository> cultivationRepoProvider,
      Provider<AlarmScheduler> schedulerProvider, Provider<LogicalClock> clockProvider) {
    return new AlarmReceiver_MembersInjector(notificationManagerProvider, settingsRepoProvider, cultivationRepoProvider, schedulerProvider, clockProvider);
  }

  @InjectedFieldSignature("com.xiuxin.app.core.alarm.AlarmReceiver.notificationManager")
  public static void injectNotificationManager(AlarmReceiver instance,
      XiuxinNotificationManager notificationManager) {
    instance.notificationManager = notificationManager;
  }

  @InjectedFieldSignature("com.xiuxin.app.core.alarm.AlarmReceiver.settingsRepo")
  public static void injectSettingsRepo(AlarmReceiver instance, SettingsRepository settingsRepo) {
    instance.settingsRepo = settingsRepo;
  }

  @InjectedFieldSignature("com.xiuxin.app.core.alarm.AlarmReceiver.cultivationRepo")
  public static void injectCultivationRepo(AlarmReceiver instance,
      CultivationRepository cultivationRepo) {
    instance.cultivationRepo = cultivationRepo;
  }

  @InjectedFieldSignature("com.xiuxin.app.core.alarm.AlarmReceiver.scheduler")
  public static void injectScheduler(AlarmReceiver instance, AlarmScheduler scheduler) {
    instance.scheduler = scheduler;
  }

  @InjectedFieldSignature("com.xiuxin.app.core.alarm.AlarmReceiver.clock")
  public static void injectClock(AlarmReceiver instance, LogicalClock clock) {
    instance.clock = clock;
  }
}
