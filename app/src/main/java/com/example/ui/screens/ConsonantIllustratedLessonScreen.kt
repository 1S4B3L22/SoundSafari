package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.LetterLesson
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.CoralBerry
import com.example.ui.theme.DeepJungle
import com.example.ui.theme.SafariCream
import com.example.ui.theme.SafariGreen
import com.example.ui.theme.WoodBrown

internal data class ConsonantChoicePicture(
    val word: String,
    val startLetter: String
)

internal data class ConsonantIllustratedSpec(
    val letter: String,
    val soundLabel: String,
    val soundSpeech: String,
    val anchorWord: String,
    val check1Choices: List<String>,
    val check2Choices: List<ConsonantChoicePicture>,
    @DrawableRes val step2MeetRes: Int,
    @DrawableRes val step3ListenRes: Int,
    @DrawableRes val step4RepeatRes: Int,
    @DrawableRes val step5Check1Res: Int,
    @DrawableRes val step6Check2Res: Int,
    @DrawableRes val step7DoneRes: Int
)

internal object ConsonantIllustratedCatalog {
    private val specs: Map<String, ConsonantIllustratedSpec> = listOf(
        spec("G", "/g/", "guh", "Goat", listOf("G", "L", "A"), listOf(pic("Goat", "G"), pic("Lion", "L"), pic("Ant", "A")),
            R.drawable.img_consonant_g_step2_meet, R.drawable.img_consonant_g_step3_listen, R.drawable.img_consonant_g_step4_repeat,
            R.drawable.img_consonant_g_step5_check1, R.drawable.img_consonant_g_step6_check2, R.drawable.img_consonant_g_step7_done),
        spec("H", "/h/", "hhh", "Hippo", listOf("H", "K", "O"), listOf(pic("Hippo", "H"), pic("Kite", "K"), pic("Owl", "O")),
            R.drawable.img_consonant_h_step2_meet, R.drawable.img_consonant_h_step3_listen, R.drawable.img_consonant_h_step4_repeat,
            R.drawable.img_consonant_h_step5_check1, R.drawable.img_consonant_h_step6_check2, R.drawable.img_consonant_h_step7_done),
        spec("J", "/j/", "juh", "Jam", listOf("J", "C", "P"), listOf(pic("Jam", "J"), pic("Cat", "C"), pic("Pig", "P")),
            R.drawable.img_consonant_j_step2_meet, R.drawable.img_consonant_j_step3_listen, R.drawable.img_consonant_j_step4_repeat,
            R.drawable.img_consonant_j_step5_check1, R.drawable.img_consonant_j_step6_check2, R.drawable.img_consonant_j_step7_done),
        spec("K", "/k/", "kuh", "Kangaroo", listOf("K", "M", "S"), listOf(pic("Kangaroo", "K"), pic("Monkey", "M"), pic("Sun", "S")),
            R.drawable.img_consonant_k_step2_meet, R.drawable.img_consonant_k_step3_listen, R.drawable.img_consonant_k_step4_repeat,
            R.drawable.img_consonant_k_step5_check1, R.drawable.img_consonant_k_step6_check2, R.drawable.img_consonant_k_step7_done),
        spec("L", "/l/", "lll", "Lion", listOf("L", "B", "E"), listOf(pic("Lion", "L"), pic("Bear", "B"), pic("Egg", "E")),
            R.drawable.img_consonant_l_step2_meet, R.drawable.img_consonant_l_step3_listen, R.drawable.img_consonant_l_step4_repeat,
            R.drawable.img_consonant_l_step5_check1, R.drawable.img_consonant_l_step6_check2, R.drawable.img_consonant_l_step7_done),
        spec("M", "/m/", "mmm", "Monkey", listOf("M", "D", "Z"), listOf(pic("Monkey", "M"), pic("Duck", "D"), pic("Zebra", "Z")),
            R.drawable.img_consonant_m_step2_meet, R.drawable.img_consonant_m_step3_listen, R.drawable.img_consonant_m_step4_repeat,
            R.drawable.img_consonant_m_step5_check1, R.drawable.img_consonant_m_step6_check2, R.drawable.img_consonant_m_step7_done),
        spec("N", "/n/", "nnn", "Nest", listOf("N", "F", "O"), listOf(pic("Nest", "N"), pic("Fox", "F"), pic("Orange", "O")),
            R.drawable.img_consonant_n_step2_meet, R.drawable.img_consonant_n_step3_listen, R.drawable.img_consonant_n_step4_repeat,
            R.drawable.img_consonant_n_step5_check1, R.drawable.img_consonant_n_step6_check2, R.drawable.img_consonant_n_step7_done),
        spec("P", "/p/", "puh", "Parrot", listOf("P", "T", "A"), listOf(pic("Parrot", "P"), pic("Tiger", "T"), pic("Ant", "A")),
            R.drawable.img_consonant_p_step2_meet, R.drawable.img_consonant_p_step3_listen, R.drawable.img_consonant_p_step4_repeat,
            R.drawable.img_consonant_p_step5_check1, R.drawable.img_consonant_p_step6_check2, R.drawable.img_consonant_p_step7_done),
        spec("R", "/r/", "rrr", "Rhino", listOf("R", "W", "C"), listOf(pic("Rhino", "R"), pic("Whale", "W"), pic("Cup", "C")),
            R.drawable.img_consonant_r_step2_meet, R.drawable.img_consonant_r_step3_listen, R.drawable.img_consonant_r_step4_repeat,
            R.drawable.img_consonant_r_step5_check1, R.drawable.img_consonant_r_step6_check2, R.drawable.img_consonant_r_step7_done),
        spec("S", "/s/", "sss", "Sun", listOf("S", "B", "G"), listOf(pic("Sun", "S"), pic("Ball", "B"), pic("Goat", "G")),
            R.drawable.img_consonant_s_step2_meet, R.drawable.img_consonant_s_step3_listen, R.drawable.img_consonant_s_step4_repeat,
            R.drawable.img_consonant_s_step5_check1, R.drawable.img_consonant_s_step6_check2, R.drawable.img_consonant_s_step7_done),
        spec("T", "/t/", "tuh", "Tiger", listOf("T", "M", "I"), listOf(pic("Tiger", "T"), pic("Monkey", "M"), pic("Igloo", "I")),
            R.drawable.img_consonant_t_step2_meet, R.drawable.img_consonant_t_step3_listen, R.drawable.img_consonant_t_step4_repeat,
            R.drawable.img_consonant_t_step5_check1, R.drawable.img_consonant_t_step6_check2, R.drawable.img_consonant_t_step7_done),
        spec("V", "/v/", "vvv", "Van", listOf("V", "H", "L"), listOf(pic("Van", "V"), pic("Hat", "H"), pic("Lemon", "L")),
            R.drawable.img_consonant_v_step2_meet, R.drawable.img_consonant_v_step3_listen, R.drawable.img_consonant_v_step4_repeat,
            R.drawable.img_consonant_v_step5_check1, R.drawable.img_consonant_v_step6_check2, R.drawable.img_consonant_v_step7_done),
        spec("W", "/w/", "wuh", "Whale", listOf("W", "P", "A"), listOf(pic("Whale", "W"), pic("Parrot", "P"), pic("Apple", "A")),
            R.drawable.img_consonant_w_step2_meet, R.drawable.img_consonant_w_step3_listen, R.drawable.img_consonant_w_step4_repeat,
            R.drawable.img_consonant_w_step5_check1, R.drawable.img_consonant_w_step6_check2, R.drawable.img_consonant_w_step7_done)
    ).associateBy { it.letter }

