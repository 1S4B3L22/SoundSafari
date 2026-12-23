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

@Composable
fun ConsonantBLessonScreen(
    lesson: LetterLesson,
    onBack: () -> Unit,
    onHome: () -> Unit = onBack,
    onSpeak: (String) -> Unit,
    onPlayTap: () -> Unit,
    onPlaySuccess: () -> Unit,
    onPlayTryAgain: () -> Unit,
    onLessonComplete: () -> Unit
) {
    // 0: Intro, 1: Meet the Letter, 2: Listen, 3: Repeat, 4: Mini Check 1, 5: Mini Check 2, 6: Great Job
    var step by remember { mutableIntStateOf(0) }
    var saidIt by remember { mutableStateOf(false) }
    var check1Selected by remember { mutableStateOf<String?>(null) }
    var check1Correct by remember { mutableStateOf(false) }
    var check2Selected by remember { mutableStateOf<Int?>(null) }
    var check2Correct by remember { mutableStateOf(false) }
    var check2Hint by remember { mutableStateOf<String?>(null) }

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

    LaunchedEffect(step) {
        when (step) {
            0 -> onSpeak("Welcome to Consonant Canyon! Let's explore the consonants!")
            1 -> onSpeak("Let's explore the letter B! ${lesson.spokenSound}")
            2 -> onSpeak("Listen carefully! ${lesson.spokenSound}")
            3 -> onSpeak("Now you try! Say the sound buh.")
            4 -> onSpeak("Which letter did you hear? ${lesson.spokenSound}")
            5 -> onSpeak("Which picture begins with buh?")
            6 -> {
                onPlaySuccess()
                onSpeak("Great job! You found the B sound!")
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
            label = "consonant_b_step"
        ) { currentStep ->
            when (currentStep) {
                0 -> ConsonantBStep1Intro(
                    onHome = {
                        onPlayTap()
                        onHome()
                    },
                    onSpeakBanner = { onSpeak("Let's explore the consonants!") },
                    onStart = ::goNext
                )

                1 -> ConsonantBStep2Meet(
                    onBack = ::goBack,
                    onSpeakBubble = { onSpeak("Let's explore the letter B!") },
                    onSpeakCard = { onSpeak("B. ${lesson.spokenSound}") },
                    onSpeakLetterName = { onSpeak("Letter B") },
                    onSpeakLetterSound = { onSpeak(lesson.spokenSound) },
                    onNext = ::goNext
                )

                2 -> ConsonantBStep3Listen(
                    onBack = ::goBack,
                    onSpeakPrompt = { onSpeak("Listen carefully!") },
                    onSpeakSound = { onSpeak(lesson.spokenSound) },
                    onNext = ::goNext
                )

                3 -> ConsonantBStep4Repeat(
                    saidIt = saidIt,
                    onBack = ::goBack,
                    onSpeakPrompt = { onSpeak("Now you try! Say the sound buh.") },
                    onSpeakSound = { onSpeak(lesson.spokenSound) },
                    onSaidIt = {
                        saidIt = true
                        onPlaySuccess()
                        onSpeak("Great job!")
                    },
                    onNext = ::goNext
                )

                4 -> ConsonantBStep5Check1(
                    selectedLetter = check1Selected,
                    isCorrect = check1Correct,
                    onBack = ::goBack,
                    onSpeakPrompt = { onSpeak("Which letter did you hear?") },
                    onSpeakSound = { onSpeak(lesson.spokenSound) },
                    onSelectLetter = { choice ->
                        check1Selected = choice
                        if (choice == "B") {
                            check1Correct = true
                            onPlaySuccess()
                            onSpeak("Awesome! That is letter B!")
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
                            onSpeak("Tap the letter B! ${lesson.spokenSound}")
                        }
                    }
                )

                5 -> ConsonantBStep6Check2(
                    selectedIndex = check2Selected,
                    isCorrect = check2Correct,
                    hintMessage = check2Hint,
                    onBack = ::goBack,
                    onSpeakPrompt = { onSpeak("Which picture begins with buh?") },
                    onSpeakSound = { onSpeak(lesson.spokenSound) },
                    onSelectPicture = { idx ->
                        check2Selected = idx
                        when (idx) {
                            0 -> {
                                check2Correct = true
                                check2Hint = "Awesome! Ball begins with /b/!"
                                onPlaySuccess()
                                onSpeak("Awesome! Ball begins with buh!")
                            }

                            1 -> {
                                check2Correct = false
                                check2Hint = "Good try! Monkey starts with M. Find /b/!"
                                onPlayTryAgain()
                                onSpeak("Good try! Monkey starts with M. Try finding the picture that starts with B!")
                            }

                            else -> {
                                check2Correct = false
                                check2Hint = "Good try! Sun starts with S. Find /b/!"
                                onPlayTryAgain()
                                onSpeak("Good try! Sun starts with S. Try finding the picture that starts with B!")
                            }
                        }
                    },
                    onNext = {
                        if (check2Correct) {
                            goNext()
                        } else {
                            onPlayTryAgain()
                            check2Hint = "Tap Ball for the /b/ sound!"
                            onSpeak("Tap the picture that begins with buh!")
                        }
                    }
                )

                else -> ConsonantBStep7Done(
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
private fun ConsonantBStep1Intro(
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

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.03f, 0.015f, 0.34f, 0.08f),
            shape = RoundedCornerShape(28.dp),
            tag = "consonant_b_home_button",
            description = "Home",
            onClick = onHome
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.36f, 0.715f, 0.41f, 0.125f),
            shape = RoundedCornerShape(20.dp),
            tag = "consonant_b_step1_banner",
            description = "Hear Let's explore the consonants",
            onClick = onSpeakBanner
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.26f, 0.845f, 0.53f, 0.125f),
            shape = RoundedCornerShape(40.dp),
            tag = "consonant_b_start_button",
            description = "Start Consonant B lesson",
            onClick = onStart
        )
    }
}

@Composable
private fun ConsonantBStep2Meet(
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
            painter = painterResource(id = R.drawable.img_consonant_b_step2_meet),
            contentDescription = "Step 1 Meet the Letter B",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.015f, 0.01f, 0.15f, 0.095f),
            shape = CircleShape,
            tag = "back_button",
            description = "Back",
            onClick = onBack
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.04f, 0.18f, 0.40f, 0.21f),
            shape = RoundedCornerShape(36.dp),
            tag = "consonant_b_step2_bubble",
            description = "Hear Let's explore the letter B",
            onClick = onSpeakBubble
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.415f, 0.21f, 0.545f, 0.445f),
            shape = RoundedCornerShape(28.dp),
            tag = "consonant_b_step2_card",
            description = "Hear B ball",
            onClick = onSpeakCard
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.41f, 0.66f, 0.285f, 0.17f),
            shape = RoundedCornerShape(28.dp),
            tag = "letter_name_speaker",
            description = "Hear letter name B",
            onClick = onSpeakLetterName
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.695f, 0.66f, 0.285f, 0.17f),
            shape = RoundedCornerShape(28.dp),
            tag = "letter_sound_speaker",
            description = "Hear letter sound",
            onClick = onSpeakLetterSound
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.45f, 0.85f, 0.47f, 0.11f),
            shape = RoundedCornerShape(36.dp),
            tag = "lesson_next_button",
            description = "Next step",
            onClick = onNext
        )
    }
}

