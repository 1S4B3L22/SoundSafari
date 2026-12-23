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
fun VowelOLessonScreen(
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
            1 -> onSpeak("This is O! ${lesson.spokenSound}")
            2 -> onSpeak("Listen carefully! ${lesson.spokenSound}")
            3 -> onSpeak("Can you make the sound? ${lesson.spokenSound}")
            4 -> onSpeak("Which letter did you hear? ${lesson.spokenSound}")
            5 -> onSpeak("Which picture starts with aw?")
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
            label = "vowel_o_step"
        ) { currentStep ->
            when (currentStep) {
                0 -> VowelOStep1Intro(
                    onBack = ::goBack,
                    onSpeakIntro = { onSpeak("Welcome to Vowel Valley! Let's meet the vowels!") },
                    onStart = ::goNext
                )

                1 -> VowelOStep2Meet(
                    onBack = ::goBack,
                    onSpeakBubble = { onSpeak("This is O!") },
                    onSpeakCard = { onSpeak("O. ${lesson.spokenSound}") },
                    onSpeakLetterName = { onSpeak("Letter O") },
                    onSpeakLetterSound = { onSpeak(lesson.spokenSound) },
                    onNext = ::goNext
                )

                2 -> VowelOStep3Listen(
                    onBack = ::goBack,
                    onSpeakPrompt = { onSpeak("Listen carefully!") },
                    onSpeakSound = { onSpeak(lesson.spokenSound) },
                    onNext = ::goNext
                )

                3 -> VowelOStep4Repeat(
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

                4 -> VowelOStep5Check1(
                    selectedLetter = check1Selected,
                    isCorrect = check1Correct,
                    onBack = ::goBack,
                    onSpeakPrompt = { onSpeak("Which letter did you hear?") },
                    onSpeakSound = { onSpeak(lesson.spokenSound) },
                    onSelectLetter = { choice ->
                        check1Selected = choice
                        if (choice == "O") {
                            check1Correct = true
                            onPlaySuccess()
                            onSpeak("Awesome! That is letter O!")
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
                            onSpeak("Tap the letter O! ${lesson.spokenSound}")
                        }
                    }
                )

                else -> VowelOStep6Check2(
                    selectedIndex = check2Selected,
                    evaluated = check2Evaluated,
                    isCorrect = check2Correct,
                    hintMessage = check2Hint,
                    onBack = ::goBack,
                    onSpeakPrompt = { onSpeak("Which picture starts with aw?") },
                    onSelectPicture = { idx ->
                        if (check2Evaluated || completed) return@VowelOStep6Check2
                        check2Selected = idx
                        check2Hint = null
                        val spoken = when (idx) {
                            0 -> "Octopus"
                            1 -> "Fox"
                            else -> "Giraffe"
                        }
                        onSpeak(spoken)
                    },
                    onSubmit = {
                        val chosen = check2Selected
                        if (chosen == null) {
                            onPlayTryAgain()
                            check2Hint = "Tap a picture first!"
                            onSpeak("Tap a picture first, then tap Submit!")
                            return@VowelOStep6Check2
                        }
                        if (check2Evaluated || completed) return@VowelOStep6Check2
                        check2Evaluated = true
                        if (chosen == 0) {
                            check2Correct = true
                            completed = true
                            check2Hint = "Awesome! Octopus starts with O!"
                            onPlaySuccess()
                            onSpeak("Awesome! Octopus starts with aw!")
                            scope.launch {
                                delay(950)
                                onLessonComplete()
                            }
                        } else {
                            check2Correct = false
                            onPlayTryAgain()
                            if (chosen == 1) {
                                check2Hint = "Good try! Fox starts with F. Find O!"
                                onSpeak("Good try! Fox starts with F. Try finding the picture that starts with O!")
                            } else {
                                check2Hint = "Good try! Giraffe starts with G. Find O!"
                                onSpeak("Good try! Giraffe starts with G. Try finding the picture that starts with O!")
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
private fun VowelOStep1Intro(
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
            tag = "vowel_o_step1_bubble",
            description = "Hear welcome message",
            onClick = onSpeakIntro
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.19f, 0.825f, 0.62f, 0.11f),
            shape = RoundedCornerShape(40.dp),
            tag = "vowel_o_start_button",
            description = "Start Vowel O lesson",
            onClick = onStart
        )
    }
}

@Composable
private fun VowelOStep2Meet(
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
            painter = painterResource(id = R.drawable.img_vowel_o_step2_meet),
            contentDescription = "Step 1 Meet the Letter O",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.025f, 0.01f, 0.275f, 0.07f),
            shape = RoundedCornerShape(28.dp),
            tag = "back_button",
            description = "Back",
            onClick = onBack
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.05f, 0.175f, 0.39f, 0.195f),
            shape = RoundedCornerShape(36.dp),
            tag = "vowel_o_step2_bubble",
            description = "Hear This is O",
            onClick = onSpeakBubble
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.455f, 0.165f, 0.49f, 0.445f),
            shape = RoundedCornerShape(32.dp),
            tag = "vowel_o_step2_card",
            description = "Hear O octopus",
            onClick = onSpeakCard
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.065f, 0.73f, 0.31f, 0.145f),
            shape = RoundedCornerShape(28.dp),
            tag = "letter_name_speaker",
            description = "Hear letter name O",
            onClick = onSpeakLetterName
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.39f, 0.73f, 0.305f, 0.145f),
            shape = RoundedCornerShape(28.dp),
            tag = "letter_sound_speaker",
            description = "Hear letter sound",
            onClick = onSpeakLetterSound
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.61f, 0.885f, 0.375f, 0.10f),
            shape = RoundedCornerShape(36.dp),
            tag = "lesson_next_button",
            description = "Next step",
            onClick = onNext
        )
    }
}

