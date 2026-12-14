package com.xiuxin.app.domain.usecase

import com.xiuxin.app.domain.model.*
import com.xiuxin.app.domain.repository.CultivationRepository
import com.xiuxin.app.domain.repository.DomainSettingsGateway
import com.xiuxin.app.domain.rules.CrackAndHealingRules
import com.xiuxin.app.domain.rules.RealmRules
import com.xiuxin.app.domain.rules.StreakRules
import com.xiuxin.app.domain.time.LogicalClock
import com.xiuxin.app.domain.time.TimeTickSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveCultivationStateUseCase(
    private val repo: CultivationRepository,
    private val settings: DomainSettingsGateway,
    private val clock: LogicalClock,
    private val timeTickSource: TimeTickSource
) {
    private data class DbSnapshot(
        val xpEvents: List<XpEvent>,
        val relapses: List<Relapse>,
        val cracks: List<Crack>,
        val latestHealing: HealingSession?,
        val checkIns: List<CheckIn>
    )

    operator fun invoke(): Flow<CultivationState> {
        val dbFlow = combine(
            repo.observeXpEvents(),
            repo.observeRelapses(),
            repo.observeActiveCracks(),
            repo.observeLatestHealing(),
            repo.observeCheckIns()
        ) { xpEvents, relapses, cracks, latestHealing, checkIns ->
            DbSnapshot(xpEvents, relapses, cracks, latestHealing, checkIns)
        }

        return combine(dbFlow, timeTickSource.ticks) { db, _ ->
            val now = clock.nowMillis()
            val snap = settings.getSnapshot()
            val totalXp = db.xpEvents.sumOf { it.amount }.coerceAtLeast(0)
            val level = RealmRules.levelForXp(totalXp)
            val nextLevel = RealmRules.nextLevel(level)
            val progress = RealmRules.progressInLevel(totalXp)
            val latestRelapse = db.relapses.maxByOrNull { it.occurredAt }
            val streakDays = StreakRules.calculateStreakDays(
                clock = clock,
                firstStartMillis = snap.firstInstallMillis,
                latestRelapseMillis = latestRelapse?.occurredAt
            )
            val activeCracksCount = CrackAndHealingRules.filterActiveCracks(db.cracks, now).size
            val syncedHealing = CrackAndHealingRules.syncHealing(db.latestHealing, now)
                ?.takeIf { it.status == HealingStatus.ACTIVE }
            val today = clock.currentLogicalDate().toString()
            val checkedInToday = db.checkIns.any { it.logicalDate == today }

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
