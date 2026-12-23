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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.BackCircleButton
import com.example.ui.components.SafariChunkyButton
import com.example.ui.components.SpeakerPillButton
import com.example.ui.components.StarRatingRow
import com.example.ui.components.WoodPanelCard
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.CoralBerry
import com.example.ui.theme.LagoonBlue
import com.example.ui.theme.LagoonLight
import com.example.ui.theme.SafariCream
import com.example.ui.theme.SafariGreen
import com.example.ui.theme.SafariGreenDeep
import com.example.ui.theme.SafariSand
import com.example.ui.theme.SunAmber
import com.example.ui.theme.SunGold
import com.example.ui.theme.WoodBrown
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val ROAR_MAP_ASPECT = 960f / 640f

private data class RoarLetterSpot(
    val letter: String,
    val word: String,
    val emoji: String,
    val soundText: String,
    val roarLine: String,
    val cx: Float,
    val cy: Float
)

private val ROAR_LETTERS = listOf(
    // Row 1: A – E
    RoarLetterSpot("A", "Apple", "🍎", "ah", "Amazing Apple!", 0.348f, 0.292f),
    RoarLetterSpot("B", "Bear", "🐻", "buh", "Bouncing Bear!", 0.478f, 0.292f),
    RoarLetterSpot("C", "Cat", "🐱", "kuh", "Clever Cat!", 0.608f, 0.292f),
    RoarLetterSpot("D", "Dog", "🐶", "duh", "Dancing Dog!", 0.732f, 0.292f),
    RoarLetterSpot("E", "Elephant", "🐘", "eh", "Excited Elephant!", 0.848f, 0.292f),
    // Row 2: F – J
    RoarLetterSpot("F", "Frog", "🐸", "fff", "Friendly Frog!", 0.326f, 0.456f),
    RoarLetterSpot("G", "Giraffe", "🦒", "guh", "Gentle Giraffe!", 0.464f, 0.456f),
    RoarLetterSpot("H", "Hippo", "🦛", "huh", "Happy Hippo!", 0.596f, 0.456f),
    RoarLetterSpot("I", "Iguana", "🦎", "ih", "Itty-Bitty Iguana!", 0.730f, 0.456f),
    RoarLetterSpot("J", "Jaguar", "🐆", "juh", "Jumping Jaguar!", 0.860f, 0.456f),
    // Row 3: K – O
    RoarLetterSpot("K", "Kangaroo", "🦘", "kuh", "Kicking Kangaroo!", 0.298f, 0.624f),
    RoarLetterSpot("L", "Lion", "🦁", "lll", "Loud Lion!", 0.438f, 0.624f),
    RoarLetterSpot("M", "Monkey", "🐒", "mmm", "Mighty Monkey!", 0.582f, 0.624f),
    RoarLetterSpot("N", "Nest", "🪺", "nnn", "Neat Nest!", 0.722f, 0.624f),
    RoarLetterSpot("O", "Octopus", "🐙", "aw", "Ocean Octopus!", 0.858f, 0.624f),
    // Row 4: P – T
    RoarLetterSpot("P", "Parrot", "🦜", "puh", "Playful Parrot!", 0.278f, 0.816f),
    RoarLetterSpot("Q", "Quail", "🐦", "kwuh", "Quick Quail!", 0.408f, 0.816f),
    RoarLetterSpot("R", "Rhino", "🦏", "rrr", "Roar like a Rhino!", 0.538f, 0.816f),
    RoarLetterSpot("S", "Sun", "☀️", "sss", "Shining Sun!", 0.668f, 0.816f),
    RoarLetterSpot("T", "Tiger", "🐯", "tuh", "Talking Tiger!", 0.798f, 0.816f)
)

