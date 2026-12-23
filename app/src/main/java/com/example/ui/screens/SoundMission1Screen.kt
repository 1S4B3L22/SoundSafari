package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.DeepJungle

private enum class SoundMission1Step {
    PROMPT_IDLE,
    LISTENING_ACTIVE,
    TRY_AGAIN,
    GREAT_JOB,
    NEXT_MISSION
}

@Composable
fun SoundMission1Screen(
    onBack: () -> Unit,
    onHome: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlaySuccess: () -> Unit,
    onPlayTryAgain: () -> Unit,
    onMissionCompleted: () -> Unit,
    onNextMission: () -> Unit
) {
    var step by remember { mutableStateOf(SoundMission1Step.PROMPT_IDLE) }
    var rewardGranted by remember { mutableStateOf(false) }

    val handleStepBack = {
        when (step) {
            SoundMission1Step.NEXT_MISSION -> step = SoundMission1Step.GREAT_JOB
            SoundMission1Step.GREAT_JOB -> step = SoundMission1Step.LISTENING_ACTIVE
            SoundMission1Step.TRY_AGAIN -> step = SoundMission1Step.LISTENING_ACTIVE
            SoundMission1Step.LISTENING_ACTIVE,
            SoundMission1Step.PROMPT_IDLE -> onBack()
        }
    }

    BackHandler(onBack = handleStepBack)

    LaunchedEffect(Unit) {
        onSpeak("Listen carefully!")
        kotlinx.coroutines.delay(900)
        if (step == SoundMission1Step.PROMPT_IDLE) {
            step = SoundMission1Step.LISTENING_ACTIVE
            onSpeak("Which sound did you hear? mmm!")
        }
    }

    val backgroundRes = when (step) {
        SoundMission1Step.PROMPT_IDLE -> R.drawable.img_sound_m1_step1
        SoundMission1Step.TRY_AGAIN -> R.drawable.img_sound_m1_step2
        SoundMission1Step.LISTENING_ACTIVE -> R.drawable.img_sound_m1_step3
        SoundMission1Step.GREAT_JOB -> R.drawable.img_sound_m1_step4
        SoundMission1Step.NEXT_MISSION -> R.drawable.img_sound_m1_step5
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepJungle)
    ) {
        val w = maxWidth
        val h = maxHeight

        Image(
            painter = painterResource(id = backgroundRes),
            contentDescription = "Sound Mission 1 of 15",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        // Top-left Home (on Step 1) or Back (on Steps 2-5)
        Box(
            modifier = Modifier
                .offset(x = w * 0.015f, y = h * 0.010f)
                .size(
                    width = (w * 0.19f).coerceAtLeast(48.dp),
                    height = (h * 0.095f).coerceAtLeast(48.dp)
                )
                .clip(CircleShape)
                .testTag(
                    if (step == SoundMission1Step.PROMPT_IDLE) "sound_m1_home_button" else "back_button"
                )
                .semantics {
                    contentDescription = if (step == SoundMission1Step.PROMPT_IDLE) "Home" else "Back"
                    role = Role.Button
                }
                .clickable {
                    if (step == SoundMission1Step.PROMPT_IDLE) onHome() else handleStepBack()
                }
        )

        when (step) {
            SoundMission1Step.PROMPT_IDLE,
            SoundMission1Step.LISTENING_ACTIVE,
            SoundMission1Step.TRY_AGAIN -> {
                val (spkX, spkY, spkW, spkH) = when (step) {
                    SoundMission1Step.LISTENING_ACTIVE -> listOf(0.45f, 0.31f, 0.38f, 0.25f)
                    SoundMission1Step.TRY_AGAIN -> listOf(0.47f, 0.36f, 0.37f, 0.28f)
                    else -> listOf(0.47f, 0.37f, 0.45f, 0.28f)
                }

                // Prompt banner tap-to-hear
                Box(
                    modifier = Modifier
                        .offset(x = w * 0.16f, y = h * 0.17f)
                        .size(width = w * 0.72f, height = (h * 0.16f).coerceAtLeast(48.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .testTag("sound_m1_prompt_banner")
                        .semantics {
                            contentDescription = "Hear instructions"
                            role = Role.Button
                        }
                        .clickable {
                            if (step == SoundMission1Step.TRY_AGAIN) {
                                onSpeak("Almost! Let's listen again. mmm!")
                            } else {
                                step = SoundMission1Step.LISTENING_ACTIVE
                                onSpeak("Listen carefully. Which sound did you hear? mmm!")
                            }
                        }
                )

                // Big blue Speaker button
                Box(
                    modifier = Modifier
                        .offset(x = w * spkX, y = h * spkY)
                        .size(
                            width = (w * spkW).coerceAtLeast(48.dp),
                            height = (h * spkH).coerceAtLeast(48.dp)
                        )
                        .clip(CircleShape)
                        .testTag("sound_m1_speaker_button")
                        .semantics {
                            contentDescription = "Play target sound mmm"
                            role = Role.Button
                        }
                        .clickable {
                            if (step == SoundMission1Step.PROMPT_IDLE) {
                                step = SoundMission1Step.LISTENING_ACTIVE
                                onSpeak("Which sound did you hear? mmm!")
                            } else {
                                onSpeak("mmm")
                            }
                        }
                )

                // Bottom 3 wooden letter tiles: M (correct), B, S
                val tiles = listOf(
                    Triple("M", 0.02f, true),
                    Triple("B", 0.34f, false),
                    Triple("S", 0.66f, false)
                )
                tiles.forEach { (letter, xFrac, isCorrect) ->
                    Box(
                        modifier = Modifier
                            .offset(x = w * xFrac, y = h * 0.655f)
                            .size(
                                width = (w * 0.315f).coerceAtLeast(48.dp),
                                height = (h * 0.275f).coerceAtLeast(48.dp)
                            )
                            .clip(RoundedCornerShape(24.dp))
                            .testTag("sound_m1_choice_$letter")
                            .semantics {
                                contentDescription = "Choose letter $letter"
                                role = Role.Button
                            }
                            .clickable {
                                when {
                                    step == SoundMission1Step.PROMPT_IDLE -> {
                                        step = SoundMission1Step.LISTENING_ACTIVE
                                        onSpeak("Which sound did you hear? mmm!")
                                    }
                                    isCorrect -> {
                                        onPlaySuccess()
                                        onSpeak("Great job! You found the sound M, mmm!")
                                        step = SoundMission1Step.GREAT_JOB
                                    }
                                    else -> {
                                        onPlayTryAgain()
                                        onSpeak("Almost! Let's listen again. Find mmm!")
                                        step = SoundMission1Step.TRY_AGAIN
                                    }
                                }
                            }
                    )
                }
            }

            SoundMission1Step.GREAT_JOB -> {
                // Glowing M card tap-to-hear
                Box(
                    modifier = Modifier
                        .offset(x = w * 0.42f, y = h * 0.38f)
                        .size(
                            width = (w * 0.36f).coerceAtLeast(48.dp),
                            height = (h * 0.21f).coerceAtLeast(48.dp)
                        )
                        .clip(RoundedCornerShape(28.dp))
                        .testTag("sound_m1_found_letter")
                        .semantics {
                            contentDescription = "Hear sound M"
                            role = Role.Button
                        }
                        .clickable { onSpeak("M! mmm!") }
                )

                // Green "Next ▶" CTA
                Box(
                    modifier = Modifier
                        .offset(x = w * 0.14f, y = h * 0.865f)
                        .size(
                            width = (w * 0.72f).coerceAtLeast(48.dp),
                            height = (h * 0.115f).coerceAtLeast(48.dp)
                        )
                        .clip(RoundedCornerShape(40.dp))
                        .testTag("sound_m1_next_button")
                        .semantics {
                            contentDescription = "Next"
                            role = Role.Button
                        }
                        .clickable {
                            if (!rewardGranted) {
                                rewardGranted = true
                                onMissionCompleted()
                            }
                            onSpeak("Let's go to the next mission!")
                            step = SoundMission1Step.NEXT_MISSION
                        }
                )
            }

            SoundMission1Step.NEXT_MISSION -> {
                // Wooden sign arrow right
                Box(
                    modifier = Modifier
                        .offset(x = w * 0.78f, y = h * 0.51f)
                        .size(
                            width = (w * 0.21f).coerceAtLeast(48.dp),
                            height = (h * 0.11f).coerceAtLeast(48.dp)
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .testTag("sound_m1_sign_next")
                        .semantics {
                            contentDescription = "Go to Mission 2"
                            role = Role.Button
                        }
                        .clickable(onClick = onNextMission)
                )

                // Green "Next Mission ▶" CTA
                Box(
                    modifier = Modifier
                        .offset(x = w * 0.11f, y = h * 0.835f)
                        .size(
                            width = (w * 0.78f).coerceAtLeast(48.dp),
                            height = (h * 0.11f).coerceAtLeast(48.dp)
                        )
                        .clip(RoundedCornerShape(40.dp))
                        .testTag("sound_m1_next_mission_button")
                        .semantics {
                            contentDescription = "Next Mission"
                            role = Role.Button
                        }
                        .clickable(onClick = onNextMission)
                )
            }
        }
    }
}
