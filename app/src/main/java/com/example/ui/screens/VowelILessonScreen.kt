package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.ui.theme.SunAmber
import com.example.ui.theme.WoodBrown
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun VowelILessonScreen(
    lesson: LetterLesson,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlayTap: () -> Unit,
    onPlaySuccess: () -> Unit,
    onPlayTryAgain: () -> Unit,
    onLessonComplete: () -> Unit
) {
    // 0: Intro, 1: Meet the Letter, 2: Listen, 3: Repeat, 4: Mini Check 1, 5: Mini Check 2
    var step by remember { mutableIntStateOf(0) }
    var saidIt by remember { mutableStateOf(false) }
    var check1Selected by remember { mutableStateOf<String?>(null) }
    var check1Correct by remember { mutableStateOf(false) }
    var check2Selected by remember { mutableStateOf<Int?>(null) }
    var check2Evaluated by remember { mutableStateOf(false) }
    var check2Correct by remember { mutableStateOf(false) }
    var check2Hint by remember { mutableStateOf<String?>(null) }
    var completed by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    fun goBack() {
        onPlayTap()
        if (step > 0) {
            step--
            check2Evaluated = false
            check2Hint = null
        } else {
            onBack()
        }
    }

    fun goNext() {
        onPlayTap()
        if (step < 5) {
            step++
            check2Evaluated = false
            check2Hint = null
        }
    }

    BackHandler { goBack() }

    LaunchedEffect(step) {
        when (step) {
            0 -> onSpeak("Welcome to Vowel Valley! Let's meet the vowels!")
            1 -> onSpeak("This is I! ${lesson.spokenSound}")
            2 -> onSpeak("Listen carefully! ${lesson.spokenSound}")
            3 -> onSpeak("Can you make the sound? ${lesson.spokenSound}")
            4 -> onSpeak("Which letter did you hear? ${lesson.spokenSound}")
            5 -> onSpeak("Which picture starts with ih?")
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
            label = "vowel_i_step"
        ) { currentStep ->
            when (currentStep) {
                0 -> VowelIStep1Intro(
                    onBack = ::goBack,
                    onSpeakIntro = { onSpeak("Welcome to Vowel Valley! Let's meet the vowels!") },
                    onStart = ::goNext
                )

                1 -> VowelIStep2Meet(
                    onBack = ::goBack,
                    onSpeakBubble = { onSpeak("This is I!") },
                    onSpeakCard = { onSpeak("I. ${lesson.spokenSound}") },
                    onSpeakLetterName = { onSpeak("Letter I") },
                    onSpeakLetterSound = { onSpeak(lesson.spokenSound) },
                    onNext = ::goNext
                )

                2 -> VowelIStep3Listen(
                    onBack = ::goBack,
                    onSpeakPrompt = { onSpeak("Listen carefully!") },
                    onSpeakSound = { onSpeak(lesson.spokenSound) },
                    onNext = ::goNext
                )

                3 -> VowelIStep4Repeat(
                    saidIt = saidIt,
                    onBack = ::goBack,
                    onSpeakPrompt = { onSpeak("Can you make the sound?") },
                    onSpeakSound = { onSpeak(lesson.spokenSound) },
                    onSaidIt = {
                        saidIt = true
                        onPlaySuccess()
                        onSpeak("Great job!")
                    },
                    onNext = ::goNext
                )

                4 -> VowelIStep5Check1(
                    selectedLetter = check1Selected,
                    isCorrect = check1Correct,
                    onBack = ::goBack,
                    onSpeakPrompt = { onSpeak("Which letter did you hear?") },
                    onSpeakSound = { onSpeak(lesson.spokenSound) },
                    onSelectLetter = { choice ->
                        check1Selected = choice
                        if (choice == "I") {
                            check1Correct = true
                            onPlaySuccess()
                            onSpeak("Awesome! That is letter I!")
                        } else {
                            check1Correct = false
                            onPlayTryAgain()
                            onSpeak("Good try! That is $choice. Listen again: ${lesson.spokenSound}")
                        }
                    },
                    onNext = {
                        if (check1Correct) {
                            goNext()
                        } else {
                            onPlayTryAgain()
                            onSpeak("Tap the letter I! ${lesson.spokenSound}")
                        }
                    }
                )

                else -> VowelIStep6Check2(
                    selectedIndex = check2Selected,
                    evaluated = check2Evaluated,
                    isCorrect = check2Correct,
                    hintMessage = check2Hint,
                    onBack = ::goBack,
                    onSpeakPrompt = { onSpeak("Which picture starts with ih?") },
                    onSelectPicture = { idx ->
                        if (check2Evaluated || completed) return@VowelIStep6Check2
                        check2Selected = idx
                        check2Hint = null
                        val spoken = when (idx) {
                            0 -> "Iguana"
                            1 -> "Rhino"
                            else -> "Elephant"
                        }
                        onSpeak(spoken)
                    },
                    onSubmit = {
                        val chosen = check2Selected
                        if (chosen == null) {
                            onPlayTryAgain()
                            check2Hint = "Tap a picture first!"
                            onSpeak("Tap a picture first, then tap Submit!")
                            return@VowelIStep6Check2
                        }
                        if (check2Evaluated || completed) return@VowelIStep6Check2
                        check2Evaluated = true
                        if (chosen == 0) {
                            check2Correct = true
                            completed = true
                            check2Hint = "Awesome! Iguana starts with I!"
                            onPlaySuccess()
                            onSpeak("Awesome! Iguana starts with ih!")
                            scope.launch {
                                delay(950)
                                onLessonComplete()
                            }
                        } else {
                            check2Correct = false
                            onPlayTryAgain()
                            if (chosen == 1) {
                                check2Hint = "Good try! Rhino starts with R. Find I!"
                                onSpeak("Good try! Rhino starts with R. Try finding the picture that starts with I!")
                            } else {
                                check2Hint = "Good try! Elephant starts with E. Find I!"
                                onSpeak("Good try! Elephant starts with E. Try finding the picture that starts with I!")
                            }
                            scope.launch {
                                delay(1400)
                                check2Evaluated = false
                                check2Selected = null
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun VowelIStep1Intro(
    onBack: () -> Unit,
    onSpeakIntro: () -> Unit,
    onStart: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight

        // Reuses the identical Vowel Valley Welcome artwork
        Image(
            painter = painterResource(id = R.drawable.img_vowel_a_step1_intro),
            contentDescription = "Vowel Valley introduction screen",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.02f, 0.01f, 0.27f, 0.07f),
            shape = RoundedCornerShape(28.dp),
            tag = "back_button",
            description = "Back",
            onClick = onBack
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.50f, 0.41f, 0.49f, 0.19f),
            shape = RoundedCornerShape(36.dp),
            tag = "vowel_i_step1_bubble",
            description = "Hear welcome message",
            onClick = onSpeakIntro
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.19f, 0.825f, 0.62f, 0.11f),
            shape = RoundedCornerShape(40.dp),
            tag = "vowel_i_start_button",
            description = "Start Vowel I lesson",
            onClick = onStart
        )
    }
}

@Composable
private fun VowelIStep2Meet(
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
            painter = painterResource(id = R.drawable.img_vowel_i_step2_meet),
            contentDescription = "Step 1 Meet the Letter I",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.025f, 0.008f, 0.265f, 0.064f),
            shape = RoundedCornerShape(28.dp),
            tag = "back_button",
            description = "Back",
            onClick = onBack
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.05f, 0.185f, 0.40f, 0.195f),
            shape = RoundedCornerShape(36.dp),
            tag = "vowel_i_step2_bubble",
            description = "Hear This is I",
            onClick = onSpeakBubble
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.455f, 0.175f, 0.49f, 0.435f),
            shape = RoundedCornerShape(32.dp),
            tag = "vowel_i_step2_card",
            description = "Hear I iguana",
            onClick = onSpeakCard
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.27f, 0.755f, 0.255f, 0.132f),
            shape = RoundedCornerShape(28.dp),
            tag = "letter_name_speaker",
            description = "Hear letter name I",
            onClick = onSpeakLetterName
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.535f, 0.755f, 0.255f, 0.132f),
            shape = RoundedCornerShape(28.dp),
            tag = "letter_sound_speaker",
            description = "Hear letter sound",
            onClick = onSpeakLetterSound
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.62f, 0.895f, 0.37f, 0.098f),
            shape = RoundedCornerShape(36.dp),
            tag = "lesson_next_button",
            description = "Next step",
            onClick = onNext
        )
    }
}

