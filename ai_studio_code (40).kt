package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.audio.DanaFeedbackManager
import com.example.data.local.DanaDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.data.model.DanaMood
import com.example.data.repository.DanaRepository
import com.example.ui.components.DanaBottomBar
import com.example.ui.components.DanaMascot
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearningPathScreen
import com.example.ui.screens.LessonScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.DanaParrotTheme
import com.example.ui.theme.DeepBlack
import com.example.ui.viewmodel.LessonViewModel
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private lateinit var feedbackManager: DanaFeedbackManager
    private lateinit var repository: DanaRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = DanaDatabase.getInstance(applicationContext)
        val prefs = UserPreferencesDataStore(applicationContext)
        repository = DanaRepository(db.danaDao(), prefs)
        feedbackManager = DanaFeedbackManager(applicationContext)

        setContent {
            val mainViewModel: MainViewModel = viewModel(
                factory = MainViewModel.Factory(repository, feedbackManager)
            )
            val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()

            DanaParrotTheme(
                darkTheme = uiState.preferences.darkModeEnabled,
                textScale = uiState.preferences.textSizeScale,
            ) {
                if (!uiState.isReady) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(DeepBlack),
                        contentAlignment = Alignment.Center,
                    ) {
                        DanaMascot(mood = DanaMood.HAPPY, size = 140.dp)
                    }
                } else {
                    DanaParrotApp(
                        mainViewModel = mainViewModel,
                        repository = repository,
                        feedbackManager = feedbackManager,
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::feedbackManager.isInitialized) {
            feedbackManager.release()
        }
    }
}

@Composable
private fun DanaParrotApp(
    mainViewModel: MainViewModel,
    repository: DanaRepository,
    feedbackManager: DanaFeedbackManager,
) {
    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "home"

    if (!uiState.preferences.onboardingCompleted) {
        OnboardingScreen(
            onFinish = { mainViewModel.completeOnboarding() },
        )
        return
    }

    val topLevelRoutes = setOf("home", "path", "practice", "rewards", "profile")
    val showBottomBar = currentRoute in topLevelRoutes

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                DanaBottomBar(
                    currentRoute = currentRoute,
                    onSelectTab = { route ->
                        if (route != currentRoute) {
                            mainViewModel.playTap()
                            navController.navigate(route) {
                                popUpTo("home") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            composable("home") {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets(0, 0, 0, 0)),
                ) {
                    HomeScreen(
                        uiState = uiState,
                        onContinueLesson = { lessonId ->
                            mainViewModel.playTap()
                            navController.navigate("lesson/$lessonId")
                        },
                        onOpenPath = {
                            navController.navigate("path") {
                                popUpTo("home") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenSettings = {
                            mainViewModel.playTap()
                            navController.navigate("settings")
                        },
                        onOpenRewards = {
                            navController.navigate("rewards") {
                                popUpTo("home") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        modifier = Modifier.windowInsetsPadding(WindowInsets(0, 0, 0, 0)).padding(top = 0.dp)
                            .let { m ->
                                m.windowInsetsPadding(androidx.compose.foundation.layout.WindowInsets.safeDrawing.onlyTop())
                            },
                    )
                }
            }

            composable("path") {
                LearningPathScreen(
                    uiState = uiState,
                    onStartLesson = { lessonId ->
                        mainViewModel.playTap()
                        navController.navigate("lesson/$lessonId")
                    },
                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.onlyTop()),
                )
            }

            composable("practice") {
                PracticeScreen(
                    uiState = uiState,
                    onStartPractice = { mode ->
                        mainViewModel.playTap()
                        navController.navigate("practice_session/${mode.routeKey}")
                    },
                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.onlyTop()),
                )
            }

            composable("rewards") {
                RewardsScreen(
                    uiState = uiState,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.onlyTop()),
                )
            }

            composable("profile") {
                ProfileScreen(
                    uiState = uiState,
                    onOpenSettings = {
                        mainViewModel.playTap()
                        navController.navigate("settings")
                    },
                    onOpenRewards = {
                        navController.navigate("rewards") {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.onlyTop()),
                )
            }

            composable("settings") {
                SettingsScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onSoundToggle = mainViewModel::setSoundEnabled,
                    onMusicToggle = mainViewModel::setMusicEnabled,
                    onVibrationToggle = mainViewModel::setVibrationEnabled,
                    onDarkModeToggle = mainViewModel::setDarkModeEnabled,
                    onDailyGoalSelect = mainViewModel::setDailyGoalMinutes,
                    onTextSizeSelect = mainViewModel::setTextSizeScale,
                    onResetProgress = {
                        mainViewModel.resetAllProgress()
                        navController.popBackStack("home", inclusive = false)
                    },
                )
            }

            composable(
                route = "lesson/{lessonId}",
                arguments = listOf(navArgument("lessonId") { type = NavType.IntType }),
            ) { entry ->
                val lessonId = entry.arguments?.getInt("lessonId") ?: 1
                val lessonViewModel: LessonViewModel = viewModel(
                    key = "lesson_$lessonId",
                    factory = LessonViewModel.Factory(
                        repository = repository,
                        feedbackManager = feedbackManager,
                        lessonId = lessonId,
                        practiceModeKey = null,
                        maxUnlockedLessonId = uiState.stats.currentLessonId,
                    ),
                )
                LessonScreen(
                    viewModel = lessonViewModel,
                    soundEnabled = uiState.preferences.soundEnabled,
                    onToggleSound = { mainViewModel.setSoundEnabled(!uiState.preferences.soundEnabled) },
                    onExit = { navController.popBackStack() },
                    onNextLesson = { nextId ->
                        navController.navigate("lesson/$nextId") {
                            popUpTo("lesson/{lessonId}") { inclusive = true }
                        }
                    },
                )
            }

            composable(
                route = "practice_session/{mode}",
                arguments = listOf(navArgument("mode") { type = NavType.StringType }),
            ) { entry ->
                val modeKey = entry.arguments?.getString("mode") ?: "quick"
                val lessonViewModel: LessonViewModel = viewModel(
                    key = "practice_$modeKey",
                    factory = LessonViewModel.Factory(
                        repository = repository,
                        feedbackManager = feedbackManager,
                        lessonId = -1,
                        practiceModeKey = modeKey,
                        maxUnlockedLessonId = uiState.stats.currentLessonId,
                    ),
                )
                LessonScreen(
                    viewModel = lessonViewModel,
                    soundEnabled = uiState.preferences.soundEnabled,
                    onToggleSound = { mainViewModel.setSoundEnabled(!uiState.preferences.soundEnabled) },
                    onExit = { navController.popBackStack() },
                    onNextLesson = { navController.popBackStack() },
                )
            }
        }
    }
}

@Composable
private fun WindowInsets.onlyTop(): WindowInsets {
    return androidx.compose.foundation.layout.WindowInsets.safeDrawing
        .let {
            androidx.compose.foundation.layout.WindowInsets(
                top = it.getTop(androidx.compose.ui.platform.LocalDensity.current),
            )
        }
}