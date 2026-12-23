package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.DeepJungle

private enum class SoundTemplateStep {
    PROMPT_IDLE,
    LISTENING_ACTIVE,
    TRY_AGAIN,
    GREAT_JOB,
    NEXT_MISSION
}

data class SoundMissionSpec(
    val missionNumber: Int,
    val targetLetter: String,
    val phoneticSound: String,
    val choices: List<String>
)

private fun specForMission(missionNumber: Int): SoundMissionSpec = when (missionNumber.coerceIn(1, 15)) {
    1 -> SoundMissionSpec(1, "M", "mmm", listOf("M", "B", "S"))
    2 -> SoundMissionSpec(2, "B", "buh", listOf("P", "B", "D"))
    3 -> SoundMissionSpec(3, "S", "sss", listOf("S", "T", "F"))
    4 -> SoundMissionSpec(4, "A", "ah", listOf("E", "A", "O"))
    5 -> SoundMissionSpec(5, "T", "tuh", listOf("D", "N", "T"))
    6 -> SoundMissionSpec(6, "P", "puh", listOf("P", "B", "R"))
    7 -> SoundMissionSpec(7, "C", "kuh", listOf("G", "C", "J"))
    8 -> SoundMissionSpec(8, "L", "lll", listOf("W", "R", "L"))
    9 -> SoundMissionSpec(9, "F", "fff", listOf("F", "V", "H"))
    10 -> SoundMissionSpec(10, "D", "duh", listOf("B", "D", "T"))
    11 -> SoundMissionSpec(11, "R", "rrr", listOf("L", "W", "R"))
    12 -> SoundMissionSpec(12, "G", "guh", listOf("G", "K", "J"))
    13 -> SoundMissionSpec(13, "N", "nnn", listOf("M", "N", "H"))
    14 -> SoundMissionSpec(14, "K", "kuh", listOf("V", "Z", "K"))
    else -> SoundMissionSpec(15, "Z", "zzz", listOf("Z", "S", "Y"))
}

