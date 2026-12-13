package com.xiuxin.app.guard;

import com.xiuxin.app.data.blocklist.BlocklistManager;
import com.xiuxin.app.data.repo.SettingsRepository;
import com.xiuxin.app.domain.repository.CultivationRepository;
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
public final class XiuxinAccessibilityService_MembersInjector implements MembersInjector<XiuxinAccessibilityService> {
  private final Provider<BlocklistManager> blocklistManagerProvider;

  private final Provider<SettingsRepository> settingsRepoProvider;

  private final Provider<CultivationRepository> cultivationRepoProvider;

  private XiuxinAccessibilityService_MembersInjector(
      Provider<BlocklistManager> blocklistManagerProvider,
      Provider<SettingsRepository> settingsRepoProvider,
      Provider<CultivationRepository> cultivationRepoProvider) {
    this.blocklistManagerProvider = blocklistManagerProvider;
    this.settingsRepoProvider = settingsRepoProvider;
    this.cultivationRepoProvider = cultivationRepoProvider;
  }

  @Override
  public void injectMembers(XiuxinAccessibilityService instance) {
    injectBlocklistManager(instance, blocklistManagerProvider.get());
    injectSettingsRepo(instance, settingsRepoProvider.get());
    injectCultivationRepo(instance, cultivationRepoProvider.get());
  }

  public static MembersInjector<XiuxinAccessibilityService> create(
      Provider<BlocklistManager> blocklistManagerProvider,
      Provider<SettingsRepository> settingsRepoProvider,
      Provider<CultivationRepository> cultivationRepoProvider) {
    return new XiuxinAccessibilityService_MembersInjector(blocklistManagerProvider, settingsRepoProvider, cultivationRepoProvider);
  }

  @InjectedFieldSignature("com.xiuxin.app.guard.XiuxinAccessibilityService.blocklistManager")
  public static void injectBlocklistManager(XiuxinAccessibilityService instance,
      BlocklistManager blocklistManager) {
    instance.blocklistManager = blocklistManager;
  }

  @InjectedFieldSignature("com.xiuxin.app.guard.XiuxinAccessibilityService.settingsRepo")
  public static void injectSettingsRepo(XiuxinAccessibilityService instance,
      SettingsRepository settingsRepo) {
    instance.settingsRepo = settingsRepo;
  }

  @InjectedFieldSignature("com.xiuxin.app.guard.XiuxinAccessibilityService.cultivationRepo")
  public static void injectCultivationRepo(XiuxinAccessibilityService instance,
      CultivationRepository cultivationRepo) {
    instance.cultivationRepo = cultivationRepo;
  }
}
