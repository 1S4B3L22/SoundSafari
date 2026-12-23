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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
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
import com.example.ui.components.SpeakerPillButton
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

private data class HuntItemSpot(
    val word: String,
    val speakPhrase: String,
    val cardX: Float,
    val cardY: Float,
    val cardW: Float,
    val cardH: Float,
    val speakerX: Float,
    val speakerY: Float
)

private data class HuntBarRect(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float
)

private data class SoundHuntActivityUiSpec(
    val title: String,
    val subtitle: String,
    val targetSoundLabel: String,
    val targetSpeechSound: String,
    val introSpeech: String,
    val defaultHint: String,
    val successSpeech: String,
    @DrawableRes val imageRes: Int,
    val promptSpeakerX: Float,
    val promptSpeakerY: Float,
    val promptBannerX: Float,
    val promptBannerY: Float,
    val promptBannerW: Float,
    val promptBannerH: Float,
    val starsBar: HuntBarRect,
    val coinsBar: HuntBarRect,
    val correctIndex: Int,
    val items: List<HuntItemSpot>
)

private fun soundHuntSpecFor(activityIndex: Int): SoundHuntActivityUiSpec = when (activityIndex) {
    0 -> SoundHuntActivityUiSpec(
        title = "Activity 1 of 4",
        subtitle = "Starts with /m/",
        targetSoundLabel = "/m/",
        targetSpeechSound = "mmm",
        introSpeech = "Find something that starts with mmm! Banana, Monkey, Sun, or Lion?",
        defaultHint = "Tap the picture that starts with /m/!",
        successSpeech = "Great job! Monkey starts with mmm!",
        imageRes = R.drawable.img_hunt_act1,
        promptSpeakerX = 0.343f,
        promptSpeakerY = 0.293f,
        promptBannerX = 0.290f,
        promptBannerY = 0.220f,
        promptBannerW = 0.355f,
        promptBannerH = 0.145f,
        starsBar = HuntBarRect(0.718f, 0.027f, 0.060f, 0.044f),
        coinsBar = HuntBarRect(0.881f, 0.027f, 0.063f, 0.044f),
        correctIndex = 1,
        items = listOf(
            HuntItemSpot(
                word = "Banana",
                speakPhrase = "Banana, buh!",
                cardX = 0.320f, cardY = 0.385f, cardW = 0.165f, cardH = 0.220f,
                speakerX = 0.465f, speakerY = 0.447f
            ),
            HuntItemSpot(
                word = "Monkey",
                speakPhrase = "Monkey, mmm!",
                cardX = 0.550f, cardY = 0.365f, cardW = 0.185f, cardH = 0.255f,
                speakerX = 0.713f, speakerY = 0.447f
            ),
            HuntItemSpot(
                word = "Sun",
                speakPhrase = "Sun, sss!",
                cardX = 0.415f, cardY = 0.610f, cardW = 0.195f, cardH = 0.265f,
                speakerX = 0.600f, speakerY = 0.709f
            ),
            HuntItemSpot(
                word = "Lion",
                speakPhrase = "Lion, lll!",
                cardX = 0.755f, cardY = 0.525f, cardW = 0.215f, cardH = 0.305f,
                speakerX = 0.948f, speakerY = 0.650f
            )
        )
    )
    1 -> SoundHuntActivityUiSpec(
        title = "Activity 2 of 4",
        subtitle = "Starts with /d/",
        targetSoundLabel = "/d/",
        targetSpeechSound = "duh",
        introSpeech = "Find the picture that starts with duh! Cat, Dog, or Cow?",
        defaultHint = "Tap the picture that starts with /d/!",
        successSpeech = "Awesome! Dog starts with duh!",
        imageRes = R.drawable.img_hunt_act2,
        promptSpeakerX = 0.309f,
        promptSpeakerY = 0.259f,
        promptBannerX = 0.245f,
        promptBannerY = 0.185f,
        promptBannerW = 0.445f,
        promptBannerH = 0.150f,
        starsBar = HuntBarRect(0.752f, 0.027f, 0.052f, 0.044f),
        coinsBar = HuntBarRect(0.892f, 0.027f, 0.055f, 0.044f),
        correctIndex = 1,
        items = listOf(
            HuntItemSpot(
                word = "Cat",
                speakPhrase = "Cat, kuh!",
                cardX = 0.050f, cardY = 0.455f, cardW = 0.235f, cardH = 0.400f,
                speakerX = 0.190f, speakerY = 0.445f
            ),
            HuntItemSpot(
                word = "Dog",
                speakPhrase = "Dog, duh!",
                cardX = 0.375f, cardY = 0.445f, cardW = 0.245f, cardH = 0.405f,
                speakerX = 0.515f, speakerY = 0.423f
            ),
            HuntItemSpot(
                word = "Cow",
                speakPhrase = "Cow, kuh!",
                cardX = 0.690f, cardY = 0.455f, cardW = 0.255f, cardH = 0.405f,
                speakerX = 0.829f, speakerY = 0.443f
            )
        )
    )
    2 -> SoundHuntActivityUiSpec(
        title = "Activity 3 of 4",
        subtitle = "Starts with /c/",
        targetSoundLabel = "/c/",
        targetSpeechSound = "kuh",
        introSpeech = "Find something that starts with kuh! Cat, Frog, or Elephant?",
        defaultHint = "Tap the picture that starts with /c/!",
        successSpeech = "Great job! Cat starts with kuh!",
        imageRes = R.drawable.img_hunt_act3,
        promptSpeakerX = 0.326f,
        promptSpeakerY = 0.324f,
        promptBannerX = 0.265f,
        promptBannerY = 0.245f,
        promptBannerW = 0.400f,
        promptBannerH = 0.155f,
        starsBar = HuntBarRect(0.718f, 0.027f, 0.060f, 0.044f),
        coinsBar = HuntBarRect(0.881f, 0.027f, 0.063f, 0.044f),
        correctIndex = 0,
        items = listOf(
            HuntItemSpot(
                word = "Cat",
                speakPhrase = "Cat, kuh!",
                cardX = 0.060f, cardY = 0.455f, cardW = 0.235f, cardH = 0.365f,
                speakerX = 0.296f, speakerY = 0.555f
            ),
            HuntItemSpot(
                word = "Frog",
                speakPhrase = "Frog, fff!",
                cardX = 0.370f, cardY = 0.505f, cardW = 0.210f, cardH = 0.300f,
                speakerX = 0.579f, speakerY = 0.570f
            ),
            HuntItemSpot(
                word = "Elephant",
                speakPhrase = "Elephant, eh!",
                cardX = 0.675f, cardY = 0.435f, cardW = 0.255f, cardH = 0.380f,
                speakerX = 0.942f, speakerY = 0.589f
            )
        )
    )
    else -> SoundHuntActivityUiSpec(
        title = "Activity 4 of 4",
        subtitle = "Starts with /e/",
        targetSoundLabel = "/e/",
        targetSpeechSound = "eh",
        introSpeech = "Find the animal that starts with eh! Elephant, Dog, Cow, or Cat?",
        defaultHint = "Tap the animal that starts with /e/!",
        successSpeech = "Wonderful! Elephant starts with eh!",
        imageRes = R.drawable.img_hunt_act4,
        promptSpeakerX = 0.307f,
        promptSpeakerY = 0.272f,
        promptBannerX = 0.255f,
        promptBannerY = 0.205f,
        promptBannerW = 0.370f,
        promptBannerH = 0.135f,
        starsBar = HuntBarRect(0.718f, 0.027f, 0.060f, 0.044f),
        coinsBar = HuntBarRect(0.881f, 0.027f, 0.063f, 0.044f),
        correctIndex = 0,
        items = listOf(
            HuntItemSpot(
                word = "Elephant",
                speakPhrase = "Elephant, eh!",
                cardX = 0.295f, cardY = 0.335f, cardW = 0.210f, cardH = 0.245f,
                speakerX = 0.486f, speakerY = 0.486f
            ),
            HuntItemSpot(
                word = "Dog",
                speakPhrase = "Dog, duh!",
                cardX = 0.640f, cardY = 0.375f, cardW = 0.165f, cardH = 0.215f,
                speakerX = 0.803f, speakerY = 0.484f
            ),
            HuntItemSpot(
                word = "Cow",
                speakPhrase = "Cow, kuh!",
                cardX = 0.235f, cardY = 0.595f, cardW = 0.205f, cardH = 0.290f,
                speakerX = 0.438f, speakerY = 0.730f
            ),
            HuntItemSpot(
                word = "Cat",
                speakPhrase = "Cat, kuh!",
                cardX = 0.595f, cardY = 0.615f, cardW = 0.205f, cardH = 0.290f,
                speakerX = 0.797f, speakerY = 0.761f
            )
        )
    )
}