@Composable
private fun VowelOStep3Listen(
    onBack: () -> Unit,
    onSpeakPrompt: () -> Unit,
    onSpeakSound: () -> Unit,
    onNext: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight

        Image(
            painter = painterResource(id = R.drawable.img_vowel_o_step3_listen),
            contentDescription = "Step 2 Listen to letter O sound",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.025f, 0.01f, 0.285f, 0.07f),
            shape = RoundedCornerShape(28.dp),
            tag = "back_button",
            description = "Back",
            onClick = onBack
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.29f, 0.175f, 0.50f, 0.165f),
            shape = RoundedCornerShape(36.dp),
            tag = "vowel_o_step3_bubble",
            description = "Hear Listen carefully",
            onClick = onSpeakPrompt
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.52f, 0.36f, 0.46f, 0.495f),
            shape = RoundedCornerShape(28.dp),
            tag = "vowel_o_step3_speaker",
            description = "Listen to O octopus sound",
            onClick = onSpeakSound
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.615f, 0.865f, 0.37f, 0.105f),
            shape = RoundedCornerShape(36.dp),
            tag = "lesson_next_button",
            description = "Next step",
            onClick = onNext
        )
    }
}

@Composable
private fun VowelOStep4Repeat(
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
            painter = painterResource(id = R.drawable.img_vowel_o_step4_repeat),
            contentDescription = "Step 3 Repeat the sound of O",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.015f, 0.01f, 0.16f, 0.095f),
            shape = CircleShape,
            tag = "back_button",
            description = "Back",
            onClick = onBack
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.22f, 0.125f, 0.50f, 0.175f),
            shape = RoundedCornerShape(36.dp),
            tag = "vowel_o_step4_bubble",
            description = "Hear Can you make the sound",
            onClick = onSpeakPrompt
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.53f, 0.315f, 0.45f, 0.475f),
            shape = RoundedCornerShape(28.dp),
            tag = "vowel_o_step4_speaker",
            description = "Listen to O sound",
            onClick = onSpeakSound
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.145f, 0.785f, 0.365f, 0.11f),
            shape = RoundedCornerShape(32.dp),
            tag = "vowel_o_listen_again",
            description = "Listen again",
            onClick = onSpeakSound
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.555f, 0.795f, 0.405f, 0.105f),
            shape = RoundedCornerShape(32.dp),
            tag = "vowel_o_i_said_it",
            description = "I said the sound",
            onClick = onSaidIt
        )

        if (saidIt) {
            Surface(
                modifier = Modifier
                    .offset(x = w * 0.875f, y = h * 0.785f)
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
            box = RectHitbox(0.295f, 0.895f, 0.41f, 0.09f),
            shape = RoundedCornerShape(36.dp),
            tag = "lesson_next_button",
            description = "Next step",
            onClick = onNext
        )
    }
}

