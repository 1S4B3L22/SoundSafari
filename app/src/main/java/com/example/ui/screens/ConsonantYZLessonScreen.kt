package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LetterLesson
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.CoralBerry
import com.example.ui.theme.DeepJungle
import com.example.ui.theme.SafariCream
import com.example.ui.theme.SafariGreen
import com.example.ui.theme.WoodBrown

private data class YZCardItem(
    val word: String,
    val startLetter: String,
    @DrawableRes val imageRes: Int? = null
)

private data class YZLessonSpec(
    val letter: String,
    val soundLabel: String,
    val soundSpeech: String,
    val anchorWord: String,
    val wordRest: String,
    val check1Choices: List<String>,
    val check2Choices: List<YZCardItem>,
    @DrawableRes val anchorImageRes: Int? = null
)

private val yzSpecs = mapOf(
    "Y" to YZLessonSpec(
        letter = "Y",
        soundLabel = "/y/",
        soundSpeech = "yuh",
        anchorWord = "Yarn",
        wordRest = "arn",
        check1Choices = listOf("Y", "R", "D"),
        check2Choices = listOf(
            YZCardItem("Yarn", "Y", null),
            YZCardItem("Rhino", "R", R.drawable.img_card_rhino),
            YZCardItem("Duck", "D", R.drawable.img_card_duck)
        )
    ),
    "Z" to YZLessonSpec(
        letter = "Z",
        soundLabel = "/z/",
        soundSpeech = "zzz",
        anchorWord = "Zebra",
        wordRest = "ebra",
        check1Choices = listOf("Z", "T", "B"),
        check2Choices = listOf(
            YZCardItem("Zebra", "Z", R.drawable.img_card_zebra),
            YZCardItem("Tiger", "T", R.drawable.img_card_tiger),
            YZCardItem("Ball", "B", R.drawable.img_card_ball)
        ),
        anchorImageRes = R.drawable.img_card_zebra
    )
)

