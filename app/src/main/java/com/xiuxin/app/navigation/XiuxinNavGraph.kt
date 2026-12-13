package com.xiuxin.app.navigation

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.xiuxin.app.core.notification.XiuxinNotificationManager
import com.xiuxin.app.core.theme.LocalXiuxinColors
import com.xiuxin.app.domain.model.SosSource
import com.xiuxin.app.feature.badge.BadgeScreen
import com.xiuxin.app.feature.cbt.*
import com.xiuxin.app.feature.checkin.CheckInScreen
import com.xiuxin.app.feature.home.HomeScreen
import com.xiuxin.app.feature.journal.JournalScreen
import com.xiuxin.app.feature.mindfulness.MindfulnessScreen
import com.xiuxin.app.feature.onboarding.OnboardingScreen
import com.xiuxin.app.feature.relapse.RelapseScreen
import com.xiuxin.app.feature.report.ReportScreen
import com.xiuxin.app.feature.settings.SettingsScreen
import com.xiuxin.app.feature.sos.SosScreen

object Routes {
    const val HOME = "home"
    const val CBT_HUB = "cbt_hub"
    const val REPORT = "report"
    const val SETTINGS = "settings"

    const val ONBOARDING = "onboarding"
    const val CHECKIN = "checkin"
    const val SOS = "sos/{source}"
    const val RELAPSE = "relapse"
    const val MINDFULNESS = "mindfulness"
    const val JOURNAL = "journal"
    const val BADGES = "badges"

    const val CBT_THOUGHT = "cbt_thought"
    const val CBT_RISK = "cbt_risk"
    const val CBT_PLANS = "cbt_plans?prefill={prefill}"
    const val CBT_REPLACE = "cbt_replace"
    const val CBT_LETTER = "cbt_letter"
    const val VALUES_PROS_CONS = "values_pros_cons"

    fun sosRoute(source: SosSource) = "sos/${source.name}"
    fun plansRoute(prefill: String = "") = "cbt_plans?prefill=${Uri.encode(prefill)}"
}

private data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val BOTTOM_TABS = listOf(
    BottomNavItem(Routes.HOME, "修行", Icons.Default.AutoAwesome),
    BottomNavItem(Routes.CBT_HUB, "修法", Icons.Default.Psychology),
    BottomNavItem(Routes.REPORT, "观照", Icons.Default.Analytics),
    BottomNavItem(Routes.SETTINGS, "我的", Icons.Default.Settings)
)

