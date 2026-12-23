package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LockOpen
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.WordExample
import com.example.ui.components.BackCircleButton
import com.example.ui.components.SafariChunkyButton
import com.example.ui.components.SpeakerPillButton
import com.example.ui.components.StarRatingRow
import com.example.ui.components.WoodPanelCard
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.CoralBerry
import com.example.ui.theme.DeepJungle
import com.example.ui.theme.SafariCream
import com.example.ui.theme.SafariGreen
import com.example.ui.theme.SafariGreenDeep
import com.example.ui.theme.SafariSand
import com.example.ui.theme.SunAmber
import com.example.ui.theme.SunGold
import com.example.ui.theme.WoodBrown
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class SoundMissionStoneSpot(
    val missionNumber: Int,
    val centerX: Float,
    val centerY: Float
)

@Composable
fun SoundMissionMapScreen(
    completedMissions: Set<Int>,
    stars: Int,
    coins: Int,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onOpenMap: () -> Unit,
    onSpeakSound: (String) -> Unit,
    onStartMission: (Int) -> Unit
) {
    BackHandler(onBack = onBack)

    val stones = remember {
        listOf(
            // Bottom row: 1..5
            SoundMissionStoneSpot(1, 0.145f, 0.782f),
            SoundMissionStoneSpot(2, 0.327f, 0.782f),
            SoundMissionStoneSpot(3, 0.508f, 0.782f),
            SoundMissionStoneSpot(4, 0.694f, 0.782f),
            SoundMissionStoneSpot(5, 0.879f, 0.782f),
            // Middle row: 6..10
            SoundMissionStoneSpot(6, 0.138f, 0.681f),
            SoundMissionStoneSpot(7, 0.324f, 0.681f),
            SoundMissionStoneSpot(8, 0.509f, 0.681f),
            SoundMissionStoneSpot(9, 0.696f, 0.681f),
            SoundMissionStoneSpot(10, 0.879f, 0.681f),
            // Top row: 11..15
            SoundMissionStoneSpot(11, 0.140f, 0.585f),
            SoundMissionStoneSpot(12, 0.327f, 0.585f),
            SoundMissionStoneSpot(13, 0.509f, 0.585f),
            SoundMissionStoneSpot(14, 0.698f, 0.585f),
            SoundMissionStoneSpot(15, 0.884f, 0.585f)
        )
    }

    val nextMission = remember(completedMissions) {
        (1..15).firstOrNull { !completedMissions.contains(it) } ?: 1
    }
    val allUnlocked = completedMissions.size >= 15

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepJungle)
    ) {
        val w = maxWidth
        val h = maxHeight

        Image(
            painter = painterResource(id = R.drawable.img_sound_mission_map),
            contentDescription = "Sound Mission map",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        // Top-left Home button hitbox
        Box(
            modifier = Modifier
                .offset(x = w * 0.015f, y = h * 0.008f)
                .size(
                    width = (w * 0.19f).coerceAtLeast(48.dp),
                    height = (h * 0.095f).coerceAtLeast(48.dp)
                )
                .clip(CircleShape)
                .testTag("sound_mission_home_button")
                .semantics {
                    contentDescription = "Home"
                    role = Role.Button
                }
                .clickable(onClick = onHome)
        )

        // Live Star counter inside the cleaned top-right brown wood bar
        Box(
            modifier = Modifier
                .offset(x = w * 0.456f, y = h * 0.019f)
                .size(width = w * 0.096f, height = (h * 0.036f).coerceAtLeast(22.dp))
                .testTag("sound_mission_stars"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$stars",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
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

        // Live Coin counter inside the cleaned top-right brown wood bar
        Box(
            modifier = Modifier
                .offset(x = w * 0.742f, y = h * 0.019f)
                .size(width = w * 0.104f, height = (h * 0.036f).coerceAtLeast(22.dp))
                .testTag("sound_mission_coins"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$coins",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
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

        // Wooden subtitle plaque speaker hitbox ("Listen carefully and find the correct sound!")
        Box(
            modifier = Modifier
                .offset(x = w * 0.28f, y = h * 0.24f)
                .size(
                    width = (w * 0.44f).coerceAtLeast(48.dp),
                    height = (h * 0.085f).coerceAtLeast(48.dp)
                )
                .clip(RoundedCornerShape(18.dp))
                .testTag("sound_mission_intro_speaker")
                .semantics {
                    contentDescription = "Hear Sound Mission instructions"
                    role = Role.Button
                }
                .clickable {
                    onSpeakSound("Sound Mission! Listen carefully and find the correct sound!")
                }
        )

        // Locked / Unlocked Cave Door hitbox on the right
        Box(
            modifier = Modifier
                .offset(x = w * 0.74f, y = h * 0.355f)
                .size(
                    width = (w * 0.21f).coerceAtLeast(48.dp),
                    height = (h * 0.145f).coerceAtLeast(48.dp)
                )
                .clip(RoundedCornerShape(24.dp))
                .testTag("sound_mission_cave_door")
                .semantics {
                    contentDescription = if (allUnlocked) {
                        "Next adventure unlocked, open Safari Map"
                    } else {
                        "Complete all 15 missions to unlock the next adventure"
                    }
                    role = Role.Button
                }
                .clickable {
                    if (allUnlocked) {
                        onSpeakSound("Hooray! All 15 missions complete! Let's go to the next adventure!")
                        onOpenMap()
                    } else {
                        onSpeakSound(
                            "Complete all 15 missions to unlock the next adventure! You finished ${completedMissions.size} of 15."
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (allUnlocked) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SafariGreen,
                    border = BorderStroke(2.dp, SunGold),
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LockOpen,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "OPEN!",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                }
            }
        }

        // 15 Paw-Print Mission Stones
        stones.forEach { spot ->
            val missionNum = spot.missionNumber
            val isDone = completedMissions.contains(missionNum)
            val isNext = !allUnlocked && missionNum == nextMission
            val hitW = (w * 0.176f).coerceAtLeast(48.dp)
            val hitH = (h * 0.095f).coerceAtLeast(48.dp)

            Box(
                modifier = Modifier
                    .offset(
                        x = w * spot.centerX - hitW / 2,
                        y = h * spot.centerY - hitH / 2
                    )
                    .size(width = hitW, height = hitH)
                    .clip(CircleShape)
                    .then(
                        if (isNext) {
                            Modifier.border(3.dp, SunGold, CircleShape)
                        } else {
                            Modifier
                        }
                    )
                    .testTag("sound_mission_node_$missionNum")
                    .semantics {
                        contentDescription = if (isDone) {
                            "Sound Mission $missionNum completed, tap to replay"
                        } else {
                            "Play Sound Mission $missionNum"
                        }
                        role = Role.Button
                    }
                    .clickable { onStartMission(missionNum) }
            )

            if (isDone) {
                Surface(
                    modifier = Modifier
                        .offset(
                            x = w * spot.centerX - hitW * 0.44f,
                            y = h * spot.centerY - hitH * 0.46f
                        )
                        .size(20.dp)
                        .testTag("sound_mission_check_$missionNum"),
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.5.dp, SafariGreen),
                    shadowElevation = 3.dp
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Mission $missionNum completed",
                        tint = SafariGreen,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Box(
                    modifier = Modifier
                        .offset(
                            x = w * spot.centerX - 24.dp,
                            y = h * spot.centerY + hitH * 0.30f
                        )
                        .width(48.dp)
                        .testTag("sound_mission_stars_$missionNum"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BarkBrown.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, SunGold),
                        shadowElevation = 2.dp
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)) {
                            StarRatingRow(earnedStars = 3, starSize = 10.dp)
                        }
                    }
                }
            }
        }

        // Bottom "Start Mission ▶" button hitbox over the illustrated green pill
        Box(
            modifier = Modifier
                .offset(x = w * 0.19f, y = h * 0.858f)
                .size(
                    width = (w * 0.675f).coerceAtLeast(48.dp),
                    height = (h * 0.115f).coerceAtLeast(48.dp)
                )
                .clip(RoundedCornerShape(40.dp))
                .testTag("sound_mission_start_button")
                .semantics {
                    contentDescription = "Start Mission $nextMission"
                    role = Role.Button
                }
                .clickable { onStartMission(nextMission) }
        )

        // Bottom-left Back button
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Bottom + WindowInsetsSides.Start
                    )
                )
                .padding(start = 6.dp, bottom = 8.dp)
        ) {
            BackCircleButton(
                onClick = onBack,
                modifier = Modifier.size(54.dp),
                contentDescription = "Back to Safari Map"
            )
        }
    }
}

