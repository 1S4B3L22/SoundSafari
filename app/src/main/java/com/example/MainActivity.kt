package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.SafariContent
import com.example.ui.screens.CharacterIntroScreen
import com.example.ui.screens.ConsonantBLessonScreen
import com.example.ui.screens.ConsonantCLessonScreen
import com.example.ui.screens.ConsonantDLessonScreen
import com.example.ui.screens.ConsonantFLessonScreen
import com.example.ui.screens.ConsonantIllustratedCatalog
import com.example.ui.screens.ConsonantIllustratedLessonScreen
import com.example.ui.screens.ConsonantYZLessonScreen
import com.example.ui.screens.ConsonantCanyonScreen
import com.example.ui.screens.ExplorerProfileScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ListeningLagoonScreen
import com.example.ui.screens.LoadingScreen
import com.example.ui.screens.MissionCompleteScreen
import com.example.ui.screens.MissionLevelRouterScreen
import com.example.ui.screens.MyProfileScreen
import com.example.ui.screens.PhonicsLessonScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SafariMapScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SoundHuntScreen
import com.example.ui.screens.SoundMission1Screen
import com.example.ui.screens.SoundMissionMapScreen
import com.example.ui.screens.SoundMissionTemplateScreen
import com.example.ui.screens.StartScreen
import com.example.ui.screens.VowelALessonScreen
import com.example.ui.screens.VowelELessonScreen
import com.example.ui.screens.VowelILessonScreen
import com.example.ui.screens.VowelOLessonScreen
import com.example.ui.screens.VowelULessonScreen
import com.example.ui.screens.VowelValleyScreen
import com.example.ui.theme.SoundSafariTheme
import com.example.ui.viewmodel.MissionReward
import com.example.ui.viewmodel.SafariViewModel
import kotlinx.coroutines.launch

object SafariRoutes {
    const val LOADING = "loading"
    const val START = "start"
    const val PROFILE_CREATE = "profile_create"
    const val CHARACTER_INTRO = "character_intro"
    const val HOME = "home"
    const val SAFARI_MAP = "safari_map"
    const val MY_PROFILE = "my_profile"
    const val PROGRESS = "progress"
    const val SETTINGS = "settings"
    const val VOWEL_VALLEY = "vowel_valley"
    const val VOWEL_LESSON = "vowel_lesson/{letter}"
    const val CONSONANT_CANYON = "consonant_canyon"
    const val CONSONANT_LESSON = "consonant_lesson/{letter}"
    const val SOUND_MISSION = "sound_mission"
    const val SOUND_MISSION_GAME = "sound_mission_game/{missionId}"
    const val LISTENING_LAGOON = "listening_lagoon"
    const val SOUND_HUNT = "sound_hunt"
    const val MISSION_GAME = "mission_game/{levelId}"
    const val MISSION_COMPLETE = "mission_complete"

    fun vowelLesson(letter: String) = "vowel_lesson/$letter"
    fun consonantLesson(letter: String) = "consonant_lesson/$letter"
    fun soundMissionGame(missionId: Int) = "sound_mission_game/$missionId"
    fun missionGame(levelId: Int) = "mission_game/$levelId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SoundSafariRoot()
        }
    }
}