    fun find(letter: String): ConsonantIllustratedSpec? = specs[letter.uppercase()]

    private fun pic(word: String, startLetter: String) = ConsonantChoicePicture(word, startLetter)

    private fun spec(
        letter: String,
        soundLabel: String,
        soundSpeech: String,
        anchorWord: String,
        check1Choices: List<String>,
        check2Choices: List<ConsonantChoicePicture>,
        @DrawableRes s2: Int,
        @DrawableRes s3: Int,
        @DrawableRes s4: Int,
        @DrawableRes s5: Int,
        @DrawableRes s6: Int,
        @DrawableRes s7: Int
    ) = ConsonantIllustratedSpec(
        letter = letter,
        soundLabel = soundLabel,
        soundSpeech = soundSpeech,
        anchorWord = anchorWord,
        check1Choices = check1Choices,
        check2Choices = check2Choices,
        step2MeetRes = s2,
        step3ListenRes = s3,
        step4RepeatRes = s4,
        step5Check1Res = s5,
        step6Check2Res = s6,
        step7DoneRes = s7
    )
}

@Composable
internal fun ConsonantIllustratedLessonScreen(
    spec: ConsonantIllustratedSpec,
    lesson: LetterLesson,
    onBack: () -> Unit,
    onHome: () -> Unit = onBack,
    onSpeak: (String) -> Unit,
    onPlayTap: () -> Unit,
    onPlaySuccess: () -> Unit,
    onPlayTryAgain: () -> Unit,
    onLessonComplete: () -> Unit
) {
    val lower = spec.letter.lowercase()
    var step by remember(spec.letter) { mutableIntStateOf(0) }
    var saidIt by remember(spec.letter) { mutableStateOf(false) }
    var check1Selected by remember(spec.letter) { mutableStateOf<String?>(null) }
    var check1Correct by remember(spec.letter) { mutableStateOf(false) }
    var check2Selected by remember(spec.letter) { mutableStateOf<Int?>(null) }
    var check2Correct by remember(spec.letter) { mutableStateOf(false) }
    var check2Hint by remember(spec.letter) { mutableStateOf<String?>(null) }

    fun goBack() {
        onPlayTap()
        if (step > 0) {
            step--
            check2Hint = null
        } else {
            onBack()
        }
    }

    fun goNext() {
        onPlayTap()
        if (step < 6) {
            step++
            check2Hint = null
        }
    }

    BackHandler { goBack() }

    LaunchedEffect(step, spec.letter) {
        when (step) {
            0 -> onSpeak("Welcome to Consonant Canyon! Let's explore the consonants!")
            1 -> onSpeak("Let's explore the letter ${spec.letter}! ${lesson.spokenSound}")
            2 -> onSpeak("Listen carefully! ${lesson.spokenSound}")
            3 -> onSpeak("Now you try! Say the sound ${spec.soundSpeech}.")
            4 -> onSpeak("Which letter did you hear? ${lesson.spokenSound}")
            5 -> onSpeak("Which picture begins with ${spec.soundSpeech}?")
            6 -> {
                onPlaySuccess()
                onSpeak("Great job! You found the ${spec.letter} sound!")
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepJungle)
    ) {
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
            },
            label = "consonant_${lower}_step"
        ) { currentStep ->
            when (currentStep) {
                0 -> IllustratedStep1Intro(
                    lower = lower,
                    letter = spec.letter,
                    onHome = {
                        onPlayTap()
                        onHome()
                    },
                    onSpeakBanner = { onSpeak("Let's explore the consonants!") },
                    onStart = ::goNext
                )

                1 -> IllustratedStep2Meet(
                    spec = spec,
                    lower = lower,
                    onBack = ::goBack,
                    onSpeakBubble = { onSpeak("Let's explore the letter ${spec.letter}!") },
                    onSpeakCard = { onSpeak("${spec.letter}. ${lesson.spokenSound}") },
                    onSpeakLetterName = { onSpeak("Letter ${spec.letter}") },
                    onSpeakLetterSound = { onSpeak(lesson.spokenSound) },
                    onNext = ::goNext
                )

                2 -> IllustratedStep3Listen(
                    spec = spec,
                    lower = lower,
                    onBack = ::goBack,
                    onSpeakPrompt = { onSpeak("Listen carefully!") },
                    onSpeakSound = { onSpeak(lesson.spokenSound) },
                    onNext = ::goNext
                )

                3 -> IllustratedStep4Repeat(
                    spec = spec,
                    lower = lower,
                    saidIt = saidIt,
                    onBack = ::goBack,
                    onSpeakPrompt = { onSpeak("Now you try! Say the sound ${spec.soundSpeech}.") },
                    onSpeakSound = { onSpeak(lesson.spokenSound) },
                    onSaidIt = {
                        saidIt = true
                        onPlaySuccess()
                        onSpeak("Great job!")
                    },
                    onNext = ::goNext
                )

                4 -> IllustratedStep5Check1(
                    spec = spec,
                    lower = lower,
                    selectedLetter = check1Selected,
                    isCorrect = check1Correct,
                    onBack = ::goBack,
                    onSpeakPrompt = { onSpeak("Which letter did you hear?") },
                    onSpeakSound = { onSpeak(lesson.spokenSound) },
                    onSelectLetter = { choice ->
                        check1Selected = choice
                        if (choice == spec.letter) {
                            check1Correct = true
                            onPlaySuccess()
                            onSpeak("Awesome! That is letter ${spec.letter}!")
                        } else {
                            check1Correct = false
                            onPlayTryAgain()
                            onSpeak("Good try! That is $choice. Listen again: ${lesson.spokenSound}")
                        }
                    },
                    onNext = {
                        if (check1Correct) goNext()
                        else {
                            onPlayTryAgain()
                            onSpeak("Tap the letter ${spec.letter}! ${lesson.spokenSound}")
                        }
                    }
                )

                5 -> IllustratedStep6Check2(
                    spec = spec,
                    lower = lower,
                    selectedIndex = check2Selected,
                    isCorrect = check2Correct,
                    hintMessage = check2Hint,
                    onBack = ::goBack,
                    onSpeakPrompt = { onSpeak("Which picture begins with ${spec.soundSpeech}?") },
                    onSpeakSound = { onSpeak(lesson.spokenSound) },
                    onSelectPicture = { idx ->
                        check2Selected = idx
                        val picked = spec.check2Choices[idx]
                        if (idx == 0) {
                            check2Correct = true
                            check2Hint = "Awesome! ${picked.word} begins with ${spec.soundLabel}!"
                            onPlaySuccess()
                            onSpeak("Awesome! ${picked.word} begins with ${spec.soundSpeech}!")
                        } else {
                            check2Correct = false
                            check2Hint = "Good try! ${picked.word} starts with ${picked.startLetter}. Find ${spec.soundLabel}!"
                            onPlayTryAgain()
                            onSpeak("Good try! ${picked.word} starts with ${picked.startLetter}. Try finding the picture that starts with ${spec.letter}!")
                        }
                    },
                    onNext = {
                        if (check2Correct) goNext()
                        else {
                            onPlayTryAgain()
                            check2Hint = "Tap ${spec.anchorWord} for the ${spec.soundLabel} sound!"
                            onSpeak("Tap the picture that begins with ${spec.soundSpeech}!")
                        }
                    }
                )

                else -> IllustratedStep7Done(
                    spec = spec,
                    lower = lower,
                    onNextLetter = {
                        onPlayTap()
                        onLessonComplete()
                    }
                )
            }
        }
    }
}

