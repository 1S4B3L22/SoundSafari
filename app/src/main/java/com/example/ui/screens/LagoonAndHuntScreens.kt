package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalContext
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
import com.example.data.SafariContent
import com.example.ui.components.BackCircleButton
import com.example.ui.components.SafariChunkyButton
import com.example.ui.components.SpeakerPillButton
import com.example.ui.components.StarRatingRow
import com.example.ui.components.WoodPanelCard
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.CoralBerry
import com.example.ui.theme.DeepJungle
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

private data class LagoonActivitySpot(
    val index: Int,
    val cardX: Float,
    val cardY: Float,
    val cardW: Float,
    val cardH: Float,
    val lockX: Float,
    val lockY: Float,
    val lockW: Float,
    val lockH: Float,
    val starsX: Float,
    val starsY: Float,
    val starsW: Float
)

private fun Context.findActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

@Composable
fun ListeningLagoonScreen(
    stars: Int = 0,
    coins: Int = 0,
    isAlreadyCompleted: Boolean = false,
    onBack: () -> Unit,
    onHome: () -> Unit = onBack,
    onSpeak: (String) -> Unit,
    onPlaySuccess: () -> Unit,
    onPlayTryAgain: () -> Unit,
    onActivityComplete: () -> Unit = {},
    onLevelComplete: () -> Unit
) {
    val context = LocalContext.current
    DisposableEffect(context) {
        val activity = context.findActivity()
        val prevOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        onDispose {
            activity?.requestedOrientation = prevOrientation
        }
    }

    val stages = SafariContent.listeningStages
    var activeStageIndex by remember { mutableStateOf<Int?>(null) }
    var completedStages by remember(isAlreadyCompleted) {
        mutableStateOf(if (isAlreadyCompleted) stages.indices.toSet() else emptySet())
    }

    val stageIdx = activeStageIndex
    if (stageIdx == null) {
        ListeningLagoonMapView(
            stars = stars,
            coins = coins,
            completedStages = completedStages,
            totalStages = stages.size,
            onBack = onBack,
            onHome = onHome,
            onSpeak = onSpeak,
            onStartActivity = { idx ->
                activeStageIndex = idx
            },
            onClaimReward = onLevelComplete
        )
    } else {
        IllustratedLagoonActivityScreen(
            stageIndex = stageIdx,
            totalStages = stages.size,
            stars = stars,
            coins = coins,
            onBackToMap = { activeStageIndex = null },
            onHome = onHome,
            onSpeak = onSpeak,
            onPlaySuccess = onPlaySuccess,
            onPlayTryAgain = onPlayTryAgain,
            onCompleted = {
                val isFirstTime = !completedStages.contains(stageIdx)
                completedStages = completedStages + stageIdx
                if (isFirstTime) {
                    onActivityComplete()
                }
                activeStageIndex = null
            }
        )
    }
}