@Composable
private fun VowelIStep3Listen(
    onBack: () -> Unit,
    onSpeakPrompt: () -> Unit,
    onSpeakSound: () -> Unit,
    onNext: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight

        Image(
            painter = painterResource(id = R.drawable.img_vowel_i_step3_listen),
            contentDescription = "Step 2 Listen to letter I sound",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.025f, 0.01f, 0.185f, 0.125f),
            shape = CircleShape,
            tag = "back_button",
            description = "Back",
            onClick = onBack
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.24f, 0.155f, 0.51f, 0.175f),
            shape = RoundedCornerShape(36.dp),
            tag = "vowel_i_step3_bubble",
            description = "Hear Listen carefully",
            onClick = onSpeakPrompt
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.53f, 0.33f, 0.45f, 0.505f),
            shape = RoundedCornerShape(28.dp),
            tag = "vowel_i_step3_speaker",
            description = "Listen to I iguana sound",
            onClick = onSpeakSound
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.60f, 0.86f, 0.385f, 0.105f),
            shape = RoundedCornerShape(36.dp),
            tag = "lesson_next_button",
            description = "Next step",
            onClick = onNext
        )
    }
}

@Composable
private fun VowelIStep4Repeat(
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
            painter = painterResource(id = R.drawable.img_vowel_i_step4_repeat),
            contentDescription = "Step 3 Repeat the sound of I",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.025f, 0.01f, 0.165f, 0.105f),
            shape = CircleShape,
            tag = "back_button",
            description = "Back",
            onClick = onBack
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.21f, 0.125f, 0.51f, 0.19f),
            shape = RoundedCornerShape(36.dp),
            tag = "vowel_i_step4_bubble",
            description = "Hear Can you make the sound",
            onClick = onSpeakPrompt
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.53f, 0.315f, 0.455f, 0.445f),
            shape = RoundedCornerShape(28.dp),
            tag = "vowel_i_step4_speaker",
            description = "Listen to I sound",
            onClick = onSpeakSound
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.14f, 0.765f, 0.375f, 0.125f),
            shape = RoundedCornerShape(32.dp),
            tag = "vowel_i_listen_again",
            description = "Listen again",
            onClick = onSpeakSound
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.555f, 0.765f, 0.355f, 0.125f),
            shape = RoundedCornerShape(32.dp),
            tag = "vowel_i_i_said_it",
            description = "I said the sound",
            onClick = onSaidIt
        )

        if (saidIt) {
            Surface(
                modifier = Modifier
                    .offset(x = w * 0.84f, y = h * 0.758f)
                    .size(32.dp),
                shape = CircleShape,
                color = Color.White,
                border = BorderStroke(2.dp, SafariGreen),
                shadowElevation = 4.dp
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Great job saying the sound",
                    tint = SafariGreen,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.295f, 0.895f, 0.415f, 0.095f),
            shape = RoundedCornerShape(36.dp),
            tag = "lesson_next_button",
            description = "Next step",
            onClick = onNext
        )
    }
}

