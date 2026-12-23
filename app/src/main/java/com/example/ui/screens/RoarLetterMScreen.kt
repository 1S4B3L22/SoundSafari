package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.BackCircleButton
import com.example.ui.components.SafariChunkyButton
import com.example.ui.components.SpeakerPillButton
import com.example.ui.components.WoodPanelCard
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.CoralBerry
import com.example.ui.theme.LagoonBlue
import com.example.ui.theme.LagoonLight
import com.example.ui.theme.SafariGreen
import com.example.ui.theme.SafariSand
import com.example.ui.theme.SunAmber
import com.example.ui.theme.SunGold
import com.example.ui.theme.WoodBrown
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class RoarStepInfo(
    val stepTitle: String,
    val subtitle: String,
    val speech: String,
    @DrawableRes val imageRes: Int
)

private data class RoarQuizOption(
    val letter: String,
    val wrongSoundSpeech: String,
    val leftFrac: Float,
    val widthFrac: Float
)

private data class RoarLessonConfig(
    val letter: String,
    val soundDisplay: String,
    val spokenSound: String,
    val animalEmoji: String,
    val listenTip: String,
    val watchTip: String,
    val yourTurnTip: String,
    val quizPromptSpeech: String,
    val correctChoiceIndex: Int,
    val quizOptions: List<RoarQuizOption>,
    val steps: List<RoarStepInfo>
)

internal fun hasIllustratedRoarLesson(letter: String): Boolean =
    letter == "A" || letter == "B" || letter == "C" || letter == "M"