@Composable
fun SoundMissionTemplateScreen(
    missionNumber: Int,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlaySuccess: () -> Unit,
    onPlayTryAgain: () -> Unit,
    onMissionCompleted: () -> Unit,
    onNextMission: () -> Unit
) {
    val safeMission = missionNumber.coerceIn(2, 15)
    val spec = remember(safeMission) { specForMission(safeMission) }
    var step by remember(safeMission) { mutableStateOf(SoundTemplateStep.PROMPT_IDLE) }
    var rewardGranted by remember(safeMission) { mutableStateOf(false) }

    val handleStepBack = {
        when (step) {
            SoundTemplateStep.NEXT_MISSION -> step = SoundTemplateStep.GREAT_JOB
            SoundTemplateStep.GREAT_JOB -> step = SoundTemplateStep.LISTENING_ACTIVE
            SoundTemplateStep.TRY_AGAIN -> step = SoundTemplateStep.LISTENING_ACTIVE
            SoundTemplateStep.LISTENING_ACTIVE,
            SoundTemplateStep.PROMPT_IDLE -> onBack()
        }
    }

    BackHandler(onBack = handleStepBack)

    LaunchedEffect(safeMission) {
        onSpeak("Listen carefully!")
        kotlinx.coroutines.delay(900)
        if (step == SoundTemplateStep.PROMPT_IDLE) {
            step = SoundTemplateStep.LISTENING_ACTIVE
            onSpeak("Which sound did you hear? ${spec.phoneticSound}!")
        }
    }

    val backgroundRes = when (step) {
        SoundTemplateStep.PROMPT_IDLE -> R.drawable.img_sound_m1_step1
        SoundTemplateStep.TRY_AGAIN -> R.drawable.img_sound_m1_step2
        SoundTemplateStep.LISTENING_ACTIVE -> R.drawable.img_sound_m1_step3
        SoundTemplateStep.GREAT_JOB -> R.drawable.img_sound_m1_step4
        SoundTemplateStep.NEXT_MISSION -> R.drawable.img_sound_m1_step5
    }

    val slotColors = remember {
        listOf(
            Color(0xFFF21B3F) to Color(0xFF9C0A24), // vibrant coral-red
            Color(0xFF0A7CFF) to Color(0xFF06459E), // sky cobalt
            Color(0xFFFFB703) to Color(0xFFB36800)  // bright sun-gold
        )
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
            contentDescription = "Sound Mission $safeMission of 15",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        // Top-right wooden progress plaque ("2/15" .. "15/15") cleanly replacing baked "1/15"
        WoodenMissionCounterPlaque(
            label = "$safeMission/15",
            modifier = Modifier
                .offset(x = w * 0.794f, y = h * 0.020f)
                .size(width = w * 0.194f, height = h * 0.092f)
                .testTag("sound_mission_progress_plaque")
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
                    if (step == SoundTemplateStep.PROMPT_IDLE) "sound_m${safeMission}_home_button" else "back_button"
                )
                .semantics {
                    contentDescription = if (step == SoundTemplateStep.PROMPT_IDLE) "Home" else "Back"
                    role = Role.Button
                }
                .clickable {
                    if (step == SoundTemplateStep.PROMPT_IDLE) onHome() else handleStepBack()
                }
        )

        when (step) {
            SoundTemplateStep.PROMPT_IDLE,
            SoundTemplateStep.LISTENING_ACTIVE,
            SoundTemplateStep.TRY_AGAIN -> {
                val (spkX, spkY, spkW, spkH) = when (step) {
                    SoundTemplateStep.LISTENING_ACTIVE -> listOf(0.45f, 0.31f, 0.38f, 0.25f)
                    SoundTemplateStep.TRY_AGAIN -> listOf(0.47f, 0.36f, 0.37f, 0.28f)
                    else -> listOf(0.47f, 0.37f, 0.45f, 0.28f)
                }

                // Prompt banner tap-to-hear
                Box(
                    modifier = Modifier
                        .offset(x = w * 0.16f, y = h * 0.17f)
                        .size(width = w * 0.72f, height = (h * 0.16f).coerceAtLeast(48.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .testTag("sound_m${safeMission}_prompt_banner")
                        .semantics {
                            contentDescription = "Hear instructions"
                            role = Role.Button
                        }
                        .clickable {
                            if (step == SoundTemplateStep.TRY_AGAIN) {
                                onSpeak("Almost! Let's listen again. ${spec.phoneticSound}!")
                            } else {
                                step = SoundTemplateStep.LISTENING_ACTIVE
                                onSpeak("Listen carefully. Which sound did you hear? ${spec.phoneticSound}!")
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
                        .testTag("sound_m${safeMission}_speaker_button")
                        .semantics {
                            contentDescription = "Play target sound ${spec.phoneticSound}"
                            role = Role.Button
                        }
                        .clickable {
                            if (step == SoundTemplateStep.PROMPT_IDLE) {
                                step = SoundTemplateStep.LISTENING_ACTIVE
                                onSpeak("Which sound did you hear? ${spec.phoneticSound}!")
                            } else {
                                onSpeak(spec.phoneticSound)
                            }
                        }
                )

                // Bottom 3 chunky wooden parchment letter tiles covering M, B, S slots cleanly
                val xStarts = listOf(0.018f, 0.340f, 0.662f)
                spec.choices.forEachIndexed { idx, letter ->
                    val (fillCol, outlineCol) = slotColors[idx % slotColors.size]
                    val isCorrect = letter.equals(spec.targetLetter, ignoreCase = true)
                    WoodenLetterTile(
                        letter = letter,
                        fillColor = fillCol,
                        outlineColor = outlineCol,
                        fontSize = 68.sp,
                        testTag = "sound_m${safeMission}_choice_$letter",
                        modifier = Modifier
                            .offset(x = w * xStarts[idx], y = h * 0.656f)
                            .size(
                                width = (w * 0.320f).coerceAtLeast(48.dp),
                                height = (h * 0.278f).coerceAtLeast(48.dp)
                            ),
                        onClick = {
                            when {
                                step == SoundTemplateStep.PROMPT_IDLE -> {
                                    step = SoundTemplateStep.LISTENING_ACTIVE
                                    onSpeak("Which sound did you hear? ${spec.phoneticSound}!")
                                }
                                isCorrect -> {
                                    onPlaySuccess()
                                    onSpeak("Great job! You found the sound ${spec.targetLetter}, ${spec.phoneticSound}!")
                                    step = SoundTemplateStep.GREAT_JOB
                                }
                                else -> {
                                    onPlayTryAgain()
                                    onSpeak("Almost! Let's listen again. Find ${spec.phoneticSound}!")
                                    step = SoundTemplateStep.TRY_AGAIN
                                }
                            }
                        }
                    )
                }
            }

            SoundTemplateStep.GREAT_JOB -> {
                val targetSlotIdx = spec.choices.indexOfFirst { it.equals(spec.targetLetter, ignoreCase = true) }
                    .coerceAtLeast(0)
                val (winFill, winOutline) = slotColors[targetSlotIdx % slotColors.size]

                // Glowing green reward tile cleanly replacing red M inside Step 4
                GreenRewardLetterTile(
                    letter = spec.targetLetter,
                    fillColor = winFill,
                    outlineColor = winOutline,
                    testTag = "sound_m${safeMission}_found_letter",
                    modifier = Modifier
                        .offset(x = w * 0.432f, y = h * 0.388f)
                        .size(
                            width = (w * 0.358f).coerceAtLeast(48.dp),
                            height = (h * 0.194f).coerceAtLeast(48.dp)
                        ),
                    onClick = { onSpeak("${spec.targetLetter}! ${spec.phoneticSound}!") }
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
                        .testTag("sound_m${safeMission}_next_button")
                        .semantics {
                            contentDescription = "Next"
                            role = Role.Button
                        }
                        .clickable {
                            if (!rewardGranted) {
                                rewardGranted = true
                                onMissionCompleted()
                            }
                            if (safeMission >= 15) {
                                onSpeak("Hooray! You completed all 15 sound missions!")
                            } else {
                                onSpeak("Let's go to the next mission!")
                            }
                            step = SoundTemplateStep.NEXT_MISSION
                        }
                )
            }

            SoundTemplateStep.NEXT_MISSION -> {
                // Wooden sign arrow right
                Box(
                    modifier = Modifier
                        .offset(x = w * 0.78f, y = h * 0.51f)
                        .size(
                            width = (w * 0.21f).coerceAtLeast(48.dp),
                            height = (h * 0.11f).coerceAtLeast(48.dp)
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .testTag("sound_m${safeMission}_sign_next")
                        .semantics {
                            contentDescription = if (safeMission >= 15) "Finish missions" else "Go to Mission ${safeMission + 1}"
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
                        .testTag("sound_m${safeMission}_next_mission_button")
                        .semantics {
                            contentDescription = if (safeMission >= 15) "Finish Adventure" else "Next Mission"
                            role = Role.Button
                        }
                        .clickable(onClick = onNextMission)
                )
            }
        }
    }
}

@Composable
private fun WoodenMissionCounterPlaque(
    label: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFFEA882B),
                        Color(0xFFCC6415),
                        Color(0xFF9F4408)
                    )
                )
            )
            .border(2.5.dp, Color(0xFF4E2307), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        // 4 subtle metallic corner rivets matching the wooden plaque style
        val rivetOffsets = listOf(
            Alignment.TopStart,
            Alignment.TopEnd,
            Alignment.BottomStart,
            Alignment.BottomEnd
        )
        rivetOffsets.forEach { align ->
            Box(
                modifier = Modifier
                    .align(align)
                    .padding(4.dp)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD6DDE6))
                    .border(0.8.dp, Color(0xFF3E220D), CircleShape)
            )
        }

        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = BarkBrown,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    drawStyle = Stroke(width = 6f)
                ),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    shadow = Shadow(
                        color = BarkBrown,
                        offset = Offset(1f, 2f),
                        blurRadius = 2f
                    )
                ),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WoodenLetterTile(
    letter: String,
    fillColor: Color,
    outlineColor: Color,
    fontSize: TextUnit,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(24.dp))
            .semantics {
                contentDescription = "Choose letter $letter"
                role = Role.Button
            }
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        shadowElevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFFC87B32),
                            Color(0xFF9A5218),
                            Color(0xFF6B310A)
                        )
                    )
                )
                .border(3.dp, Color(0xFF471E05), RoundedCornerShape(24.dp))
                .padding(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFFFFFCEB),
                                Color(0xFFFFF4C8),
                                Color(0xFFF6DF9E)
                            )
                        )
                    )
                    .border(2.dp, Color(0xFFD8A458), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Chunky3DLetter(
                    letter = letter,
                    fillColor = fillColor,
                    outlineColor = outlineColor,
                    fontSize = fontSize
                )
            }
        }
    }
}

