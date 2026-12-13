package com.xiuxin.app.feature.badge;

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
public final class BadgeViewModel_Factory implements Factory<BadgeViewModel> {
  private final Provider<CultivationRepository> repoProvider;

  private BadgeViewModel_Factory(Provider<CultivationRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public BadgeViewModel get() {
    return newInstance(repoProvider.get());
  }

  public static BadgeViewModel_Factory create(Provider<CultivationRepository> repoProvider) {
    return new BadgeViewModel_Factory(repoProvider);
  }

  public static BadgeViewModel newInstance(CultivationRepository repo) {
    return new BadgeViewModel(repo);
  }
}