@Composable
internal fun ConsonantYZLessonScreen(
    letter: String,
    lesson: LetterLesson,
    onBack: () -> Unit,
    onHome: () -> Unit = onBack,
    onSpeak: (String) -> Unit,
    onPlayTap: () -> Unit,
    onPlaySuccess: () -> Unit,
    onPlayTryAgain: () -> Unit,
    onLessonComplete: () -> Unit
) {
    val spec = remember(letter) { yzSpecs[letter.uppercase()] ?: yzSpecs.getValue("Y") }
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
                0 -> YZStep1Intro(
                    lower = lower,
                    letter = spec.letter,
                    onHome = {
                        onPlayTap()
                        onHome()
                    },
                    onSpeakBanner = { onSpeak("Let's explore the consonants!") },
                    onStart = ::goNext
                )

                1 -> YZStep2Meet(
                    spec = spec,
                    lower = lower,
                    onBack = ::goBack,
                    onSpeakBubble = { onSpeak("Let's explore the letter ${spec.letter}!") },
                    onSpeakCard = { onSpeak("${spec.letter}. ${lesson.spokenSound}") },
                    onSpeakLetterName = { onSpeak("Letter ${spec.letter}") },
                    onSpeakLetterSound = { onSpeak(lesson.spokenSound) },
                    onNext = ::goNext
                )

                2 -> YZStep3Listen(
                    spec = spec,
                    lower = lower,
                    onBack = ::goBack,
                    onSpeakPrompt = { onSpeak("Listen carefully!") },
                    onSpeakSound = { onSpeak(lesson.spokenSound) },
                    onNext = ::goNext
                )

                3 -> YZStep4Repeat(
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

                4 -> YZStep5Check1(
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

                5 -> YZStep6Check2(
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

                else -> YZStep7Done(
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
private fun YZStep1Intro(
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
private fun YZStep2Meet(
    spec: YZLessonSpec,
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
            painter = painterResource(id = R.drawable.img_consonant_tpl_step2_meet),
            contentDescription = "Step 1 Meet the Letter ${spec.letter}",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        // Bubble glossy letter (Y! or Z!)
        Box(
            modifier = Modifier
                .offset(x = w * 0.16f, y = h * 0.275f)
                .size(width = w * 0.21f, height = h * 0.095f),
            contentAlignment = Alignment.Center
        ) {
            Glossy3DLetter("${spec.letter}!", Color(0xFF0B86F3), fontSize = (w.value * 0.135f).coerceIn(36f, 62f))
        }

        // Parchment board content (Y y / Z z + Illustration + yarn / zebra)
        Column(
            modifier = Modifier
                .offset(x = w * 0.49f, y = h * 0.24f)
                .size(width = w * 0.43f, height = h * 0.39f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val letterSp = (w.value * 0.175f).coerceIn(48f, 84f)
                Glossy3DLetter(spec.letter, Color(0xFF0A85F5), fontSize = letterSp)
                Glossy3DLetter(lower, Color(0xFF0A85F5), fontSize = letterSp)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .weight(1f)
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                if (spec.anchorImageRes != null) {
                    Image(
                        painter = painterResource(id = spec.anchorImageRes),
                        contentDescription = spec.anchorWord,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(18.dp))
                    )
                } else {
                    KawaiiYarnIllustration(modifier = Modifier.size((w * 0.29f).coerceAtMost(130.dp)))
                }
            }

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color(0xFF0A85F5))) { append(lower) }
                    withStyle(SpanStyle(color = Color(0xFF3E1C0A))) { append(spec.wordRest) }
                },
                fontSize = (w.value * 0.105f).coerceIn(28f, 46f).sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        }

        HotspotButton(w, h, RectHitbox(0.015f, 0.01f, 0.15f, 0.095f), CircleShape, "back_button", "Back", onBack)
        HotspotButton(w, h, RectHitbox(0.04f, 0.18f, 0.40f, 0.21f), RoundedCornerShape(36.dp), "consonant_${lower}_step2_bubble", "Hear Let's explore the letter ${spec.letter}", onSpeakBubble)
        HotspotButton(w, h, RectHitbox(0.415f, 0.21f, 0.545f, 0.445f), RoundedCornerShape(28.dp), "consonant_${lower}_step2_card", "Hear ${spec.letter} ${spec.anchorWord}", onSpeakCard)
        HotspotButton(w, h, RectHitbox(0.41f, 0.66f, 0.285f, 0.17f), RoundedCornerShape(28.dp), "letter_name_speaker", "Hear letter name ${spec.letter}", onSpeakLetterName)
        HotspotButton(w, h, RectHitbox(0.695f, 0.66f, 0.285f, 0.17f), RoundedCornerShape(28.dp), "letter_sound_speaker", "Hear letter sound", onSpeakLetterSound)
        HotspotButton(w, h, RectHitbox(0.45f, 0.85f, 0.47f, 0.11f), RoundedCornerShape(36.dp), "lesson_next_button", "Next step", onNext)
    }
}

@Composable
private fun YZStep3Listen(
    spec: YZLessonSpec,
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
            painter = painterResource(id = R.drawable.img_consonant_tpl_step3_listen),
            contentDescription = "Step 2 Listen to letter ${spec.letter} sound",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .offset(x = w * 0.62f, y = h * 0.625f)
                .size(width = w * 0.28f, height = h * 0.105f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = spec.soundLabel,
                color = Color(0xFF2B1307),
                fontSize = (w.value * 0.145f).coerceIn(40f, 64f).sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
        }
        HotspotButton(w, h, RectHitbox(0.015f, 0.01f, 0.15f, 0.095f), CircleShape, "back_button", "Back", onBack)
        HotspotButton(w, h, RectHitbox(0.07f, 0.185f, 0.45f, 0.185f), RoundedCornerShape(36.dp), "consonant_${lower}_step3_bubble", "Hear Listen carefully", onSpeakPrompt)
        HotspotButton(w, h, RectHitbox(0.47f, 0.335f, 0.50f, 0.435f), RoundedCornerShape(28.dp), "consonant_${lower}_step3_speaker", "Listen to ${spec.letter} sound", onSpeakSound)
        HotspotButton(w, h, RectHitbox(0.56f, 0.87f, 0.42f, 0.11f), RoundedCornerShape(36.dp), "lesson_next_button", "Next step", onNext)
    }
}

