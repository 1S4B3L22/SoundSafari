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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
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
import com.example.ui.components.BackCircleButton
import com.example.ui.components.StarRatingRow
import com.example.ui.components.WoodPanelCard
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.SafariGreen
import com.example.ui.theme.SafariSand
import com.example.ui.theme.SunGold
import com.example.ui.theme.WoodBrown

private const val SOUND_HUNT_ACTIVITY_COUNT = 4
private const val SOUND_HUNT_MAP_ASPECT = 1211f / 1299f

private data class SoundHuntIslandSpot(
    val index: Int,
    val islandX: Float,
    val islandY: Float,
    val islandW: Float,
    val islandH: Float,
    val lockX: Float,
    val lockY: Float,
    val lockW: Float,
    val lockH: Float,
    val badgeCenterX: Float,
    val badgeY: Float,
    val keepBakedOpenLock: Boolean = false
)

@Composable
fun SoundHuntScreen(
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
    val activityIndices = remember { (0 until SOUND_HUNT_ACTIVITY_COUNT).toList() }
    var activeIndex by remember { mutableStateOf<Int?>(null) }
    var completedActivities by remember(isAlreadyCompleted) {
        mutableStateOf(if (isAlreadyCompleted) activityIndices.toSet() else emptySet())
    }

    val currentIdx = activeIndex
    if (currentIdx == null) {
        SoundHuntMapView(
            stars = stars,
            coins = coins,
            completedActivities = completedActivities,
            totalActivities = SOUND_HUNT_ACTIVITY_COUNT,
            onBack = onBack,
            onHome = onHome,
            onSpeak = onSpeak,
            onPlayTryAgain = onPlayTryAgain,
            onStartActivity = { idx -> activeIndex = idx }
        )
    } else {
        IllustratedSoundHuntActivityScreen(
            activityIndex = currentIdx,
            totalActivities = SOUND_HUNT_ACTIVITY_COUNT,
            stars = stars,
            coins = coins,
            onBackToMap = { activeIndex = null },
            onHome = onHome,
            onSpeak = onSpeak,
            onPlaySuccess = onPlaySuccess,
            onPlayTryAgain = onPlayTryAgain,
            onCompleted = {
                val updated = completedActivities + currentIdx
                completedActivities = updated
                if (updated.size >= SOUND_HUNT_ACTIVITY_COUNT && currentIdx == SOUND_HUNT_ACTIVITY_COUNT - 1) {
                    activeIndex = null
                    onLevelComplete()
                } else {
                    onActivityComplete()
                    activeIndex = null
                }
            }
        )
    }
}