@Composable
internal fun IllustratedSoundHuntActivityScreen(
    activityIndex: Int,
    totalActivities: Int,
    stars: Int,
    coins: Int,
    onBackToMap: () -> Unit,
    onHome: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlaySuccess: () -> Unit,
    onPlayTryAgain: () -> Unit,
    onCompleted: () -> Unit
) {
    val safeIndex = activityIndex.coerceIn(0, 3)
    val spec = remember(safeIndex) { soundHuntSpecFor(safeIndex) }
    val scope = rememberCoroutineScope()

    var selectedIdx by remember(safeIndex) { mutableStateOf<Int?>(null) }
    var wrongIdx by remember(safeIndex) { mutableStateOf<Int?>(null) }
    var solved by remember(safeIndex) { mutableStateOf(false) }
    var hintMessage by remember(safeIndex) { mutableStateOf(spec.defaultHint) }

    BackHandler(onBack = onBackToMap)

    LaunchedEffect(safeIndex) {
        onSpeak(spec.introSpeech)
    }

    fun handleItemTap(idx: Int) {
        if (solved) return
        val item = spec.items[idx]
        if (idx == spec.correctIndex) {
            selectedIdx = idx
            wrongIdx = null
            solved = true
            hintMessage = spec.successSpeech
            onPlaySuccess()
            onSpeak(spec.successSpeech)
            scope.launch {
                delay(950)
                onCompleted()
            }
        } else {
            selectedIdx = null
            wrongIdx = idx
            val msg = "Oops! ${item.word} doesn't start with ${spec.targetSoundLabel}. Try again!"
            hintMessage = msg
            onPlayTryAgain()
            onSpeak("Almost! ${item.speakPhrase} Find what starts with ${spec.targetSpeechSound}!")
            scope.launch {
                delay(850)
                wrongIdx = null
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A4F6B), LagoonBlue, LagoonLight, Color(0xFF0A4F6B))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top header bar above the 3:2 illustrated scene
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp),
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
                    progress = { (safeIndex + 1) / totalActivities.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = SunAmber,
                    trackColor = Color.White.copy(alpha = 0.75f)
                )
            }

            // Distortion-free 3:2 illustrated activity scene
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(3.dp, WoodBrown),
                shadowElevation = 10.dp,
                color = Color(0xFF0A4F6B)
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(900f / 600f)
                ) {
                    val w = maxWidth
                    val h = maxHeight

                    Image(
                        painter = painterResource(id = spec.imageRes),
                        contentDescription = "Sound Hunt ${spec.title} - ${spec.subtitle}",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Top-left Home button hitbox
                    Box(
                        modifier = Modifier
                            .offset(x = w * 0.008f, y = h * 0.008f)
                            .size(
                                width = (w * 0.115f).coerceAtLeast(48.dp),
                                height = (h * 0.165f).coerceAtLeast(48.dp)
                            )
                            .clip(CircleShape)
                            .testTag("sound_hunt_act_home")
                            .semantics {
                                contentDescription = "Home"
                                role = Role.Button
                            }
                            .clickable(onClick = onHome)
                    )

                    // Live Stars counter cleanly covering static "120" inside wood bar
                    Box(
                        modifier = Modifier
                            .offset(x = w * spec.starsBar.x, y = h * spec.starsBar.y)
                            .size(width = w * spec.starsBar.w, height = h * spec.starsBar.h)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF5D2D0F))
                            .testTag("sound_hunt_act_stars"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$stars",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp
                            ),
                            maxLines = 1
                        )
                    }

                    // Live Coins counter cleanly covering static "350" inside wood bar
                    Box(
                        modifier = Modifier
                            .offset(x = w * spec.coinsBar.x, y = h * spec.coinsBar.y)
                            .size(width = w * spec.coinsBar.w, height = h * spec.coinsBar.h)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF5D2D0F))
                            .testTag("sound_hunt_act_coins"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$coins",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp
                            ),
                            maxLines = 1
                        )
                    }

                    // Prompt wooden banner + speaker hitbox
                    Box(
                        modifier = Modifier
                            .offset(x = w * spec.promptBannerX, y = h * spec.promptBannerY)
                            .size(
                                width = (w * spec.promptBannerW).coerceAtLeast(48.dp),
                                height = (h * spec.promptBannerH).coerceAtLeast(48.dp)
                            )
                            .clip(RoundedCornerShape(24.dp))
                            .testTag("sound_hunt_act_prompt_speaker")
                            .semantics {
                                contentDescription = "Hear clue for ${spec.targetSoundLabel}"
                                role = Role.Button
                            }
                            .clickable { onSpeak(spec.introSpeech) }
                    )

                    // Interactive picture cards + selection/feedback highlight
                    spec.items.forEachIndexed { idx, item ->
                        val isCorrectSelected = solved && selectedIdx == idx
                        val isWrong = wrongIdx == idx
                        val borderColor = when {
                            isCorrectSelected -> SafariGreen
                            isWrong -> CoralBerry
                            else -> Color.Transparent
                        }
                        val tintColor = when {
                            isCorrectSelected -> SafariGreen.copy(alpha = 0.24f)
                            isWrong -> CoralBerry.copy(alpha = 0.24f)
                            else -> Color.Transparent
                        }

                        // Animal/item island hitbox
                        Box(
                            modifier = Modifier
                                .offset(x = w * item.cardX, y = h * item.cardY)
                                .size(
                                    width = (w * item.cardW).coerceAtLeast(48.dp),
                                    height = (h * item.cardH).coerceAtLeast(48.dp)
                                )
                                .clip(RoundedCornerShape(20.dp))
                                .background(tintColor)
                                .border(
                                    width = if (isCorrectSelected || isWrong) 3.5.dp else 0.dp,
                                    color = borderColor,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .testTag("hunt_item_$idx")
                                .semantics {
                                    contentDescription = item.word
                                    role = Role.Button
                                }
                                .clickable(enabled = !solved) { handleItemTap(idx) },
                            contentAlignment = Alignment.TopEnd
                        ) {
                            if (isCorrectSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Correct",
                                    tint = SafariGreen,
                                    modifier = Modifier
                                        .padding(4.dp)
                                        .size(28.dp)
                                        .background(Color.White, CircleShape)
                                )
                            } else if (isWrong) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Try again",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .padding(4.dp)
                                        .size(26.dp)
                                        .background(CoralBerry, CircleShape)
                                        .padding(3.dp)
                                )
                            }
                        }

                        // Separate per-item speaker circle hitbox (speaks word sound hint)
                        val spkTouch = 48.dp
                        Box(
                            modifier = Modifier
                                .offset(
                                    x = (w * item.speakerX - spkTouch / 2).coerceIn(0.dp, (w - spkTouch).coerceAtLeast(0.dp)),
                                    y = (h * item.speakerY - spkTouch / 2).coerceIn(0.dp, (h - spkTouch).coerceAtLeast(0.dp))
                                )
                                .size(spkTouch)
                                .clip(CircleShape)
                                .testTag("hunt_speaker_$idx")
                                .semantics {
                                    contentDescription = "Hear ${item.word}"
                                    role = Role.Button
                                }
                                .clickable { onSpeak(item.speakPhrase) }
                        )
                    }
                }
            }

            // Friendly bottom wood instruction + speaker button
            WoodPanelCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp),
                backgroundColor = SafariSand
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = hintMessage,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = if (solved) SafariGreen else BarkBrown,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SpeakerPillButton(
                        label = "Hear Sound Clue",
                        onClick = { onSpeak(spec.introSpeech) },
                        accentColor = LagoonBlue
                    )
                }
            }
        }
    }
}