@Composable
private fun YZStep4Repeat(
    spec: YZLessonSpec,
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
            painter = painterResource(id = R.drawable.img_consonant_tpl_step4_repeat),
            contentDescription = "Step 3 Repeat the sound of ${spec.letter}",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .offset(x = w * 0.62f, y = h * 0.25f)
                .size(width = w * 0.22f, height = h * 0.06f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${spec.soundLabel}.",
                color = Color(0xFF2B1307),
                fontSize = (w.value * 0.075f).coerceIn(22f, 34f).sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Box(
            modifier = Modifier
                .offset(x = w * 0.64f, y = h * 0.55f)
                .size(width = w * 0.22f, height = h * 0.085f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = spec.soundLabel,
                color = Color(0xFF2B1307),
                fontSize = (w.value * 0.125f).coerceIn(36f, 56f).sp,
                fontWeight = FontWeight.Black
            )
        }
        HotspotButton(w, h, RectHitbox(0.015f, 0.01f, 0.16f, 0.095f), CircleShape, "back_button", "Back", onBack)
        HotspotButton(w, h, RectHitbox(0.40f, 0.135f, 0.58f, 0.21f), RoundedCornerShape(36.dp), "consonant_${lower}_step4_bubble", "Hear Now you try say the sound", onSpeakPrompt)
        HotspotButton(w, h, RectHitbox(0.55f, 0.345f, 0.34f, 0.215f), CircleShape, "consonant_${lower}_step4_mic", "Say the ${spec.letter} sound", onSaidIt)
        HotspotButton(w, h, RectHitbox(0.25f, 0.66f, 0.36f, 0.20f), RoundedCornerShape(32.dp), "consonant_${lower}_listen_again", "Listen again", onSpeakSound)
        HotspotButton(w, h, RectHitbox(0.61f, 0.655f, 0.35f, 0.205f), RoundedCornerShape(32.dp), "consonant_${lower}_i_said_it", "I said the sound", onSaidIt)

        if (saidIt) {
            Surface(
                modifier = Modifier.offset(x = w * 0.875f, y = h * 0.65f).size(32.dp),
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
private fun YZStep5Check1(
    spec: YZLessonSpec,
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
    val cardColors = remember { listOf(Color(0xFF0A85F5), Color(0xFFFFB200), Color(0xFFE5222C)) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        Image(
            painter = painterResource(id = R.drawable.img_consonant_tpl_step5_check1),
            contentDescription = "Step 4 Mini Check 1 which letter did you hear",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .offset(x = w * 0.76f, y = h * 0.468f)
                .size(width = w * 0.17f, height = h * 0.065f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = spec.soundLabel,
                color = Color(0xFF2B1307),
                fontSize = (w.value * 0.088f).coerceIn(26f, 40f).sp,
                fontWeight = FontWeight.Black
            )
        }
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
                    .clickable { onSelectLetter(choice) },
                contentAlignment = Alignment.Center
            ) {
                Glossy3DLetter(choice, cardColors[index], fontSize = (w.value * 0.21f).coerceIn(58f, 96f))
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
private fun YZStep6Check2(
    spec: YZLessonSpec,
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
            painter = painterResource(id = R.drawable.img_consonant_tpl_step6_check2),
            contentDescription = "Step 5 Mini Check 2 which picture begins with ${spec.soundLabel}",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .offset(x = w * 0.515f, y = h * 0.205f)
                .size(width = w * 0.15f, height = h * 0.055f),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "${spec.soundLabel}?",
                color = Color(0xFF2B1307),
                fontSize = (w.value * 0.068f).coerceIn(20f, 30f).sp,
                fontWeight = FontWeight.Black
            )
        }
        Box(
            modifier = Modifier
                .offset(x = w * 0.765f, y = h * 0.275f)
                .size(width = w * 0.17f, height = h * 0.062f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = spec.soundLabel,
                color = Color(0xFF2B1307),
                fontSize = (w.value * 0.088f).coerceIn(26f, 40f).sp,
                fontWeight = FontWeight.Black
            )
        }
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
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        if (choice.imageRes != null) {
                            Image(
                                painter = painterResource(id = choice.imageRes),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxHeight()
                            )
                        } else {
                            KawaiiYarnIllustration(modifier = Modifier.size((h * 0.115f).coerceAtMost(84.dp)))
                        }
                    }
                    Text(
                        text = choice.word,
                        color = Color(0xFF2B1307),
                        fontSize = (w.value * 0.056f).coerceIn(16f, 24f).sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                }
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
private fun YZStep7Done(
    spec: YZLessonSpec,
    lower: String,
    onNextLetter: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        Image(
            painter = painterResource(id = R.drawable.img_consonant_tpl_step7_done),
            contentDescription = "Great job you found the ${spec.letter} sound",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .offset(x = w * 0.568f, y = h * 0.258f)
                .size(width = w * 0.125f, height = h * 0.052f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = spec.soundLabel,
                color = Color(0xFF7B1912),
                fontSize = (w.value * 0.070f).coerceIn(20f, 30f).sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
        }
        HotspotButton(w, h, RectHitbox(0.16f, 0.85f, 0.68f, 0.13f), RoundedCornerShape(42.dp), "consonant_${lower}_next_letter_button", "Next letter", onNextLetter)
    }
}

@Composable
private fun Glossy3DLetter(
    text: String,
    fillColor: Color,
    fontSize: Float
) {
    val darker = Color(
        red = (fillColor.red * 0.55f).coerceIn(0f, 1f),
        green = (fillColor.green * 0.55f).coerceIn(0f, 1f),
        blue = (fillColor.blue * 0.55f).coerceIn(0f, 1f)
    )
    Box(contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = TextStyle(color = darker, fontSize = fontSize.sp, fontWeight = FontWeight.Black),
            modifier = Modifier.offset(x = 2.dp, y = 3.dp)
        )
        Text(
            text = text,
            style = TextStyle(color = fillColor, fontSize = fontSize.sp, fontWeight = FontWeight.Black)
        )
    }
}

@Composable
private fun KawaiiYarnIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.48f
        val cy = h * 0.48f
        val r = minOf(w, h) * 0.36f

        // Soft shadow
        drawOval(
            color = Color(0x337A4B20),
            topLeft = Offset(cx - r * 0.9f, cy + r * 0.85f),
            size = Size(r * 1.85f, r * 0.28f)
        )

        // Curled yarn tail on right
        val tail = Path().apply {
            moveTo(cx + r * 0.72f, cy + r * 0.48f)
            cubicTo(cx + r * 1.25f, cy + r * 0.75f, cx + r * 0.92f, cy + r * 1.08f, cx + r * 1.32f, cy + r * 0.95f)
        }
        drawPath(tail, color = Color(0xFFB7245C), style = Stroke(width = r * 0.14f, cap = StrokeCap.Round))
        drawPath(tail, color = Color(0xFFFF6B9D), style = Stroke(width = r * 0.09f, cap = StrokeCap.Round))

        // Main wool ball
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFF9EC4), Color(0xFFFF5C93), Color(0xFFD12D67)),
                center = Offset(cx - r * 0.28f, cy - r * 0.28f),
                radius = r * 1.35f
            ),
            radius = r,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = Color(0xFF7D193D),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = r * 0.08f)
        )

        // Golden & pink yarn wrap bands
        drawArc(
            color = Color(0xFFFFD166),
            startAngle = -55f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.78f, cy - r * 0.78f),
            size = Size(r * 1.56f, r * 1.15f),
            style = Stroke(width = r * 0.085f, cap = StrokeCap.Round)
        )
        drawArc(
            color = Color(0xFFB7245C),
            startAngle = 155f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.85f, cy - r * 0.62f),
            size = Size(r * 1.45f, r * 1.25f),
            style = Stroke(width = r * 0.07f, cap = StrokeCap.Round)
        )

        // Cute kawaii eyes, blush & smile
        val eyeY = cy + r * 0.02f
        val eyeOffset = r * 0.34f
        drawCircle(Color(0xFF2B1307), radius = r * 0.13f, center = Offset(cx - eyeOffset, eyeY))
        drawCircle(Color(0xFF2B1307), radius = r * 0.13f, center = Offset(cx + eyeOffset, eyeY))
        drawCircle(Color.White, radius = r * 0.048f, center = Offset(cx - eyeOffset - r * 0.04f, eyeY - r * 0.04f))
        drawCircle(Color.White, radius = r * 0.048f, center = Offset(cx + eyeOffset - r * 0.04f, eyeY - r * 0.04f))
        drawCircle(Color(0x66FF2E63), radius = r * 0.13f, center = Offset(cx - r * 0.54f, eyeY + r * 0.16f))
        drawCircle(Color(0x66FF2E63), radius = r * 0.13f, center = Offset(cx + r * 0.54f, eyeY + r * 0.16f))

        drawArc(
            color = Color(0xFF2B1307),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.18f, eyeY + r * 0.04f),
            size = Size(r * 0.36f, r * 0.28f),
            style = Stroke(width = r * 0.065f, cap = StrokeCap.Round)
        )
    }
}