@Composable
private fun GreenRewardLetterTile(
    letter: String,
    fillColor: Color,
    outlineColor: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(26.dp))
            .semantics {
                contentDescription = "Hear sound $letter"
                role = Role.Button
            }
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(26.dp),
        color = Color.Transparent,
        border = BorderStroke(3.dp, Color(0xFF0A5804)),
        shadowElevation = 8.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF43EE27), Color(0xFF15A608))
                    )
                )
                .padding(9.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFFFFFCEB),
                                Color(0xFFFFF4C8),
                                Color(0xFFF6DF9E)
                            )
                        )
                    )
                    .border(2.dp, Color(0xFFD8A458), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Chunky3DLetter(
                    letter = letter,
                    fillColor = fillColor,
                    outlineColor = outlineColor,
                    fontSize = 72.sp
                )
            }
        }
    }
}

@Composable
private fun Chunky3DLetter(
    letter: String,
    fillColor: Color,
    outlineColor: Color,
    fontSize: TextUnit
) {
    Box(contentAlignment = Alignment.Center) {
        Text(
            text = letter,
            style = MaterialTheme.typography.displayLarge.copy(
                color = outlineColor,
                fontWeight = FontWeight.Black,
                fontSize = fontSize,
                drawStyle = Stroke(width = 10f)
            ),
            textAlign = TextAlign.Center
        )
        Text(
            text = letter,
            style = MaterialTheme.typography.displayLarge.copy(
                color = fillColor,
                fontWeight = FontWeight.Black,
                fontSize = fontSize,
                shadow = Shadow(
                    color = outlineColor.copy(alpha = 0.7f),
                    offset = Offset(2f, 4f),
                    blurRadius = 4f
                )
            ),
            textAlign = TextAlign.Center
        )
    }
}
