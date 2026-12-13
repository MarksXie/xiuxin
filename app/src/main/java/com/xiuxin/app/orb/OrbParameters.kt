package com.xiuxin.app.orb

import androidx.compose.ui.graphics.Color
import com.xiuxin.app.core.theme.ThemeMode
import com.xiuxin.app.domain.model.CultivationLevel
import com.xiuxin.app.domain.model.Realm

data class OrbVisualParams(
    val coreColor: Color,
    val secondaryColor: Color,
    val rimColor: Color,
    val auraAlpha: Float,
    val auraRadiusFactor: Float,
    val particleCount: Int,
    val condensation: Float, // 0.35..1.0，炼气九层渐凝实
    val brightness: Float
)

object OrbParameters {
    fun resolve(level: CultivationLevel, themeMode: ThemeMode): OrbVisualParams {
        val stageProgress = when (level.realm) {
            Realm.QI_REFINING -> (level.stageIndex + 1) / 9f
            Realm.ASCENSION -> 1f
            else -> (level.stageIndex + 1) / 4f
        }

        val condensation = if (level.realm == Realm.QI_REFINING) {
            0.35f + stageProgress * 0.55f
        } else {
            0.95f
        }

        val brightness = 0.72f + stageProgress * 0.28f
        val auraRadiusFactor = 1.18f + stageProgress * 0.22f
        val particleCount = (18 + level.index * 2).coerceAtMost(96)

        return if (themeMode == ThemeMode.STARRY) {
            val (core, sec, rim) = when (level.realm) {
                Realm.QI_REFINING -> Triple(Color(0xFF4CC9F0), Color(0xFF2B6CB0), Color(0xFF80FFDB))
                Realm.FOUNDATION -> Triple(Color(0xFFA8F9FF), Color(0xFF48CAE4), Color(0xFFE0FBFC))
                Realm.GOLDEN_CORE -> Triple(Color(0xFFFFD166), Color(0xFF4CC9F0), Color(0xFFFFF3B0))
                Realm.NASCENT_SOUL -> Triple(Color(0xFFFFCA3A), Color(0xFFFF9F1C), Color(0xFFFFE599))
                Realm.SOUL_FORMATION -> Triple(Color(0xFF90E0EF), Color(0xFF7209B7), Color(0xFFE9C46A))
                Realm.VOID_REFINING -> Triple(Color(0xFFB388EB), Color(0xFF6930C3), Color(0xFFE0AAFF))
                Realm.BODY_INTEGRATION -> Triple(Color(0xFF48BFE3), Color(0xFFFFD166), Color(0xFFFFFFFF))
                Realm.MAHAYANA -> Triple(Color(0xFF80FFDB), Color(0xFF9D4EDD), Color(0xFFFFD166))
                Realm.TRIBULATION -> Triple(Color(0xFF9D4EDD), Color(0xFF5A189A), Color(0xFFE0AAFF))
                Realm.ASCENSION -> Triple(Color(0xFFCAF0F8), Color(0xFFFFD166), Color(0xFF9D4EDD))
            }
            OrbVisualParams(
                coreColor = core,
                secondaryColor = sec,
                rimColor = rim,
                auraAlpha = 0.28f + stageProgress * 0.24f,
                auraRadiusFactor = auraRadiusFactor,
                particleCount = particleCount,
                condensation = condensation,
                brightness = brightness
            )
        } else {
            val (core, sec, rim) = when (level.realm) {
                Realm.QI_REFINING -> Triple(Color(0xFF788585), Color(0xFFB8C0BE), Color(0xFF525B5A))
                Realm.FOUNDATION -> Triple(Color(0xFF36454F), Color(0xFF6B7B8C), Color(0xFF1F272B))
                Realm.GOLDEN_CORE -> Triple(Color(0xFF242423), Color(0xFFD4AF37), Color(0xFFF3C65F))
                Realm.NASCENT_SOUL -> Triple(Color(0xFFB23A2E), Color(0xFF2B2D42), Color(0xFFE07A5F))
                Realm.SOUL_FORMATION -> Triple(Color(0xFF2F3E46), Color(0xFF52796F), Color(0xFFCAD2C5))
                Realm.VOID_REFINING -> Triple(Color(0xFF6C757D), Color(0xFFADB5BD), Color(0xFF343A40))
                Realm.BODY_INTEGRATION -> Triple(Color(0xFF1B1B1E), Color(0xFFF8F9FA), Color(0xFF6C757D))
                Realm.MAHAYANA -> Triple(Color(0xFF2B2D42), Color(0xFF8D99AE), Color(0xFFD4AF37))
                Realm.TRIBULATION -> Triple(Color(0xFF2B2D42), Color(0xFFC0392B), Color(0xFFE74C3C))
                Realm.ASCENSION -> Triple(Color(0xFF1F2421), Color(0xFFD4AF37), Color(0xFF8D99AE))
            }
            OrbVisualParams(
                coreColor = core,
                secondaryColor = sec,
                rimColor = rim,
                auraAlpha = 0.22f + stageProgress * 0.22f,
                auraRadiusFactor = auraRadiusFactor,
                particleCount = particleCount,
                condensation = condensation,
                brightness = brightness
            )
        }
    }
}