private fun roarLessonConfigFor(letter: String): RoarLessonConfig = when (letter) {
    "A" -> RoarLessonConfig(
        letter = "A",
        soundDisplay = "/æ/",
        spokenSound = "aah",
        animalEmoji = "🐘",
        listenTip = "A says aah! Listen carefully!",
        watchTip = "A says aah! Open wide and look at my mouth!",
        yourTurnTip = "aah! Roar with me! aah!",
        quizPromptSpeech = "Which letter makes aah?",
        correctChoiceIndex = 0,
        quizOptions = listOf(
            RoarQuizOption("A", "aah", 0.050f, 0.285f),
            RoarQuizOption("B", "buh", 0.365f, 0.268f),
            RoarQuizOption("C", "kuh", 0.665f, 0.285f)
        ),
        steps = listOf(
            RoarStepInfo(
                stepTitle = "Roar & Say • A",
                subtitle = "Let's learn the /æ/ sound!",
                speech = "Roar and Say! Let's learn and say the sound for letter A! Tap Start!",
                imageRes = R.drawable.img_roar_a_01
            ),
            RoarStepInfo(
                stepTitle = "Step 1 of 4",
                subtitle = "Listen to the Sound",
                speech = "Listen carefully! A says aah!",
                imageRes = R.drawable.img_roar_a_02
            ),
            RoarStepInfo(
                stepTitle = "Step 2 of 4",
                subtitle = "Watch Me",
                speech = "A says aah! Look at my mouth!",
                imageRes = R.drawable.img_roar_a_03
            ),
            RoarStepInfo(
                stepTitle = "Step 3 of 4",
                subtitle = "Your Turn!",
                speech = "Now you try it! Tap the button to hear the sound again, and roar with me! aah!",
                imageRes = R.drawable.img_roar_a_04
            ),
            RoarStepInfo(
                stepTitle = "Step 4 of 4",
                subtitle = "Which Letter Makes /æ/?",
                speech = "Which letter makes aah? Tap A, B, or C!",
                imageRes = R.drawable.img_roar_a_05
            ),
            RoarStepInfo(
                stepTitle = "Great Job!",
                subtitle = "You found the /æ/ sound!",
                speech = "Great job! You found the aah sound!",
                imageRes = R.drawable.img_roar_a_06
            )
        )
    )
    "B" -> RoarLessonConfig(
        letter = "B",
        soundDisplay = "/b/",
        spokenSound = "buh",
        animalEmoji = "🐻",
        listenTip = "B says buh! Listen carefully!",
        watchTip = "B says buh! Pop your lips and look at my mouth!",
        yourTurnTip = "buh! Roar with me! buh!",
        quizPromptSpeech = "Which letter makes buh?",
        correctChoiceIndex = 1,
        quizOptions = listOf(
            RoarQuizOption("A", "aah", 0.050f, 0.285f),
            RoarQuizOption("B", "buh", 0.365f, 0.268f),
            RoarQuizOption("C", "kuh", 0.665f, 0.285f)
        ),
        steps = listOf(
            RoarStepInfo(
                stepTitle = "Roar & Say • B",
                subtitle = "Let's learn the /b/ sound!",
                speech = "Roar and Say! Let's learn and say the sound for letter B! Tap Start!",
                imageRes = R.drawable.img_roar_b_01
            ),
            RoarStepInfo(
                stepTitle = "Step 1 of 4",
                subtitle = "Listen to the Sound",
                speech = "Listen carefully! B says buh!",
                imageRes = R.drawable.img_roar_b_02
            ),
            RoarStepInfo(
                stepTitle = "Step 2 of 4",
                subtitle = "Watch Me",
                speech = "B says buh! Look at my mouth!",
                imageRes = R.drawable.img_roar_b_03
            ),
            RoarStepInfo(
                stepTitle = "Step 3 of 4",
                subtitle = "Your Turn!",
                speech = "Now you try it! Tap the button to hear the sound again, and roar with me! buh!",
                imageRes = R.drawable.img_roar_b_04
            ),
            RoarStepInfo(
                stepTitle = "Step 4 of 4",
                subtitle = "Which Letter Makes /b/?",
                speech = "Which letter makes buh? Tap A, B, or C!",
                imageRes = R.drawable.img_roar_b_05
            ),
            RoarStepInfo(
                stepTitle = "Great Job!",
                subtitle = "You found the /b/ sound!",
                speech = "Great job! You found the buh sound!",
                imageRes = R.drawable.img_roar_b_06
            )
        )
    )
    "C" -> RoarLessonConfig(
        letter = "C",
        soundDisplay = "/k/",
        spokenSound = "kuh",
        animalEmoji = "🐱",
        listenTip = "C says kuh! Listen carefully!",
        watchTip = "C says kuh! Look at my mouth!",
        yourTurnTip = "kuh! Roar with me! kuh!",
        quizPromptSpeech = "Which letter makes kuh?",
        correctChoiceIndex = 0,
        quizOptions = listOf(
            RoarQuizOption("C", "kuh", 0.050f, 0.285f),
            RoarQuizOption("B", "buh", 0.365f, 0.268f),
            RoarQuizOption("D", "duh", 0.665f, 0.285f)
        ),
        steps = listOf(
            RoarStepInfo(
                stepTitle = "Roar & Say • C",
                subtitle = "Let's learn the /k/ sound!",
                speech = "Roar and Say! Let's learn and say the sound for letter C! Tap Start!",
                imageRes = R.drawable.img_roar_c_01
            ),
            RoarStepInfo(
                stepTitle = "Step 1 of 4",
                subtitle = "Listen to the Sound",
                speech = "Listen carefully! C says kuh!",
                imageRes = R.drawable.img_roar_c_02
            ),
            RoarStepInfo(
                stepTitle = "Step 2 of 4",
                subtitle = "Watch Me",
                speech = "C says kuh! Look at my mouth!",
                imageRes = R.drawable.img_roar_c_03
            ),
            RoarStepInfo(
                stepTitle = "Step 3 of 4",
                subtitle = "Your Turn!",
                speech = "Now you try it! Tap the button to hear the sound again, and roar with me! kuh!",
                imageRes = R.drawable.img_roar_c_04
            ),
            RoarStepInfo(
                stepTitle = "Step 4 of 4",
                subtitle = "Which Letter Makes /k/?",
                speech = "Which letter makes kuh? Tap C, B, or D!",
                imageRes = R.drawable.img_roar_c_05
            ),
            RoarStepInfo(
                stepTitle = "Great Job!",
                subtitle = "You found the /k/ sound!",
                speech = "Great job! You found the kuh sound!",
                imageRes = R.drawable.img_roar_c_06
            )
        )
    )
    else -> RoarLessonConfig(
        letter = "M",
        soundDisplay = "/m/",
        spokenSound = "mmm",
        animalEmoji = "🐯",
        listenTip = "M says mmm! Listen carefully!",
        watchTip = "M says mmm! Press your lips together and roar!",
        yourTurnTip = "mmm! Roar with me! mmm!",
        quizPromptSpeech = "Which letter makes mmm?",
        correctChoiceIndex = 0,
        quizOptions = listOf(
            RoarQuizOption("M", "mmm", 0.050f, 0.285f),
            RoarQuizOption("B", "buh", 0.365f, 0.268f),
            RoarQuizOption("S", "sss", 0.665f, 0.285f)
        ),
        steps = listOf(
            RoarStepInfo(
                stepTitle = "Roar & Say • M",
                subtitle = "Let's learn the /m/ sound!",
                speech = "Roar and Say! Let's learn and say the sound for letter M! Tap Start!",
                imageRes = R.drawable.img_roar_m_01
            ),
            RoarStepInfo(
                stepTitle = "Step 1 of 4",
                subtitle = "Listen to the Sound",
                speech = "Listen carefully! M says mmm!",
                imageRes = R.drawable.img_roar_m_02
            ),
            RoarStepInfo(
                stepTitle = "Step 2 of 4",
                subtitle = "Watch Me",
                speech = "M says mmm! Look at my mouth!",
                imageRes = R.drawable.img_roar_m_03
            ),
            RoarStepInfo(
                stepTitle = "Step 3 of 4",
                subtitle = "Your Turn!",
                speech = "Now you try it! Tap the button to hear the sound again, and roar with me! mmm!",
                imageRes = R.drawable.img_roar_m_04
            ),
            RoarStepInfo(
                stepTitle = "Step 4 of 4",
                subtitle = "Which Letter Makes /m/?",
                speech = "Which letter makes mmm? Tap M, B, or S!",
                imageRes = R.drawable.img_roar_m_05
            ),
            RoarStepInfo(
                stepTitle = "Great Job!",
                subtitle = "You found the /m/ sound!",
                speech = "Great job! You found the mmm sound!",
                imageRes = R.drawable.img_roar_m_06
            )
        )
    )
}

