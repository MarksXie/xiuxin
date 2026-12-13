package com.xiuxin.app.overlay;

import com.xiuxin.app.core.notification.XiuxinNotificationManager;
import com.xiuxin.app.data.repo.SettingsRepository;
import com.xiuxin.app.domain.usecase.ObserveCultivationStateUseCase;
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
public final class FloatingOrbService_MembersInjector implements MembersInjector<FloatingOrbService> {
  private final Provider<ObserveCultivationStateUseCase> observeCultivationStateProvider;

  private final Provider<SettingsRepository> settingsRepoProvider;

  private final Provider<XiuxinNotificationManager> notificationManagerProvider;

  private FloatingOrbService_MembersInjector(
      Provider<ObserveCultivationStateUseCase> observeCultivationStateProvider,
      Provider<SettingsRepository> settingsRepoProvider,
      Provider<XiuxinNotificationManager> notificationManagerProvider) {
    this.observeCultivationStateProvider = observeCultivationStateProvider;
    this.settingsRepoProvider = settingsRepoProvider;
    this.notificationManagerProvider = notificationManagerProvider;
  }

  @Override
  public void injectMembers(FloatingOrbService instance) {
    injectObserveCultivationState(instance, observeCultivationStateProvider.get());
    injectSettingsRepo(instance, settingsRepoProvider.get());
    injectNotificationManager(instance, notificationManagerProvider.get());
  }

  public static MembersInjector<FloatingOrbService> create(
      Provider<ObserveCultivationStateUseCase> observeCultivationStateProvider,
      Provider<SettingsRepository> settingsRepoProvider,
      Provider<XiuxinNotificationManager> notificationManagerProvider) {
    return new FloatingOrbService_MembersInjector(observeCultivationStateProvider, settingsRepoProvider, notificationManagerProvider);
  }

  @InjectedFieldSignature("com.xiuxin.app.overlay.FloatingOrbService.observeCultivationState")
  public static void injectObserveCultivationState(FloatingOrbService instance,
      ObserveCultivationStateUseCase observeCultivationState) {
    instance.observeCultivationState = observeCultivationState;
  }

  @InjectedFieldSignature("com.xiuxin.app.overlay.FloatingOrbService.settingsRepo")
  public static void injectSettingsRepo(FloatingOrbService instance,
      SettingsRepository settingsRepo) {
    instance.settingsRepo = settingsRepo;
  }

  @InjectedFieldSignature("com.xiuxin.app.overlay.FloatingOrbService.notificationManager")
  public static void injectNotificationManager(FloatingOrbService instance,
      XiuxinNotificationManager notificationManager) {
    instance.notificationManager = notificationManager;
  }
}
