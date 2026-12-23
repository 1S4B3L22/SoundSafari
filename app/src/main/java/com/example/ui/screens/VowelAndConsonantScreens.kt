package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.scale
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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LetterLesson
import com.example.data.SafariContent
import com.example.ui.components.BackCircleButton
import com.example.ui.components.SafariChunkyButton
import com.example.ui.components.SpeakerPillButton
import com.example.ui.components.StarRatingRow
import com.example.ui.components.WoodPanelCard
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.CanyonTerracotta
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

private data class VowelMapHotspot(
    val letter: String,
    val cardX: Float,
    val cardY: Float,
    val cardW: Float,
    val cardH: Float,
    val speakerX: Float,
    val speakerY: Float,
    val speakerSizeW: Float,
    val speakerSizeH: Float,
    val playX: Float,
    val playY: Float,
    val playW: Float,
    val playH: Float
)

@Composable
fun VowelValleyScreen(
    completedVowels: Set<String>,
    stars: Int = 0,
    coins: Int = 0,
    onBack: () -> Unit,
    onHome: () -> Unit = onBack,
    onSpeakSound: (String) -> Unit,
    onStartLesson: (String) -> Unit
) {
    val hotspots = remember {
        listOf(
            VowelMapHotspot(
                letter = "A",
                cardX = 0.12f, cardY = 0.445f, cardW = 0.28f, cardH = 0.145f,
                speakerX = 0.295f, speakerY = 0.508f, speakerSizeW = 0.095f, speakerSizeH = 0.055f,
                playX = 0.34f, playY = 0.548f, playW = 0.125f, playH = 0.065f
            ),
            VowelMapHotspot(
                letter = "E",
                cardX = 0.57f, cardY = 0.45f, cardW = 0.31f, cardH = 0.145f,
                speakerX = 0.71f, speakerY = 0.512f, speakerSizeW = 0.095f, speakerSizeH = 0.055f,
                playX = 0.79f, playY = 0.548f, playW = 0.125f, playH = 0.065f
            ),
            VowelMapHotspot(
                letter = "I",
                cardX = 0.05f, cardY = 0.625f, cardW = 0.25f, cardH = 0.165f,
                speakerX = 0.18f, speakerY = 0.708f, speakerSizeW = 0.095f, speakerSizeH = 0.055f,
                playX = 0.205f, playY = 0.745f, playW = 0.125f, playH = 0.065f
            ),
            VowelMapHotspot(
                letter = "O",
                cardX = 0.37f, cardY = 0.635f, cardW = 0.28f, cardH = 0.155f,
                speakerX = 0.505f, speakerY = 0.708f, speakerSizeW = 0.095f, speakerSizeH = 0.055f,
                playX = 0.555f, playY = 0.745f, playW = 0.125f, playH = 0.065f
            ),
            VowelMapHotspot(
                letter = "U",
                cardX = 0.70f, cardY = 0.635f, cardW = 0.27f, cardH = 0.155f,
                speakerX = 0.84f, speakerY = 0.708f, speakerSizeW = 0.095f, speakerSizeH = 0.055f,
                playX = 0.87f, playY = 0.745f, playW = 0.125f, playH = 0.065f
            )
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
            painter = painterResource(id = R.drawable.img_vowel_valley_map),
            contentDescription = "Vowel Valley map",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle Stars & Coins pills in open sky top-right
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 8.dp, end = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.testTag("vowel_valley_stars"),
                shape = RoundedCornerShape(16.dp),
                color = SunGold.copy(alpha = 0.94f),
                border = BorderStroke(2.dp, WoodBrown),
                shadowElevation = 3.dp
            ) {
                Text(
                    text = "⭐ $stars",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = BarkBrown,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            Surface(
                modifier = Modifier.testTag("vowel_valley_coins"),
                shape = RoundedCornerShape(16.dp),
                color = SafariSand.copy(alpha = 0.94f),
                border = BorderStroke(2.dp, WoodBrown),
                shadowElevation = 3.dp
            ) {
                Text(
                    text = "🪙 $coins",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = BarkBrown,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // Top-left Home button hitbox
        Box(
            modifier = Modifier
                .offset(x = w * 0.015f, y = h * 0.012f)
                .size(
                    width = (w * 0.145f).coerceAtLeast(48.dp),
                    height = (h * 0.075f).coerceAtLeast(48.dp)
                )
                .clip(CircleShape)
                .testTag("vowel_valley_home_button")
                .semantics {
                    contentDescription = "Home"
                    role = Role.Button
                }
                .clickable(onClick = onHome)
        )

        // Bottom-left Back button hitbox
        Box(
            modifier = Modifier
                .offset(x = w * 0.025f, y = h * 0.855f)
                .size(
                    width = (w * 0.145f).coerceAtLeast(48.dp),
                    height = (h * 0.095f).coerceAtLeast(48.dp)
                )
                .clip(CircleShape)
                .testTag("back_button")
                .semantics {
                    contentDescription = "Back"
                    role = Role.Button
                }
                .clickable(onClick = onBack)
        )

        // Momo speech bubble + blue speaker hitbox
        Box(
            modifier = Modifier
                .offset(x = w * 0.30f, y = h * 0.295f)
                .size(width = w * 0.33f, height = h * 0.11f)
                .clip(RoundedCornerShape(28.dp))
                .testTag("vowel_valley_intro_speaker")
                .semantics {
                    contentDescription = "Hear Momo's Vowel Valley greeting"
                    role = Role.Button
                }
                .clickable {
                    onSpeakSound("Hi! I'm Momo! Let's explore the vowels and their sounds!")
                }
        )

        // Vowel A, E, I, O, U hotspots
        hotspots.forEach { spot ->
            val vowel = SafariContent.getVowel(spot.letter)
            val isDone = completedVowels.contains(spot.letter)

            // Main letter & picture tap area (launches lesson)
            Box(
                modifier = Modifier
                    .offset(x = w * spot.cardX, y = h * spot.cardY)
                    .size(width = w * spot.cardW, height = h * spot.cardH)
                    .clip(RoundedCornerShape(20.dp))
                    .testTag("vowel_card_${spot.letter}")
                    .semantics {
                        contentDescription = "Learn vowel ${spot.letter}, ${vowel.anchorWord}"
                        role = Role.Button
                    }
                    .clickable { onStartLesson(spot.letter) }
            )

            // Green Play button hitbox (launches lesson)
            Box(
                modifier = Modifier
                    .offset(x = w * spot.playX, y = h * spot.playY)
                    .size(
                        width = (w * spot.playW).coerceAtLeast(48.dp),
                        height = (h * spot.playH).coerceAtLeast(48.dp)
                    )
                    .clip(CircleShape)
                    .testTag("vowel_play_${spot.letter}")
                    .semantics {
                        contentDescription = "Play vowel ${spot.letter}"
                        role = Role.Button
                    }
                    .clickable { onStartLesson(spot.letter) }
            )

            // Blue Speaker icon hitbox (placed above card so it captures taps cleanly)
            Box(
                modifier = Modifier
                    .offset(x = w * spot.speakerX, y = h * spot.speakerY)
                    .size(
                        width = (w * spot.speakerSizeW).coerceAtLeast(48.dp),
                        height = (h * spot.speakerSizeH).coerceAtLeast(48.dp)
                    )
                    .clip(CircleShape)
                    .testTag("vowel_speaker_${spot.letter}")
                    .semantics {
                        contentDescription = "Hear vowel ${spot.letter} sound"
                        role = Role.Button
                    }
                    .clickable { onSpeakSound(vowel.spokenSound) }
            )

            // Completed checkmark badge
            if (isDone) {
                Surface(
                    modifier = Modifier
                        .offset(
                            x = w * (spot.cardX + 0.01f),
                            y = h * (spot.cardY + 0.005f)
                        )
                        .size(26.dp),
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.5.dp, SafariGreen),
                    shadowElevation = 3.dp
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Vowel ${spot.letter} completed",
                        tint = SafariGreen,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

private data class ConsonantMapHotspot(
    val letter: String,
    val letterX: Float,
    val letterY: Float,
    val letterW: Float,
    val letterH: Float,
    val speakerCenterX: Float,
    val speakerCenterY: Float
)

@Composable
fun ConsonantCanyonScreen(
    completedConsonants: Set<String>,
    stars: Int = 0,
    coins: Int = 0,
    onBack: () -> Unit,
    onHome: () -> Unit = onBack,
    onSpeakSound: (String) -> Unit,
    onStartLesson: (String) -> Unit
) {
    val hotspots = remember {
        listOf(
            // Row 1: B, C, D
            ConsonantMapHotspot("B", 0.258f, 0.312f, 0.115f, 0.088f, 0.393f, 0.359f),
            ConsonantMapHotspot("C", 0.440f, 0.312f, 0.112f, 0.088f, 0.563f, 0.358f),
            ConsonantMapHotspot("D", 0.622f, 0.315f, 0.112f, 0.088f, 0.745f, 0.365f),
            // Row 2: F, G, H
            ConsonantMapHotspot("F", 0.258f, 0.412f, 0.115f, 0.085f, 0.385f, 0.454f),
            ConsonantMapHotspot("G", 0.448f, 0.414f, 0.115f, 0.085f, 0.578f, 0.460f),
            ConsonantMapHotspot("H", 0.668f, 0.414f, 0.115f, 0.085f, 0.797f, 0.458f),
            // Row 3: J, K, L, M
            ConsonantMapHotspot("J", 0.095f, 0.506f, 0.115f, 0.086f, 0.224f, 0.554f),
            ConsonantMapHotspot("K", 0.330f, 0.510f, 0.115f, 0.086f, 0.461f, 0.559f),
            ConsonantMapHotspot("L", 0.548f, 0.515f, 0.115f, 0.086f, 0.674f, 0.565f),
            ConsonantMapHotspot("M", 0.770f, 0.522f, 0.125f, 0.086f, 0.917f, 0.569f),
            // Row 4: N, P, R, S
            ConsonantMapHotspot("N", 0.068f, 0.604f, 0.125f, 0.086f, 0.218f, 0.650f),
            ConsonantMapHotspot("P", 0.335f, 0.606f, 0.118f, 0.086f, 0.472f, 0.651f),
            ConsonantMapHotspot("R", 0.565f, 0.620f, 0.118f, 0.086f, 0.696f, 0.667f),
            ConsonantMapHotspot("S", 0.802f, 0.622f, 0.118f, 0.086f, 0.933f, 0.670f),
            // Row 5: T, V, W, Y, Z
            ConsonantMapHotspot("T", 0.025f, 0.708f, 0.118f, 0.088f, 0.162f, 0.754f),
            ConsonantMapHotspot("V", 0.245f, 0.714f, 0.118f, 0.088f, 0.372f, 0.759f),
            ConsonantMapHotspot("W", 0.440f, 0.718f, 0.125f, 0.088f, 0.577f, 0.765f),
            ConsonantMapHotspot("Y", 0.635f, 0.724f, 0.118f, 0.088f, 0.762f, 0.773f),
            ConsonantMapHotspot("Z", 0.825f, 0.730f, 0.122f, 0.088f, 0.959f, 0.779f)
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
            painter = painterResource(id = R.drawable.img_consonant_canyon_map),
            contentDescription = "Consonant Canyon map",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        // Live Stars & Coins pills overlaying static placeholder counters in top-right bar
        Row(
            modifier = Modifier
                .offset(x = w * 0.540f, y = h * 0.006f)
                .size(width = w * 0.452f, height = (h * 0.044f).coerceAtLeast(32.dp)),
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .testTag("consonant_canyon_stars"),
                shape = RoundedCornerShape(18.dp),
                color = SunGold,
                border = BorderStroke(2.dp, WoodBrown),
                shadowElevation = 4.dp
            ) {
                Text(
                    text = "⭐ $stars",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = BarkBrown,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .testTag("consonant_canyon_coins"),
                shape = RoundedCornerShape(18.dp),
                color = SafariSand,
                border = BorderStroke(2.dp, WoodBrown),
                shadowElevation = 4.dp
            ) {
                Text(
                    text = "🪙 $coins",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = BarkBrown,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }

        // Top-left Home button hitbox
        Box(
            modifier = Modifier
                .offset(x = w * 0.015f, y = h * 0.008f)
                .size(
                    width = (w * 0.145f).coerceAtLeast(48.dp),
                    height = (h * 0.075f).coerceAtLeast(48.dp)
                )
                .clip(CircleShape)
                .testTag("consonant_canyon_home_button")
                .semantics {
                    contentDescription = "Home"
                    role = Role.Button
                }
                .clickable(onClick = onHome)
        )

        // Bottom-left Back button hitbox
        Box(
            modifier = Modifier
                .offset(x = w * 0.018f, y = h * 0.872f)
                .size(
                    width = (w * 0.15f).coerceAtLeast(48.dp),
                    height = (h * 0.095f).coerceAtLeast(48.dp)
                )
                .clip(CircleShape)
                .testTag("back_button")
                .semantics {
                    contentDescription = "Back"
                    role = Role.Button
                }
                .clickable(onClick = onBack)
        )

        // Explorer greeting speech bubble hitbox
        Box(
            modifier = Modifier
                .offset(x = w * 0.245f, y = h * 0.232f)
                .size(
                    width = (w * 0.22f).coerceAtLeast(48.dp),
                    height = (h * 0.082f).coerceAtLeast(48.dp)
                )
                .clip(RoundedCornerShape(24.dp))
                .testTag("consonant_canyon_intro_bubble")
                .semantics {
                    contentDescription = "Hear Consonant Canyon greeting"
                    role = Role.Button
                }
                .clickable {
                    onSpeakSound("Hi! Let's explore the consonants!")
                }
        )

        val orderedConsonants = listOf("B", "C", "D", "F", "G", "H", "J", "K", "L", "M", "N", "P", "R", "S", "T", "V", "W", "Y", "Z")

        // All 19 consonant letter + speaker hotspots
        hotspots.forEachIndexed { index, spot ->
            val item = SafariContent.getConsonant(spot.letter)
            val isDone = completedConsonants.contains(spot.letter)
            val isUnlocked = if (index == 0) {
                true
            } else {
                val prevLetter = orderedConsonants[index - 1]
                completedConsonants.contains(prevLetter) || isDone
            }

            val letterW = (w * spot.letterW).coerceAtLeast(48.dp)
            val letterH = (h * spot.letterH).coerceAtLeast(48.dp)
            val lockBadgeSize = (w * 0.068f).coerceIn(26.dp, 36.dp)

            // Main letter & star plaque hitbox (dims while locked; opens consonant lesson if unlocked)
            Box(
                modifier = Modifier
                    .offset(x = w * spot.letterX, y = h * spot.letterY)
                    .size(width = letterW, height = letterH)
                    .clip(RoundedCornerShape(16.dp))
                    .then(
                        if (!isUnlocked) {
                            Modifier.background(Color(0xFF1F2730).copy(alpha = 0.46f))
                        } else {
                            Modifier
                        }
                    )
                    .testTag("consonant_card_${spot.letter}")
                    .semantics {
                        contentDescription = if (isUnlocked) {
                            "Learn consonant ${spot.letter}, ${item.anchorWord}"
                        } else {
                            "Locked consonant ${spot.letter}"
                        }
                        role = Role.Button
                    }
                    .clickable {
                        if (isUnlocked) {
                            onStartLesson(spot.letter)
                        } else {
                            onSpeakSound("Complete the previous letter first!")
                        }
                    }
            )

            // Blue speaker icon hitbox (shows padlock icon badge covering the speaker while locked)
            Box(
                modifier = Modifier
                    .offset(
                        x = w * spot.speakerCenterX - 24.dp,
                        y = h * spot.speakerCenterY - 24.dp
                    )
                    .size(48.dp)
                    .clip(CircleShape)
                    .testTag("consonant_speaker_${spot.letter}")
                    .semantics {
                        contentDescription = if (isUnlocked) {
                            "Hear consonant ${spot.letter} sound"
                        } else {
                            "Locked consonant ${spot.letter}"
                        }
                        role = Role.Button
                    }
                    .clickable {
                        if (isUnlocked) {
                            onSpeakSound(item.spokenSound)
                        } else {
                            onSpeakSound("Complete the previous letter first!")
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (!isUnlocked) {
                    Surface(
                        modifier = Modifier
                            .size(lockBadgeSize)
                            .testTag("consonant_lock_${spot.letter}"),
                        shape = CircleShape,
                        color = Color(0xFFE7ECF2),
                        border = BorderStroke(2.dp, Color(0xFF424B57)),
                        shadowElevation = 4.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Consonant ${spot.letter} locked",
                                tint = Color(0xFF333B45),
                                modifier = Modifier.size(lockBadgeSize * 0.62f)
                            )
                        }
                    }
                }
            }

            // Completed checkmark badge + 3 glowing gold stars over the bottom plaque
            if (isDone) {
                Surface(
                    modifier = Modifier
                        .offset(
                            x = w * (spot.letterX - 0.006f),
                            y = h * (spot.letterY - 0.004f)
                        )
                        .size(22.dp),
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.5.dp, SafariGreen),
                    shadowElevation = 3.dp
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Consonant ${spot.letter} completed",
                        tint = SafariGreen,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // 3 gold stars lighting up the wooden star bar underneath each completed letter
                Box(
                    modifier = Modifier
                        .offset(
                            x = w * (spot.letterX + 0.004f),
                            y = h * (spot.letterY + spot.letterH - 0.029f)
                        )
                        .width((w * (spot.letterW - 0.004f)).coerceAtLeast(44.dp))
                        .testTag("consonant_stars_${spot.letter}"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BarkBrown.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, SunGold),
                        shadowElevation = 2.dp
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)) {
                            StarRatingRow(earnedStars = 3, starSize = 12.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PhonicsLessonScreen(
    lesson: LetterLesson,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlayTap: () -> Unit,
    onPlaySuccess: () -> Unit,
    onPlayTryAgain: () -> Unit,
    onLessonComplete: () -> Unit
) {
    val totalSteps = if (lesson.isVowel) 6 else 7
    var currentStep by remember { mutableIntStateOf(0) }
    var bounceTrigger by remember { mutableStateOf(false) }
    var tappedWords by remember { mutableStateOf(setOf<String>()) }
    var selectedQuizIdx by remember { mutableStateOf<Int?>(null) }
    var quizEvaluated by remember { mutableStateOf(false) }
    var quizCorrect by remember { mutableStateOf(false) }
    var starterPicked by remember { mutableStateOf<Char?>(null) }
    var completed by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    val bounceScale by animateFloatAsState(
        targetValue = if (bounceTrigger) 1.12f else 1f,
        animationSpec = spring(dampingRatio = 0.45f),
        label = "letter_bounce"
    )

    LaunchedEffect(bounceTrigger) {
        if (bounceTrigger) {
            delay(220)
            bounceTrigger = false
        }
    }

    LaunchedEffect(currentStep) {
        when (currentStep) {
            0 -> onSpeak("Letter ${lesson.letter}. ${lesson.spokenSound}")
            1 -> onSpeak("${lesson.letter} is for ${lesson.anchorWord}")
            totalSteps - 1 -> onSpeak(lesson.quizPrompt)
        }
    }

    fun handlePrevious() {
        if (currentStep > 0) {
            currentStep--
            selectedQuizIdx = null
            quizEvaluated = false
            quizCorrect = false
            starterPicked = null
        } else {
            onBack()
        }
    }

    fun handleNext() {
        onPlayTap()
        if (currentStep < totalSteps - 1) {
            currentStep++
            selectedQuizIdx = null
            quizEvaluated = false
            quizCorrect = false
            starterPicked = null
        }
    }

    fun submitQuiz() {
        val chosen = selectedQuizIdx ?: return
        if (quizEvaluated || completed) return
        quizEvaluated = true
        quizCorrect = (chosen == lesson.correctQuizIndex)
        if (quizCorrect) {
            completed = true
            onPlaySuccess()
            onSpeak("Awesome! ${lesson.anchorWord} starts with ${lesson.letter}!")
            scope.launch {
                delay(900)
                onLessonComplete()
            }
        } else {
            onPlayTryAgain()
            onSpeak("Good try! Listen again: ${lesson.spokenSound}")
            scope.launch {
                delay(1100)
                quizEvaluated = false
                selectedQuizIdx = null
            }
        }
    }

    val headerGradient = if (lesson.isVowel) {
        listOf(SafariGreen.copy(alpha = 0.85f), SafariCream)
    } else {
        listOf(CanyonTerracotta.copy(alpha = 0.85f), SafariCream)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(headerGradient))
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
                // Top Bar + Step Indicator
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BackCircleButton(onClick = ::handlePrevious)
                        WoodPanelCard(backgroundColor = SafariSand) {
                            Text(
                                text = "Letter ${lesson.letter} • Step ${currentStep + 1}/$totalSteps",
                                style = MaterialTheme.typography.titleLarge.copy(color = BarkBrown),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                        Spacer(modifier = Modifier.size(48.dp))
                    }

                    LinearProgressIndicator(
                        progress = { (currentStep + 1) / totalSteps.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = SafariGreen,
                        trackColor = Color.White.copy(alpha = 0.8f)
                    )
                }

                // Step Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    when (currentStep) {
                        0 -> {
                            // Step 1: Letter Name vs Sound
                            WoodPanelCard(modifier = Modifier.fillMaxWidth(), backgroundColor = SafariSand) {
                                Column(
                                    modifier = Modifier.padding(22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Meet Letter ${lesson.letter}",
                                        style = MaterialTheme.typography.headlineMedium.copy(color = BarkBrown)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White,
                                        border = BorderStroke(4.dp, SafariGreen),
                                        shadowElevation = 6.dp
                                    ) {
                                        Text(
                                            text = "${lesson.letter}${lesson.letter.lowercase()}",
                                            style = MaterialTheme.typography.displayLarge.copy(
                                                fontSize = 72.sp,
                                                color = SafariGreenDeep
                                            ),
                                            modifier = Modifier.padding(horizontal = 36.dp, vertical = 18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = lesson.soundDescription,
                                        style = MaterialTheme.typography.bodyLarge.copy(color = BarkBrown),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(18.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        SpeakerPillButton(
                                            label = "Letter Name",
                                            onClick = { onSpeak("Letter ${lesson.letter}") },
                                            testTag = "letter_name_speaker",
                                            accentColor = SunAmber,
                                            modifier = Modifier.weight(1f)
                                        )
                                        SpeakerPillButton(
                                            label = "Letter Sound",
                                            onClick = { onSpeak(lesson.spokenSound) },
                                            testTag = "letter_sound_speaker",
                                            accentColor = SafariGreen,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        1 -> {
                            // Step 2: Anchor Friend
                            WoodPanelCard(modifier = Modifier.fillMaxWidth(), backgroundColor = SafariSand) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${lesson.letter} is for ${lesson.anchorWord}!",
                                        style = MaterialTheme.typography.headlineMedium.copy(color = BarkBrown),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(18.dp))
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(28.dp))
                                            .clickable { onSpeak("${lesson.letter}. ${lesson.anchorWord}") },
                                        shape = RoundedCornerShape(28.dp),
                                        color = Color.White,
                                        border = BorderStroke(3.dp, SafariGreen)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 42.dp, vertical = 24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(text = lesson.anchorEmoji, fontSize = 86.sp)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = lesson.anchorWord,
                                                style = MaterialTheme.typography.displayMedium.copy(color = BarkBrown)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    SpeakerPillButton(
                                        label = "Hear ${lesson.anchorWord}",
                                        onClick = { onSpeak(lesson.anchorWord) }
                                    )
                                }
                            }
                        }

                        2 -> {
                            // Step 3: Interactive Bounce Sound Tap
                            WoodPanelCard(modifier = Modifier.fillMaxWidth(), backgroundColor = SafariSand) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Tap the Big Letter to Roar the Sound!",
                                        style = MaterialTheme.typography.headlineMedium.copy(color = BarkBrown),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(20.dp))
                                    Surface(
                                        modifier = Modifier
                                            .size(180.dp)
                                            .scale(bounceScale)
                                            .testTag("big_letter_tap")
                                            .clip(CircleShape)
                                            .clickable {
                                                bounceTrigger = true
                                                onSpeak(lesson.spokenSound)
                                            },
                                        shape = CircleShape,
                                        color = SunGold,
                                        border = BorderStroke(5.dp, WoodBrown),
                                        shadowElevation = 8.dp
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = lesson.letter,
                                                style = MaterialTheme.typography.displayLarge.copy(
                                                    fontSize = 88.sp,
                                                    color = BarkBrown
                                                )
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "Sound: ${lesson.phoneticSymbol}",
                                        style = MaterialTheme.typography.titleLarge.copy(color = SafariGreenDeep)
                                    )
                                }
                            }
                        }

                        3 -> {
                            // Step 4: 3 Example Words
                            WoodPanelCard(modifier = Modifier.fillMaxWidth(), backgroundColor = SafariSand) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Words Starting With ${lesson.letter}",
                                        style = MaterialTheme.typography.headlineMedium.copy(color = BarkBrown),
                                        textAlign = TextAlign.Center
                                    )
                                    lesson.examples.forEach { example ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(20.dp))
                                                .clickable { onSpeak("${lesson.letter} is for ${example.word}") },
                                            shape = RoundedCornerShape(20.dp),
                                            color = Color.White,
                                            border = BorderStroke(2.dp, SafariGreen)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(text = example.emoji, fontSize = 38.sp)
                                                Spacer(modifier = Modifier.width(14.dp))
                                                Text(
                                                    text = example.word,
                                                    style = MaterialTheme.typography.titleLarge.copy(color = BarkBrown),
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                    contentDescription = "Hear ${example.word}",
                                                    tint = SafariGreenDeep
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        4 -> {
                            // Step 5: Tap all 3 words to collect checks!
                            WoodPanelCard(modifier = Modifier.fillMaxWidth(), backgroundColor = SafariSand) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Tap All 3 ${lesson.letter} Words!",
                                        style = MaterialTheme.typography.headlineMedium.copy(color = BarkBrown),
                                        textAlign = TextAlign.Center
                                    )
                                    SpeakerPillButton(
                                        label = "Hear Sound ${lesson.phoneticSymbol}",
                                        onClick = { onSpeak(lesson.spokenSound) }
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        lesson.examples.forEach { ex ->
                                            val isTapped = tappedWords.contains(ex.word)
                                            Surface(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(18.dp))
                                                    .clickable {
                                                        tappedWords = tappedWords + ex.word
                                                        onSpeak(ex.word)
                                                    },
                                                shape = RoundedCornerShape(18.dp),
                                                color = if (isTapped) Color(0xFFE8F5E9) else Color.White,
                                                border = BorderStroke(
                                                    2.5.dp,
                                                    if (isTapped) SafariGreen else WoodBrown.copy(alpha = 0.5f)
                                                )
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(10.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(ex.emoji, fontSize = 38.sp)
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Text(
                                                        ex.word,
                                                        style = MaterialTheme.typography.titleMedium.copy(color = BarkBrown),
                                                        maxLines = 1
                                                    )
                                                    if (isTapped) {
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Icon(
                                                            Icons.Rounded.CheckCircle,
                                                            contentDescription = "Checked",
                                                            tint = SafariGreen,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        5 if !lesson.isVowel -> {
                            // Consonant Step 6: Missing first letter warm-up
                            val targetChar = lesson.letter.first()
                            val options = remember(lesson.letter) {
                                val alt1 = if (targetChar == 'B') 'M' else 'B'
                                val alt2 = if (targetChar == 'S') 'T' else 'S'
                                listOf(targetChar, alt1, alt2).sorted()
                            }
                            WoodPanelCard(modifier = Modifier.fillMaxWidth(), backgroundColor = SafariSand) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Which Letter Starts ${lesson.anchorWord}?",
                                        style = MaterialTheme.typography.headlineMedium.copy(color = BarkBrown),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(lesson.anchorEmoji, fontSize = 68.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    val rest = lesson.anchorWord.drop(1)
                                    Text(
                                        text = "${starterPicked ?: '_'} $rest",
                                        style = MaterialTheme.typography.displayMedium.copy(color = SafariGreenDeep)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        options.forEach { ch ->
                                            val isTarget = ch == targetChar
                                            val isChosen = starterPicked == ch
                                            Surface(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(18.dp))
                                                    .clickable {
                                                        starterPicked = ch
                                                        if (isTarget) {
                                                            onPlayTap()
                                                            onSpeak("${lesson.letter}! ${lesson.anchorWord}")
                                                        } else {
                                                            onPlayTryAgain()
                                                        }
                                                    },
                                                shape = RoundedCornerShape(18.dp),
                                                color = when {
                                                    isChosen && isTarget -> Color(0xFFE8F5E9)
                                                    isChosen -> Color(0xFFFFEBEE)
                                                    else -> Color.White
                                                },
                                                border = BorderStroke(
                                                    2.5.dp,
                                                    when {
                                                        isChosen && isTarget -> SafariGreen
                                                        isChosen -> CoralBerry
                                                        else -> WoodBrown
                                                    }
                                                )
                                            ) {
                                                Box(
                                                    modifier = Modifier.padding(vertical = 16.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = ch.toString(),
                                                        style = MaterialTheme.typography.headlineLarge.copy(color = BarkBrown)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            // Final Step: 3-Choice Mini-Check Quiz
                            WoodPanelCard(modifier = Modifier.fillMaxWidth(), backgroundColor = SafariSand) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Mini Check!",
                                        style = MaterialTheme.typography.labelLarge.copy(color = SafariGreenDeep)
                                    )
                                    Text(
                                        text = lesson.quizPrompt,
                                        style = MaterialTheme.typography.headlineMedium.copy(color = BarkBrown),
                                        textAlign = TextAlign.Center
                                    )
                                    lesson.quizChoices.forEachIndexed { idx, choice ->
                                        val isSelected = selectedQuizIdx == idx
                                        val borderColor = when {
                                            quizEvaluated && isSelected && quizCorrect -> SafariGreen
                                            quizEvaluated && isSelected && !quizCorrect -> CoralBerry
                                            isSelected -> SunAmber
                                            else -> WoodBrown.copy(alpha = 0.45f)
                                        }
                                        val cardColor = when {
                                            quizEvaluated && isSelected && quizCorrect -> Color(0xFFE8F5E9)
                                            quizEvaluated && isSelected && !quizCorrect -> Color(0xFFFFEBEE)
                                            isSelected -> Color(0xFFFFF8E1)
                                            else -> Color.White
                                        }
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("quiz_choice_$idx")
                                                .clip(RoundedCornerShape(20.dp))
                                                .clickable(enabled = !quizEvaluated) {
                                                    selectedQuizIdx = idx
                                                    onSpeak(choice.word)
                                                },
                                            shape = RoundedCornerShape(20.dp),
                                            color = cardColor,
                                            border = BorderStroke(if (isSelected) 3.dp else 2.dp, borderColor)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(choice.emoji, fontSize = 40.sp)
                                                Spacer(modifier = Modifier.width(16.dp))
                                                Text(
                                                    choice.word,
                                                    style = MaterialTheme.typography.titleLarge.copy(color = BarkBrown)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Action CTA
                if (currentStep < totalSteps - 1) {
                    SafariChunkyButton(
                        text = "NEXT STEP",
                        leadingEmoji = "➡️",
                        onClick = ::handleNext,
                        testTag = "lesson_next_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    SafariChunkyButton(
                        text = if (quizCorrect) "AWESOME! +3 STARS" else "SUBMIT ANSWER",
                        leadingEmoji = "🌟",
                        enabled = selectedQuizIdx != null && !quizEvaluated,
                        onClick = ::submitQuiz,
                        testTag = "lesson_submit_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