@Composable
private fun ListeningLagoonMapView(
    stars: Int,
    coins: Int,
    completedStages: Set<Int>,
    totalStages: Int,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onSpeak: (String) -> Unit,
    onStartActivity: (Int) -> Unit,
    onClaimReward: () -> Unit
) {
    BackHandler(onBack = onBack)
    val allDone = completedStages.size >= totalStages

    val spots = remember {
        listOf(
            LagoonActivitySpot(
                index = 0,
                cardX = 0.160f, cardY = 0.345f, cardW = 0.275f, cardH = 0.205f,
                lockX = 0.236f, lockY = 0.406f, lockW = 0.120f, lockH = 0.088f,
                starsX = 0.195f, starsY = 0.498f, starsW = 0.205f
            ),
            LagoonActivitySpot(
                index = 1,
                cardX = 0.600f, cardY = 0.345f, cardW = 0.275f, cardH = 0.205f,
                lockX = 0.678f, lockY = 0.406f, lockW = 0.120f, lockH = 0.088f,
                starsX = 0.635f, starsY = 0.498f, starsW = 0.205f
            ),
            LagoonActivitySpot(
                index = 2,
                cardX = 0.170f, cardY = 0.610f, cardW = 0.275f, cardH = 0.205f,
                lockX = 0.244f, lockY = 0.672f, lockW = 0.120f, lockH = 0.088f,
                starsX = 0.202f, starsY = 0.764f, starsW = 0.205f
            ),
            LagoonActivitySpot(
                index = 3,
                cardX = 0.610f, cardY = 0.610f, cardW = 0.275f, cardH = 0.205f,
                lockX = 0.686f, lockY = 0.672f, lockW = 0.120f, lockH = 0.088f,
                starsX = 0.644f, starsY = 0.764f, starsW = 0.205f
            )
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepJungle),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_lagoon_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        val targetAspect = 768f / 1152f
        val containerAspect = maxWidth / maxHeight
        val mapModifier = if (containerAspect > targetAspect) {
            Modifier
                .fillMaxHeight()
                .aspectRatio(targetAspect, matchHeightConstraintsFirst = true)
        } else {
            Modifier
                .fillMaxWidth()
                .aspectRatio(targetAspect, matchHeightConstraintsFirst = false)
        }

        BoxWithConstraints(modifier = mapModifier) {
        val w = maxWidth
        val h = maxHeight

        Image(
            painter = painterResource(id = R.drawable.img_listening_lagoon_map),
            contentDescription = "Listening Lagoon adventure map",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        // Top-left Home button hitbox
        Box(
            modifier = Modifier
                .offset(x = w * 0.015f, y = h * 0.008f)
                .size(
                    width = (w * 0.165f).coerceAtLeast(48.dp),
                    height = (h * 0.095f).coerceAtLeast(48.dp)
                )
                .clip(CircleShape)
                .testTag("listening_lagoon_home_button")
                .semantics {
                    contentDescription = "Home"
                    role = Role.Button
                }
                .clickable(onClick = onHome)
        )

        // Live Stars counter cleanly covering static "120" inside top-right wood bar
        Box(
            modifier = Modifier
                .offset(x = w * 0.558f, y = h * 0.017f)
                .size(width = w * 0.098f, height = (h * 0.032f).coerceAtLeast(22.dp))
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF5D2D0F))
                .testTag("listening_lagoon_stars"),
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

        // Live Coins counter cleanly covering static "350" inside top-right wood bar
        Box(
            modifier = Modifier
                .offset(x = w * 0.738f, y = h * 0.017f)
                .size(width = w * 0.112f, height = (h * 0.032f).coerceAtLeast(22.dp))
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF5D2D0F))
                .testTag("listening_lagoon_coins"),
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

        // Wooden subtitle banner tap-to-hear
        Box(
            modifier = Modifier
                .offset(x = w * 0.25f, y = h * 0.205f)
                .size(
                    width = (w * 0.50f).coerceAtLeast(48.dp),
                    height = (h * 0.070f).coerceAtLeast(48.dp)
                )
                .clip(RoundedCornerShape(18.dp))
                .testTag("listening_lagoon_intro_banner")
                .semantics {
                    contentDescription = "Hear Listening Lagoon instructions"
                    role = Role.Button
                }
                .clickable { onSpeak("Listening Lagoon! Let's explore the sounds!") }
        )

        // Bottom-left Back button hitbox
        Box(
            modifier = Modifier
                .offset(x = w * 0.008f, y = h * 0.870f)
                .size(
                    width = (w * 0.175f).coerceAtLeast(48.dp),
                    height = (h * 0.120f).coerceAtLeast(48.dp)
                )
                .clip(CircleShape)
                .testTag("back_button")
                .semantics {
                    contentDescription = "Back"
                    role = Role.Button
                }
                .clickable(onClick = onBack)
        )

        // 4 Activity plaques: Activity 1 unlocked initially; 2–4 unlock sequentially
        spots.forEach { spot ->
            val activityNum = spot.index + 1
            val isDone = completedStages.contains(spot.index)
            val isUnlocked = spot.index == 0 || completedStages.contains(spot.index - 1) || isDone

            // Cover baked padlock with PLAY (if unlocked) or DONE checkmark (if completed)
            if (isUnlocked) {
                Box(
                    modifier = Modifier
                        .offset(x = w * spot.lockX, y = h * spot.lockY)
                        .size(width = w * spot.lockW, height = h * spot.lockH)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.verticalGradient(
                                if (isDone) {
                                    listOf(Color(0xFF4BE33D), Color(0xFF199B0E))
                                } else {
                                    listOf(Color(0xFF39C6FF), Color(0xFF0B6FE0))
                                }
                            )
                        )
                        .border(2.5.dp, Color(0xFF5D2F0D), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size((w * 0.068f).coerceIn(22.dp, 34.dp))
                        )
                        Text(
                            text = if (isDone) "DONE" else "PLAY",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp,
                                shadow = Shadow(
                                    color = BarkBrown,
                                    offset = Offset(1f, 1.5f),
                                    blurRadius = 2f
                                )
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            // Glowing 3 gold stars over the star bar once completed
            if (isDone) {
                Box(
                    modifier = Modifier
                        .offset(x = w * spot.starsX, y = h * spot.starsY)
                        .size(width = w * spot.starsW, height = (h * 0.032f).coerceAtLeast(20.dp))
                        .testTag("lagoon_activity_stars_$activityNum"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BarkBrown.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, SunGold),
                        shadowElevation = 2.dp
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)) {
                            StarRatingRow(earnedStars = 3, starSize = 14.dp)
                        }
                    }
                }
            }

            // Full activity card clickable hitbox
            Box(
                modifier = Modifier
                    .offset(x = w * spot.cardX, y = h * spot.cardY)
                    .size(
                        width = (w * spot.cardW).coerceAtLeast(48.dp),
                        height = (h * spot.cardH).coerceAtLeast(48.dp)
                    )
                    .clip(RoundedCornerShape(22.dp))
                    .testTag("lagoon_activity_$activityNum")
                    .semantics {
                        contentDescription = if (isUnlocked) {
                            "Play Listening Lagoon Activity $activityNum"
                        } else {
                            "Activity $activityNum locked"
                        }
                        role = Role.Button
                    }
                    .clickable {
                        if (isUnlocked) {
                            onStartActivity(spot.index)
                        } else {
                            onSpeak("Complete Activity ${activityNum - 1} first!")
                        }
                    }
            )
        }

        // Once all 4 activities are completed, show a celebratory Finish Lagoon button on the map
        if (allDone) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 18.dp)
                    .widthIn(max = (w * 0.72f).coerceAtLeast(180.dp))
            ) {
                SafariChunkyButton(
                    text = "FINISH LAGOON!",
                    leadingEmoji = "🏆",
                    onClick = onClaimReward,
                    testTag = "lagoon_finish_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        }
    }
}