@Composable
private fun IllustratedStep1Intro(
    lower: String,
    letter: String,
    onHome: () -> Unit,
    onSpeakBanner: () -> Unit,
    onStart: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        Image(
            painter = painterResource(id = R.drawable.img_consonant_b_step1_intro),
            contentDescription = "Consonant Canyon introduction screen",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        HotspotButton(w, h, RectHitbox(0.03f, 0.015f, 0.34f, 0.08f), RoundedCornerShape(28.dp), "consonant_${lower}_home_button", "Home", onHome)
        HotspotButton(w, h, RectHitbox(0.36f, 0.715f, 0.41f, 0.125f), RoundedCornerShape(20.dp), "consonant_${lower}_step1_banner", "Hear Let's explore the consonants", onSpeakBanner)
        HotspotButton(w, h, RectHitbox(0.26f, 0.845f, 0.53f, 0.125f), RoundedCornerShape(40.dp), "consonant_${lower}_start_button", "Start Consonant $letter lesson", onStart)
    }
}

@Composable
private fun IllustratedStep2Meet(
    spec: ConsonantIllustratedSpec,
    lower: String,
    onBack: () -> Unit,
    onSpeakBubble: () -> Unit,
    onSpeakCard: () -> Unit,
    onSpeakLetterName: () -> Unit,
    onSpeakLetterSound: () -> Unit,
    onNext: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        Image(
            painter = painterResource(id = spec.step2MeetRes),
            contentDescription = "Step 1 Meet the Letter ${spec.letter}",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        HotspotButton(w, h, RectHitbox(0.015f, 0.01f, 0.15f, 0.095f), CircleShape, "back_button", "Back", onBack)
        HotspotButton(w, h, RectHitbox(0.04f, 0.18f, 0.40f, 0.21f), RoundedCornerShape(36.dp), "consonant_${lower}_step2_bubble", "Hear Let's explore the letter ${spec.letter}", onSpeakBubble)
        HotspotButton(w, h, RectHitbox(0.415f, 0.21f, 0.545f, 0.445f), RoundedCornerShape(28.dp), "consonant_${lower}_step2_card", "Hear ${spec.letter} ${spec.anchorWord}", onSpeakCard)
        HotspotButton(w, h, RectHitbox(0.41f, 0.66f, 0.285f, 0.17f), RoundedCornerShape(28.dp), "letter_name_speaker", "Hear letter name ${spec.letter}", onSpeakLetterName)
        HotspotButton(w, h, RectHitbox(0.695f, 0.66f, 0.285f, 0.17f), RoundedCornerShape(28.dp), "letter_sound_speaker", "Hear letter sound", onSpeakLetterSound)
        HotspotButton(w, h, RectHitbox(0.45f, 0.85f, 0.47f, 0.11f), RoundedCornerShape(36.dp), "lesson_next_button", "Next step", onNext)
    }
}

