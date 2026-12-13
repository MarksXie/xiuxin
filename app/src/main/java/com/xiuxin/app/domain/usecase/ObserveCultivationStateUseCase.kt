package com.xiuxin.app.domain.usecase

import com.xiuxin.app.domain.model.CultivationState
import com.xiuxin.app.domain.model.HealingStatus
import com.xiuxin.app.domain.repository.CultivationRepository
import com.xiuxin.app.domain.repository.DomainSettingsGateway
import com.xiuxin.app.domain.rules.CrackAndHealingRules
import com.xiuxin.app.domain.rules.RealmRules
import com.xiuxin.app.domain.rules.StreakRules
import com.xiuxin.app.domain.time.LogicalClock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveCultivationStateUseCase(
    private val repo: CultivationRepository,
    private val settings: DomainSettingsGateway,
    private val clock: LogicalClock
) {
    operator fun invoke(): Flow<CultivationState> {
        return combine(
            repo.observeXpEvents(),
            repo.observeRelapses(),
            repo.observeActiveCracks(),
            repo.observeLatestHealing(),
            repo.observeCheckIns()
        ) { xpEvents, relapses, cracks, latestHealing, checkIns ->
            val now = clock.nowMillis()
            val snap = settings.getSnapshot()
            val totalXp = xpEvents.sumOf { it.amount }.coerceAtLeast(0)
            val level = RealmRules.levelForXp(totalXp)
            val nextLevel = RealmRules.nextLevel(level)
            val progress = RealmRules.progressInLevel(totalXp)
            val latestRelapse = relapses.maxByOrNull { it.occurredAt }
            val streakDays = StreakRules.calculateStreakDays(
                clock = clock,
                firstStartMillis = snap.firstInstallMillis,
                latestRelapseMillis = latestRelapse?.occurredAt
            )
            val activeCracksCount = CrackAndHealingRules.filterActiveCracks(cracks, now).size
            val syncedHealing = CrackAndHealingRules.syncHealing(latestHealing, now)
                ?.takeIf { it.status == HealingStatus.ACTIVE }
            val today = clock.currentLogicalDate().toString()
            val checkedInToday = checkIns.any { it.logicalDate == today }

            CultivationState(
                totalXp = totalXp,
                level = level,
                nextLevel = nextLevel,
                levelProgress = progress,
                streakDays = streakDays,
                activeCracksCount = activeCracksCount,
                healingSession = syncedHealing,
                checkedInToday = checkedInToday
            )
        }
    }
}