@Composable
fun XiuxinRootNav(
    onboardingCompleted: Boolean,
    pendingGuardSos: Boolean,
    pendingDirectSos: Boolean,
    pendingNavRoute: String?,
    onConsumedLaunchAction: () -> Unit,
    navController: NavHostController = rememberNavController()
) {
    val colors = LocalXiuxinColors.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val startDestination = remember(onboardingCompleted) {
        if (onboardingCompleted) Routes.HOME else Routes.ONBOARDING
    }

    LaunchedEffect(pendingGuardSos, pendingDirectSos, pendingNavRoute) {
        if (pendingGuardSos) {
            navController.navigate(Routes.sosRoute(SosSource.ACCESSIBILITY_GUARD)) {
                launchSingleTop = true
            }
            onConsumedLaunchAction()
        } else if (pendingDirectSos) {
            navController.navigate(Routes.sosRoute(SosSource.HOME_BUTTON)) {
                launchSingleTop = true
            }
            onConsumedLaunchAction()
        } else if (!pendingNavRoute.isNullOrBlank()) {
            val target = when (pendingNavRoute) {
                XiuxinNotificationManager.ROUTE_CHECKIN -> Routes.CHECKIN
                XiuxinNotificationManager.ROUTE_PLANS -> Routes.plansRoute()
                XiuxinNotificationManager.ROUTE_REPORT -> Routes.REPORT
                else -> Routes.HOME
            }
            navController.navigate(target) { launchSingleTop = true }
            onConsumedLaunchAction()
        }
    }

    val showBottomBar = currentRoute in BOTTOM_TABS.map { it.route }

    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = colors.surface) {
                    BOTTOM_TABS.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = colors.primary,
                                selectedTextColor = colors.primary,
                                unselectedIconColor = colors.textSecondary,
                                unselectedTextColor = colors.textSecondary,
                                indicatorColor = colors.surfaceElevated
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onOpenSos = { navController.navigate(Routes.sosRoute(SosSource.HOME_BUTTON)) },
                    onOpenCheckIn = { navController.navigate(Routes.CHECKIN) },
                    onOpenRelapse = { navController.navigate(Routes.RELAPSE) },
                    onOpenMindfulness = { navController.navigate(Routes.MINDFULNESS) },
                    onOpenJournal = { navController.navigate(Routes.JOURNAL) }
                )
            }

            composable(Routes.CBT_HUB) {
                CbtHubScreen(
                    onOpenThoughtRecord = { navController.navigate(Routes.CBT_THOUGHT) },
                    onOpenRiskMap = { navController.navigate(Routes.CBT_RISK) },
                    onOpenPlans = { navController.navigate(Routes.plansRoute()) },
                    onOpenReplacements = { navController.navigate(Routes.CBT_REPLACE) },
                    onOpenLetters = { navController.navigate(Routes.CBT_LETTER) },
                    onOpenMindfulness = { navController.navigate(Routes.MINDFULNESS) },
                    onOpenJournal = { navController.navigate(Routes.JOURNAL) },
                    onOpenValuesProsCons = { navController.navigate(Routes.VALUES_PROS_CONS) }
                )
            }

            composable(Routes.REPORT) {
                ReportScreen(
                    onOpenBadges = { navController.navigate(Routes.BADGES) },
                    onCreatePlanForSlot = { slot -> navController.navigate(Routes.plansRoute(slot)) }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    onOpenOnboarding = { navController.navigate(Routes.ONBOARDING) },
                    onOpenValuesProsCons = { navController.navigate(Routes.VALUES_PROS_CONS) }
                )
            }

            composable(Routes.ONBOARDING) {
                OnboardingScreen(
                    onFinished = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.CHECKIN) {
                CheckInScreen(onBack = { navController.popBackStack() })
            }

            composable(
                route = Routes.SOS,
                arguments = listOf(navArgument("source") { type = NavType.StringType })
            ) { backStackEntry ->
                val rawSource = backStackEntry.arguments?.getString("source")
                val source = runCatching { SosSource.valueOf(rawSource.orEmpty()) }
                    .getOrDefault(SosSource.HOME_BUTTON)
                SosScreen(
                    source = source,
                    onClose = { navController.popBackStack() },
                    onRelapseClick = {
                        navController.navigate(Routes.RELAPSE) {
                            popUpTo(Routes.HOME)
                        }
                    }
                )
            }

            composable(Routes.RELAPSE) {
                RelapseScreen(
                    onFinished = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.MINDFULNESS) {
                MindfulnessScreen(onBack = { navController.popBackStack() })
            }

            composable(Routes.JOURNAL) {
                JournalScreen(onBack = { navController.popBackStack() })
            }

            composable(Routes.BADGES) {
                BadgeScreen(onBack = { navController.popBackStack() })
            }

            composable(Routes.CBT_THOUGHT) {
                ThoughtRecordScreen(onBack = { navController.popBackStack() })
            }

            composable(Routes.CBT_RISK) {
                RiskMapScreen(onBack = { navController.popBackStack() })
            }

            composable(
                route = Routes.CBT_PLANS,
                arguments = listOf(navArgument("prefill") {
                    type = NavType.StringType
                    defaultValue = ""
                })
            ) { entry ->
                val prefill = entry.arguments?.getString("prefill").orEmpty()
                IfThenPlanScreen(prefillIfText = prefill, onBack = { navController.popBackStack() })
            }

            composable(Routes.CBT_REPLACE) {
                ReplacementScreen(onBack = { navController.popBackStack() })
            }

            composable(Routes.CBT_LETTER) {
                FutureLetterScreen(onBack = { navController.popBackStack() })
            }

            composable(Routes.VALUES_PROS_CONS) {
                ValuesProsConsScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