private data class SoundChallengeRound(
    val letter: String,
    val phoneticHint: String,
    val choices: List<WordExample>,
    val correctIndex: Int
)

private fun challengesForSoundMission(missionNumber: Int): List<SoundChallengeRound> = when (missionNumber) {
    1 -> listOf(
        SoundChallengeRound(
            "S",
            "Tap the picture that starts with sss, S!",
            listOf(WordExample("Sun", "☀️", 'S'), WordExample("Ball", "⚽", 'B'), WordExample("Cat", "🐱", 'C')),
            0
        ),
        SoundChallengeRound(
            "A",
            "Tap the picture that starts with ah, A!",
            listOf(WordExample("Dog", "🐶", 'D'), WordExample("Apple", "🍎", 'A'), WordExample("Moon", "🌙", 'M')),
            1
        ),
        SoundChallengeRound(
            "T",
            "Tap the picture that starts with tuh, T!",
            listOf(WordExample("Hat", "🎩", 'H'), WordExample("Pig", "🐷", 'P'), WordExample("Tiger", "🐯", 'T')),
            2
        )
    )
    2 -> listOf(
        SoundChallengeRound(
            "B",
            "Tap the picture that starts with buh, B!",
            listOf(WordExample("Apple", "🍎", 'A'), WordExample("Banana", "🍌", 'B'), WordExample("Sun", "☀️", 'S')),
            1
        ),
        SoundChallengeRound(
            "M",
            "Tap the picture that starts with mmm, M!",
            listOf(WordExample("Monkey", "🐒", 'M'), WordExample("Frog", "🐸", 'F'), WordExample("Kite", "🪁", 'K')),
            0
        ),
        SoundChallengeRound(
            "P",
            "Tap the picture that starts with puh, P!",
            listOf(WordExample("Lion", "🦁", 'L'), WordExample("Duck", "🦆", 'D'), WordExample("Pig", "🐷", 'P')),
            2
        )
    )
    3 -> listOf(
        SoundChallengeRound(
            "C",
            "Tap the picture that starts with kuh, C!",
            listOf(WordExample("Cat", "🐱", 'C'), WordExample("Fish", "🐟", 'F'), WordExample("Bear", "🐻", 'B')),
            0
        ),
        SoundChallengeRound(
            "D",
            "Tap the picture that starts with duh, D!",
            listOf(WordExample("Car", "🚗", 'C'), WordExample("Duck", "🦆", 'D'), WordExample("Leaf", "🍃", 'L')),
            1
        ),
        SoundChallengeRound(
            "F",
            "Tap the picture that starts with fff, F!",
            listOf(WordExample("Fish", "🐟", 'F'), WordExample("Goat", "🐐", 'G'), WordExample("Turtle", "🐢", 'T')),
            0
        )
    )
    4 -> listOf(
        SoundChallengeRound(
            "E",
            "Tap the picture that starts with eh, E!",
            listOf(WordExample("Moon", "🌙", 'M'), WordExample("Elephant", "🐘", 'E'), WordExample("Rabbit", "🐰", 'R')),
            1
        ),
        SoundChallengeRound(
            "L",
            "Tap the picture that starts with lll, L!",
            listOf(WordExample("Zebra", "🦓", 'Z'), WordExample("Owl", "🦉", 'O'), WordExample("Lion", "🦁", 'L')),
            2
        ),
        SoundChallengeRound(
            "R",
            "Tap the picture that starts with rrr, R!",
            listOf(WordExample("Rabbit", "🐰", 'R'), WordExample("Nest", "🪺", 'N'), WordExample("Sun", "☀️", 'S')),
            0
        )
    )
    5 -> listOf(
        SoundChallengeRound(
            "G",
            "Tap the picture that starts with guh, G!",
            listOf(WordExample("Goat", "🐐", 'G'), WordExample("Apple", "🍎", 'A'), WordExample("Duck", "🦆", 'D')),
            0
        ),
        SoundChallengeRound(
            "H",
            "Tap the picture that starts with hhh, H!",
            listOf(WordExample("Ball", "⚽", 'B'), WordExample("Hippo", "🦛", 'H'), WordExample("Owl", "🦉", 'O')),
            1
        ),
        SoundChallengeRound(
            "K",
            "Tap the picture that starts with kuh, K!",
            listOf(WordExample("Snake", "🐍", 'S'), WordExample("Whale", "🐳", 'W'), WordExample("Koala", "🐨", 'K')),
            2
        )
    )
    6 -> listOf(
        SoundChallengeRound(
            "I",
            "Tap the picture that starts with ih, I!",
            listOf(WordExample("Iguana", "🦎", 'I'), WordExample("Banana", "🍌", 'B'), WordExample("Tiger", "🐯", 'T')),
            0
        ),
        SoundChallengeRound(
            "J",
            "Tap the picture that starts with juh, J!",
            listOf(WordExample("Tree", "🌴", 'T'), WordExample("Jam", "🍓", 'J'), WordExample("Pig", "🐷", 'P')),
            1
        ),
        SoundChallengeRound(
            "N",
            "Tap the picture that starts with nnn, N!",
            listOf(WordExample("Dog", "🐶", 'D'), WordExample("Lemon", "🍋", 'L'), WordExample("Nest", "🪺", 'N')),
            2
        )
    )
    7 -> listOf(
        SoundChallengeRound(
            "O",
            "Tap the picture that starts with aw, O!",
            listOf(WordExample("Octopus", "🐙", 'O'), WordExample("Frog", "🐸", 'F'), WordExample("Cat", "🐱", 'C')),
            0
        ),
        SoundChallengeRound(
            "V",
            "Tap the picture that starts with vvv, V!",
            listOf(WordExample("Hat", "🎩", 'H'), WordExample("Van", "🚐", 'V'), WordExample("Sun", "☀️", 'S')),
            1
        ),
        SoundChallengeRound(
            "W",
            "Tap the picture that starts with wuh, W!",
            listOf(WordExample("Monkey", "🐒", 'M'), WordExample("Rhino", "🦏", 'R'), WordExample("Whale", "🐳", 'W')),
            2
        )
    )
    8 -> listOf(
        SoundChallengeRound(
            "U",
            "Tap the picture that starts with uh, U!",
            listOf(WordExample("Umbrella", "☂️", 'U'), WordExample("Bear", "🐻", 'B'), WordExample("Duck", "🦆", 'D')),
            0
        ),
        SoundChallengeRound(
            "Y",
            "Tap the picture that starts with yuh, Y!",
            listOf(WordExample("Apple", "🍎", 'A'), WordExample("Yarn", "🧶", 'Y'), WordExample("Fish", "🐟", 'F')),
            1
        ),
        SoundChallengeRound(
            "Z",
            "Tap the picture that starts with zzz, Z!",
            listOf(WordExample("Elephant", "🐘", 'E'), WordExample("Parrot", "🦜", 'P'), WordExample("Zebra", "🦓", 'Z')),
            2
        )
    )
    9 -> listOf(
        SoundChallengeRound(
            "B",
            "Tap the picture that starts with buh, B!",
            listOf(WordExample("Bear", "🐻", 'B'), WordExample("Turtle", "🐢", 'T'), WordExample("Mango", "🥭", 'M')),
            0
        ),
        SoundChallengeRound(
            "F",
            "Tap the picture that starts with fff, F!",
            listOf(WordExample("Owl", "🦉", 'O'), WordExample("Frog", "🐸", 'F'), WordExample("Koala", "🐨", 'K')),
            1
        ),
        SoundChallengeRound(
            "L",
            "Tap the picture that starts with lll, L!",
            listOf(WordExample("Snake", "🐍", 'S'), WordExample("Pig", "🐷", 'P'), WordExample("Leaf", "🍃", 'L')),
            2
        )
    )
    10 -> listOf(
        SoundChallengeRound(
            "M",
            "Tap the picture that starts with mmm, M!",
            listOf(WordExample("Moon", "🌙", 'M'), WordExample("Dog", "🐶", 'D'), WordExample("Banana", "🍌", 'B')),
            0
        ),
        SoundChallengeRound(
            "S",
            "Tap the picture that starts with sss, S!",
            listOf(WordExample("Rabbit", "🐰", 'R'), WordExample("Snake", "🐍", 'S'), WordExample("Hat", "🎩", 'H')),
            1
        ),
        SoundChallengeRound(
            "T",
            "Tap the picture that starts with tuh, T!",
            listOf(WordExample("Goat", "🐐", 'G'), WordExample("Whale", "🐳", 'W'), WordExample("Turtle", "🐢", 'T')),
            2
        )
    )
    11 -> listOf(
        SoundChallengeRound(
            "A",
            "Tap the picture that starts with ah, A!",
            listOf(WordExample("Ant", "🐜", 'A'), WordExample("Ball", "⚽", 'B'), WordExample("Tiger", "🐯", 'T')),
            0
        ),
        SoundChallengeRound(
            "J",
            "Tap the picture that starts with juh, J!",
            listOf(WordExample("Cat", "🐱", 'C'), WordExample("Juice", "🧃", 'J'), WordExample("Sun", "☀️", 'S')),
            1
        ),
        SoundChallengeRound(
            "M",
            "Tap the picture that starts with mmm, M!",
            listOf(WordExample("Zebra", "🦓", 'Z'), WordExample("Duck", "🦆", 'D'), WordExample("Mango", "🥭", 'M')),
            2
        )
    )
    12 -> listOf(
        SoundChallengeRound(
            "D",
            "Tap the picture that starts with duh, D!",
            listOf(WordExample("Dog", "🐶", 'D'), WordExample("Elephant", "🐘", 'E'), WordExample("Fish", "🐟", 'F')),
            0
        ),
        SoundChallengeRound(
            "K",
            "Tap the picture that starts with kuh, K!",
            listOf(WordExample("Apple", "🍎", 'A'), WordExample("Kangaroo", "🦘", 'K'), WordExample("Nest", "🪺", 'N')),
            1
        ),
        SoundChallengeRound(
            "R",
            "Tap the picture that starts with rrr, R!",
            listOf(WordExample("Pig", "🐷", 'P'), WordExample("Monkey", "🐒", 'M'), WordExample("Rhino", "🦏", 'R')),
            2
        )
    )
    13 -> listOf(
        SoundChallengeRound(
            "O",
            "Tap the picture that starts with aw, O!",
            listOf(WordExample("Owl", "🦉", 'O'), WordExample("Lion", "🦁", 'L'), WordExample("Van", "🚐", 'V')),
            0
        ),
        SoundChallengeRound(
            "P",
            "Tap the picture that starts with puh, P!",
            listOf(WordExample("Goat", "🐐", 'G'), WordExample("Parrot", "🦜", 'P'), WordExample("Moon", "🌙", 'M')),
            1
        ),
        SoundChallengeRound(
            "W",
            "Tap the picture that starts with wuh, W!",
            listOf(WordExample("Tiger", "🐯", 'T'), WordExample("Bear", "🐻", 'B'), WordExample("Whale", "🐳", 'W')),
            2
        )
    )
    14 -> listOf(
        SoundChallengeRound(
            "A",
            "Tap the picture that starts with ah, A!",
            listOf(WordExample("Alligator", "🐊", 'A'), WordExample("Dog", "🐶", 'D'), WordExample("Sun", "☀️", 'S')),
            0
        ),
        SoundChallengeRound(
            "E",
            "Tap the picture that starts with eh, E!",
            listOf(WordExample("Banana", "🍌", 'B'), WordExample("Egg", "🥚", 'E'), WordExample("Fish", "🐟", 'F')),
            1
        ),
        SoundChallengeRound(
            "O",
            "Tap the picture that starts with aw, O!",
            listOf(WordExample("Rabbit", "🐰", 'R'), WordExample("Kite", "🪁", 'K'), WordExample("Orange", "🍊", 'O')),
            2
        )
    )
    else -> listOf(
        SoundChallengeRound(
            "C",
            "Tap the picture that starts with kuh, C!",
            listOf(WordExample("Car", "🚗", 'C'), WordExample("Mango", "🥭", 'M'), WordExample("Duck", "🦆", 'D')),
            0
        ),
        SoundChallengeRound(
            "H",
            "Tap the picture that starts with hhh, H!",
            listOf(WordExample("Lion", "🦁", 'L'), WordExample("Hat", "🎩", 'H'), WordExample("Turtle", "🐢", 'T')),
            1
        ),
        SoundChallengeRound(
            "Z",
            "Tap the picture that starts with zzz, Z!",
            listOf(WordExample("Elephant", "🐘", 'E'), WordExample("Pig", "🐷", 'P'), WordExample("Zebra", "🦓", 'Z')),
            2
        )
    )
}

