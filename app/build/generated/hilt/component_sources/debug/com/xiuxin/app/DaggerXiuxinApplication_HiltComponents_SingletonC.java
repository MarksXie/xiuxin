package com.xiuxin.app;

import android.app.Activity;
import android.app.Service;
import android.content.Context;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.hilt.work.HiltWorkerFactory;
import androidx.hilt.work.WorkerAssistedFactory;
import androidx.hilt.work.WorkerFactoryModule_ProvideFactoryFactory;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import androidx.work.ListenableWorker;
import androidx.work.WorkerParameters;
import com.xiuxin.app.core.alarm.AlarmReceiver;
import com.xiuxin.app.core.alarm.AlarmReceiver_MembersInjector;
import com.xiuxin.app.core.alarm.AlarmScheduler;
import com.xiuxin.app.core.alarm.BootReceiver;
import com.xiuxin.app.core.alarm.BootReceiver_MembersInjector;
import com.xiuxin.app.core.alarm.PlanDoneActionReceiver;
import com.xiuxin.app.core.alarm.PlanDoneActionReceiver_MembersInjector;
import com.xiuxin.app.core.crypto.KeystoreCrypto;
import com.xiuxin.app.core.icon.AppIconManager;
import com.xiuxin.app.core.notification.XiuxinNotificationManager;
import com.xiuxin.app.core.time.SystemLogicalClock;
import com.xiuxin.app.data.backup.BackupManager;
import com.xiuxin.app.data.blocklist.BlocklistManager;
import com.xiuxin.app.data.db.XiuxinDao;
import com.xiuxin.app.data.db.XiuxinDatabase;
import com.xiuxin.app.data.qwen.QwenClient;
import com.xiuxin.app.data.repo.CultivationRepositoryImpl;
import com.xiuxin.app.data.repo.SettingsRepository;
import com.xiuxin.app.di.AppModule_ProvideCompleteChainAnalysisUseCaseFactory;
import com.xiuxin.app.di.AppModule_ProvideCompleteSosUseCaseFactory;
import com.xiuxin.app.di.AppModule_ProvideComputeReportStatsUseCaseFactory;
import com.xiuxin.app.di.AppModule_ProvideDaoFactory;
import com.xiuxin.app.di.AppModule_ProvideDatabaseFactory;
import com.xiuxin.app.di.AppModule_ProvideObserveCultivationStateUseCaseFactory;
import com.xiuxin.app.di.AppModule_ProvideOkHttpClientFactory;
import com.xiuxin.app.di.AppModule_ProvideReportRelapseUseCaseFactory;
import com.xiuxin.app.di.AppModule_ProvideStateEvaluatorFactory;
import com.xiuxin.app.di.AppModule_ProvideSubmitCheckInUseCaseFactory;
import com.xiuxin.app.di.WorkerModule_ProvideWorkSchedulerFactory;
import com.xiuxin.app.domain.usecase.CompleteChainAnalysisUseCase;
import com.xiuxin.app.domain.usecase.CompleteSosUseCase;
import com.xiuxin.app.domain.usecase.ComputeReportStatsUseCase;
import com.xiuxin.app.domain.usecase.ObserveCultivationStateUseCase;
import com.xiuxin.app.domain.usecase.ReportRelapseUseCase;
import com.xiuxin.app.domain.usecase.StateEvaluator;
import com.xiuxin.app.domain.usecase.SubmitCheckInUseCase;
import com.xiuxin.app.feature.badge.BadgeViewModel;
import com.xiuxin.app.feature.badge.BadgeViewModel_HiltModules;
import com.xiuxin.app.feature.badge.BadgeViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.xiuxin.app.feature.badge.BadgeViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.xiuxin.app.feature.cbt.CbtViewModel;
import com.xiuxin.app.feature.cbt.CbtViewModel_HiltModules;
import com.xiuxin.app.feature.cbt.CbtViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.xiuxin.app.feature.cbt.CbtViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.xiuxin.app.feature.checkin.CheckInViewModel;
import com.xiuxin.app.feature.checkin.CheckInViewModel_HiltModules;
import com.xiuxin.app.feature.checkin.CheckInViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.xiuxin.app.feature.checkin.CheckInViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.xiuxin.app.feature.home.HomeViewModel;
import com.xiuxin.app.feature.home.HomeViewModel_HiltModules;
import com.xiuxin.app.feature.home.HomeViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.xiuxin.app.feature.home.HomeViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.xiuxin.app.feature.journal.JournalViewModel;
import com.xiuxin.app.feature.journal.JournalViewModel_HiltModules;
import com.xiuxin.app.feature.journal.JournalViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.xiuxin.app.feature.journal.JournalViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.xiuxin.app.feature.mindfulness.MindfulnessViewModel;
import com.xiuxin.app.feature.mindfulness.MindfulnessViewModel_HiltModules;
import com.xiuxin.app.feature.mindfulness.MindfulnessViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.xiuxin.app.feature.mindfulness.MindfulnessViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.xiuxin.app.feature.onboarding.OnboardingViewModel;
import com.xiuxin.app.feature.onboarding.OnboardingViewModel_HiltModules;
import com.xiuxin.app.feature.onboarding.OnboardingViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.xiuxin.app.feature.onboarding.OnboardingViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.xiuxin.app.feature.relapse.RelapseViewModel;
import com.xiuxin.app.feature.relapse.RelapseViewModel_HiltModules;
import com.xiuxin.app.feature.relapse.RelapseViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.xiuxin.app.feature.relapse.RelapseViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.xiuxin.app.feature.report.ReportViewModel;
import com.xiuxin.app.feature.report.ReportViewModel_HiltModules;
import com.xiuxin.app.feature.report.ReportViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.xiuxin.app.feature.report.ReportViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.xiuxin.app.feature.settings.SettingsViewModel;
import com.xiuxin.app.feature.settings.SettingsViewModel_HiltModules;
import com.xiuxin.app.feature.settings.SettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.xiuxin.app.feature.settings.SettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.xiuxin.app.feature.sos.SosViewModel;
import com.xiuxin.app.feature.sos.SosViewModel_HiltModules;
import com.xiuxin.app.feature.sos.SosViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.xiuxin.app.feature.sos.SosViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.xiuxin.app.guard.XiuxinAccessibilityService;
import com.xiuxin.app.guard.XiuxinAccessibilityService_MembersInjector;
import com.xiuxin.app.overlay.FloatingOrbService;
import com.xiuxin.app.overlay.FloatingOrbService_MembersInjector;
import com.xiuxin.app.worker.AutoBackupWorker;
import com.xiuxin.app.worker.AutoBackupWorker_AssistedFactory;
import com.xiuxin.app.worker.CrackHealingSyncWorker;
import com.xiuxin.app.worker.CrackHealingSyncWorker_AssistedFactory;
import com.xiuxin.app.worker.HighRiskRecalcWorker;
import com.xiuxin.app.worker.HighRiskRecalcWorker_AssistedFactory;
import com.xiuxin.app.worker.ReportGenerationWorker;
import com.xiuxin.app.worker.ReportGenerationWorker_AssistedFactory;
import com.xiuxin.app.worker.WorkScheduler;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.MapBuilder;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.SingleCheck;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;
import okhttp3.OkHttpClient;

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
public final class DaggerXiuxinApplication_HiltComponents_SingletonC {
  private DaggerXiuxinApplication_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public XiuxinApplication_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements XiuxinApplication_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public XiuxinApplication_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements XiuxinApplication_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public XiuxinApplication_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements XiuxinApplication_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public XiuxinApplication_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements XiuxinApplication_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public XiuxinApplication_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements XiuxinApplication_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public XiuxinApplication_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements XiuxinApplication_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public XiuxinApplication_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements XiuxinApplication_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public XiuxinApplication_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends XiuxinApplication_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends XiuxinApplication_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    FragmentCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends XiuxinApplication_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends XiuxinApplication_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    ActivityCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    Map keySetMapOfClassOfAndBooleanBuilder() {
      MapBuilder mapBuilder = MapBuilder.<String, Boolean>newMapBuilder(11);
      mapBuilder.put(BadgeViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, BadgeViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(CbtViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, CbtViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(CheckInViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, CheckInViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(HomeViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, HomeViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(JournalViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, JournalViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(MindfulnessViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, MindfulnessViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(OnboardingViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, OnboardingViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(RelapseViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, RelapseViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(ReportViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, ReportViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(SettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, SettingsViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(SosViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, SosViewModel_HiltModules.KeyModule.provide());
      return mapBuilder.build();
    }

    @Override
    public void injectMainActivity(MainActivity mainActivity) {
      injectMainActivity2(mainActivity);
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(keySetMapOfClassOfAndBooleanBuilder());
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    private MainActivity injectMainActivity2(MainActivity instance) {
      MainActivity_MembersInjector.injectSettingsRepository(instance, singletonCImpl.settingsRepositoryProvider.get());
      return instance;
    }
  }

  private static final class ViewModelCImpl extends XiuxinApplication_HiltComponents.ViewModelC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    Provider<BadgeViewModel> badgeViewModelProvider;

    Provider<CbtViewModel> cbtViewModelProvider;

    Provider<CheckInViewModel> checkInViewModelProvider;

    Provider<HomeViewModel> homeViewModelProvider;

    Provider<JournalViewModel> journalViewModelProvider;

    Provider<MindfulnessViewModel> mindfulnessViewModelProvider;

    Provider<OnboardingViewModel> onboardingViewModelProvider;

    Provider<RelapseViewModel> relapseViewModelProvider;

    Provider<ReportViewModel> reportViewModelProvider;

    Provider<SettingsViewModel> settingsViewModelProvider;

    Provider<SosViewModel> sosViewModelProvider;

    ViewModelCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        SavedStateHandle savedStateHandleParam, ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;

      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    Map hiltViewModelMapMapOfClassOfAndProviderOfViewModelBuilder() {
      MapBuilder mapBuilder = MapBuilder.<String, javax.inject.Provider<ViewModel>>newMapBuilder(11);
      mapBuilder.put(BadgeViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (badgeViewModelProvider)));
      mapBuilder.put(CbtViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (cbtViewModelProvider)));
      mapBuilder.put(CheckInViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (checkInViewModelProvider)));
      mapBuilder.put(HomeViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (homeViewModelProvider)));
      mapBuilder.put(JournalViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (journalViewModelProvider)));
      mapBuilder.put(MindfulnessViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (mindfulnessViewModelProvider)));
      mapBuilder.put(OnboardingViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (onboardingViewModelProvider)));
      mapBuilder.put(RelapseViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (relapseViewModelProvider)));
      mapBuilder.put(ReportViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (reportViewModelProvider)));
      mapBuilder.put(SettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (settingsViewModelProvider)));
      mapBuilder.put(SosViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (sosViewModelProvider)));
      return mapBuilder.build();
    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.badgeViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.cbtViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.checkInViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 2);
      this.homeViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 3);
      this.journalViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 4);
      this.mindfulnessViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 5);
      this.onboardingViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 6);
      this.relapseViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 7);
      this.reportViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 8);
      this.settingsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 9);
      this.sosViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 10);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(hiltViewModelMapMapOfClassOfAndProviderOfViewModelBuilder());
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return Collections.<Class<?>, Object>emptyMap();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // com.xiuxin.app.feature.badge.BadgeViewModel
          return (T) new BadgeViewModel(singletonCImpl.cultivationRepositoryImplProvider.get());

          case 1: // com.xiuxin.app.feature.cbt.CbtViewModel
          return (T) new CbtViewModel(singletonCImpl.cultivationRepositoryImplProvider.get(), singletonCImpl.provideStateEvaluatorProvider.get(), singletonCImpl.alarmSchedulerProvider.get(), singletonCImpl.systemLogicalClockProvider.get());

          case 2: // com.xiuxin.app.feature.checkin.CheckInViewModel
          return (T) new CheckInViewModel(singletonCImpl.cultivationRepositoryImplProvider.get(), singletonCImpl.provideSubmitCheckInUseCaseProvider.get(), singletonCImpl.systemLogicalClockProvider.get());

          case 3: // com.xiuxin.app.feature.home.HomeViewModel
          return (T) new HomeViewModel(singletonCImpl.provideObserveCultivationStateUseCaseProvider.get(), singletonCImpl.cultivationRepositoryImplProvider.get(), singletonCImpl.settingsRepositoryProvider.get(), singletonCImpl.provideStateEvaluatorProvider.get(), singletonCImpl.systemLogicalClockProvider.get());

          case 4: // com.xiuxin.app.feature.journal.JournalViewModel
          return (T) new JournalViewModel(singletonCImpl.cultivationRepositoryImplProvider.get(), singletonCImpl.provideStateEvaluatorProvider.get(), singletonCImpl.systemLogicalClockProvider.get());

          case 5: // com.xiuxin.app.feature.mindfulness.MindfulnessViewModel
          return (T) new MindfulnessViewModel(singletonCImpl.provideStateEvaluatorProvider.get(), singletonCImpl.systemLogicalClockProvider.get());

          case 6: // com.xiuxin.app.feature.onboarding.OnboardingViewModel
          return (T) new OnboardingViewModel(singletonCImpl.cultivationRepositoryImplProvider.get(), singletonCImpl.settingsRepositoryProvider.get(), singletonCImpl.provideStateEvaluatorProvider.get(), singletonCImpl.appIconManagerProvider.get(), singletonCImpl.systemLogicalClockProvider.get());

          case 7: // com.xiuxin.app.feature.relapse.RelapseViewModel
          return (T) new RelapseViewModel(singletonCImpl.cultivationRepositoryImplProvider.get(), singletonCImpl.provideReportRelapseUseCaseProvider.get(), singletonCImpl.provideCompleteChainAnalysisUseCaseProvider.get(), singletonCImpl.systemLogicalClockProvider.get());

          case 8: // com.xiuxin.app.feature.report.ReportViewModel
          return (T) new ReportViewModel(singletonCImpl.cultivationRepositoryImplProvider.get(), singletonCImpl.settingsRepositoryProvider.get(), singletonCImpl.provideComputeReportStatsUseCaseProvider.get(), singletonCImpl.provideStateEvaluatorProvider.get(), singletonCImpl.provideWorkSchedulerProvider.get(), singletonCImpl.systemLogicalClockProvider.get());

          case 9: // com.xiuxin.app.feature.settings.SettingsViewModel
          return (T) new SettingsViewModel(singletonCImpl.settingsRepositoryProvider.get(), singletonCImpl.provideDaoProvider.get(), singletonCImpl.cultivationRepositoryImplProvider.get(), singletonCImpl.blocklistManagerProvider.get(), singletonCImpl.backupManagerProvider.get(), singletonCImpl.appIconManagerProvider.get(), singletonCImpl.alarmSchedulerProvider.get());

          case 10: // com.xiuxin.app.feature.sos.SosViewModel
          return (T) new SosViewModel(singletonCImpl.cultivationRepositoryImplProvider.get(), singletonCImpl.provideCompleteSosUseCaseProvider.get(), singletonCImpl.systemLogicalClockProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends XiuxinApplication_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends XiuxinApplication_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }

    @Override
    public void injectXiuxinAccessibilityService(
        XiuxinAccessibilityService xiuxinAccessibilityService) {
      injectXiuxinAccessibilityService2(xiuxinAccessibilityService);
    }

    @Override
    public void injectFloatingOrbService(FloatingOrbService floatingOrbService) {
      injectFloatingOrbService2(floatingOrbService);
    }

    private XiuxinAccessibilityService injectXiuxinAccessibilityService2(
        XiuxinAccessibilityService instance) {
      XiuxinAccessibilityService_MembersInjector.injectBlocklistManager(instance, singletonCImpl.blocklistManagerProvider.get());
      XiuxinAccessibilityService_MembersInjector.injectSettingsRepo(instance, singletonCImpl.settingsRepositoryProvider.get());
      XiuxinAccessibilityService_MembersInjector.injectCultivationRepo(instance, singletonCImpl.cultivationRepositoryImplProvider.get());
      return instance;
    }

    private FloatingOrbService injectFloatingOrbService2(FloatingOrbService instance2) {
      FloatingOrbService_MembersInjector.injectObserveCultivationState(instance2, singletonCImpl.provideObserveCultivationStateUseCaseProvider.get());
      FloatingOrbService_MembersInjector.injectSettingsRepo(instance2, singletonCImpl.settingsRepositoryProvider.get());
      FloatingOrbService_MembersInjector.injectNotificationManager(instance2, singletonCImpl.xiuxinNotificationManagerProvider.get());
      return instance2;
    }
  }

  private static final class SingletonCImpl extends XiuxinApplication_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    Provider<KeystoreCrypto> keystoreCryptoProvider;

    Provider<SettingsRepository> settingsRepositoryProvider;

    Provider<XiuxinDatabase> provideDatabaseProvider;

    Provider<BackupManager> backupManagerProvider;

    Provider<AutoBackupWorker_AssistedFactory> autoBackupWorker_AssistedFactoryProvider;

    Provider<XiuxinDao> provideDaoProvider;

    Provider<CultivationRepositoryImpl> cultivationRepositoryImplProvider;

    Provider<SystemLogicalClock> systemLogicalClockProvider;

    Provider<StateEvaluator> provideStateEvaluatorProvider;

    Provider<XiuxinNotificationManager> xiuxinNotificationManagerProvider;

    Provider<CrackHealingSyncWorker_AssistedFactory> crackHealingSyncWorker_AssistedFactoryProvider;

    Provider<AlarmScheduler> alarmSchedulerProvider;

    Provider<HighRiskRecalcWorker_AssistedFactory> highRiskRecalcWorker_AssistedFactoryProvider;

    Provider<ComputeReportStatsUseCase> provideComputeReportStatsUseCaseProvider;

    Provider<OkHttpClient> provideOkHttpClientProvider;

    Provider<QwenClient> qwenClientProvider;

    Provider<ReportGenerationWorker_AssistedFactory> reportGenerationWorker_AssistedFactoryProvider;

    Provider<BlocklistManager> blocklistManagerProvider;

    Provider<WorkScheduler> provideWorkSchedulerProvider;

    Provider<SubmitCheckInUseCase> provideSubmitCheckInUseCaseProvider;

    Provider<ObserveCultivationStateUseCase> provideObserveCultivationStateUseCaseProvider;

    Provider<AppIconManager> appIconManagerProvider;

    Provider<ReportRelapseUseCase> provideReportRelapseUseCaseProvider;

    Provider<CompleteChainAnalysisUseCase> provideCompleteChainAnalysisUseCaseProvider;

    Provider<CompleteSosUseCase> provideCompleteSosUseCaseProvider;

    SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    Map mapOfStringAndProviderOfWorkerAssistedFactoryOfBuilder() {
      MapBuilder mapBuilder = MapBuilder.<String, javax.inject.Provider<WorkerAssistedFactory<? extends ListenableWorker>>>newMapBuilder(4);
      mapBuilder.put("com.xiuxin.app.worker.AutoBackupWorker", ((Provider) (autoBackupWorker_AssistedFactoryProvider)));
      mapBuilder.put("com.xiuxin.app.worker.CrackHealingSyncWorker", ((Provider) (crackHealingSyncWorker_AssistedFactoryProvider)));
      mapBuilder.put("com.xiuxin.app.worker.HighRiskRecalcWorker", ((Provider) (highRiskRecalcWorker_AssistedFactoryProvider)));
      mapBuilder.put("com.xiuxin.app.worker.ReportGenerationWorker", ((Provider) (reportGenerationWorker_AssistedFactoryProvider)));
      return mapBuilder.build();
    }

    Map<String, javax.inject.Provider<WorkerAssistedFactory<? extends ListenableWorker>>> mapOfStringAndProviderOfWorkerAssistedFactoryOf(
        ) {
      return mapOfStringAndProviderOfWorkerAssistedFactoryOfBuilder();
    }

    HiltWorkerFactory hiltWorkerFactory() {
      return WorkerFactoryModule_ProvideFactoryFactory.provideFactory(mapOfStringAndProviderOfWorkerAssistedFactoryOf());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.keystoreCryptoProvider = DoubleCheck.provider(new SwitchingProvider<KeystoreCrypto>(singletonCImpl, 2));
      this.settingsRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<SettingsRepository>(singletonCImpl, 1));
      this.provideDatabaseProvider = DoubleCheck.provider(new SwitchingProvider<XiuxinDatabase>(singletonCImpl, 4));
      this.backupManagerProvider = DoubleCheck.provider(new SwitchingProvider<BackupManager>(singletonCImpl, 3));
      this.autoBackupWorker_AssistedFactoryProvider = SingleCheck.provider(new SwitchingProvider<AutoBackupWorker_AssistedFactory>(singletonCImpl, 0));
      this.provideDaoProvider = DoubleCheck.provider(new SwitchingProvider<XiuxinDao>(singletonCImpl, 8));
      this.cultivationRepositoryImplProvider = DoubleCheck.provider(new SwitchingProvider<CultivationRepositoryImpl>(singletonCImpl, 7));
      this.systemLogicalClockProvider = DoubleCheck.provider(new SwitchingProvider<SystemLogicalClock>(singletonCImpl, 9));
      this.provideStateEvaluatorProvider = DoubleCheck.provider(new SwitchingProvider<StateEvaluator>(singletonCImpl, 6));
      this.xiuxinNotificationManagerProvider = DoubleCheck.provider(new SwitchingProvider<XiuxinNotificationManager>(singletonCImpl, 10));
      this.crackHealingSyncWorker_AssistedFactoryProvider = SingleCheck.provider(new SwitchingProvider<CrackHealingSyncWorker_AssistedFactory>(singletonCImpl, 5));
      this.alarmSchedulerProvider = DoubleCheck.provider(new SwitchingProvider<AlarmScheduler>(singletonCImpl, 12));
      this.highRiskRecalcWorker_AssistedFactoryProvider = SingleCheck.provider(new SwitchingProvider<HighRiskRecalcWorker_AssistedFactory>(singletonCImpl, 11));
      this.provideComputeReportStatsUseCaseProvider = DoubleCheck.provider(new SwitchingProvider<ComputeReportStatsUseCase>(singletonCImpl, 14));
      this.provideOkHttpClientProvider = DoubleCheck.provider(new SwitchingProvider<OkHttpClient>(singletonCImpl, 16));
      this.qwenClientProvider = DoubleCheck.provider(new SwitchingProvider<QwenClient>(singletonCImpl, 15));
      this.reportGenerationWorker_AssistedFactoryProvider = SingleCheck.provider(new SwitchingProvider<ReportGenerationWorker_AssistedFactory>(singletonCImpl, 13));
      this.blocklistManagerProvider = DoubleCheck.provider(new SwitchingProvider<BlocklistManager>(singletonCImpl, 17));
      this.provideWorkSchedulerProvider = DoubleCheck.provider(new SwitchingProvider<WorkScheduler>(singletonCImpl, 18));
      this.provideSubmitCheckInUseCaseProvider = DoubleCheck.provider(new SwitchingProvider<SubmitCheckInUseCase>(singletonCImpl, 19));
      this.provideObserveCultivationStateUseCaseProvider = DoubleCheck.provider(new SwitchingProvider<ObserveCultivationStateUseCase>(singletonCImpl, 20));
      this.appIconManagerProvider = DoubleCheck.provider(new SwitchingProvider<AppIconManager>(singletonCImpl, 21));
      this.provideReportRelapseUseCaseProvider = DoubleCheck.provider(new SwitchingProvider<ReportRelapseUseCase>(singletonCImpl, 22));
      this.provideCompleteChainAnalysisUseCaseProvider = DoubleCheck.provider(new SwitchingProvider<CompleteChainAnalysisUseCase>(singletonCImpl, 23));
      this.provideCompleteSosUseCaseProvider = DoubleCheck.provider(new SwitchingProvider<CompleteSosUseCase>(singletonCImpl, 24));
    }

    @Override
    public void injectXiuxinApplication(XiuxinApplication xiuxinApplication) {
      injectXiuxinApplication2(xiuxinApplication);
    }

    @Override
    public void injectAlarmReceiver(AlarmReceiver alarmReceiver) {
      injectAlarmReceiver2(alarmReceiver);
    }

    @Override
    public void injectBootReceiver(BootReceiver bootReceiver) {
      injectBootReceiver2(bootReceiver);
    }

    @Override
    public void injectPlanDoneActionReceiver(PlanDoneActionReceiver planDoneActionReceiver) {
      injectPlanDoneActionReceiver2(planDoneActionReceiver);
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return Collections.<Boolean>emptySet();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    private XiuxinApplication injectXiuxinApplication2(XiuxinApplication instance) {
      XiuxinApplication_MembersInjector.injectWorkerFactory(instance, hiltWorkerFactory());
      XiuxinApplication_MembersInjector.injectNotificationManager(instance, xiuxinNotificationManagerProvider.get());
      XiuxinApplication_MembersInjector.injectSettingsRepository(instance, settingsRepositoryProvider.get());
      XiuxinApplication_MembersInjector.injectBlocklistManager(instance, blocklistManagerProvider.get());
      XiuxinApplication_MembersInjector.injectEvaluator(instance, provideStateEvaluatorProvider.get());
      XiuxinApplication_MembersInjector.injectAlarmScheduler(instance, alarmSchedulerProvider.get());
      XiuxinApplication_MembersInjector.injectWorkScheduler(instance, provideWorkSchedulerProvider.get());
      XiuxinApplication_MembersInjector.injectClock(instance, systemLogicalClockProvider.get());
      return instance;
    }

    private AlarmReceiver injectAlarmReceiver2(AlarmReceiver instance2) {
      AlarmReceiver_MembersInjector.injectNotificationManager(instance2, xiuxinNotificationManagerProvider.get());
      AlarmReceiver_MembersInjector.injectSettingsRepo(instance2, settingsRepositoryProvider.get());
      AlarmReceiver_MembersInjector.injectCultivationRepo(instance2, cultivationRepositoryImplProvider.get());
      AlarmReceiver_MembersInjector.injectScheduler(instance2, alarmSchedulerProvider.get());
      AlarmReceiver_MembersInjector.injectClock(instance2, systemLogicalClockProvider.get());
      return instance2;
    }

    private BootReceiver injectBootReceiver2(BootReceiver instance3) {
      BootReceiver_MembersInjector.injectAlarmScheduler(instance3, alarmSchedulerProvider.get());
      BootReceiver_MembersInjector.injectSettingsRepo(instance3, settingsRepositoryProvider.get());
      return instance3;
    }

    private PlanDoneActionReceiver injectPlanDoneActionReceiver2(PlanDoneActionReceiver instance4) {
      PlanDoneActionReceiver_MembersInjector.injectRepo(instance4, cultivationRepositoryImplProvider.get());
      PlanDoneActionReceiver_MembersInjector.injectEvaluator(instance4, provideStateEvaluatorProvider.get());
      PlanDoneActionReceiver_MembersInjector.injectNotificationManager(instance4, xiuxinNotificationManagerProvider.get());
      return instance4;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // com.xiuxin.app.worker.AutoBackupWorker_AssistedFactory
          return (T) new AutoBackupWorker_AssistedFactory() {
            @Override
            public AutoBackupWorker create(Context appContext, WorkerParameters params) {
              return new AutoBackupWorker(appContext, params, singletonCImpl.settingsRepositoryProvider.get(), singletonCImpl.backupManagerProvider.get());
            }
          };

          case 1: // com.xiuxin.app.data.repo.SettingsRepository
          return (T) new SettingsRepository(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.keystoreCryptoProvider.get());

          case 2: // com.xiuxin.app.core.crypto.KeystoreCrypto
          return (T) new KeystoreCrypto(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 3: // com.xiuxin.app.data.backup.BackupManager
          return (T) new BackupManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.provideDatabaseProvider.get(), singletonCImpl.settingsRepositoryProvider.get());

          case 4: // com.xiuxin.app.data.db.XiuxinDatabase
          return (T) AppModule_ProvideDatabaseFactory.provideDatabase(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.keystoreCryptoProvider.get());

          case 5: // com.xiuxin.app.worker.CrackHealingSyncWorker_AssistedFactory
          return (T) new CrackHealingSyncWorker_AssistedFactory() {
            @Override
            public CrackHealingSyncWorker create(Context appContext2, WorkerParameters params2) {
              return new CrackHealingSyncWorker(appContext2, params2, singletonCImpl.provideStateEvaluatorProvider.get(), singletonCImpl.settingsRepositoryProvider.get(), singletonCImpl.xiuxinNotificationManagerProvider.get());
            }
          };

          case 6: // com.xiuxin.app.domain.usecase.StateEvaluator
          return (T) AppModule_ProvideStateEvaluatorFactory.provideStateEvaluator(singletonCImpl.cultivationRepositoryImplProvider.get(), singletonCImpl.settingsRepositoryProvider.get(), singletonCImpl.systemLogicalClockProvider.get());

          case 7: // com.xiuxin.app.data.repo.CultivationRepositoryImpl
          return (T) new CultivationRepositoryImpl(singletonCImpl.provideDaoProvider.get());

          case 8: // com.xiuxin.app.data.db.XiuxinDao
          return (T) AppModule_ProvideDaoFactory.provideDao(singletonCImpl.provideDatabaseProvider.get());

          case 9: // com.xiuxin.app.core.time.SystemLogicalClock
          return (T) new SystemLogicalClock();

          case 10: // com.xiuxin.app.core.notification.XiuxinNotificationManager
          return (T) new XiuxinNotificationManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 11: // com.xiuxin.app.worker.HighRiskRecalcWorker_AssistedFactory
          return (T) new HighRiskRecalcWorker_AssistedFactory() {
            @Override
            public HighRiskRecalcWorker create(Context appContext3, WorkerParameters params3) {
              return new HighRiskRecalcWorker(appContext3, params3, singletonCImpl.cultivationRepositoryImplProvider.get(), singletonCImpl.settingsRepositoryProvider.get(), singletonCImpl.systemLogicalClockProvider.get(), singletonCImpl.alarmSchedulerProvider.get());
            }
          };

          case 12: // com.xiuxin.app.core.alarm.AlarmScheduler
          return (T) new AlarmScheduler(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.settingsRepositoryProvider.get(), singletonCImpl.cultivationRepositoryImplProvider.get());

          case 13: // com.xiuxin.app.worker.ReportGenerationWorker_AssistedFactory
          return (T) new ReportGenerationWorker_AssistedFactory() {
            @Override
            public ReportGenerationWorker create(Context appContext4, WorkerParameters params4) {
              return new ReportGenerationWorker(appContext4, params4, singletonCImpl.cultivationRepositoryImplProvider.get(), singletonCImpl.settingsRepositoryProvider.get(), singletonCImpl.provideComputeReportStatsUseCaseProvider.get(), singletonCImpl.qwenClientProvider.get(), singletonCImpl.systemLogicalClockProvider.get(), singletonCImpl.xiuxinNotificationManagerProvider.get());
            }
          };

          case 14: // com.xiuxin.app.domain.usecase.ComputeReportStatsUseCase
          return (T) AppModule_ProvideComputeReportStatsUseCaseFactory.provideComputeReportStatsUseCase(singletonCImpl.cultivationRepositoryImplProvider.get(), singletonCImpl.systemLogicalClockProvider.get());

          case 15: // com.xiuxin.app.data.qwen.QwenClient
          return (T) new QwenClient(singletonCImpl.provideOkHttpClientProvider.get());

          case 16: // okhttp3.OkHttpClient
          return (T) AppModule_ProvideOkHttpClientFactory.provideOkHttpClient();

          case 17: // com.xiuxin.app.data.blocklist.BlocklistManager
          return (T) new BlocklistManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.provideDaoProvider.get(), singletonCImpl.settingsRepositoryProvider.get(), singletonCImpl.provideOkHttpClientProvider.get());

          case 18: // com.xiuxin.app.worker.WorkScheduler
          return (T) WorkerModule_ProvideWorkSchedulerFactory.provideWorkScheduler(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 19: // com.xiuxin.app.domain.usecase.SubmitCheckInUseCase
          return (T) AppModule_ProvideSubmitCheckInUseCaseFactory.provideSubmitCheckInUseCase(singletonCImpl.cultivationRepositoryImplProvider.get(), singletonCImpl.provideStateEvaluatorProvider.get(), singletonCImpl.systemLogicalClockProvider.get());

          case 20: // com.xiuxin.app.domain.usecase.ObserveCultivationStateUseCase
          return (T) AppModule_ProvideObserveCultivationStateUseCaseFactory.provideObserveCultivationStateUseCase(singletonCImpl.cultivationRepositoryImplProvider.get(), singletonCImpl.settingsRepositoryProvider.get(), singletonCImpl.systemLogicalClockProvider.get());

          case 21: // com.xiuxin.app.core.icon.AppIconManager
          return (T) new AppIconManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 22: // com.xiuxin.app.domain.usecase.ReportRelapseUseCase
          return (T) AppModule_ProvideReportRelapseUseCaseFactory.provideReportRelapseUseCase(singletonCImpl.cultivationRepositoryImplProvider.get(), singletonCImpl.settingsRepositoryProvider.get(), singletonCImpl.provideStateEvaluatorProvider.get(), singletonCImpl.systemLogicalClockProvider.get());

          case 23: // com.xiuxin.app.domain.usecase.CompleteChainAnalysisUseCase
          return (T) AppModule_ProvideCompleteChainAnalysisUseCaseFactory.provideCompleteChainAnalysisUseCase(singletonCImpl.cultivationRepositoryImplProvider.get(), singletonCImpl.provideStateEvaluatorProvider.get());

          case 24: // com.xiuxin.app.domain.usecase.CompleteSosUseCase
          return (T) AppModule_ProvideCompleteSosUseCaseFactory.provideCompleteSosUseCase(singletonCImpl.cultivationRepositoryImplProvider.get(), singletonCImpl.provideStateEvaluatorProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