@Composable
private fun VowelOStep5Check1(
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
            "A" to RectHitbox(0.035f, 0.67f, 0.305f, 0.195f),
            "E" to RectHitbox(0.345f, 0.67f, 0.305f, 0.195f),
            "O" to RectHitbox(0.655f, 0.67f, 0.315f, 0.195f)
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight

        Image(
            painter = painterResource(id = R.drawable.img_vowel_o_step5_check1),
            contentDescription = "Step 4 Mini Check which letter did you hear",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.02f, 0.01f, 0.165f, 0.095f),
            shape = CircleShape,
            tag = "back_button",
            description = "Back",
            onClick = onBack
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.21f, 0.095f, 0.575f, 0.13f),
            shape = RoundedCornerShape(36.dp),
            tag = "vowel_o_step5_bubble",
            description = "Hear Which letter did you hear",
            onClick = onSpeakPrompt
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.52f, 0.26f, 0.465f, 0.415f),
            shape = RoundedCornerShape(28.dp),
            tag = "vowel_o_step5_speaker",
            description = "Hear target sound",
            onClick = onSpeakSound
        )

        letters.forEach { (letter, rect) ->
            val isSelected = selectedLetter == letter
            val borderColor = when {
                isSelected && letter == "O" -> SafariGreen
                isSelected -> CoralBerry
                else -> Color.Transparent
            }
            val tint = when {
                isSelected && letter == "O" -> SafariGreen.copy(alpha = 0.22f)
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
                    .testTag("vowel_o_check1_$letter")
                    .semantics {
                        contentDescription = "Choose letter $letter"
                        role = Role.Button
                    }
                    .clickable { onSelectLetter(letter) }
            ) {
                if (isSelected && letter == "O") {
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
            box = RectHitbox(0.04f, 0.865f, 0.40f, 0.11f),
            shape = RoundedCornerShape(32.dp),
            tag = "vowel_o_check1_listen_again",
            description = "Listen again",
            onClick = onSpeakSound
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.605f, 0.865f, 0.38f, 0.10f),
            shape = RoundedCornerShape(36.dp),
            tag = "lesson_next_button",
            description = if (isCorrect) "Next step" else "Select letter O first",
            onClick = onNext
        )
    }
}

@Composable
private fun VowelOStep6Check2(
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
            Triple(0, "Octopus", RectHitbox(0.115f, 0.25f, 0.405f, 0.21f)),
            Triple(1, "Fox", RectHitbox(0.53f, 0.25f, 0.43f, 0.21f)),
            Triple(2, "Giraffe", RectHitbox(0.32f, 0.465f, 0.46f, 0.245f))
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight

        Image(
            painter = painterResource(id = R.drawable.img_vowel_o_step6_check2),
            contentDescription = "Step 5 Mini Check which picture starts with aw",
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
            box = RectHitbox(0.15f, 0.115f, 0.72f, 0.135f),
            shape = RoundedCornerShape(36.dp),
            tag = "vowel_o_step6_bubble",
            description = "Hear Which picture starts with aw",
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
                    .testTag("vowel_o_check2_hint"),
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

        // Submit button sits at right-middle on O Step 6 artwork
        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.64f, 0.725f, 0.35f, 0.115f),
            shape = RoundedCornerShape(40.dp),
            tag = "lesson_submit_button",
            description = "Submit answer",
            onClick = onSubmit
        )
    }
}
