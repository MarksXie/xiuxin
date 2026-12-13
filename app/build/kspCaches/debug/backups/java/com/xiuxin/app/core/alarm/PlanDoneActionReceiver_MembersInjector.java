package com.xiuxin.app.core.alarm;

import com.xiuxin.app.core.notification.XiuxinNotificationManager;
import com.xiuxin.app.domain.repository.CultivationRepository;
import com.xiuxin.app.domain.usecase.StateEvaluator;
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
public final class PlanDoneActionReceiver_MembersInjector implements MembersInjector<PlanDoneActionReceiver> {
  private final Provider<CultivationRepository> repoProvider;

  private final Provider<StateEvaluator> evaluatorProvider;

  private final Provider<XiuxinNotificationManager> notificationManagerProvider;

  private PlanDoneActionReceiver_MembersInjector(Provider<CultivationRepository> repoProvider,
      Provider<StateEvaluator> evaluatorProvider,
      Provider<XiuxinNotificationManager> notificationManagerProvider) {
    this.repoProvider = repoProvider;
    this.evaluatorProvider = evaluatorProvider;
    this.notificationManagerProvider = notificationManagerProvider;
  }

  @Override
  public void injectMembers(PlanDoneActionReceiver instance) {
    injectRepo(instance, repoProvider.get());
    injectEvaluator(instance, evaluatorProvider.get());
    injectNotificationManager(instance, notificationManagerProvider.get());
  }

  public static MembersInjector<PlanDoneActionReceiver> create(
      Provider<CultivationRepository> repoProvider, Provider<StateEvaluator> evaluatorProvider,
      Provider<XiuxinNotificationManager> notificationManagerProvider) {
    return new PlanDoneActionReceiver_MembersInjector(repoProvider, evaluatorProvider, notificationManagerProvider);
  }

  @InjectedFieldSignature("com.xiuxin.app.core.alarm.PlanDoneActionReceiver.repo")
  public static void injectRepo(PlanDoneActionReceiver instance, CultivationRepository repo) {
    instance.repo = repo;
  }

  @InjectedFieldSignature("com.xiuxin.app.core.alarm.PlanDoneActionReceiver.evaluator")
  public static void injectEvaluator(PlanDoneActionReceiver instance, StateEvaluator evaluator) {
    instance.evaluator = evaluator;
  }

  @InjectedFieldSignature("com.xiuxin.app.core.alarm.PlanDoneActionReceiver.notificationManager")
  public static void injectNotificationManager(PlanDoneActionReceiver instance,
      XiuxinNotificationManager notificationManager) {
    instance.notificationManager = notificationManager;
  }
}