@Composable
fun SoundSafariRoot(
    viewModel: SafariViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pendingCelebration by viewModel.pendingCelebration.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    fun launchMissionComplete(popRoute: String, reward: MissionReward) {
        viewModel.setMissionCelebration(reward)
        navController.navigate(SafariRoutes.MISSION_COMPLETE) {
            popUpTo(popRoute) { inclusive = true }
            launchSingleTop = true
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.startMusicIfEnabled()
                Lifecycle.Event.ON_PAUSE -> viewModel.pauseMusic()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    SoundSafariTheme(darkTheme = uiState.progress.darkMode) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { _ ->
            NavHost(
                navController = navController,
                startDestination = SafariRoutes.LOADING
            ) {
                composable(SafariRoutes.LOADING) {
                    LoadingScreen(
                        onFinished = {
                            navController.navigate(SafariRoutes.START) {
                                popUpTo(SafariRoutes.LOADING) { inclusive = true }
                            }
                        }
                    )
                }

                composable(SafariRoutes.START) {
                    StartScreen(
                        onStartClick = {
                            viewModel.playTap()
                            navController.navigate(SafariRoutes.PROFILE_CREATE)
                        }
                    )
                }

                composable(SafariRoutes.PROFILE_CREATE) {
                    ExplorerProfileScreen(
                        initialName = uiState.progress.childName,
                        initialCharacterIndex = uiState.progress.selectedCharacter,
                        onContinue = { name, charIndex ->
                            viewModel.playTap()
                            viewModel.saveProfile(name, charIndex)
                            navController.navigate(SafariRoutes.CHARACTER_INTRO) {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(SafariRoutes.CHARACTER_INTRO) {
                    CharacterIntroScreen(
                        childName = uiState.progress.childName,
                        characterIndex = uiState.progress.selectedCharacter,
                        onSpeakIntro = { viewModel.speak(it) },
                        onBackToProfile = {
                            navController.navigate(SafariRoutes.PROFILE_CREATE) {
                                popUpTo(SafariRoutes.CHARACTER_INTRO) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onEnterJungle = {
                            viewModel.playSuccess()
                            navController.navigate(SafariRoutes.HOME) {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(SafariRoutes.HOME) {
                    HomeScreen(
                        uiState = uiState,
                        onOpenProfile = {
                            viewModel.playTap()
                            navController.navigate(SafariRoutes.MY_PROFILE)
                        },
                        onOpenMap = {
                            viewModel.playTap()
                            navController.navigate(SafariRoutes.SAFARI_MAP)
                        },
                        onOpenProgress = {
                            viewModel.playTap()
                            navController.navigate(SafariRoutes.PROGRESS)
                        },
                        onOpenSettings = {
                            viewModel.playTap()
                            navController.navigate(SafariRoutes.SETTINGS)
                        },
                        onEditProfile = {
                            viewModel.playTap()
                            navController.navigate(SafariRoutes.PROFILE_CREATE)
                        },
                        onSpeakGreeting = { viewModel.speak(it) }
                    )
                }

                composable(SafariRoutes.SAFARI_MAP) {
                    SafariMapScreen(
                        uiState = uiState,
                        onOpenHome = {
                            viewModel.playTap()
                            navController.navigate(SafariRoutes.HOME) {
                                popUpTo(SafariRoutes.HOME) { inclusive = true }
                            }
                        },
                        onOpenProfile = {
                            viewModel.playTap()
                            navController.navigate(SafariRoutes.MY_PROFILE)
                        },
                        onOpenSettings = {
                            viewModel.playTap()
                            navController.navigate(SafariRoutes.SETTINGS)
                        },
                        onLaunchLevel = { levelId ->
                            viewModel.playTap()
                            when (levelId) {
                                1 -> navController.navigate(SafariRoutes.VOWEL_VALLEY)
                                2 -> navController.navigate(SafariRoutes.CONSONANT_CANYON)
                                3 -> navController.navigate(SafariRoutes.SOUND_MISSION)
                                4 -> navController.navigate(SafariRoutes.LISTENING_LAGOON)
                                5 -> navController.navigate(SafariRoutes.SOUND_HUNT)
                                else -> navController.navigate(SafariRoutes.missionGame(levelId))
                            }
                        }
                    )
                }

                composable(SafariRoutes.MY_PROFILE) {
                    MyProfileScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onOpenSettings = { navController.navigate(SafariRoutes.SETTINGS) },
                        onEditProfile = { navController.navigate(SafariRoutes.PROFILE_CREATE) },
                        onUpdateName = { viewModel.updateChildName(it) },
                        onLaunchLevel = { levelId ->
                            viewModel.playTap()
                            when (levelId) {
                                1 -> navController.navigate(SafariRoutes.VOWEL_VALLEY)
                                2 -> navController.navigate(SafariRoutes.CONSONANT_CANYON)
                                3 -> navController.navigate(SafariRoutes.SOUND_MISSION)
                                4 -> navController.navigate(SafariRoutes.LISTENING_LAGOON)
                                5 -> navController.navigate(SafariRoutes.SOUND_HUNT)
                                else -> navController.navigate(SafariRoutes.missionGame(levelId))
                            }
                        }
                    )
                }

                composable(SafariRoutes.PROGRESS) {
                    ProgressScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onOpenSettings = { navController.navigate(SafariRoutes.SETTINGS) },
                        onEditProfile = { navController.navigate(SafariRoutes.PROFILE_CREATE) },
                        onLaunchLevel = { levelId ->
                            viewModel.playTap()
                            when (levelId) {
                                1 -> navController.navigate(SafariRoutes.VOWEL_VALLEY)
                                2 -> navController.navigate(SafariRoutes.CONSONANT_CANYON)
                                3 -> navController.navigate(SafariRoutes.SOUND_MISSION)
                                4 -> navController.navigate(SafariRoutes.LISTENING_LAGOON)
                                5 -> navController.navigate(SafariRoutes.SOUND_HUNT)
                                else -> navController.navigate(SafariRoutes.missionGame(levelId))
                            }
                        }
                    )
                }

                composable(SafariRoutes.SETTINGS) {
                    SettingsScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onToggleSound = { viewModel.toggleSound() },
                        onToggleMusic = { viewModel.toggleMusic() },
                        onToggleVoice = { viewModel.toggleVoice() },
                        onToggleDarkMode = { viewModel.toggleDarkMode() },
                        onSelectLanguage = { viewModel.setLanguage(it) },
                        onUpdateName = { viewModel.updateChildName(it) },
                        onResetProgress = { viewModel.resetProgress() }
                    )
                }

                composable(SafariRoutes.VOWEL_VALLEY) {
                    VowelValleyScreen(
                        completedVowels = uiState.progress.completedVowels,
                        stars = uiState.progress.stars,
                        coins = uiState.progress.coins,
                        onBack = { navController.popBackStack() },
                        onHome = {
                            viewModel.playTap()
                            navController.navigate(SafariRoutes.HOME) {
                                popUpTo(SafariRoutes.HOME) { inclusive = true }
                            }
                        },
                        onSpeakSound = { viewModel.speak(it) },
                        onStartLesson = { letter ->
                            viewModel.playTap()
                            navController.navigate(SafariRoutes.vowelLesson(letter))
                        }
                    )
                }

                composable(
                    route = SafariRoutes.VOWEL_LESSON,
                    arguments = listOf(navArgument("letter") { type = NavType.StringType })
                ) { entry ->
                    val letter = entry.arguments?.getString("letter") ?: "A"
                    val lesson = SafariContent.getVowel(letter)
                    val onCompleteVowel = {
                        viewModel.completeVowel(letter)
                        val isLastVowel = letter.equals("U", ignoreCase = true)
                        launchMissionComplete(
                            popRoute = SafariRoutes.VOWEL_LESSON,
                            reward = MissionReward(
                                missionTitle = if (isLastVowel) "Vowel Valley Complete!" else "Vowel $letter Complete!",
                                starsEarned = 3,
                                coinsEarned = 10,
                                badgeTitle = if (isLastVowel) "Vowel Master Badge!" else "Vowel Explorer Badge!",
                                badgeEmoji = if (isLastVowel) "🌈" else "🍎",
                                goToMap = isLastVowel
                            )
                        )
                    }
                    when (letter.uppercase()) {
                        "A" -> VowelALessonScreen(
                            lesson = lesson,
                            onBack = { navController.popBackStack() },
                            onSpeak = { viewModel.speak(it) },
                            onPlayTap = { viewModel.playTap() },
                            onPlaySuccess = { viewModel.playSuccess() },
                            onPlayTryAgain = { viewModel.playTryAgain() },
                            onLessonComplete = onCompleteVowel
                        )

                        "E" -> VowelELessonScreen(
                            lesson = lesson,
                            onBack = { navController.popBackStack() },
                            onSpeak = { viewModel.speak(it) },
                            onPlayTap = { viewModel.playTap() },
                            onPlaySuccess = { viewModel.playSuccess() },
                            onPlayTryAgain = { viewModel.playTryAgain() },
                            onLessonComplete = onCompleteVowel
                        )

                        "I" -> VowelILessonScreen(
                            lesson = lesson,
                            onBack = { navController.popBackStack() },
                            onSpeak = { viewModel.speak(it) },
                            onPlayTap = { viewModel.playTap() },
                            onPlaySuccess = { viewModel.playSuccess() },
                            onPlayTryAgain = { viewModel.playTryAgain() },
                            onLessonComplete = onCompleteVowel
                        )

                        "O" -> VowelOLessonScreen(
                            lesson = lesson,
                            onBack = { navController.popBackStack() },
                            onSpeak = { viewModel.speak(it) },
                            onPlayTap = { viewModel.playTap() },
                            onPlaySuccess = { viewModel.playSuccess() },
                            onPlayTryAgain = { viewModel.playTryAgain() },
                            onLessonComplete = onCompleteVowel
                        )

                        "U" -> VowelULessonScreen(
                            lesson = lesson,
                            onBack = { navController.popBackStack() },
                            onSpeak = { viewModel.speak(it) },
                            onPlayTap = { viewModel.playTap() },
                            onPlaySuccess = { viewModel.playSuccess() },
                            onPlayTryAgain = { viewModel.playTryAgain() },
                            onLessonComplete = onCompleteVowel
                        )

                        else -> PhonicsLessonScreen(
                            lesson = lesson,
                            onBack = { navController.popBackStack() },
                            onSpeak = { viewModel.speak(it) },
                            onPlayTap = { viewModel.playTap() },
                            onPlaySuccess = { viewModel.playSuccess() },
                            onPlayTryAgain = { viewModel.playTryAgain() },
                            onLessonComplete = onCompleteVowel
                        )
                    }
                }

                composable(SafariRoutes.CONSONANT_CANYON) {
                    ConsonantCanyonScreen(
                        completedConsonants = uiState.progress.completedConsonants,
                        stars = uiState.progress.stars,
                        coins = uiState.progress.coins,
                        onBack = { navController.popBackStack() },
                        onHome = {
                            viewModel.playTap()
                            navController.navigate(SafariRoutes.HOME) {
                                popUpTo(SafariRoutes.HOME) { inclusive = true }
                            }
                        },
                        onSpeakSound = { viewModel.speak(it) },
                        onStartLesson = { letter ->
                            viewModel.playTap()
                            navController.navigate(SafariRoutes.consonantLesson(letter))
                        }
                    )
                }

                composable(
                    route = SafariRoutes.CONSONANT_LESSON,
                    arguments = listOf(navArgument("letter") { type = NavType.StringType })
                ) { entry ->
                    val letter = entry.arguments?.getString("letter") ?: "B"
                    val lesson = SafariContent.getConsonant(letter)
                    val onCompleteConsonant = {
                        viewModel.completeConsonant(letter)
                        val isLastConsonant = letter.equals("Z", ignoreCase = true)
                        if (isLastConsonant) {
                            launchMissionComplete(
                                popRoute = SafariRoutes.CONSONANT_LESSON,
                                reward = MissionReward(
                                    missionTitle = "Consonant Canyon Complete!",
                                    starsEarned = 3,
                                    coinsEarned = 50,
                                    badgeTitle = "Canyon Master Badge!",
                                    badgeEmoji = "🦁",
                                    goToMap = true
                                )
                            )
                        } else {
                            val poppedToCanyon = navController.popBackStack(
                                SafariRoutes.CONSONANT_CANYON,
                                inclusive = false
                            )
                            if (!poppedToCanyon) {
                                navController.navigate(SafariRoutes.CONSONANT_CANYON) {
                                    popUpTo(SafariRoutes.CONSONANT_LESSON) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        }
                    }
                    when {
                        letter.equals("B", ignoreCase = true) -> {
                            ConsonantBLessonScreen(
                                lesson = lesson,
                                onBack = { navController.popBackStack() },
                                onHome = {
                                    viewModel.playTap()
                                    navController.navigate(SafariRoutes.HOME) {
                                        popUpTo(SafariRoutes.HOME) { inclusive = true }
                                    }
                                },
                                onSpeak = { viewModel.speak(it) },
                                onPlayTap = { viewModel.playTap() },
                                onPlaySuccess = { viewModel.playSuccess() },
                                onPlayTryAgain = { viewModel.playTryAgain() },
                                onLessonComplete = onCompleteConsonant
                            )
                        }
                        letter.equals("C", ignoreCase = true) -> {
                            ConsonantCLessonScreen(
                                lesson = lesson,
                                onBack = { navController.popBackStack() },
                                onHome = {
                                    viewModel.playTap()
                                    navController.navigate(SafariRoutes.HOME) {
                                        popUpTo(SafariRoutes.HOME) { inclusive = true }
                                    }
                                },
                                onSpeak = { viewModel.speak(it) },
                                onPlayTap = { viewModel.playTap() },
                                onPlaySuccess = { viewModel.playSuccess() },
                                onPlayTryAgain = { viewModel.playTryAgain() },
                                onLessonComplete = onCompleteConsonant
                            )
                        }
                        letter.equals("D", ignoreCase = true) -> {
                            ConsonantDLessonScreen(
                                lesson = lesson,
                                onBack = { navController.popBackStack() },
                                onHome = {
                                    viewModel.playTap()
                                    navController.navigate(SafariRoutes.HOME) {
                                        popUpTo(SafariRoutes.HOME) { inclusive = true }
                                    }
                                },
                                onSpeak = { viewModel.speak(it) },
                                onPlayTap = { viewModel.playTap() },
                                onPlaySuccess = { viewModel.playSuccess() },
                                onPlayTryAgain = { viewModel.playTryAgain() },
                                onLessonComplete = onCompleteConsonant
                            )
                        }
                        letter.equals("F", ignoreCase = true) -> {
                            ConsonantFLessonScreen(
                                lesson = lesson,
                                onBack = { navController.popBackStack() },
                                onHome = {
                                    viewModel.playTap()
                                    navController.navigate(SafariRoutes.HOME) {
                                        popUpTo(SafariRoutes.HOME) { inclusive = true }
                                    }
                                },
                                onSpeak = { viewModel.speak(it) },
                                onPlayTap = { viewModel.playTap() },
                                onPlaySuccess = { viewModel.playSuccess() },
                                onPlayTryAgain = { viewModel.playTryAgain() },
                                onLessonComplete = onCompleteConsonant
                            )
                        }
                        letter.equals("Y", ignoreCase = true) || letter.equals("Z", ignoreCase = true) -> {
                            ConsonantYZLessonScreen(
                                letter = letter,
                                lesson = lesson,
                                onBack = { navController.popBackStack() },
                                onHome = {
                                    viewModel.playTap()
                                    navController.navigate(SafariRoutes.HOME) {
                                        popUpTo(SafariRoutes.HOME) { inclusive = true }
                                    }
                                },
                                onSpeak = { viewModel.speak(it) },
                                onPlayTap = { viewModel.playTap() },
                                onPlaySuccess = { viewModel.playSuccess() },
                                onPlayTryAgain = { viewModel.playTryAgain() },
                                onLessonComplete = onCompleteConsonant
                            )
                        }
                        else -> {
                            val illustratedSpec = ConsonantIllustratedCatalog.find(letter)
                            if (illustratedSpec != null) {
                                ConsonantIllustratedLessonScreen(
                                    spec = illustratedSpec,
                                    lesson = lesson,
                                    onBack = { navController.popBackStack() },
                                    onHome = {
                                        viewModel.playTap()
                                        navController.navigate(SafariRoutes.HOME) {
                                            popUpTo(SafariRoutes.HOME) { inclusive = true }
                                        }
                                    },
                                    onSpeak = { viewModel.speak(it) },
                                    onPlayTap = { viewModel.playTap() },
                                    onPlaySuccess = { viewModel.playSuccess() },
                                    onPlayTryAgain = { viewModel.playTryAgain() },
                                    onLessonComplete = onCompleteConsonant
                                )
                            } else {
                                PhonicsLessonScreen(
                                    lesson = lesson,
                                    onBack = { navController.popBackStack() },
                                    onSpeak = { viewModel.speak(it) },
                                    onPlayTap = { viewModel.playTap() },
                                    onPlaySuccess = { viewModel.playSuccess() },
                                    onPlayTryAgain = { viewModel.playTryAgain() },
                                    onLessonComplete = onCompleteConsonant
                                )
                            }
                        }
                    }
                }

                composable(SafariRoutes.SOUND_MISSION) {
                    SoundMissionMapScreen(
                        completedMissions = uiState.progress.completedSoundMissions,
                        stars = uiState.progress.stars,
                        coins = uiState.progress.coins,
                        onBack = { navController.popBackStack() },
                        onHome = {
                            viewModel.playTap()
                            navController.navigate(SafariRoutes.HOME) {
                                popUpTo(SafariRoutes.HOME) { inclusive = true }
                            }
                        },
                        onOpenMap = {
                            viewModel.playTap()
                            val popped = navController.popBackStack(SafariRoutes.SAFARI_MAP, inclusive = false)
                            if (!popped) {
                                navController.navigate(SafariRoutes.SAFARI_MAP) { launchSingleTop = true }
                            }
                        },
                        onSpeakSound = { viewModel.speak(it) },
                        onStartMission = { missionNum ->
                            viewModel.playTap()
                            navController.navigate(SafariRoutes.soundMissionGame(missionNum))
                        }
                    )
                }

                composable(
                    route = SafariRoutes.SOUND_MISSION_GAME,
                    arguments = listOf(navArgument("missionId") { type = NavType.IntType })
                ) { entry ->
                    val missionNum = entry.arguments?.getInt("missionId") ?: 1
                    if (missionNum == 1) {
                        SoundMission1Screen(
                            onBack = { navController.popBackStack() },
                            onHome = {
                                viewModel.playTap()
                                navController.navigate(SafariRoutes.HOME) {
                                    popUpTo(SafariRoutes.HOME) { inclusive = true }
                                }
                            },
                            onSpeak = { viewModel.speak(it) },
                            onPlaySuccess = { viewModel.playSuccess() },
                            onPlayTryAgain = { viewModel.playTryAgain() },
                            onMissionCompleted = {
                                viewModel.completeSoundMission(1, starsEarned = 3, coinsEarned = 10)
                            },
                            onNextMission = {
                                viewModel.playTap()
                                val poppedToMap = navController.popBackStack(
                                    SafariRoutes.SOUND_MISSION,
                                    inclusive = false
                                )
                                if (!poppedToMap) {
                                    navController.navigate(SafariRoutes.SOUND_MISSION) {
                                        popUpTo(SafariRoutes.SOUND_MISSION_GAME) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            }
                        )
                    } else {
                        SoundMissionTemplateScreen(
                            missionNumber = missionNum,
                            onBack = { navController.popBackStack() },
                            onHome = {
                                viewModel.playTap()
                                navController.navigate(SafariRoutes.HOME) {
                                    popUpTo(SafariRoutes.HOME) { inclusive = true }
                                }
                            },
                            onSpeak = { viewModel.speak(it) },
                            onPlaySuccess = { viewModel.playSuccess() },
                            onPlayTryAgain = { viewModel.playTryAgain() },
                            onMissionCompleted = {
                                viewModel.completeSoundMission(missionNum, starsEarned = 3, coinsEarned = 10)
                            },
                            onNextMission = {
                                viewModel.playTap()
                                if (missionNum == 15) {
                                    launchMissionComplete(
                                        popRoute = SafariRoutes.SOUND_MISSION_GAME,
                                        reward = MissionReward(
                                            missionTitle = "Sound Mission Complete!",
                                            starsEarned = 3,
                                            coinsEarned = 50,
                                            badgeTitle = "Sound Seeker Badge!",
                                            badgeEmoji = "🎯",
                                            goToMap = true
                                        )
                                    )
                                } else {
                                    val poppedToMap = navController.popBackStack(
                                        SafariRoutes.SOUND_MISSION,
                                        inclusive = false
                                    )
                                    if (!poppedToMap) {
                                        navController.navigate(SafariRoutes.SOUND_MISSION) {
                                            popUpTo(SafariRoutes.SOUND_MISSION_GAME) { inclusive = true }
                                            launchSingleTop = true
                                        }
                                    }
                                }
                            }
                        )
                    }
                }

                composable(SafariRoutes.LISTENING_LAGOON) {
                    ListeningLagoonScreen(
                        stars = uiState.progress.stars,
                        coins = uiState.progress.coins,
                        isAlreadyCompleted = uiState.progress.completedLevels.contains(4),
                        onBack = { navController.popBackStack() },
                        onHome = {
                            viewModel.playTap()
                            navController.navigate(SafariRoutes.HOME) {
                                popUpTo(SafariRoutes.HOME) { inclusive = true }
                            }
                        },
                        onSpeak = { viewModel.speak(it) },
                        onPlaySuccess = { viewModel.playSuccess() },
                        onPlayTryAgain = { viewModel.playTryAgain() },
                        onActivityComplete = {
                            viewModel.addActivityReward(starsEarned = 5)
                        },
                        onLevelComplete = {
                            viewModel.completeLevel(4, starsEarned = 5, coinsEarned = 15)
                            launchMissionComplete(
                                popRoute = SafariRoutes.LISTENING_LAGOON,
                                reward = MissionReward(
                                    missionTitle = "Listening Lagoon Complete!",
                                    starsEarned = 20,
                                    coinsEarned = 15,
                                    badgeTitle = "Sharp Listener Badge!",
                                    badgeEmoji = "🎧",
                                    goToMap = true
                                )
                            )
                        }
                    )
                }

                composable(SafariRoutes.SOUND_HUNT) {
                    SoundHuntScreen(
                        stars = uiState.progress.stars,
                        coins = uiState.progress.coins,
                        isAlreadyCompleted = uiState.progress.completedLevels.contains(5),
                        onBack = { navController.popBackStack() },
                        onHome = {
                            viewModel.playTap()
                            navController.navigate(SafariRoutes.HOME) {
                                popUpTo(SafariRoutes.HOME) { inclusive = true }
                            }
                        },
                        onSpeak = { viewModel.speak(it) },
                        onPlaySuccess = { viewModel.playSuccess() },
                        onPlayTryAgain = { viewModel.playTryAgain() },
                        onActivityComplete = {
                            viewModel.addActivityReward(starsEarned = 3)
                        },
                        onLevelComplete = {
                            viewModel.completeLevel(5, starsEarned = 3, coinsEarned = 15)
                            launchMissionComplete(
                                popRoute = SafariRoutes.SOUND_HUNT,
                                reward = MissionReward(
                                    missionTitle = "Sound Hunt Complete!",
                                    starsEarned = 12,
                                    coinsEarned = 15,
                                    badgeTitle = "Sound Detective Badge!",
                                    badgeEmoji = "🔎",
                                    goToMap = true
                                )
                            )
                        }
                    )
                }

                composable(
                    route = SafariRoutes.MISSION_GAME,
                    arguments = listOf(navArgument("levelId") { type = NavType.IntType })
                ) { entry ->
                    val levelId = entry.arguments?.getInt("levelId") ?: 3
                    MissionLevelRouterScreen(
                        levelId = levelId,
                        stars = uiState.progress.stars,
                        coins = uiState.progress.coins,
                        isAlreadyCompleted = uiState.progress.completedLevels.contains(levelId),
                        onBack = { navController.popBackStack() },
                        onSpeak = { viewModel.speak(it) },
                        onPlayTap = { viewModel.playTap() },
                        onPlaySuccess = { viewModel.playSuccess() },
                        onPlayTryAgain = { viewModel.playTryAgain() },
                        onActivityComplete = { bonusStars ->
                            viewModel.addActivityReward(starsEarned = bonusStars)
                        },
                        onLevelComplete = { id, stars, coins ->
                            viewModel.completeLevel(id, stars, coins)
                            val (title, badge, emoji) = when (id) {
                                3 -> Triple("Sound Mission Complete!", "Sound Seeker Badge!", "🎯")
                                6 -> Triple("Roar & Say Complete!", "Roar & Say Badge!", "📣")
                                7 -> Triple("Sound Match Complete!", "Match Master Badge!", "🃏")
                                8 -> Triple("Sound Builder Complete!", "Word Builder Badge!", "🧱")
                                9 -> Triple("Word Trail Complete!", "Trail Blazer Badge!", "🐾")
                                10 -> Triple("CVC Safari Complete!", "CVC Explorer Badge!", "🦓")
                                else -> Triple("CVC Challenge Complete!", "Safari Champion Badge!", "🏆")
                            }
                            launchMissionComplete(
                                popRoute = SafariRoutes.MISSION_GAME,
                                reward = MissionReward(
                                    missionTitle = title,
                                    starsEarned = stars,
                                    coinsEarned = coins,
                                    badgeTitle = badge,
                                    badgeEmoji = emoji,
                                    goToMap = true
                                )
                            )
                        }
                    )
                }

                composable(SafariRoutes.MISSION_COMPLETE) {
                    val reward = pendingCelebration ?: MissionReward()
                    MissionCompleteScreen(
                        childName = uiState.progress.childName,
                        activeCharacter = uiState.activeCharacter,
                        missionTitle = reward.missionTitle,
                        starsEarned = reward.starsEarned,
                        coinsEarned = reward.coinsEarned,
                        badgeTitle = reward.badgeTitle,
                        badgeEmoji = reward.badgeEmoji,
                        onPlayCelebration = { viewModel.playSuccess() },
                        onSpeakCelebration = { viewModel.speak(it) },
                        onNextAdventure = {
                            viewModel.playTap()
                            viewModel.clearMissionCelebration()
                            if (reward.goToMap) {
                                val poppedToMap = navController.popBackStack(
                                    SafariRoutes.SAFARI_MAP,
                                    inclusive = false
                                )
                                if (!poppedToMap) {
                                    navController.navigate(SafariRoutes.SAFARI_MAP) {
                                        popUpTo(SafariRoutes.MISSION_COMPLETE) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            } else {
                                navController.popBackStack()
                            }
                        }
                    )
                }
            }
        }
    }
}