@Composable
internal fun IllustratedRoarLetterLessonScreen(
    letter: String,
    stars: Int,
    onBackToMap: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlayTap: () -> Unit,
    onPlaySuccess: () -> Unit,
    onPlayTryAgain: () -> Unit,
    onCompleted: () -> Unit
) {
    val config = remember(letter) { roarLessonConfigFor(letter) }
    val tagPrefix = "roar_${config.letter.lowercase()}"
    var stepIdx by remember(letter) { mutableIntStateOf(0) }
    var wrongChoice by remember(letter) { mutableStateOf<Int?>(null) }
    var quizSolved by remember(letter) { mutableStateOf(false) }
    var hintMessage by remember(letter) { mutableStateOf("Tap the letter that makes ${config.soundDisplay}!") }
    val scope = rememberCoroutineScope()

    val currentStep = config.steps[stepIdx]

    fun goBack() {
        if (stepIdx in 1..4) {
            stepIdx--
            wrongChoice = null
        } else {
            onBackToMap()
        }
    }

    BackHandler(onBack = ::goBack)

    LaunchedEffect(letter, stepIdx) {
        onSpeak(currentStep.speech)
    }

    fun handleQuizTap(choiceIdx: Int) {
        if (quizSolved) return
        val option = config.quizOptions[choiceIdx]
        if (choiceIdx == config.correctChoiceIndex) {
            quizSolved = true
            wrongChoice = null
            hintMessage = "Great job! ${config.letter} makes ${config.soundDisplay}!"
            onPlaySuccess()
            onSpeak("Awesome! ${config.letter} makes ${config.spokenSound}!")
            scope.launch {
                delay(850)
                stepIdx = 5
            }
        } else {
            wrongChoice = choiceIdx
            hintMessage = "Almost! ${option.letter} says ${option.wrongSoundSpeech}. Find ${config.soundDisplay}!"
            onPlayTryAgain()
            onSpeak("Almost! ${option.letter} says ${option.wrongSoundSpeech}. ${config.quizPromptSpeech}")
            scope.launch {
                delay(800)
                wrongChoice = null
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0B5E8E), LagoonBlue, LagoonLight, Color(0xFF0D5944))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top header bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BackCircleButton(onClick = ::goBack)

                    WoodPanelCard(backgroundColor = SafariSand) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = currentStep.stepTitle,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = LagoonBlue,
                                    fontWeight = FontWeight.Black
                                )
                            )
                            Text(
                                text = currentStep.subtitle,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = BarkBrown,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SunGold,
                        border = BorderStroke(2.dp, WoodBrown)
                    ) {
                        Text(
                            text = "⭐ $stars",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = BarkBrown,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { (stepIdx + 1) / config.steps.size.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = SunAmber,
                    trackColor = Color.White.copy(alpha = 0.8f)
                )
            }

            // Distortion-free 1:1 illustrated lesson frame
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(3.dp, WoodBrown),
                shadowElevation = 10.dp,
                color = Color(0xFF0A4F6B)
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                ) {
                    val w = maxWidth
                    val h = maxHeight

                    Image(
                        painter = painterResource(id = currentStep.imageRes),
                        contentDescription = "Roar and Say Letter ${config.letter} - ${currentStep.subtitle}",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Top-left baked orange Back arrow hitbox
                    Box(
                        modifier = Modifier
                            .offset(x = w * 0.010f, y = h * 0.010f)
                            .size(
                                width = (w * 0.145f).coerceAtLeast(48.dp),
                                height = (h * 0.145f).coerceAtLeast(48.dp)
                            )
                            .clip(CircleShape)
                            .testTag("${tagPrefix}_back_arrow")
                            .semantics {
                                contentDescription = "Back"
                                role = Role.Button
                            }
                            .clickable(onClick = ::goBack)
                    )

                    when (stepIdx) {
                        0 -> {
                            // Intro green "Start >" button
                            Box(
                                modifier = Modifier
                                    .offset(x = w * 0.275f, y = h * 0.825f)
                                    .size(
                                        width = (w * 0.475f).coerceAtLeast(48.dp),
                                        height = (h * 0.155f).coerceAtLeast(48.dp)
                                    )
                                    .clip(RoundedCornerShape(32.dp))
                                    .testTag("${tagPrefix}_start_button")
                                    .semantics {
                                        contentDescription = "Start letter ${config.letter} lesson"
                                        role = Role.Button
                                    }
                                    .clickable {
                                        onPlayTap()
                                        stepIdx = 1
                                    }
                            )
                        }
                        1 -> {
                            // Big letter + speaker button
                            Box(
                                modifier = Modifier
                                    .offset(x = w * 0.34f, y = h * 0.36f)
                                    .size(
                                        width = (w * 0.38f).coerceAtLeast(48.dp),
                                        height = (h * 0.46f).coerceAtLeast(48.dp)
                                    )
                                    .clip(RoundedCornerShape(24.dp))
                                    .testTag("${tagPrefix}_listen_speaker")
                                    .semantics {
                                        contentDescription = "Hear ${config.letter} sound"
                                        role = Role.Button
                                    }
                                    .clickable {
                                        onPlayTap()
                                        onSpeak(config.listenTip)
                                    }
                            )
                        }
                        2 -> {
                            // Animal + "Look at my mouth!" inset
                            Box(
                                modifier = Modifier
                                    .offset(x = w * 0.56f, y = h * 0.18f)
                                    .size(
                                        width = (w * 0.42f).coerceAtLeast(48.dp),
                                        height = (h * 0.62f).coerceAtLeast(48.dp)
                                    )
                                    .clip(RoundedCornerShape(22.dp))
                                    .testTag("${tagPrefix}_watch_mouth")
                                    .semantics {
                                        contentDescription = "Hear ${config.letter} mouth tip"
                                        role = Role.Button
                                    }
                                    .clickable {
                                        onPlayTap()
                                        onSpeak(config.watchTip)
                                    }
                            )
                        }
                        3 -> {
                            // Giant glowing blue speaker button + "ROAR WITH ME!"
                            Box(
                                modifier = Modifier
                                    .offset(x = w * 0.33f, y = h * 0.46f)
                                    .size(
                                        width = (w * 0.34f).coerceAtLeast(48.dp),
                                        height = (h * 0.31f).coerceAtLeast(48.dp)
                                    )
                                    .clip(CircleShape)
                                    .testTag("${tagPrefix}_your_turn_speaker")
                                    .semantics {
                                        contentDescription = "Hear sound again"
                                        role = Role.Button
                                    }
                                    .clickable {
                                        onPlayTap()
                                        onSpeak(config.yourTurnTip)
                                    }
                            )
                        }
                        4 -> {
                            // Prompt speaker bubble
                            Box(
                                modifier = Modifier
                                    .offset(x = w * 0.32f, y = h * 0.24f)
                                    .size(
                                        width = (w * 0.50f).coerceAtLeast(48.dp),
                                        height = (h * 0.20f).coerceAtLeast(48.dp)
                                    )
                                    .clip(RoundedCornerShape(28.dp))
                                    .testTag("${tagPrefix}_quiz_speaker")
                                    .semantics {
                                        contentDescription = "Hear quiz prompt"
                                        role = Role.Button
                                    }
                                    .clickable {
                                        onSpeak(config.quizPromptSpeech)
                                    }
                            )

                            // 3 Choice tiles
                            config.quizOptions.forEachIndexed { idx, opt ->
                                val isCorrectSelected = quizSolved && idx == config.correctChoiceIndex
                                val isWrong = wrongChoice == idx
                                val borderColor = when {
                                    isCorrectSelected -> SafariGreen
                                    isWrong -> CoralBerry
                                    else -> Color.Transparent
                                }
                                val tintColor = when {
                                    isCorrectSelected -> SafariGreen.copy(alpha = 0.22f)
                                    isWrong -> CoralBerry.copy(alpha = 0.22f)
                                    else -> Color.Transparent
                                }

                                Box(
                                    modifier = Modifier
                                        .offset(x = w * opt.leftFrac, y = h * 0.585f)
                                        .size(
                                            width = (w * opt.widthFrac).coerceAtLeast(48.dp),
                                            height = (h * 0.310f).coerceAtLeast(48.dp)
                                        )
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(tintColor)
                                        .border(
                                            width = if (isCorrectSelected || isWrong) 4.dp else 0.dp,
                                            color = borderColor,
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                        .testTag("${tagPrefix}_choice_${opt.letter}")
                                        .semantics {
                                            contentDescription = "Letter ${opt.letter}"
                                            role = Role.Button
                                        }
                                        .clickable(enabled = !quizSolved) { handleQuizTap(idx) },
                                    contentAlignment = Alignment.TopEnd
                                ) {
                                    if (isCorrectSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Correct",
                                            tint = SafariGreen,
                                            modifier = Modifier
                                                .padding(6.dp)
                                                .size(28.dp)
                                                .background(Color.White, CircleShape)
                                        )
                                    } else if (isWrong) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Try again",
                                            tint = Color.White,
                                            modifier = Modifier
                                                .padding(6.dp)
                                                .size(26.dp)
                                                .background(CoralBerry, CircleShape)
                                                .padding(3.dp)
                                        )
                                    }
                                }
                            }
                        }
                        else -> {
                            // Step 5: Celebration green "Next >" button
                            Box(
                                modifier = Modifier
                                    .offset(x = w * 0.535f, y = h * 0.790f)
                                    .size(
                                        width = (w * 0.430f).coerceAtLeast(48.dp),
                                        height = (h * 0.165f).coerceAtLeast(48.dp)
                                    )
                                    .clip(RoundedCornerShape(32.dp))
                                    .testTag("${tagPrefix}_next_button")
                                    .semantics {
                                        contentDescription = "Continue to next letter"
                                        role = Role.Button
                                    }
                                    .clickable {
                                        onPlaySuccess()
                                        onCompleted()
                                    }
                            )
                        }
                    }
                }
            }

            // Bottom action control synced with each step
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
            ) {
                when (stepIdx) {
                    0 -> SafariChunkyButton(
                        text = "START LESSON",
                        leadingEmoji = "📣",
                        testTag = "${tagPrefix}_footer_start",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            onPlayTap()
                            stepIdx = 1
                        }
                    )
                    1 -> SafariChunkyButton(
                        text = "NEXT: WATCH ME",
                        leadingEmoji = config.animalEmoji,
                        testTag = "${tagPrefix}_footer_next",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            onPlayTap()
                            stepIdx = 2
                        }
                    )
                    2 -> SafariChunkyButton(
                        text = "NEXT: YOUR TURN!",
                        leadingEmoji = "🗣️",
                        testTag = "${tagPrefix}_footer_next",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            onPlayTap()
                            stepIdx = 3
                        }
                    )
                    3 -> SafariChunkyButton(
                        text = "NEXT: QUIZ TIME!",
                        leadingEmoji = "❓",
                        testTag = "${tagPrefix}_footer_next",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            onPlayTap()
                            stepIdx = 4
                        }
                    )
                    4 -> WoodPanelCard(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = SafariSand
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = hintMessage,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = if (quizSolved) SafariGreen else BarkBrown,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            SpeakerPillButton(
                                label = "Hear",
                                onClick = { onSpeak(config.quizPromptSpeech) },
                                accentColor = LagoonBlue
                            )
                        }
                    }
                    else -> SafariChunkyButton(
                        text = "NEXT LETTER",
                        leadingEmoji = "⭐",
                        testTag = "${tagPrefix}_footer_finish",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            onPlaySuccess()
                            onCompleted()
                        }
                    )
                }
            }
        }
    }
}
