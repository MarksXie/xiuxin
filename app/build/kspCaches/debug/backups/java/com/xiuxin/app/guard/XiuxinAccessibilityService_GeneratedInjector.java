package com.xiuxin.app.guard;

import dagger.hilt.InstallIn;
import dagger.hilt.android.components.ServiceComponent;
import dagger.hilt.codegen.OriginatingElement;
import dagger.hilt.internal.GeneratedEntryPoint;
import javax.annotation.processing.Generated;

@OriginatingElement(
    topLevelClass = XiuxinAccessibilityService.class
)
@GeneratedEntryPoint
@InstallIn(ServiceComponent.class)
@Generated("dagger.hilt.android.processor.internal.androidentrypoint.InjectorEntryPointGenerator")
public interface XiuxinAccessibilityService_GeneratedInjector {
  void injectXiuxinAccessibilityService(XiuxinAccessibilityService xiuxinAccessibilityService);
}
