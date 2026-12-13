package com.xiuxin.app.core.alarm;

import com.xiuxin.app.data.repo.SettingsRepository;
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
public final class BootReceiver_MembersInjector implements MembersInjector<BootReceiver> {
  private final Provider<AlarmScheduler> alarmSchedulerProvider;

  private final Provider<SettingsRepository> settingsRepoProvider;

  private BootReceiver_MembersInjector(Provider<AlarmScheduler> alarmSchedulerProvider,
      Provider<SettingsRepository> settingsRepoProvider) {
    this.alarmSchedulerProvider = alarmSchedulerProvider;
    this.settingsRepoProvider = settingsRepoProvider;
  }

  @Override
  public void injectMembers(BootReceiver instance) {
    injectAlarmScheduler(instance, alarmSchedulerProvider.get());
    injectSettingsRepo(instance, settingsRepoProvider.get());
  }

  public static MembersInjector<BootReceiver> create(
      Provider<AlarmScheduler> alarmSchedulerProvider,
      Provider<SettingsRepository> settingsRepoProvider) {
    return new BootReceiver_MembersInjector(alarmSchedulerProvider, settingsRepoProvider);
  }

  @InjectedFieldSignature("com.xiuxin.app.core.alarm.BootReceiver.alarmScheduler")
  public static void injectAlarmScheduler(BootReceiver instance, AlarmScheduler alarmScheduler) {
    instance.alarmScheduler = alarmScheduler;
  }

  @InjectedFieldSignature("com.xiuxin.app.core.alarm.BootReceiver.settingsRepo")
  public static void injectSettingsRepo(BootReceiver instance, SettingsRepository settingsRepo) {
    instance.settingsRepo = settingsRepo;
  }
}
