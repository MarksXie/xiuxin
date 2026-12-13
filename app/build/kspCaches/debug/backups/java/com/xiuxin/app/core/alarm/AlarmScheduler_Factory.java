package com.xiuxin.app.core.alarm;

import android.content.Context;
import com.xiuxin.app.data.repo.SettingsRepository;
import com.xiuxin.app.domain.repository.CultivationRepository;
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
public final class AlarmScheduler_Factory implements Factory<AlarmScheduler> {
  private final Provider<Context> contextProvider;

  private final Provider<SettingsRepository> settingsRepoProvider;

  private final Provider<CultivationRepository> cultivationRepoProvider;

  private AlarmScheduler_Factory(Provider<Context> contextProvider,
      Provider<SettingsRepository> settingsRepoProvider,
      Provider<CultivationRepository> cultivationRepoProvider) {
    this.contextProvider = contextProvider;
    this.settingsRepoProvider = settingsRepoProvider;
    this.cultivationRepoProvider = cultivationRepoProvider;
  }

  @Override
  public AlarmScheduler get() {
    return newInstance(contextProvider.get(), settingsRepoProvider.get(), cultivationRepoProvider.get());
  }

  public static AlarmScheduler_Factory create(Provider<Context> contextProvider,
      Provider<SettingsRepository> settingsRepoProvider,
      Provider<CultivationRepository> cultivationRepoProvider) {
    return new AlarmScheduler_Factory(contextProvider, settingsRepoProvider, cultivationRepoProvider);
  }

  public static AlarmScheduler newInstance(Context context, SettingsRepository settingsRepo,
      CultivationRepository cultivationRepo) {
    return new AlarmScheduler(context, settingsRepo, cultivationRepo);
  }
}
