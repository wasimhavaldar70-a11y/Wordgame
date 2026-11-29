package com.example.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.MysteryChestDialog
import com.example.ui.components.RankUpDialog
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LevelSelectionScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileAndSettingsScreen
import com.example.ui.screens.RewardsAndMissionsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StoreScreen
import com.example.ui.screens.WorldMapScreen
import com.example.ui.theme.CandyIndigo
import com.example.ui.theme.InkDeep
import com.example.ui.theme.WordHuntTheme
import com.example.viewmodel.AppViewModel
import com.example.viewmodel.GameplayViewModel

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val WORLDS = "worlds"
    const val LEVELS = "levels/{worldId}"
    const val GAMEPLAY = "gameplay/{mode}/{param}"
    const val REWARDS = "rewards"
    const val LEADERBOARD = "leaderboard"
    const val PROFILE = "profile"
    const val STORE = "store"

    fun levelsRoute(worldId: Int) = "levels/$worldId"
    fun gameplayRoute(mode: String, param: Int) = "gameplay/$mode/$param"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun WordHuntApp(
    appViewModel: AppViewModel = viewModel()
) {
    val uiState by appViewModel.uiState.collectAsStateWithLifecycle()
    val toastMessage by appViewModel.toastMessage.collectAsStateWithLifecycle()
    val chestReward by appViewModel.chestRewardEvent.collectAsStateWithLifecycle()
    val rankUp by appViewModel.rankUpEvent.collectAsStateWithLifecycle()
    val remoteLeaderboard by appViewModel.remoteLeaderboard.collectAsStateWithLifecycle()
    val isAuthBusy by appViewModel.isAuthBusy.collectAsStateWithLifecycle()

    val gameplayViewModel = remember(appViewModel) {
        GameplayViewModel(
            repository = appViewModel.repository,
            soundEngine = appViewModel.soundEngine,
            onRankUp = { newRank -> appViewModel.notifyRankUp(newRank) }
        )
    }
    val gameplayState by gameplayViewModel.state.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            appViewModel.clearToast()
        }
    }

    val bottomTabs = remember {
        listOf(
            BottomTab(Routes.HOME, "Home", Icons.Rounded.Home),
            BottomTab(Routes.WORLDS, "Worlds", Icons.Rounded.Explore),
            BottomTab(Routes.REWARDS, "Quests", Icons.Rounded.CardGiftcard),
            BottomTab(Routes.LEADERBOARD, "Ranks", Icons.Rounded.Leaderboard),
            BottomTab(Routes.PROFILE, "Profile", Icons.Rounded.Person)
        )
    }
    val showBottomBar = currentRoute in bottomTabs.map { it.route }

    fun navigateToBottomTab(route: String) {
        if (currentRoute == route) return
        if (route == Routes.HOME) {
            val popped = navController.popBackStack(Routes.HOME, inclusive = false)
            if (!popped) {
                navController.navigate(Routes.HOME) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        } else {
            navController.navigate(route) {
                popUpTo(Routes.HOME) {
                    inclusive = false
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    WordHuntTheme(darkTheme = uiState.settings.darkTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = Routes.SPLASH
            ) {
                composable(Routes.SPLASH) {
                    SplashScreen(
                        isLoaded = uiState.isLoaded,
                        hasCompletedOnboarding = uiState.profile.hasCompletedOnboarding,
                        onNavigateToOnboarding = {
                            navController.navigate(Routes.ONBOARDING) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        },
                        onNavigateToHome = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.ONBOARDING) {
                    OnboardingScreen(
                        onFinish = { name, avatar ->
                            appViewModel.completeOnboarding(name, avatar)
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.HOME) {
                    HomeScreen(
                        uiState = uiState,
                        onPlayCampaignLevel = { lvl ->
                            gameplayViewModel.startCampaignLevel(lvl)
                            navController.navigate(Routes.gameplayRoute("CAMPAIGN", lvl))
                        },
                        onPlayDailyMystery = {
                            gameplayViewModel.startDailyMystery()
                            navController.navigate(Routes.gameplayRoute("DAILY", 0))
                        },
                        onPlayWordRush = { seconds ->
                            gameplayViewModel.startWordRush(seconds)
                            navController.navigate(Routes.gameplayRoute("RUSH", seconds))
                        },
                        onPlayBossChallenge = {
                            gameplayViewModel.startBossChallenge(1)
                            navController.navigate(Routes.gameplayRoute("BOSS", 1))
                        },
                        onOpenMysteryChest = { appViewModel.openMysteryChest() },
                        onNavigateToWorlds = { navigateToBottomTab(Routes.WORLDS) },
                        onNavigateToRewards = { navigateToBottomTab(Routes.REWARDS) },
                        onNavigateToStore = { navController.navigate(Routes.STORE) },
                        onNavigateToRankDetails = { navigateToBottomTab(Routes.LEADERBOARD) }
                    )
                }

                composable(Routes.WORLDS) {
                    WorldMapScreen(
                        uiState = uiState,
                        onSelectWorld = { worldId ->
                            navController.navigate(Routes.levelsRoute(worldId))
                        }
                    )
                }

                composable(
                    route = Routes.LEVELS,
                    arguments = listOf(navArgument("worldId") { type = NavType.IntType })
                ) { entry ->
                    val worldId = entry.arguments?.getInt("worldId") ?: 1
                    LevelSelectionScreen(
                        worldId = worldId,
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onSelectLevel = { lvl ->
                            gameplayViewModel.startCampaignLevel(lvl)
                            navController.navigate(Routes.gameplayRoute("CAMPAIGN", lvl))
                        }
                    )
                }

                composable(
                    route = Routes.GAMEPLAY,
                    arguments = listOf(
                        navArgument("mode") { type = NavType.StringType },
                        navArgument("param") { type = NavType.IntType }
                    )
                ) {
                    GameplayScreen(
                        appState = uiState,
                        gameState = gameplayState,
                        onBack = { navController.popBackStack() },
                        onGoHome = { navigateToBottomTab(Routes.HOME) },
                        onTogglePause = { gameplayViewModel.togglePause(it) },
                        onRestart = { gameplayViewModel.restartCurrentLevel() },
                        onNextLevel = { nextLvl -> gameplayViewModel.startCampaignLevel(nextLvl) },
                        onRequestHint = { hintType ->
                            gameplayViewModel.requestHint(hintType) {
                                appViewModel.showToast("Need more Hints or Coins! Visit the Hint Shop.")
                            }
                        },
                        onDismissTutorial = { gameplayViewModel.dismissTutorialBanner() },
                        onDragStart = { gameplayViewModel.onDragStart(it) },
                        onDragMove = { gameplayViewModel.onDragMove(it) },
                        onDragEnd = { gameplayViewModel.onDragEnd() },
                        onDragCancel = { gameplayViewModel.onDragCancel() },
                        onOpenStore = { navController.navigate(Routes.STORE) }
                    )
                }

                composable(Routes.REWARDS) {
                    RewardsAndMissionsScreen(
                        uiState = uiState,
                        onClaimDailyReward = { appViewModel.claimDailyReward() },
                        onClaimMission = { appViewModel.claimMission(it) },
                        onClaimAchievement = { appViewModel.claimAchievement(it) }
                    )
                }

                composable(Routes.LEADERBOARD) {
                    LeaderboardScreen(
                        uiState = uiState,
                        remoteEntries = remoteLeaderboard,
                        onRefreshScope = { appViewModel.refreshLeaderboard(it) }
                    )
                }

                composable(Routes.PROFILE) {
                    ProfileAndSettingsScreen(
                        uiState = uiState,
                        isAuthBusy = isAuthBusy,
                        onUpdateIdentity = { name, avatar -> appViewModel.updateProfileIdentity(name, avatar) },
                        onToggleSound = { appViewModel.toggleSound(it) },
                        onToggleMusic = { appViewModel.toggleMusic(it) },
                        onToggleHaptics = { appViewModel.toggleHaptics(it) },
                        onToggleReducedMotion = { appViewModel.toggleReducedMotion(it) },
                        onToggleDarkTheme = { appViewModel.toggleDarkTheme(it) },
                        onSignInSupabase = { e, p -> appViewModel.signInSupabase(e, p) },
                        onSignUpSupabase = { e, p -> appViewModel.signUpSupabase(e, p) },
                        onSignOutSupabase = { appViewModel.signOutSupabase() },
                        onSyncNow = { appViewModel.syncNow() }
                    )
                }

                composable(Routes.STORE) {
                    StoreScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onBuyHintPack = { hints, coins -> appViewModel.buyHintPack(hints, coins) },
                        onRefillLives = { appViewModel.refillLives() },
                        onSelectOrUnlockTheme = { appViewModel.selectOrUnlockTheme(it) }
                    )
                }
            }

            // Floating Playful Bottom Navigation Bar (respects WindowInsets.navigationBars)
            if (showBottomBar) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White.copy(alpha = 0.96f),
                    border = BorderStroke(2.dp, Color.White),
                    shadowElevation = 14.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            Surface(
                                onClick = { navigateToBottomTab(tab.route) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("nav_tab_${tab.route}"),
                                shape = RoundedCornerShape(20.dp),
                                color = if (selected) CandyIndigo else Color.Transparent
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                        tint = if (selected) Color.White else InkDeep.copy(alpha = 0.6f),
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = if (selected) Color.White else InkDeep.copy(alpha = 0.65f),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Floating Toast Snackbar
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = if (showBottomBar) 88.dp else 18.dp, start = 16.dp, end = 16.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(18.dp),
                    containerColor = InkDeep,
                    contentColor = Color.White
                )
            }

            // Global Mystery Chest Celebration Dialog
            chestReward?.let { reward ->
                MysteryChestDialog(
                    reward = reward,
                    onDismiss = { appViewModel.dismissChestDialog() }
                )
            }

            // Global Rank-Up Celebration Dialog
            rankUp?.let { rank ->
                RankUpDialog(
                    rank = rank,
                    onDismiss = { appViewModel.dismissRankUpDialog() }
                )
            }
        }
    }
}