@Composable
fun SoundMissionStageScreen(
    missionNumber: Int,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlaySuccess: () -> Unit,
    onPlayTryAgain: () -> Unit,
    onMissionComplete: () -> Unit
) {
    BackHandler(onBack = onBack)

    val safeMission = missionNumber.coerceIn(1, 15)
    val rounds = remember(safeMission) { challengesForSoundMission(safeMission) }
    var roundIdx by remember(safeMission) { mutableIntStateOf(0) }
    var selectedIdx by remember(safeMission) { mutableStateOf<Int?>(null) }
    var evaluated by remember(safeMission) { mutableStateOf(false) }
    var isCorrect by remember(safeMission) { mutableStateOf(false) }
    var completed by remember(safeMission) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val current = rounds[roundIdx]

    LaunchedEffect(safeMission, roundIdx) {
        onSpeak(current.phoneticHint)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SunAmber.copy(alpha = 0.85f), SafariCream)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BackCircleButton(onClick = onBack)
                        WoodPanelCard(backgroundColor = SafariSand) {
                            Text(
                                text = "Mission $safeMission of 15",
                                style = MaterialTheme.typography.headlineMedium.copy(color = BarkBrown),
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                            )
                        }
                        Spacer(modifier = Modifier.size(48.dp))
                    }

                    LinearProgressIndicator(
                        progress = { ((roundIdx + 1) / rounds.size.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = SafariGreen,
                        trackColor = Color.White.copy(alpha = 0.8f)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    WoodPanelCard(modifier = Modifier.fillMaxWidth(), backgroundColor = SafariSand) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Sound ${roundIdx + 1} of ${rounds.size}",
                                style = MaterialTheme.typography.labelLarge.copy(color = SafariGreenDeep)
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                border = BorderStroke(3.dp, SunAmber)
                            ) {
                                Text(
                                    text = current.letter,
                                    style = MaterialTheme.typography.displayMedium.copy(color = BarkBrown),
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
                                )
                            }
                            Text(
                                text = current.phoneticHint,
                                style = MaterialTheme.typography.headlineMedium.copy(color = BarkBrown),
                                textAlign = TextAlign.Center
                            )
                            SpeakerPillButton(
                                label = "Hear Sound",
                                onClick = { onSpeak(current.phoneticHint) }
                            )

                            current.choices.forEachIndexed { idx, item ->
                                val isSel = selectedIdx == idx
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("sound_mission_choice_$idx")
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable(enabled = !evaluated) {
                                            selectedIdx = idx
                                            onSpeak(item.word)
                                        },
                                    shape = RoundedCornerShape(20.dp),
                                    color = when {
                                        evaluated && isSel && isCorrect -> Color(0xFFE8F5E9)
                                        evaluated && isSel && !isCorrect -> Color(0xFFFFEBEE)
                                        isSel -> Color(0xFFFFF8E1)
                                        else -> Color.White
                                    },
                                    border = BorderStroke(
                                        if (isSel) 3.dp else 2.dp,
                                        when {
                                            evaluated && isSel && isCorrect -> SafariGreen
                                            evaluated && isSel && !isCorrect -> CoralBerry
                                            isSel -> SunAmber
                                            else -> WoodBrown.copy(alpha = 0.4f)
                                        }
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(item.emoji, fontSize = 38.sp)
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Text(
                                            text = item.word,
                                            style = MaterialTheme.typography.titleLarge.copy(color = BarkBrown)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                SafariChunkyButton(
                    text = if (roundIdx == rounds.lastIndex) "FINISH MISSION" else "CHECK SOUND",
                    leadingEmoji = "🎯",
                    enabled = selectedIdx != null && !evaluated,
                    testTag = "sound_mission_submit",
                    onClick = {
                        val chosen = selectedIdx ?: return@SafariChunkyButton
                        if (evaluated || completed) return@SafariChunkyButton
                        evaluated = true
                        isCorrect = chosen == current.correctIndex
                        if (isCorrect) {
                            onPlaySuccess()
                            scope.launch {
                                delay(750)
                                if (roundIdx < rounds.lastIndex) {
                                    roundIdx++
                                    selectedIdx = null
                                    evaluated = false
                                    isCorrect = false
                                } else {
                                    completed = true
                                    onMissionComplete()
                                }
                            }
                        } else {
                            onPlayTryAgain()
                            scope.launch {
                                delay(950)
                                evaluated = false
                                selectedIdx = null
                            }
                        }
                    }
                )
            }
        }
    }
}