@Composable
private fun ConsonantBStep3Listen(
    onBack: () -> Unit,
    onSpeakPrompt: () -> Unit,
    onSpeakSound: () -> Unit,
    onNext: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight

        Image(
            painter = painterResource(id = R.drawable.img_consonant_b_step3_listen),
            contentDescription = "Step 2 Listen to letter B sound",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.015f, 0.01f, 0.15f, 0.095f),
            shape = CircleShape,
            tag = "back_button",
            description = "Back",
            onClick = onBack
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.07f, 0.185f, 0.45f, 0.185f),
            shape = RoundedCornerShape(36.dp),
            tag = "consonant_b_step3_bubble",
            description = "Hear Listen carefully",
            onClick = onSpeakPrompt
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.47f, 0.335f, 0.50f, 0.435f),
            shape = RoundedCornerShape(28.dp),
            tag = "consonant_b_step3_speaker",
            description = "Listen to B sound",
            onClick = onSpeakSound
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.56f, 0.87f, 0.42f, 0.11f),
            shape = RoundedCornerShape(36.dp),
            tag = "lesson_next_button",
            description = "Next step",
            onClick = onNext
        )
    }
}

@Composable
private fun ConsonantBStep4Repeat(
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
            painter = painterResource(id = R.drawable.img_consonant_b_step4_repeat),
            contentDescription = "Step 3 Repeat the sound of B",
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
            box = RectHitbox(0.40f, 0.135f, 0.58f, 0.21f),
            shape = RoundedCornerShape(36.dp),
            tag = "consonant_b_step4_bubble",
            description = "Hear Now you try say the sound buh",
            onClick = onSpeakPrompt
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.55f, 0.345f, 0.34f, 0.215f),
            shape = CircleShape,
            tag = "consonant_b_step4_mic",
            description = "Say the B sound",
            onClick = onSaidIt
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.25f, 0.66f, 0.36f, 0.20f),
            shape = RoundedCornerShape(32.dp),
            tag = "consonant_b_listen_again",
            description = "Listen again",
            onClick = onSpeakSound
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.61f, 0.655f, 0.35f, 0.205f),
            shape = RoundedCornerShape(32.dp),
            tag = "consonant_b_i_said_it",
            description = "I said the sound",
            onClick = onSaidIt
        )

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
            box = RectHitbox(0.245f, 0.875f, 0.52f, 0.11f),
            shape = RoundedCornerShape(36.dp),
            tag = "lesson_next_button",
            description = "Next step",
            onClick = onNext
        )
    }
}

