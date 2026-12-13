package com.xiuxin.app;

import androidx.hilt.work.HiltWorkerFactory;
import com.xiuxin.app.core.alarm.AlarmScheduler;
import com.xiuxin.app.core.notification.XiuxinNotificationManager;
import com.xiuxin.app.data.blocklist.BlocklistManager;
import com.xiuxin.app.data.repo.SettingsRepository;
import com.xiuxin.app.domain.time.LogicalClock;
import com.xiuxin.app.domain.usecase.StateEvaluator;
import com.xiuxin.app.worker.WorkScheduler;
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
public final class XiuxinApplication_MembersInjector implements MembersInjector<XiuxinApplication> {
  private final Provider<HiltWorkerFactory> workerFactoryProvider;

  private final Provider<XiuxinNotificationManager> notificationManagerProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<BlocklistManager> blocklistManagerProvider;

  private final Provider<StateEvaluator> evaluatorProvider;

  private final Provider<AlarmScheduler> alarmSchedulerProvider;

  private final Provider<WorkScheduler> workSchedulerProvider;

  private final Provider<LogicalClock> clockProvider;

  private XiuxinApplication_MembersInjector(Provider<HiltWorkerFactory> workerFactoryProvider,
      Provider<XiuxinNotificationManager> notificationManagerProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<BlocklistManager> blocklistManagerProvider,
      Provider<StateEvaluator> evaluatorProvider, Provider<AlarmScheduler> alarmSchedulerProvider,
      Provider<WorkScheduler> workSchedulerProvider, Provider<LogicalClock> clockProvider) {
    this.workerFactoryProvider = workerFactoryProvider;
    this.notificationManagerProvider = notificationManagerProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.blocklistManagerProvider = blocklistManagerProvider;
    this.evaluatorProvider = evaluatorProvider;
    this.alarmSchedulerProvider = alarmSchedulerProvider;
    this.workSchedulerProvider = workSchedulerProvider;
    this.clockProvider = clockProvider;
  }

  @Override
  public void injectMembers(XiuxinApplication instance) {
    injectWorkerFactory(instance, workerFactoryProvider.get());
    injectNotificationManager(instance, notificationManagerProvider.get());
    injectSettingsRepository(instance, settingsRepositoryProvider.get());
    injectBlocklistManager(instance, blocklistManagerProvider.get());
    injectEvaluator(instance, evaluatorProvider.get());
    injectAlarmScheduler(instance, alarmSchedulerProvider.get());
    injectWorkScheduler(instance, workSchedulerProvider.get());
    injectClock(instance, clockProvider.get());
  }

  public static MembersInjector<XiuxinApplication> create(
      Provider<HiltWorkerFactory> workerFactoryProvider,
      Provider<XiuxinNotificationManager> notificationManagerProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<BlocklistManager> blocklistManagerProvider,
      Provider<StateEvaluator> evaluatorProvider, Provider<AlarmScheduler> alarmSchedulerProvider,
      Provider<WorkScheduler> workSchedulerProvider, Provider<LogicalClock> clockProvider) {
    return new XiuxinApplication_MembersInjector(workerFactoryProvider, notificationManagerProvider, settingsRepositoryProvider, blocklistManagerProvider, evaluatorProvider, alarmSchedulerProvider, workSchedulerProvider, clockProvider);
  }

  @InjectedFieldSignature("com.xiuxin.app.XiuxinApplication.workerFactory")
  public static void injectWorkerFactory(XiuxinApplication instance,
      HiltWorkerFactory workerFactory) {
    instance.workerFactory = workerFactory;
  }

  @InjectedFieldSignature("com.xiuxin.app.XiuxinApplication.notificationManager")
  public static void injectNotificationManager(XiuxinApplication instance,
      XiuxinNotificationManager notificationManager) {
    instance.notificationManager = notificationManager;
  }

  @InjectedFieldSignature("com.xiuxin.app.XiuxinApplication.settingsRepository")
  public static void injectSettingsRepository(XiuxinApplication instance,
      SettingsRepository settingsRepository) {
    instance.settingsRepository = settingsRepository;
  }

  @InjectedFieldSignature("com.xiuxin.app.XiuxinApplication.blocklistManager")
  public static void injectBlocklistManager(XiuxinApplication instance,
      BlocklistManager blocklistManager) {
    instance.blocklistManager = blocklistManager;
  }

  @InjectedFieldSignature("com.xiuxin.app.XiuxinApplication.evaluator")
  public static void injectEvaluator(XiuxinApplication instance, StateEvaluator evaluator) {
    instance.evaluator = evaluator;
  }

  @InjectedFieldSignature("com.xiuxin.app.XiuxinApplication.alarmScheduler")
  public static void injectAlarmScheduler(XiuxinApplication instance,
      AlarmScheduler alarmScheduler) {
    instance.alarmScheduler = alarmScheduler;
  }

  @InjectedFieldSignature("com.xiuxin.app.XiuxinApplication.workScheduler")
  public static void injectWorkScheduler(XiuxinApplication instance, WorkScheduler workScheduler) {
    instance.workScheduler = workScheduler;
  }

  @InjectedFieldSignature("com.xiuxin.app.XiuxinApplication.clock")
  public static void injectClock(XiuxinApplication instance, LogicalClock clock) {
    instance.clock = clock;
  }
}
