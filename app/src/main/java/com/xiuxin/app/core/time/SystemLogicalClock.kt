package com.xiuxin.app.core.time

import com.xiuxin.app.domain.time.LogicalClock
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SystemLogicalClock @Inject constructor() : LogicalClock {
    override fun nowMillis(): Long = System.currentTimeMillis()
    override fun zoneId(): ZoneId = ZoneId.systemDefault()
}
