package com.xiuxin.app.core.time;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class SystemLogicalClock_Factory implements Factory<SystemLogicalClock> {
  @Override
  public SystemLogicalClock get() {
    return newInstance();
  }

  public static SystemLogicalClock_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static SystemLogicalClock newInstance() {
    return new SystemLogicalClock();
  }

  private static final class InstanceHolder {
    static final SystemLogicalClock_Factory INSTANCE = new SystemLogicalClock_Factory();
  }
}