@Composable
private fun ConsonantBStep5Check1(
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
            "B" to RectHitbox(0.035f, 0.535f, 0.315f, 0.235f),
            "M" to RectHitbox(0.35f, 0.535f, 0.30f, 0.235f),
            "S" to RectHitbox(0.65f, 0.535f, 0.315f, 0.235f)
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight

        Image(
            painter = painterResource(id = R.drawable.img_consonant_b_step5_check1),
            contentDescription = "Step 4 Mini Check 1 which letter did you hear",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.015f, 0.01f, 0.15f, 0.095f),
            shape = CircleShape,
            tag = "back_button",
            description = "Back",
            onClick = onBack
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.32f, 0.195f, 0.47f, 0.17f),
            shape = RoundedCornerShape(36.dp),
            tag = "consonant_b_step5_bubble",
            description = "Hear Which letter did you hear",
            onClick = onSpeakPrompt
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.71f, 0.28f, 0.26f, 0.18f),
            shape = CircleShape,
            tag = "consonant_b_step5_speaker",
            description = "Hear target sound",
            onClick = onSpeakSound
        )

        letters.forEach { (letter, rect) ->
            val isSelected = selectedLetter == letter
            val borderColor = when {
                isSelected && letter == "B" -> SafariGreen
                isSelected -> CoralBerry
                else -> Color.Transparent
            }
            val tint = when {
                isSelected && letter == "B" -> SafariGreen.copy(alpha = 0.22f)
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
                    .testTag("consonant_b_check1_$letter")
                    .semantics {
                        contentDescription = "Choose letter $letter"
                        role = Role.Button
                    }
                    .clickable { onSelectLetter(letter) }
            ) {
                if (isSelected && letter == "B") {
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

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.26f, 0.805f, 0.485f, 0.115f),
            shape = RoundedCornerShape(36.dp),
            tag = "lesson_next_button",
            description = if (isCorrect) "Next step" else "Select letter B first",
            onClick = onNext
        )
    }
}

@Composable
private fun ConsonantBStep6Check2(
    selectedIndex: Int?,
    isCorrect: Boolean,
    hintMessage: String?,
    onBack: () -> Unit,
    onSpeakPrompt: () -> Unit,
    onSpeakSound: () -> Unit,
    onSelectPicture: (Int) -> Unit,
    onNext: () -> Unit
) {
    val pictures = remember {
        listOf(
            Triple(0, "Ball", RectHitbox(0.47f, 0.33f, 0.48f, 0.185f)),
            Triple(1, "Monkey", RectHitbox(0.47f, 0.515f, 0.48f, 0.185f)),
            Triple(2, "Sun", RectHitbox(0.47f, 0.705f, 0.48f, 0.185f))
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight

        Image(
            painter = painterResource(id = R.drawable.img_consonant_b_step6_check2),
            contentDescription = "Step 5 Mini Check 2 which picture begins with buh",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.01f, 0.01f, 0.155f, 0.095f),
            shape = CircleShape,
            tag = "back_button",
            description = "Back",
            onClick = onBack
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.135f, 0.135f, 0.57f, 0.165f),
            shape = RoundedCornerShape(36.dp),
            tag = "consonant_b_step6_bubble",
            description = "Hear Which picture begins with buh",
            onClick = onSpeakPrompt
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.73f, 0.135f, 0.24f, 0.15f),
            shape = CircleShape,
            tag = "consonant_b_step6_speaker",
            description = "Hear target sound",
            onClick = onSpeakSound
        )

        pictures.forEach { (idx, name, rect) ->
            val isSelected = selectedIndex == idx
            val borderColor = when {
                isSelected && idx == 0 -> SafariGreen
                isSelected -> CoralBerry
                else -> Color.Transparent
            }
            val tint = when {
                isSelected && idx == 0 -> SafariGreen.copy(alpha = 0.22f)
                isSelected -> CoralBerry.copy(alpha = 0.20f)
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
                    .clickable { onSelectPicture(idx) }
            ) {
                if (isSelected && idx == 0) {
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
                    .align(Alignment.BottomStart)
                    .padding(start = 12.dp, end = w * 0.50f, bottom = 18.dp)
                    .testTag("consonant_b_check2_hint"),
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
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.495f, 0.89f, 0.435f, 0.10f),
            shape = RoundedCornerShape(36.dp),
            tag = "lesson_next_button",
            description = if (isCorrect) "Next step" else "Tap Ball first",
            onClick = onNext
        )
    }
}

@Composable
private fun ConsonantBStep7Done(
    onNextLetter: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight

        Image(
            painter = painterResource(id = R.drawable.img_consonant_b_step7_done),
            contentDescription = "Great job you found the B sound",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        HotspotButton(
            w = w, h = h,
            box = RectHitbox(0.16f, 0.85f, 0.68f, 0.13f),
            shape = RoundedCornerShape(42.dp),
            tag = "consonant_b_next_letter_button",
            description = "Next letter",
            onClick = onNextLetter
        )
    }
}