@Composable
private fun IllustratedStep3Listen(
    spec: ConsonantIllustratedSpec,
    lower: String,
    onBack: () -> Unit,
    onSpeakPrompt: () -> Unit,
    onSpeakSound: () -> Unit,
    onNext: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        Image(
            painter = painterResource(id = spec.step3ListenRes),
            contentDescription = "Step 2 Listen to letter ${spec.letter} sound",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        HotspotButton(w, h, RectHitbox(0.015f, 0.01f, 0.15f, 0.095f), CircleShape, "back_button", "Back", onBack)
        HotspotButton(w, h, RectHitbox(0.07f, 0.185f, 0.45f, 0.185f), RoundedCornerShape(36.dp), "consonant_${lower}_step3_bubble", "Hear Listen carefully", onSpeakPrompt)
        HotspotButton(w, h, RectHitbox(0.47f, 0.335f, 0.50f, 0.435f), RoundedCornerShape(28.dp), "consonant_${lower}_step3_speaker", "Listen to ${spec.letter} sound", onSpeakSound)
        HotspotButton(w, h, RectHitbox(0.56f, 0.87f, 0.42f, 0.11f), RoundedCornerShape(36.dp), "lesson_next_button", "Next step", onNext)
    }
}

@Composable
private fun IllustratedStep4Repeat(
    spec: ConsonantIllustratedSpec,
    lower: String,
    saidIt: Boolean,
    onBack: () -> Unit,
    onSpeakPrompt: () -> Unit,
    onSpeakSound: () -> Unit,
    onSaidIt: () -> Unit,
    onNext: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        Image(
            painter = painterResource(id = spec.step4RepeatRes),
            contentDescription = "Step 3 Repeat the sound of ${spec.letter}",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        HotspotButton(w, h, RectHitbox(0.015f, 0.01f, 0.16f, 0.095f), CircleShape, "back_button", "Back", onBack)
        HotspotButton(w, h, RectHitbox(0.40f, 0.135f, 0.58f, 0.21f), RoundedCornerShape(36.dp), "consonant_${lower}_step4_bubble", "Hear Now you try say the sound", onSpeakPrompt)
        HotspotButton(w, h, RectHitbox(0.55f, 0.345f, 0.34f, 0.215f), CircleShape, "consonant_${lower}_step4_mic", "Say the ${spec.letter} sound", onSaidIt)
        HotspotButton(w, h, RectHitbox(0.25f, 0.66f, 0.36f, 0.20f), RoundedCornerShape(32.dp), "consonant_${lower}_listen_again", "Listen again", onSpeakSound)
        HotspotButton(w, h, RectHitbox(0.61f, 0.655f, 0.35f, 0.205f), RoundedCornerShape(32.dp), "consonant_${lower}_i_said_it", "I said the sound", onSaidIt)

        if (saidIt) {
            Surface(
                modifier = Modifier
                    .offset(x = w * 0.875f, y = h * 0.65f)
                    .size(32.dp),
                shape = CircleShape,
                color = Color.White,
                border = BorderStroke(2.dp, SafariGreen),
                shadowElevation = 4.dp
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = "Great job saying the sound", tint = SafariGreen, modifier = Modifier.fillMaxSize())
            }
        }
        HotspotButton(w, h, RectHitbox(0.245f, 0.875f, 0.52f, 0.11f), RoundedCornerShape(36.dp), "lesson_next_button", "Next step", onNext)
    }
}

