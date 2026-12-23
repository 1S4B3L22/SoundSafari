package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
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
import com.example.ui.components.WoodPanelCard
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.CoralBerry
import com.example.ui.theme.LagoonBlue
import com.example.ui.theme.LagoonLight
import com.example.ui.theme.SafariGreen
import com.example.ui.theme.SafariSand
import com.example.ui.theme.SunAmber
import com.example.ui.theme.SunGold
import com.example.ui.theme.WoodBrown
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class LagoonCardSpot(
    val word: String,
    val emoji: String,
    val speakPhrase: String,
    val centerX: Float,
    val cardTop: Float,
    val cardWidth: Float,
    val cardHeight: Float,
    val speakerCenterY: Float
)

private data class LagoonActivityUiSpec(
    val title: String,
    val subtitle: String,
    val introSpeech: String,
    val defaultHint: String,
    @DrawableRes val imageRes: Int,
    val promptSpeakerX: Float?,
    val promptSpeakerY: Float?,
    val topLeftIsHome: Boolean,
    val cards: List<LagoonCardSpot>
)

private fun lagoonSpecFor(stageIndex: Int): LagoonActivityUiSpec = when (stageIndex) {
    0 -> LagoonActivityUiSpec(
        title = "Activity 1 of 4",
        subtitle = "Find the Same Beginning Sound",
        introSpeech = "Listen carefully! Which two words start with the same sound? Monkey, Moon, Sun!",
        defaultHint = "Tap the TWO words that start with the same sound!",
        imageRes = R.drawable.img_lagoon_act1,
        promptSpeakerX = 0.340f,
        promptSpeakerY = 0.381f,
        topLeftIsHome = true,
        cards = listOf(
            LagoonCardSpot("Monkey", "🐒", "Monkey, mmm!", 0.392f, 0.525f, 0.188f, 0.300f, 0.819f),
            LagoonCardSpot("Moon", "🌙", "Moon, mmm!", 0.621f, 0.525f, 0.188f, 0.300f, 0.809f),
            LagoonCardSpot("Sun", "☀️", "Sun, sss!", 0.860f, 0.525f, 0.188f, 0.300f, 0.807f)
        )
    )
    1 -> LagoonActivityUiSpec(
        title = "Activity 2 of 4",
        subtitle = "Which One Sounds Different?",
        introSpeech = "One sounds different. Can you find it? Ball, Banana, Monkey!",
        defaultHint = "Tap the one that sounds DIFFERENT!",
        imageRes = R.drawable.img_lagoon_act2,
        promptSpeakerX = 0.351f,
        promptSpeakerY = 0.369f,
        topLeftIsHome = false,
        cards = listOf(
            LagoonCardSpot("Ball", "🏀", "Ball, buh!", 0.453f, 0.525f, 0.182f, 0.300f, 0.816f),
            LagoonCardSpot("Banana", "🍌", "Banana, buh!", 0.665f, 0.525f, 0.182f, 0.300f, 0.821f),
            LagoonCardSpot("Monkey", "🐒", "Monkey, mmm!", 0.884f, 0.525f, 0.182f, 0.300f, 0.812f)
        )
    )
    2 -> LagoonActivityUiSpec(
        title = "Activity 3 of 4",
        subtitle = "Match What You Hear",
        introSpeech = "What did you hear? Sun! Tap Sun!",
        defaultHint = "Listen and tap the picture for Sun!",
        imageRes = R.drawable.img_lagoon_act3,
        promptSpeakerX = 0.369f,
        promptSpeakerY = 0.377f,
        topLeftIsHome = true,
        cards = listOf(
            LagoonCardSpot("Sun", "☀️", "Sun, sss!", 0.395f, 0.500f, 0.195f, 0.325f, 0.817f),
            LagoonCardSpot("Monkey", "🐒", "Monkey, mmm!", 0.612f, 0.500f, 0.195f, 0.325f, 0.811f),
            LagoonCardSpot("Ball", "🏀", "Ball, buh!", 0.831f, 0.500f, 0.195f, 0.325f, 0.811f)
        )
    )
    else -> LagoonActivityUiSpec(
        title = "Activity 4 of 4",
        subtitle = "Same or Different?",
        introSpeech = "Do Moon and Monkey start with the same sound? Tap Same or Different!",
        defaultHint = "Tap SAME or DIFFERENT!",
        imageRes = R.drawable.img_lagoon_act4,
        promptSpeakerX = 0.500f,
        promptSpeakerY = 0.330f,
        topLeftIsHome = false,
        cards = listOf(
            LagoonCardSpot("Moon", "🌙", "Moon, mmm!", 0.528f, 0.415f, 0.210f, 0.305f, 0.695f),
            LagoonCardSpot("Monkey", "🐒", "Monkey, mmm!", 0.761f, 0.415f, 0.210f, 0.305f, 0.693f)
        )
    )
}