@Composable
private fun SoundHuntMapView(
    stars: Int,
    coins: Int,
    completedActivities: Set<Int>,
    totalActivities: Int,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlayTryAgain: () -> Unit,
    onStartActivity: (Int) -> Unit
) {
    BackHandler(onBack = onBack)

    val spots = remember {
        listOf(
            SoundHuntIslandSpot(
                index = 0,
                islandX = 0.085f, islandY = 0.340f, islandW = 0.390f, islandH = 0.255f,
                lockX = 0.218f, lockY = 0.388f, lockW = 0.128f, lockH = 0.086f,
                badgeCenterX = 0.285f, badgeY = 0.546f,
                keepBakedOpenLock = true
            ),
            SoundHuntIslandSpot(
                index = 1,
                islandX = 0.530f, islandY = 0.340f, islandW = 0.390f, islandH = 0.255f,
                lockX = 0.664f, lockY = 0.396f, lockW = 0.130f, lockH = 0.082f,
                badgeCenterX = 0.732f, badgeY = 0.546f
            ),
            SoundHuntIslandSpot(
                index = 2,
                islandX = 0.085f, islandY = 0.620f, islandW = 0.390f, islandH = 0.255f,
                lockX = 0.222f, lockY = 0.674f, lockW = 0.130f, lockH = 0.082f,
                badgeCenterX = 0.288f, badgeY = 0.824f
            ),
            SoundHuntIslandSpot(
                index = 3,
                islandX = 0.530f, islandY = 0.620f, islandW = 0.390f, islandH = 0.255f,
                lockX = 0.668f, lockY = 0.674f, lockW = 0.130f, lockH = 0.082f,
                badgeCenterX = 0.738f, badgeY = 0.824f
            )
        )
    }

    val nextUnlockedNum = remember(completedActivities, totalActivities) {
        (0 until totalActivities).firstOrNull { !completedActivities.contains(it) }?.plus(1)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A6AA4), Color(0xFF159AD6), Color(0xFF0D5988))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Compact top bar with Back button + live Stars/Coins pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BackCircleButton(onClick = onBack)

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF5D2D0F),
                    border = BorderStroke(2.5.dp, Color(0xFFF6C453)),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "⭐ $stars",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            modifier = Modifier.testTag("sound_hunt_stars")
                        )
                        Text(
                            text = "🪙 $coins",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = SunGold,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            modifier = Modifier.testTag("sound_hunt_coins")
                        )
                    }
                }
            }

            // Distortion-free Sound Hunt adventure map
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .weight(1f, fill = false)
                    .padding(vertical = 8.dp)
                    .aspectRatio(SOUND_HUNT_MAP_ASPECT)
                    .clip(RoundedCornerShape(24.dp))
                    .border(3.dp, Color(0xFFF6C453).copy(alpha = 0.85f), RoundedCornerShape(24.dp))
            ) {
                val w = maxWidth
                val h = maxHeight

                Image(
                    painter = painterResource(id = R.drawable.img_sound_hunt_map),
                    contentDescription = "Sound Hunt adventure map",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )

                // Top-left Home button hitbox
                Box(
                    modifier = Modifier
                        .offset(x = w * 0.012f, y = h * 0.012f)
                        .size(
                            width = (w * 0.140f).coerceAtLeast(48.dp),
                            height = (h * 0.130f).coerceAtLeast(48.dp)
                        )
                        .clip(CircleShape)
                        .testTag("sound_hunt_home_button")
                        .semantics {
                            contentDescription = "Home"
                            role = Role.Button
                        }
                        .clickable(onClick = onHome)
                )

                // Magnifying-glass speaker icon hitbox
                Box(
                    modifier = Modifier
                        .offset(x = w * 0.672f, y = h * 0.068f)
                        .size(
                            width = (w * 0.165f).coerceAtLeast(48.dp),
                            height = (h * 0.155f).coerceAtLeast(48.dp)
                        )
                        .clip(CircleShape)
                        .testTag("sound_hunt_speaker_button")
                        .semantics {
                            contentDescription = "Hear Sound Hunt instructions"
                            role = Role.Button
                        }
                        .clickable {
                            onSpeak("Sound Hunt! Tap an unlocked island and find the matching sound!")
                        }
                )

                // Wooden banner "Find something that starts with /m/." hitbox
                Box(
                    modifier = Modifier
                        .offset(x = w * 0.255f, y = h * 0.215f)
                        .size(
                            width = (w * 0.490f).coerceAtLeast(48.dp),
                            height = (h * 0.115f).coerceAtLeast(48.dp)
                        )
                        .clip(RoundedCornerShape(18.dp))
                        .testTag("sound_hunt_prompt_banner")
                        .semantics {
                            contentDescription = "Hear clue: Find something that starts with m"
                            role = Role.Button
                        }
                        .clickable {
                            onSpeak("Find something that starts with mmm, Monkey!")
                        }
                )

                // 4 Island Activities with sequential unlocking
                spots.forEach { spot ->
                    val activityNum = spot.index + 1
                    val isDone = completedActivities.contains(spot.index)
                    val isUnlocked = spot.index == 0 || completedActivities.contains(spot.index - 1) || isDone

                    // Overlay lock area when unlocked/done (Activity 1 keeps its baked open lock visible until done)
                    val showLockOverlay = isDone || (isUnlocked && !spot.keepBakedOpenLock)
                    if (showLockOverlay) {
                        Box(
                            modifier = Modifier
                                .offset(x = w * spot.lockX, y = h * spot.lockY)
                                .size(width = w * spot.lockW, height = h * spot.lockH)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.verticalGradient(
                                        if (isDone) {
                                            listOf(Color(0xFF4BE33D), Color(0xFF199B0E))
                                        } else {
                                            listOf(Color(0xFF39C6FF), Color(0xFF0B6FE0))
                                        }
                                    )
                                )
                                .border(2.dp, Color(0xFF5D2F0D), RoundedCornerShape(14.dp)),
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
                                    modifier = Modifier.size((w * 0.056f).coerceIn(18.dp, 28.dp))
                                )
                                Text(
                                    text = if (isDone) "DONE" else "PLAY",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 10.sp,
                                        shadow = Shadow(
                                            color = BarkBrown,
                                            offset = Offset(1f, 1f),
                                            blurRadius = 2f
                                        )
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Below-plaque badge: glowing 3 gold stars when completed, or blue PLAY pill on Activity 1
                    val badgeW = w * 0.22f
                    if (isDone) {
                        Box(
                            modifier = Modifier
                                .offset(x = w * spot.badgeCenterX - badgeW / 2, y = h * spot.badgeY)
                                .size(width = badgeW, height = 24.dp)
                                .testTag("sound_hunt_activity_stars_$activityNum"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BarkBrown.copy(alpha = 0.90f),
                                border = BorderStroke(1.5.dp, SunGold),
                                shadowElevation = 3.dp
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)) {
                                    StarRatingRow(earnedStars = 3, starSize = 14.dp)
                                }
                            }
                        }
                    } else if (isUnlocked && spot.keepBakedOpenLock) {
                        Box(
                            modifier = Modifier
                                .offset(x = w * spot.badgeCenterX - badgeW / 2, y = h * spot.badgeY)
                                .size(width = badgeW, height = 24.dp)
                                .testTag("sound_hunt_play_chip_$activityNum"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF0E7FE8),
                                border = BorderStroke(1.5.dp, Color.White),
                                shadowElevation = 3.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "PLAY",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 10.sp
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Full island clickable hitbox (min 48.dp touch target)
                    Box(
                        modifier = Modifier
                            .offset(x = w * spot.islandX, y = h * spot.islandY)
                            .size(
                                width = (w * spot.islandW).coerceAtLeast(48.dp),
                                height = (h * spot.islandH).coerceAtLeast(48.dp)
                            )
                            .clip(RoundedCornerShape(24.dp))
                            .testTag("sound_hunt_activity_$activityNum")
                            .semantics {
                                contentDescription = if (isUnlocked) {
                                    "Play Sound Hunt Activity $activityNum"
                                } else {
                                    "Sound Hunt Activity $activityNum locked"
                                }
                                role = Role.Button
                            }
                            .clickable {
                                if (isUnlocked) {
                                    onStartActivity(spot.index)
                                } else {
                                    onPlayTryAgain()
                                    onSpeak("Complete Activity ${activityNum - 1} first!")
                                }
                            }
                    )
                }
            }

            // Bottom progress wood banner
            WoodPanelCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .padding(horizontal = 4.dp),
                backgroundColor = SafariSand
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (nextUnlockedNum != null) {
                                "Tap Activity $nextUnlockedNum to start hunting!"
                            } else {
                                "All 4 islands complete! Tap any to replay!"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = BarkBrown,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = {
                                if (totalActivities == 0) 0f
                                else completedActivities.size / totalActivities.toFloat()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            color = SafariGreen,
                            trackColor = WoodBrown.copy(alpha = 0.25f)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SafariGreen,
                        border = BorderStroke(1.5.dp, Color.White)
                    ) {
                        Text(
                            text = "${completedActivities.size}/$totalActivities",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Black
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