@Composable
private fun VowelIStep5Check1(
    selectedLetter: String?,
    isCorrect: Boolean,
    onBack: () -> Unit,
    onSpeakPrompt: () -> Unit,
    onSpeakSound: () -> Unit,
    onSelectLetter: (String) -> Unit,
    onNext: () -> Unit
) {
    val letters = remember {
        listOf(
            "A" to RectHitbox(0.045f, 0.675f, 0.305f, 0.19f),
            "I" to RectHitbox(0.355f, 0.675f, 0.30f, 0.19f),
            "E" to RectHitbox(0.66f, 0.675f, 0.30f, 0.19f)
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight

        Image(
            painter = painterResource(id = R.drawable.img_vowel_i_step5_check1),
            contentDescription = "Step 4 Mini Check which letter did you hear",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.015f, 0.01f, 0.175f, 0.115f),
            shape = CircleShape,
            tag = "back_button",
            description = "Back",
            onClick = onBack
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.21f, 0.125f, 0.60f, 0.145f),
            shape = RoundedCornerShape(36.dp),
            tag = "vowel_i_step5_bubble",
            description = "Hear Which letter did you hear",
            onClick = onSpeakPrompt
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.54f, 0.31f, 0.445f, 0.355f),
            shape = RoundedCornerShape(28.dp),
            tag = "vowel_i_step5_speaker",
            description = "Hear target sound",
            onClick = onSpeakSound
        )

        letters.forEach { (letter, rect) ->
            val isSelected = selectedLetter == letter
            val borderColor = when {
                isSelected && letter == "I" -> SafariGreen
                isSelected -> CoralBerry
                else -> Color.Transparent
            }
            val tint = when {
                isSelected && letter == "I" -> SafariGreen.copy(alpha = 0.22f)
                isSelected -> CoralBerry.copy(alpha = 0.22f)
                else -> Color.Transparent
            }

            Box(
                modifier = Modifier
                    .offset(x = w * rect.x, y = h * rect.y)
                    .size(
                        width = (w * rect.w).coerceAtLeast(48.dp),
                        height = (h * rect.h).coerceAtLeast(48.dp)
                    )
                    .clip(RoundedCornerShape(24.dp))
                    .background(tint)
                    .then(
                        if (isSelected) Modifier.border(4.dp, borderColor, RoundedCornerShape(24.dp))
                        else Modifier
                    )
                    .testTag("vowel_i_check1_$letter")
                    .semantics {
                        contentDescription = "Choose letter $letter"
                        role = Role.Button
                    }
                    .clickable { onSelectLetter(letter) }
            ) {
                if (isSelected && letter == "I") {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(30.dp),
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(2.dp, SafariGreen),
                        shadowElevation = 4.dp
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Correct",
                            tint = SafariGreen,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.06f, 0.872f, 0.36f, 0.12f),
            shape = RoundedCornerShape(32.dp),
            tag = "vowel_i_check1_listen_again",
            description = "Listen again",
            onClick = onSpeakSound
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.61f, 0.872f, 0.375f, 0.105f),
            shape = RoundedCornerShape(36.dp),
            tag = "lesson_next_button",
            description = if (isCorrect) "Next step" else "Select letter I first",
            onClick = onNext
        )
    }
}