@Composable
internal fun IllustratedLagoonActivityScreen(
    stageIndex: Int,
    totalStages: Int,
    stars: Int,
    coins: Int,
    onBackToMap: () -> Unit,
    onHome: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlaySuccess: () -> Unit,
    onPlayTryAgain: () -> Unit,
    onCompleted: () -> Unit
) {
    val safeStage = stageIndex.coerceIn(0, 3)
    val spec = remember(safeStage) { lagoonSpecFor(safeStage) }
    val scope = rememberCoroutineScope()

    var selectedCards by remember(safeStage) { mutableStateOf(emptySet<Int>()) }
    var wrongCards by remember(safeStage) { mutableStateOf(emptySet<Int>()) }
    var solved by remember(safeStage) { mutableStateOf(false) }
    var wrongChoiceBtn by remember(safeStage) { mutableStateOf<String?>(null) }
    var hintMessage by remember(safeStage) { mutableStateOf(spec.defaultHint) }

    BackHandler(onBack = onBackToMap)

    LaunchedEffect(safeStage) {
        onSpeak(spec.introSpeech)
    }

    fun finishSuccess(message: String) {
        solved = true
        hintMessage = message
        onPlaySuccess()
        onSpeak(message)
        scope.launch {
            delay(650)
            onCompleted()
        }
    }

    fun flashWrong(message: String, cardIdx: Int? = null, buttonTag: String? = null) {
        hintMessage = message
        if (cardIdx != null) wrongCards = wrongCards + cardIdx
        if (buttonTag != null) wrongChoiceBtn = buttonTag
        onPlayTryAgain()
        onSpeak(message)
        scope.launch {
            delay(900)
            wrongCards = emptySet()
            wrongChoiceBtn = null
            if (safeStage == 0 && !solved) {
                selectedCards = selectedCards.filter { it == 0 || it == 1 }.toSet()
            }
        }
    }

    fun onCardTapped(idx: Int) {
        if (solved) return
        val card = spec.cards[idx]
        when (safeStage) {
            0 -> {
                // Activity 1: Pick TWO words that start with /m/ (Monkey = 0, Moon = 1)
                if (idx == 2) {
                    onSpeak(card.speakPhrase)
                    flashWrong("Almost! Sun starts with sss. Find two that sound the same!", cardIdx = idx)
                    return
                }
                val updated = if (selectedCards.contains(idx)) selectedCards - idx else selectedCards + idx
                selectedCards = updated
                onSpeak(card.speakPhrase)
                if (updated.contains(0) && updated.contains(1)) {
                    finishSuccess("Great job! Monkey and Moon both start with mmm!")
                } else {
                    hintMessage = "Great pick! Tap the other word that starts with the same sound!"
                }
            }
            1 -> {
                // Activity 2: Odd one out -> Monkey (idx 2)
                if (idx == 2) {
                    selectedCards = setOf(2)
                    finishSuccess("Awesome! Monkey sounds different!")
                } else {
                    flashWrong("Almost! Ball and Banana both start with buh! Which one is different?", cardIdx = idx)
                }
            }
            2 -> {
                // Activity 3: Match what you hear -> Sun (idx 0)
                if (idx == 0) {
                    selectedCards = setOf(0)
                    finishSuccess("Great listening! You found Sun!")
                } else {
                    flashWrong("Oops! Listen again and find Sun!", cardIdx = idx)
                }
            }
            else -> {
                // Activity 4: Tapping Moon / Monkey speaks the sound
                onSpeak(card.speakPhrase)
                hintMessage = "${card.word} starts with /m/! Tap SAME or DIFFERENT!"
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_lagoon_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF063244).copy(alpha = 0.16f))
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top header bar (visible cleanly above the 3:2 illustrated scene on portrait phones)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BackCircleButton(onClick = onBackToMap)
                    WoodPanelCard(backgroundColor = SafariSand) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = spec.title,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = LagoonBlue,
                                    fontWeight = FontWeight.Black
                                )
                            )
                            Text(
                                text = spec.subtitle,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = BarkBrown,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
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
                    progress = { (safeStage + 1) / totalStages.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = SafariGreen,
                    trackColor = Color.White.copy(alpha = 0.75f)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
            ) {
            // Crisp, distortion-free 3:2 illustrated activity board
            Surface(
                modifier = Modifier
                    .fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(3.dp, WoodBrown),
                shadowElevation = 10.dp,
                color = Color(0xFF0A4F6B)
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(765f / 509f)
                ) {
                    val w = maxWidth
                    val h = maxHeight

                    Image(
                        painter = painterResource(id = spec.imageRes),
                        contentDescription = "${spec.title} - ${spec.subtitle}",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Top-left Home (Act 1 & 3) or Back (Act 2 & 4) hitbox
                    Box(
                        modifier = Modifier
                            .offset(x = w * 0.010f, y = h * 0.012f)
                            .size(
                                width = (w * 0.125f).coerceAtLeast(48.dp),
                                height = (h * 0.175f).coerceAtLeast(48.dp)
                            )
                            .clip(CircleShape)
                            .testTag(if (spec.topLeftIsHome) "lagoon_act_home" else "back_button")
                            .semantics {
                                contentDescription = if (spec.topLeftIsHome) "Home" else "Back to map"
                                role = Role.Button
                            }
                            .clickable {
                                if (spec.topLeftIsHome) onHome() else onBackToMap()
                            }
                    )

                    // Live Stars counter cleanly covering static "120" inside top-right wood bar
                    Box(
                        modifier = Modifier
                            .offset(x = w * 0.738f, y = h * 0.022f)
                            .size(width = w * 0.088f, height = h * 0.068f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF5D2D0F))
                            .testTag("lagoon_act_stars"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$stars",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            ),
                            maxLines = 1
                        )
                    }

                    // Live Coins counter cleanly covering static "350" inside top-right wood bar
                    Box(
                        modifier = Modifier
                            .offset(x = w * 0.876f, y = h * 0.022f)
                            .size(width = w * 0.072f, height = h * 0.068f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF5D2D0F))
                            .testTag("lagoon_act_coins"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$coins",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            ),
                            maxLines = 1
                        )
                    }

                    // Prompt speaker / speech bubble tap-to-hear
                    if (spec.promptSpeakerX != null && spec.promptSpeakerY != null) {
                        val spkW = if (safeStage == 3) w * 0.36f else w * 0.44f
                        val spkH = if (safeStage == 3) h * 0.14f else h * 0.16f
                        Box(
                            modifier = Modifier
                                .offset(
                                    x = (w * spec.promptSpeakerX - spkW * 0.25f).coerceAtLeast(0.dp),
                                    y = (h * spec.promptSpeakerY - spkH / 2).coerceAtLeast(0.dp)
                                )
                                .size(
                                    width = spkW.coerceAtLeast(48.dp),
                                    height = spkH.coerceAtLeast(48.dp)
                                )
                                .clip(RoundedCornerShape(28.dp))
                                .testTag("lagoon_prompt_speaker")
                                .semantics {
                                    contentDescription = "Hear instructions"
                                    role = Role.Button
                                }
                                .clickable { onSpeak(spec.introSpeech) }
                        )
                    }

                    // Interactive picture cards + speaker hitboxes
                    spec.cards.forEachIndexed { idx, card ->
                        val isSelected = selectedCards.contains(idx)
                        val isWrong = wrongCards.contains(idx)
                        val borderColor = when {
                            solved && isSelected -> SafariGreen
                            isWrong -> CoralBerry
                            isSelected -> SunAmber
                            else -> Color.Transparent
                        }
                        val tintColor = when {
                            solved && isSelected -> SafariGreen.copy(alpha = 0.22f)
                            isWrong -> CoralBerry.copy(alpha = 0.22f)
                            isSelected -> SunGold.copy(alpha = 0.18f)
                            else -> Color.Transparent
                        }

                        // Card selection hitbox (upper body of the card)
                        Box(
                            modifier = Modifier
                                .offset(
                                    x = w * (card.centerX - card.cardWidth / 2f),
                                    y = h * card.cardTop
                                )
                                .size(
                                    width = (w * card.cardWidth).coerceAtLeast(48.dp),
                                    height = (h * card.cardHeight).coerceAtLeast(48.dp)
                                )
                                .clip(RoundedCornerShape(16.dp))
                                .background(tintColor)
                                .then(
                                    if (borderColor != Color.Transparent) {
                                        Modifier.border(3.5.dp, borderColor, RoundedCornerShape(16.dp))
                                    } else {
                                        Modifier
                                    }
                                )
                                .testTag("lagoon_item_$idx")
                                .semantics {
                                    contentDescription = card.word
                                    role = Role.Button
                                }
                                .clickable { onCardTapped(idx) }
                        ) {
                            if (isSelected) {
                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(22.dp),
                                    shape = CircleShape,
                                    color = Color.White,
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (solved) SafariGreen else SunAmber
                                    ),
                                    shadowElevation = 3.dp
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = if (solved) SafariGreen else SunAmber,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }

                        // Blue speaker button below each card
                        Box(
                            modifier = Modifier
                                .offset(
                                    x = w * card.centerX - 24.dp,
                                    y = h * card.speakerCenterY - 24.dp
                                )
                                .size(48.dp)
                                .clip(CircleShape)
                                .testTag("lagoon_speaker_$idx")
                                .semantics {
                                    contentDescription = "Hear ${card.word}"
                                    role = Role.Button
                                }
                                .clickable { onSpeak(card.speakPhrase) }
                        )
                    }

                    // Activity 4 extra bottom buttons: SAME (correct!) and DIFFERENT
                    if (safeStage == 3) {
                        Box(
                            modifier = Modifier
                                .offset(x = w * 0.400f, y = h * 0.770f)
                                .size(
                                    width = (w * 0.245f).coerceAtLeast(48.dp),
                                    height = (h * 0.165f).coerceAtLeast(48.dp)
                                )
                                .clip(RoundedCornerShape(32.dp))
                                .then(
                                    if (solved) {
                                        Modifier
                                            .background(SafariGreen.copy(alpha = 0.22f))
                                            .border(3.dp, Color.White, RoundedCornerShape(32.dp))
                                    } else {
                                        Modifier
                                    }
                                )
                                .testTag("lagoon_same_button")
                                .semantics {
                                    contentDescription = "Same sound"
                                    role = Role.Button
                                }
                                .clickable(enabled = !solved) {
                                    selectedCards = setOf(0, 1)
                                    finishSuccess("Amazing! Moon and Monkey both start with mmm!")
                                }
                        )

                        Box(
                            modifier = Modifier
                                .offset(x = w * 0.648f, y = h * 0.770f)
                                .size(
                                    width = (w * 0.312f).coerceAtLeast(48.dp),
                                    height = (h * 0.165f).coerceAtLeast(48.dp)
                                )
                                .clip(RoundedCornerShape(32.dp))
                                .then(
                                    if (wrongChoiceBtn == "DIFFERENT") {
                                        Modifier
                                            .background(CoralBerry.copy(alpha = 0.25f))
                                            .border(3.dp, Color.White, RoundedCornerShape(32.dp))
                                    } else {
                                        Modifier
                                    }
                                )
                                .testTag("lagoon_different_button")
                                .semantics {
                                    contentDescription = "Different sound"
                                    role = Role.Button
                                }
                                .clickable(enabled = !solved) {
                                    flashWrong(
                                        "Listen closely! Moon, mmm. Monkey, mmm. They start with the same sound!",
                                        buttonTag = "DIFFERENT"
                                    )
                                }
                        )
                    }
                }
            }

            // Friendly portrait feedback banner + big easy-tap answer cards
            WoodPanelCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = if (solved) Color(0xFFE7FBE5) else SafariSand
            ) {
                Text(
                    text = hintMessage,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = if (solved) Color(0xFF196F12) else BarkBrown,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }

            if (safeStage < 3) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    spec.cards.forEachIndexed { idx, card ->
                        val isSelected = selectedCards.contains(idx)
                        val isWrong = wrongCards.contains(idx)
                        val borderColor = when {
                            solved && isSelected -> SafariGreen
                            isWrong -> CoralBerry
                            isSelected -> SunAmber
                            else -> WoodBrown.copy(alpha = 0.55f)
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lagoon_portrait_card_$idx")
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(enabled = !solved) { onCardTapped(idx) },
                            shape = RoundedCornerShape(18.dp),
                            color = when {
                                solved && isSelected -> Color(0xFFE7FBE5)
                                isWrong -> Color(0xFFFFEBEE)
                                isSelected -> Color(0xFFFFF8E1)
                                else -> Color.White
                            },
                            border = BorderStroke(if (isSelected || isWrong) 3.dp else 2.dp, borderColor),
                            shadowElevation = 3.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(card.emoji, fontSize = 30.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = card.word,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = BarkBrown,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = if (solved) SafariGreen else SunAmber,
                                        modifier = Modifier.size(26.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "Hear ${card.word}",
                                        tint = LagoonBlue,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SafariChunkyButton(
                        text = "SAME",
                        leadingEmoji = "👍",
                        enabled = !solved,
                        onClick = {
                            selectedCards = setOf(0, 1)
                            finishSuccess("Amazing! Moon and Monkey both start with mmm!")
                        },
                        testTag = "lagoon_portrait_same",
                        modifier = Modifier.weight(1f)
                    )
                    SafariChunkyButton(
                        text = "DIFFERENT",
                        leadingEmoji = "👎",
                        enabled = !solved,
                        onClick = {
                            flashWrong(
                                "Listen closely! Moon, mmm. Monkey, mmm. They start with the same sound!",
                                buttonTag = "DIFFERENT"
                            )
                        },
                        testTag = "lagoon_portrait_different",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            }

            Spacer(modifier = Modifier.height(6.dp))

            SafariChunkyButton(
                text = "BACK TO LAGOON MAP",
                leadingEmoji = "🏝️",
                onClick = onBackToMap,
                testTag = "lagoon_back_to_map_button",
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            )
        }
    }
}