@Composable
private fun IllustratedStep5Check1(
    spec: ConsonantIllustratedSpec,
    lower: String,
    selectedLetter: String?,
    isCorrect: Boolean,
    onBack: () -> Unit,
    onSpeakPrompt: () -> Unit,
    onSpeakSound: () -> Unit,
    onSelectLetter: (String) -> Unit,
    onNext: () -> Unit
) {
    val hitboxes = remember {
        listOf(
            RectHitbox(0.035f, 0.535f, 0.315f, 0.235f),
            RectHitbox(0.35f, 0.535f, 0.30f, 0.235f),
            RectHitbox(0.65f, 0.535f, 0.315f, 0.235f)
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        Image(
            painter = painterResource(id = spec.step5Check1Res),
            contentDescription = "Step 4 Mini Check 1 which letter did you hear",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        HotspotButton(w, h, RectHitbox(0.015f, 0.01f, 0.15f, 0.095f), CircleShape, "back_button", "Back", onBack)
        HotspotButton(w, h, RectHitbox(0.32f, 0.195f, 0.47f, 0.17f), RoundedCornerShape(36.dp), "consonant_${lower}_step5_bubble", "Hear Which letter did you hear", onSpeakPrompt)
        HotspotButton(w, h, RectHitbox(0.71f, 0.28f, 0.26f, 0.18f), CircleShape, "consonant_${lower}_step5_speaker", "Hear target sound", onSpeakSound)

        spec.check1Choices.forEachIndexed { index, choice ->
            val rect = hitboxes[index]
            val isSelected = selectedLetter == choice
            val isRight = choice == spec.letter
            val borderColor = if (isSelected && isRight) SafariGreen else if (isSelected) CoralBerry else Color.Transparent
            val tint = if (isSelected && isRight) SafariGreen.copy(alpha = 0.22f) else if (isSelected) CoralBerry.copy(alpha = 0.22f) else Color.Transparent

            Box(
                modifier = Modifier
                    .offset(x = w * rect.x, y = h * rect.y)
                    .size(width = (w * rect.w).coerceAtLeast(48.dp), height = (h * rect.h).coerceAtLeast(48.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(tint)
                    .then(if (isSelected) Modifier.border(4.dp, borderColor, RoundedCornerShape(24.dp)) else Modifier)
                    .testTag("consonant_${lower}_check1_$choice")
                    .semantics {
                        contentDescription = "Choose letter $choice"
                        role = Role.Button
                    }
                    .clickable { onSelectLetter(choice) }
            ) {
                if (isSelected && isRight) {
                    Surface(
                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(32.dp),
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(2.dp, SafariGreen),
                        shadowElevation = 4.dp
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct", tint = SafariGreen, modifier = Modifier.fillMaxSize())
                    }
                }
            }
        }
        HotspotButton(w, h, RectHitbox(0.26f, 0.805f, 0.485f, 0.115f), RoundedCornerShape(36.dp), "lesson_next_button", if (isCorrect) "Next step" else "Select letter ${spec.letter} first", onNext)
    }
}

@Composable
private fun IllustratedStep6Check2(
    spec: ConsonantIllustratedSpec,
    lower: String,
    selectedIndex: Int?,
    isCorrect: Boolean,
    hintMessage: String?,
    onBack: () -> Unit,
    onSpeakPrompt: () -> Unit,
    onSpeakSound: () -> Unit,
    onSelectPicture: (Int) -> Unit,
    onNext: () -> Unit
) {
    val hitboxes = remember {
        listOf(
            RectHitbox(0.47f, 0.33f, 0.48f, 0.185f),
            RectHitbox(0.47f, 0.515f, 0.48f, 0.185f),
            RectHitbox(0.47f, 0.705f, 0.48f, 0.185f)
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        Image(
            painter = painterResource(id = spec.step6Check2Res),
            contentDescription = "Step 5 Mini Check 2 which picture begins with ${spec.soundLabel}",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        HotspotButton(w, h, RectHitbox(0.01f, 0.01f, 0.155f, 0.095f), CircleShape, "back_button", "Back", onBack)
        HotspotButton(w, h, RectHitbox(0.135f, 0.135f, 0.57f, 0.165f), RoundedCornerShape(36.dp), "consonant_${lower}_step6_bubble", "Hear Which picture begins with ${spec.soundLabel}", onSpeakPrompt)
        HotspotButton(w, h, RectHitbox(0.73f, 0.135f, 0.24f, 0.15f), CircleShape, "consonant_${lower}_step6_speaker", "Hear target sound", onSpeakSound)

        spec.check2Choices.forEachIndexed { idx, choice ->
            val rect = hitboxes[idx]
            val isSelected = selectedIndex == idx
            val borderColor = if (isSelected && idx == 0) SafariGreen else if (isSelected) CoralBerry else Color.Transparent
            val tint = if (isSelected && idx == 0) SafariGreen.copy(alpha = 0.22f) else if (isSelected) CoralBerry.copy(alpha = 0.20f) else Color.Transparent

            Box(
                modifier = Modifier
                    .offset(x = w * rect.x, y = h * rect.y)
                    .size(width = (w * rect.w).coerceAtLeast(48.dp), height = (h * rect.h).coerceAtLeast(48.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(tint)
                    .then(if (isSelected) Modifier.border(4.dp, borderColor, RoundedCornerShape(24.dp)) else Modifier)
                    .testTag("quiz_choice_$idx")
                    .semantics {
                        contentDescription = choice.word
                        role = Role.Button
                    }
                    .clickable { onSelectPicture(idx) }
            ) {
                if (isSelected && idx == 0) {
                    Surface(
                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(32.dp),
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(2.dp, SafariGreen),
                        shadowElevation = 4.dp
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct", tint = SafariGreen, modifier = Modifier.fillMaxSize())
                    }
                }
            }
        }

        if (hintMessage != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 12.dp, end = w * 0.50f, bottom = 18.dp)
                    .testTag("consonant_${lower}_check2_hint"),
                shape = RoundedCornerShape(18.dp),
                color = SafariCream.copy(alpha = 0.96f),
                border = BorderStroke(2.dp, if (isCorrect) SafariGreen else WoodBrown),
                shadowElevation = 5.dp
            ) {
                Text(
                    text = hintMessage,
                    style = MaterialTheme.typography.labelLarge.copy(color = BarkBrown, fontWeight = FontWeight.ExtraBold),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        HotspotButton(w, h, RectHitbox(0.495f, 0.89f, 0.435f, 0.10f), RoundedCornerShape(36.dp), "lesson_next_button", if (isCorrect) "Next step" else "Tap ${spec.anchorWord} first", onNext)
    }
}

@Composable
private fun IllustratedStep7Done(
    spec: ConsonantIllustratedSpec,
    lower: String,
    onNextLetter: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        Image(
            painter = painterResource(id = spec.step7DoneRes),
            contentDescription = "Great job you found the ${spec.letter} sound",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        HotspotButton(w, h, RectHitbox(0.16f, 0.85f, 0.68f, 0.13f), RoundedCornerShape(42.dp), "consonant_${lower}_next_letter_button", "Next letter", onNextLetter)
    }
}