@Composable
private fun ListeningLagoonActivityView(
    stageIndex: Int,
    totalStages: Int,
    stars: Int,
    onBackToMap: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlaySuccess: () -> Unit,
    onPlayTryAgain: () -> Unit,
    onCompleted: () -> Unit
) {
    val stages = SafariContent.listeningStages
    val stage = stages[stageIndex]
    var selectedIdx by remember(stageIndex) { mutableStateOf<Int?>(null) }
    var evaluated by remember(stageIndex) { mutableStateOf(false) }
    var isCorrect by remember(stageIndex) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    BackHandler(onBack = onBackToMap)

    LaunchedEffect(stageIndex) {
        onSpeak("Listen closely! Find ${stage.targetWord}!")
    }

    fun checkStageAnswer() {
        val chosen = selectedIdx ?: return
        if (evaluated) return
        evaluated = true
        isCorrect = (chosen == stage.correctIndex)
        if (isCorrect) {
            onPlaySuccess()
            onSpeak("Great listening! ${stage.targetWord}!")
            scope.launch {
                delay(850)
                onCompleted()
            }
        } else {
            onPlayTryAgain()
            onSpeak("Oops! Listen again and find ${stage.targetWord}")
            scope.launch {
                delay(1000)
                evaluated = false
                selectedIdx = null
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(LagoonBlue, LagoonLight, SafariCream)))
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
                        BackCircleButton(onClick = onBackToMap)
                        WoodPanelCard(backgroundColor = SafariSand) {
                            Text(
                                text = "Listening Lagoon",
                                style = MaterialTheme.typography.headlineSmall.copy(color = BarkBrown),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = SunGold,
                            border = BorderStroke(2.dp, WoodBrown)
                        ) {
                            Text(
                                text = "⭐ $stars",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = BarkBrown,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (stageIndex + 1) / totalStages.toFloat() },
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
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    WoodPanelCard(modifier = Modifier.fillMaxWidth(), backgroundColor = SafariSand) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "${stage.title}  •  ⭐ +5 Stars",
                                style = MaterialTheme.typography.labelLarge.copy(color = LagoonBlue)
                            )
                            Text(
                                text = stage.instruction,
                                style = MaterialTheme.typography.headlineMedium.copy(color = BarkBrown),
                                textAlign = TextAlign.Center
                            )
                            SpeakerPillButton(
                                label = "Hear Clue",
                                onClick = { onSpeak("Listen closely! Find ${stage.targetWord}!") },
                                accentColor = LagoonBlue
                            )

                            stage.items.forEachIndexed { idx, item ->
                                val isSel = selectedIdx == idx
                                val borderColor = when {
                                    evaluated && isSel && isCorrect -> SafariGreen
                                    evaluated && isSel && !isCorrect -> CoralBerry
                                    isSel -> SunAmber
                                    else -> WoodBrown.copy(alpha = 0.45f)
                                }
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("lagoon_item_$idx")
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable(enabled = !evaluated) {
                                            selectedIdx = idx
                                            onSpeak(item.word)
                                        },
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (isSel) Color(0xFFFFF8E1) else Color.White,
                                    border = BorderStroke(if (isSel) 3.dp else 2.dp, borderColor)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(item.emoji, fontSize = 42.sp)
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Text(
                                            item.word,
                                            style = MaterialTheme.typography.titleLarge.copy(color = BarkBrown),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = "Hear ${item.word}",
                                            tint = LagoonBlue
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                SafariChunkyButton(
                    text = if (stageIndex == stages.lastIndex) "FINISH LAGOON" else "CHECK ANSWER",
                    leadingEmoji = "🏝️",
                    enabled = selectedIdx != null && !evaluated,
                    onClick = ::checkStageAnswer,
                    testTag = "lagoon_submit_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