@Composable
fun RoarAndSayMapScreen(
    stars: Int = 0,
    coins: Int = 0,
    isAlreadyCompleted: Boolean = false,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlayTap: () -> Unit,
    onPlaySuccess: () -> Unit,
    onPlayTryAgain: () -> Unit,
    onActivityComplete: () -> Unit = {},
    onLevelComplete: () -> Unit
) {
    var activeLetterIdx by remember { mutableStateOf<Int?>(null) }
    var completedIndices by remember(isAlreadyCompleted) {
        mutableStateOf(if (isAlreadyCompleted) ROAR_LETTERS.indices.toSet() else emptySet())
    }

    val currentIdx = activeLetterIdx
    if (currentIdx == null) {
        RoarAndSayBoardView(
            stars = stars,
            coins = coins,
            completedIndices = completedIndices,
            onBack = onBack,
            onSpeak = onSpeak,
            onPlayTap = onPlayTap,
            onPlayTryAgain = onPlayTryAgain,
            onOpenLetter = { idx -> activeLetterIdx = idx },
            onFinish = onLevelComplete
        )
    } else if (hasIllustratedRoarLesson(ROAR_LETTERS[currentIdx].letter)) {
        IllustratedRoarLetterLessonScreen(
            letter = ROAR_LETTERS[currentIdx].letter,
            stars = stars,
            onBackToMap = { activeLetterIdx = null },
            onSpeak = onSpeak,
            onPlayTap = onPlayTap,
            onPlaySuccess = onPlaySuccess,
            onPlayTryAgain = onPlayTryAgain,
            onCompleted = {
                val updated = completedIndices + currentIdx
                completedIndices = updated
                onActivityComplete()
                activeLetterIdx = null
            }
        )
    } else {
        RoarLetterPracticeView(
            spot = ROAR_LETTERS[currentIdx],
            index = currentIdx,
            total = ROAR_LETTERS.size,
            stars = stars,
            onBackToMap = { activeLetterIdx = null },
            onSpeak = onSpeak,
            onPlayTap = onPlayTap,
            onPlaySuccess = onPlaySuccess,
            onCompleted = {
                val updated = completedIndices + currentIdx
                completedIndices = updated
                if (updated.size >= ROAR_LETTERS.size && currentIdx == ROAR_LETTERS.lastIndex) {
                    activeLetterIdx = null
                    onLevelComplete()
                } else {
                    onActivityComplete()
                    activeLetterIdx = null
                }
            }
        )
    }
}

