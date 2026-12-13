package com.xiuxin.app.data.blocklist;

import android.content.Context;
import com.xiuxin.app.data.db.XiuxinDao;
import com.xiuxin.app.data.repo.SettingsRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import okhttp3.OkHttpClient;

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
public final class BlocklistManager_Factory implements Factory<BlocklistManager> {
  private final Provider<Context> contextProvider;

  private final Provider<XiuxinDao> daoProvider;

  private final Provider<SettingsRepository> settingsRepoProvider;

  private final Provider<OkHttpClient> okHttpClientProvider;

  private BlocklistManager_Factory(Provider<Context> contextProvider,
      Provider<XiuxinDao> daoProvider, Provider<SettingsRepository> settingsRepoProvider,
      Provider<OkHttpClient> okHttpClientProvider) {
    this.contextProvider = contextProvider;
    this.daoProvider = daoProvider;
    this.settingsRepoProvider = settingsRepoProvider;
    this.okHttpClientProvider = okHttpClientProvider;
  }

  @Override
  public BlocklistManager get() {
    return newInstance(contextProvider.get(), daoProvider.get(), settingsRepoProvider.get(), okHttpClientProvider.get());
  }

  public static BlocklistManager_Factory create(Provider<Context> contextProvider,
      Provider<XiuxinDao> daoProvider, Provider<SettingsRepository> settingsRepoProvider,
      Provider<OkHttpClient> okHttpClientProvider) {
    return new BlocklistManager_Factory(contextProvider, daoProvider, settingsRepoProvider, okHttpClientProvider);
  }

  public static BlocklistManager newInstance(Context context, XiuxinDao dao,
      SettingsRepository settingsRepo, OkHttpClient okHttpClient) {
    return new BlocklistManager(context, dao, settingsRepo, okHttpClient);
  }
}