@Composable
private fun VowelIStep6Check2(
    selectedIndex: Int?,
    evaluated: Boolean,
    isCorrect: Boolean,
    hintMessage: String?,
    onBack: () -> Unit,
    onSpeakPrompt: () -> Unit,
    onSelectPicture: (Int) -> Unit,
    onSubmit: () -> Unit
) {
    val pictures = remember {
        listOf(
            Triple(0, "Iguana", RectHitbox(0.16f, 0.265f, 0.37f, 0.19f)),
            Triple(1, "Rhino", RectHitbox(0.545f, 0.265f, 0.385f, 0.19f)),
            Triple(2, "Elephant", RectHitbox(0.32f, 0.465f, 0.44f, 0.195f))
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight

        Image(
            painter = painterResource(id = R.drawable.img_vowel_i_step6_check2),
            contentDescription = "Step 5 Mini Check which picture starts with ih",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        // Baked-in orange Back button top-left
        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.015f, 0.01f, 0.155f, 0.11f),
            shape = CircleShape,
            tag = "back_button",
            description = "Back",
            onClick = onBack
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.18f, 0.125f, 0.68f, 0.14f),
            shape = RoundedCornerShape(36.dp),
            tag = "vowel_i_step6_bubble",
            description = "Hear Which picture starts with ih",
            onClick = onSpeakPrompt
        )

        pictures.forEach { (idx, name, rect) ->
            val isSelected = selectedIndex == idx
            val borderColor = when {
                evaluated && isSelected && isCorrect -> SafariGreen
                evaluated && isSelected && !isCorrect -> CoralBerry
                isSelected -> SunAmber
                else -> Color.Transparent
            }
            val tint = when {
                evaluated && isSelected && isCorrect -> SafariGreen.copy(alpha = 0.24f)
                evaluated && isSelected && !isCorrect -> CoralBerry.copy(alpha = 0.22f)
                isSelected -> SunAmber.copy(alpha = 0.18f)
                else -> Color.Transparent
            }

            Box(
                modifier = Modifier
                    .offset(x = w * rect.x, y = h * rect.y)
                    .size(
                        width = (w * rect.w).coerceAtLeast(48.dp),
                        height = (h * rect.h).coerceAtLeast(48.dp)
                    )
                    .clip(RoundedCornerShape(24.dp))
                    .background(tint)
                    .then(
                        if (isSelected) Modifier.border(4.dp, borderColor, RoundedCornerShape(24.dp))
                        else Modifier
                    )
                    .testTag("quiz_choice_$idx")
                    .semantics {
                        contentDescription = name
                        role = Role.Button
                    }
                    .clickable(enabled = !evaluated) { onSelectPicture(idx) }
            ) {
                if (evaluated && isSelected && isCorrect) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(32.dp),
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(2.dp, SafariGreen),
                        shadowElevation = 4.dp
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Correct",
                            tint = SafariGreen,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        if (hintMessage != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = h * 0.285f)
                    .testTag("vowel_i_check2_hint"),
                shape = RoundedCornerShape(18.dp),
                color = SafariCream.copy(alpha = 0.96f),
                border = BorderStroke(2.dp, if (isCorrect) SafariGreen else WoodBrown),
                shadowElevation = 5.dp
            ) {
                Text(
                    text = hintMessage,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = BarkBrown,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        // Submit button sits at right-middle on I Step 6 artwork
        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.64f, 0.725f, 0.345f, 0.11f),
            shape = RoundedCornerShape(40.dp),
            tag = "lesson_submit_button",
            description = "Submit answer",
            onClick = onSubmit
        )
    }
}