@Composable
private fun RoarAndSayBoardView(
    stars: Int,
    coins: Int,
    completedIndices: Set<Int>,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlayTap: () -> Unit,
    onPlayTryAgain: () -> Unit,
    onOpenLetter: (Int) -> Unit,
    onFinish: () -> Unit
) {
    BackHandler(onBack = onBack)

    val nextUnlockedIdx = remember(completedIndices) {
        ROAR_LETTERS.indices.firstOrNull { !completedIndices.contains(it) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A6AA4), LagoonBlue, LagoonLight, Color(0xFF0B5840))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar with Back, title/progress, and live Stars/Coins
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BackCircleButton(onClick = onBack)

                    WoodPanelCard(backgroundColor = SafariSand) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Roar & Say",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = BarkBrown,
                                    fontWeight = FontWeight.Black
                                )
                            )
                            Text(
                                text = "${completedIndices.size}/${ROAR_LETTERS.size} Letters",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = SafariGreenDeep,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF5D2D0F),
                        border = BorderStroke(2.dp, SunGold),
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "⭐ $stars",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                modifier = Modifier.testTag("roar_map_stars")
                            )
                            Text(
                                text = "🪙 $coins",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = SunGold,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                modifier = Modifier.testTag("roar_map_coins")
                            )
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { completedIndices.size / ROAR_LETTERS.size.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = SunAmber,
                    trackColor = Color.White.copy(alpha = 0.8f)
                )
            }

            // Distortion-free 3:2 Roar & Say adventure board
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(3.dp, WoodBrown),
                shadowElevation = 10.dp,
                color = Color(0xFF0A4F6B)
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(ROAR_MAP_ASPECT)
                ) {
                    val w = maxWidth
                    val h = maxHeight

                    Image(
                        painter = painterResource(id = R.drawable.img_roar_and_say_map),
                        contentDescription = "Roar and Say jungle adventure board from A to T",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Top-left corner wooden button hitbox
                    Box(
                        modifier = Modifier
                            .offset(x = w * 0.004f, y = h * 0.008f)
                            .size(48.dp)
                            .clip(CircleShape)
                            .testTag("roar_board_back_corner")
                            .semantics {
                                contentDescription = "Back"
                                role = Role.Button
                            }
                            .clickable(onClick = onBack)
                    )

                    // Wooden subtitle banner tap-to-hear
                    Box(
                        modifier = Modifier
                            .offset(x = w * 0.095f, y = h * 0.235f)
                            .size(
                                width = (w * 0.210f).coerceAtLeast(48.dp),
                                height = (h * 0.115f).coerceAtLeast(48.dp)
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .testTag("roar_intro_banner")
                            .semantics {
                                contentDescription = "Hear Roar and Say instructions"
                                role = Role.Button
                            }
                            .clickable {
                                onSpeak("Roar and Say! Let's learn and say the sounds from A to T!")
                            }
                    )

                    // Bottom-left START arrow launches the next unlocked letter
                    Box(
                        modifier = Modifier
                            .offset(x = w * 0.015f, y = h * 0.610f)
                            .size(
                                width = (w * 0.200f).coerceAtLeast(48.dp),
                                height = (h * 0.160f).coerceAtLeast(48.dp)
                            )
                            .clip(RoundedCornerShape(18.dp))
                            .testTag("roar_start_button")
                            .semantics {
                                contentDescription = "Start next letter"
                                role = Role.Button
                            }
                            .clickable {
                                onPlayTap()
                                onOpenLetter(nextUnlockedIdx ?: 0)
                            }
                    )

                    // Bottom-right FINISH trophy button
                    Box(
                        modifier = Modifier
                            .offset(x = w * 0.855f, y = h * 0.750f)
                            .size(
                                width = (w * 0.140f).coerceAtLeast(48.dp),
                                height = (h * 0.235f).coerceAtLeast(48.dp)
                            )
                            .clip(RoundedCornerShape(18.dp))
                            .testTag("roar_finish_button")
                            .semantics {
                                contentDescription = "Finish Roar and Say"
                                role = Role.Button
                            }
                            .clickable {
                                if (completedIndices.size >= ROAR_LETTERS.size) {
                                    onFinish()
                                } else {
                                    onPlayTryAgain()
                                    val left = ROAR_LETTERS.size - completedIndices.size
                                    onSpeak("Keep going! Finish $left more letters to reach the trophy!")
                                }
                            }
                    )

                    // 20 stepping-stone letter plaques A–T (sequential unlock with visible lock icons)
                    val discW = (w * 0.114f).coerceAtLeast(42.dp)
                    val discH = (h * 0.132f).coerceAtLeast(42.dp)
                    ROAR_LETTERS.forEachIndexed { idx, spot ->
                        val isDone = completedIndices.contains(idx)
                        val isUnlocked = idx == 0 || completedIndices.contains(idx - 1) || isDone
                        val isCurrentTarget = idx == nextUnlockedIdx

                        val left = (w * spot.cx - discW / 2).coerceIn(0.dp, (w - discW).coerceAtLeast(0.dp))
                        val top = (h * spot.cy - discH / 2).coerceIn(0.dp, (h - discH).coerceAtLeast(0.dp))

                        Box(
                            modifier = Modifier
                                .offset(x = left, y = top)
                                .size(width = discW, height = discH)
                                .clip(RoundedCornerShape(18.dp))
                                .then(
                                    when {
                                        isCurrentTarget -> Modifier.border(2.5.dp, SunGold, RoundedCornerShape(18.dp))
                                        isDone -> Modifier.border(2.dp, SafariGreen, RoundedCornerShape(18.dp))
                                        else -> Modifier
                                    }
                                )
                                .testTag("roar_letter_${spot.letter}")
                                .semantics {
                                    contentDescription = when {
                                        isDone -> "Letter ${spot.letter} completed"
                                        isUnlocked -> "Practice letter ${spot.letter}"
                                        else -> "Letter ${spot.letter} locked"
                                    }
                                    role = Role.Button
                                }
                                .clickable {
                                    if (isUnlocked) {
                                        onPlayTap()
                                        onOpenLetter(idx)
                                    } else {
                                        onPlayTryAgain()
                                        val prev = ROAR_LETTERS[idx - 1].letter
                                        onSpeak("Complete letter $prev first!")
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (!isUnlocked) {
                                // Translucent dark dim + metallic padlock badge on locked letters
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFF1F2730).copy(alpha = 0.50f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(0xFF3E4A59).copy(alpha = 0.94f),
                                        border = BorderStroke(1.5.dp, Color(0xFFDDE3EA)),
                                        shadowElevation = 2.dp,
                                        modifier = Modifier.testTag("roar_lock_${spot.letter}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = "Locked",
                                            tint = Color.White,
                                            modifier = Modifier
                                                .padding(4.dp)
                                                .size((w * 0.036f).coerceIn(14.dp, 20.dp))
                                        )
                                    }
                                }
                            } else if (isDone) {
                                // Completed green checkmark badge at top-right corner
                                Box(
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Done",
                                        tint = SafariGreen,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(1.dp)
                                            .size((w * 0.036f).coerceIn(14.dp, 20.dp))
                                            .background(Color.White, CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Friendly bottom wood instruction bar
            WoodPanelCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                backgroundColor = SafariSand
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (nextUnlockedIdx != null) {
                                "Tap letter ${ROAR_LETTERS[nextUnlockedIdx].letter} or START to roar!"
                            } else {
                                "All 20 letters done! Tap FINISH trophy!"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = BarkBrown,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = "Say each letter sound aloud to unlock the next stone!",
                            style = MaterialTheme.typography.bodySmall.copy(color = WoodBrown),
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    SpeakerPillButton(
                        label = "Hear",
                        onClick = {
                            val next = nextUnlockedIdx?.let { ROAR_LETTERS[it].letter }
                            if (next != null) {
                                onSpeak("Tap letter $next and say its sound out loud!")
                            } else {
                                onSpeak("You finished all twenty letters! Tap the Finish trophy!")
                            }
                        },
                        accentColor = LagoonBlue
                    )
                }
            }
        }
    }
}

@Composable
private fun RoarLetterPracticeView(
    spot: RoarLetterSpot,
    index: Int,
    total: Int,
    stars: Int,
    onBackToMap: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlayTap: () -> Unit,
    onPlaySuccess: () -> Unit,
    onCompleted: () -> Unit
) {
    var heardCount by remember(index) { mutableStateOf(0) }
    var completed by remember(index) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    BackHandler(onBack = onBackToMap)

    LaunchedEffect(index) {
        onSpeak("${spot.letter}! ${spot.soundText}! ${spot.roarLine}")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(CoralBerry.copy(alpha = 0.85f), SunAmber.copy(alpha = 0.45f), SafariCream)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar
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
                    BackCircleButton(onClick = onBackToMap)
                    WoodPanelCard(backgroundColor = SafariSand) {
                        Text(
                            text = "Letter ${spot.letter}  (${index + 1}/$total)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = BarkBrown,
                                fontWeight = FontWeight.Black
                            ),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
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
                    progress = { (index + 1) / total.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = SafariGreen,
                    trackColor = Color.White.copy(alpha = 0.85f)
                )
            }

            // Center Roar Card
            WoodPanelCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                backgroundColor = SafariSand
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SunGold,
                        border = BorderStroke(4.dp, WoodBrown),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .size(116.dp)
                            .testTag("roar_big_letter_${spot.letter}")
                            .clickable {
                                onPlayTap()
                                heardCount++
                                onSpeak("${spot.letter}! ${spot.soundText}! ${spot.word}!")
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = spot.letter,
                                fontSize = 62.sp,
                                fontWeight = FontWeight.Black,
                                color = BarkBrown
                            )
                        }
                    }

                    Text(
                        text = spot.emoji,
                        fontSize = 68.sp
                    )

                    Text(
                        text = spot.roarLine,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = BarkBrown,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(2.dp, WoodBrown.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "Say: \"${spot.letter} says ${spot.soundText}, ${spot.word}!\"",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = SafariGreenDeep,
                                fontWeight = FontWeight.Bold
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }

                    if (completed) {
                        StarRatingRow(earnedStars = 3, starSize = 28.dp)
                    }

                    SpeakerPillButton(
                        label = if (heardCount == 0) "Listen & Roar!" else "Hear Again!",
                        onClick = {
                            heardCount++
                            onSpeak("${spot.letter}! ${spot.soundText}! ${spot.roarLine}")
                        },
                        accentColor = LagoonBlue
                    )
                }
            }

            // Bottom complete button unlocks the next letter on the Roar & Say board
            SafariChunkyButton(
                text = if (index == total - 1) "FINISH ROAR & SAY! 🏆" else "I ROARED IT! UNLOCK NEXT",
                leadingEmoji = "📣",
                enabled = !completed,
                testTag = "roar_complete_letter_button",
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                onClick = {
                    completed = true
                    onPlaySuccess()
                    onSpeak("Great roaring! ${spot.letter} complete!")
                    scope.launch {
                        delay(700)
                        onCompleted()
                    }
                }
            )
        }
    }
}
