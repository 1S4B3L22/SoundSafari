package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SafariBadge
import com.example.data.SafariContent
import com.example.data.SafariLevel
import com.example.ui.components.CharacterAvatarBadge
import com.example.ui.components.ExplorerTopChip
import com.example.ui.components.SettingsCircleButton
import com.example.ui.components.StarRatingRow
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.CoralBerry
import com.example.ui.theme.DeepJungle
import com.example.ui.theme.LagoonBlue
import com.example.ui.theme.SafariCream
import com.example.ui.theme.SafariGreen
import com.example.ui.theme.SafariGreenBright
import com.example.ui.theme.SafariGreenDeep
import com.example.ui.theme.SafariSand
import com.example.ui.theme.SunAmber
import com.example.ui.theme.SunGold
import com.example.ui.theme.WoodBorder
import com.example.ui.theme.WoodBrown
import com.example.ui.viewmodel.SafariUiState
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    uiState: SafariUiState,
    onOpenProfile: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenSettings: () -> Unit,
    onEditProfile: () -> Unit,
    onSpeakGreeting: (String) -> Unit
) {
    val progress = uiState.progress
    val character = uiState.activeCharacter
    val greetingPrefix = progress.language.greetingWord
    val soundIdDone = listOf(1, 3, 4, 5, 7).count { progress.completedLevels.contains(it) }
    val cvcDone = listOf(7, 8, 9, 10, 11).count { progress.completedLevels.contains(it) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            WoodenHomeBottomBar(
                onHomeClick = onEditProfile,
                onMapClick = onOpenMap,
                onBadgesClick = onOpenProgress,
                onSettingsClick = onOpenSettings
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_home_safari_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
            )

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                val heroWindowHeight = (maxHeight - 405.dp).coerceAtLeast(145.dp)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 620.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top Bar: Explorer Chip | Stars & Coins Pills | Settings Button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("profile_chip")
                                    .clip(RoundedCornerShape(28.dp))
                                    .clickable(onClick = onOpenProfile),
                                shape = RoundedCornerShape(28.dp),
                                color = SafariSand,
                                border = BorderStroke(2.5.dp, WoodBrown),
                                shadowElevation = 4.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 5.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CharacterAvatarBadge(character = character, size = 36.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Hi, ${progress.childName}!",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = BarkBrown,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            HomeCounterPill(
                                emoji = "⭐",
                                value = "${progress.stars}",
                                onClick = onOpenProgress
                            )

                            HomeCounterPill(
                                emoji = "🪙",
                                value = "${progress.coins}",
                                onClick = onOpenProgress
                            )

                            SettingsCircleButton(onClick = onOpenSettings)
                        }

                        // Tappable transparent hero window showing Sound Safari artwork & characters
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(heroWindowHeight)
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                                ) {
                                    onSpeakGreeting("$greetingPrefix ${progress.childName}! ${character.greeting} Let's explore Sound Safari!")
                                }
                        )

                    // Continue Safari Button + Last Played Wooden Strip
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.84f)
                                .testTag("open_safari_map_button")
                                .clip(RoundedCornerShape(36.dp))
                                .semantics {
                                    contentDescription = "Continue Safari"
                                    role = Role.Button
                                }
                                .clickable(onClick = onOpenMap),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.btn_jungle_continue),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(122.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp),
                            color = SafariSand,
                            border = BorderStroke(2.dp, WoodBrown),
                            shadowElevation = 2.dp
                        ) {
                            Text(
                                text = "Last played: ${progress.lastPlayed}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = BarkBrown,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // 3 Feature Cards: Safari Map | Progress | Badges
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Left: Safari Map Card
                        WoodenHomeFeatureCard(
                            title = "Safari Map",
                            emoji = "🍃",
                            testTag = "map_card_button",
                            onClick = onOpenMap,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_safari_map),
                                contentDescription = "Safari Map preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.5.dp, WoodBrown, RoundedCornerShape(10.dp))
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Explore new areas & adventures!",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = BarkBrown,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp
                                ),
                                textAlign = TextAlign.Center,
                                maxLines = 3
                            )
                        }

                        // Middle: Progress Card
                        WoodenHomeFeatureCard(
                            title = "Progress",
                            emoji = "📊",
                            testTag = "home_progress_card",
                            onClick = onOpenProgress,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(7.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                MiniHomeSkillRow(
                                    label = "Vowels",
                                    done = progress.completedVowels.size,
                                    total = 5,
                                    color = CoralBerry
                                )
                                MiniHomeSkillRow(
                                    label = "Sound ID",
                                    done = soundIdDone,
                                    total = 5,
                                    color = LagoonBlue
                                )
                                MiniHomeSkillRow(
                                    label = "CVC Read",
                                    done = cvcDone,
                                    total = 5,
                                    color = SunAmber
                                )
                            }
                        }

                        // Right: Badges Card
                        WoodenHomeFeatureCard(
                            title = "Badges",
                            emoji = "⭐",
                            testTag = "badges_card_button",
                            onClick = onOpenProgress,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            HomeBadgesMiniGrid(badges = uiState.badges)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Collect badges to be Champion!",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = BarkBrown,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp
                                ),
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }
    }
}
}

@Composable
private fun HomeCounterPill(
    emoji: String,
    value: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = BarkBrown,
        border = BorderStroke(2.dp, WoodBorder),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = emoji, fontSize = 15.sp)
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                ),
                maxLines = 1
            )
            Surface(
                shape = CircleShape,
                color = SafariGreen,
                border = BorderStroke(1.dp, Color.White),
                modifier = Modifier.size(16.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WoodenHomeFeatureCard(
    title: String,
    emoji: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = WoodBrown,
        border = BorderStroke(2.5.dp, WoodBorder),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = emoji, fontSize = 13.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 5.dp, end = 5.dp, bottom = 5.dp),
                shape = RoundedCornerShape(13.dp),
                color = SafariCream,
                border = BorderStroke(1.5.dp, WoodBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun MiniHomeSkillRow(
    label: String,
    done: Int,
    total: Int,
    color: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = BarkBrown,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.5.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$done/$total",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = WoodBrown,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.5.sp
                ),
                maxLines = 1
            )
        }
        LinearProgressIndicator(
            progress = { (done / total.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(6.dp)),
            color = color,
            trackColor = SafariSand
        )
    }
}

@Composable
private fun HomeBadgesMiniGrid(badges: List<SafariBadge>) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        badges.take(6).chunked(3).forEach { rowBadges ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                rowBadges.forEach { badge ->
                    Surface(
                        shape = CircleShape,
                        color = if (badge.isUnlocked) SunGold.copy(alpha = 0.35f) else SafariSand,
                        border = BorderStroke(
                            1.5.dp,
                            if (badge.isUnlocked) SunAmber else WoodBrown.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.size(26.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (badge.isUnlocked) badge.emoji else "🔒",
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WoodenHomeBottomBar(
    onHomeClick: () -> Unit,
    onMapClick: () -> Unit,
    onBadgesClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = Color.Transparent,
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFA5672C), WoodBrown, Color(0xFF562E11))
                    )
                )
        ) {
            // Leafy vine trim accent along the top of the wooden nav bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(SafariGreenDeep, SafariGreenBright, SafariGreen, SafariGreenBright, SafariGreenDeep)
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal
                        )
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                JungleImageNavItem(
                    drawableRes = R.drawable.btn_jungle_home,
                    label = stringResource(R.string.nav_home),
                    selected = true,
                    testTag = "nav_home_button",
                    onClick = onHomeClick,
                    modifier = Modifier.weight(1f)
                )
                JungleImageNavItem(
                    drawableRes = R.drawable.btn_jungle_map,
                    label = stringResource(R.string.nav_map),
                    selected = false,
                    testTag = "nav_map_button",
                    onClick = onMapClick,
                    modifier = Modifier.weight(1f)
                )
                WoodenMedallionNavItem(
                    icon = Icons.Rounded.EmojiEvents,
                    label = stringResource(R.string.nav_badges),
                    accentColor = SunGold,
                    testTag = "nav_badges_button",
                    onClick = onBadgesClick,
                    modifier = Modifier.weight(1f)
                )
                WoodenMedallionNavItem(
                    icon = Icons.Rounded.Settings,
                    label = stringResource(R.string.nav_settings),
                    accentColor = SafariSand,
                    testTag = "nav_settings_button",
                    onClick = onSettingsClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun JungleImageNavItem(
    drawableRes: Int,
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = 66.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(18.dp))
            .then(
                if (selected) {
                    Modifier
                        .background(SunGold.copy(alpha = 0.28f))
                        .border(2.dp, SunGold, RoundedCornerShape(18.dp))
                } else {
                    Modifier
                }
            )
            .semantics {
                contentDescription = label
                role = Role.Button
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        )
    }
}

@Composable
private fun WoodenMedallionNavItem(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .heightIn(min = 66.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(18.dp))
            .semantics {
                contentDescription = label
                role = Role.Button
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFC98740), WoodBrown, WoodBorder)
                    )
                )
                .border(2.5.dp, SafariGreenBright, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFB36D28),
            border = BorderStroke(1.5.dp, WoodBorder),
            shadowElevation = 2.dp
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = SafariCream,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
            )
        }
    }
}

private data class SafariMapStation(
    val levelId: Int,
    val title: String,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val archX: Float = 0f,
    val archY: Float = 0f,
    val archW: Float = 0f,
    val archH: Float = 0f,
    val badgeCenterX: Float,
    val badgeCenterY: Float,
    val starCenterX: Float,
    val starCenterY: Float
)

@Composable
fun SafariMapScreen(
    uiState: SafariUiState,
    onOpenHome: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onLaunchLevel: (Int) -> Unit
) {
    val progress = uiState.progress
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val lockedMsg = stringResource(R.string.level_locked_message)

    val stations = remember {
        listOf(
            SafariMapStation(
                levelId = 1, title = "Vowel Valley",
                x = 0.020f, y = 0.225f, w = 0.505f, h = 0.235f,
                badgeCenterX = 0.310f, badgeCenterY = 0.415f,
                starCenterX = 0.310f, starCenterY = 0.456f
            ),
            SafariMapStation(
                levelId = 2, title = "Consonant Canyon",
                x = 0.535f, y = 0.235f, w = 0.450f, h = 0.245f,
                archX = 0.630f, archY = 0.308f, archW = 0.264f, archH = 0.122f,
                badgeCenterX = 0.822f, badgeCenterY = 0.406f,
                starCenterX = 0.822f, starCenterY = 0.442f
            ),
            SafariMapStation(
                levelId = 3, title = "Sound Mission",
                x = 0.105f, y = 0.538f, w = 0.330f, h = 0.130f,
                archX = 0.175f, archY = 0.578f, archW = 0.165f, archH = 0.068f,
                badgeCenterX = 0.314f, badgeCenterY = 0.627f,
                starCenterX = 0.314f, starCenterY = 0.653f
            ),
            SafariMapStation(
                levelId = 4, title = "Listening Lagoon",
                x = 0.595f, y = 0.548f, w = 0.315f, h = 0.130f,
                archX = 0.665f, archY = 0.585f, archW = 0.165f, archH = 0.064f,
                badgeCenterX = 0.722f, badgeCenterY = 0.638f,
                starCenterX = 0.722f, starCenterY = 0.668f
            ),
            SafariMapStation(
                levelId = 5, title = "Sound Hunt",
                x = 0.135f, y = 0.672f, w = 0.270f, h = 0.100f,
                archX = 0.178f, archY = 0.698f, archW = 0.145f, archH = 0.055f,
                badgeCenterX = 0.318f, badgeCenterY = 0.728f,
                starCenterX = 0.318f, starCenterY = 0.752f
            ),
            SafariMapStation(
                levelId = 6, title = "Roar & Say",
                x = 0.425f, y = 0.675f, w = 0.265f, h = 0.100f,
                archX = 0.482f, archY = 0.703f, archW = 0.132f, archH = 0.052f,
                badgeCenterX = 0.608f, badgeCenterY = 0.735f,
                starCenterX = 0.608f, starCenterY = 0.758f
            ),
            SafariMapStation(
                levelId = 7, title = "Sound Match",
                x = 0.100f, y = 0.768f, w = 0.235f, h = 0.090f,
                archX = 0.148f, archY = 0.793f, archW = 0.132f, archH = 0.044f,
                badgeCenterX = 0.214f, badgeCenterY = 0.808f,
                starCenterX = 0.214f, starCenterY = 0.840f
            ),
            SafariMapStation(
                levelId = 8, title = "Sound Builder",
                x = 0.405f, y = 0.770f, w = 0.240f, h = 0.088f,
                archX = 0.460f, archY = 0.795f, archW = 0.132f, archH = 0.044f,
                badgeCenterX = 0.526f, badgeCenterY = 0.808f,
                starCenterX = 0.526f, starCenterY = 0.840f
            ),
            SafariMapStation(
                levelId = 9, title = "Word Trail",
                x = 0.710f, y = 0.768f, w = 0.225f, h = 0.090f,
                archX = 0.760f, archY = 0.793f, archW = 0.130f, archH = 0.044f,
                badgeCenterX = 0.825f, badgeCenterY = 0.808f,
                starCenterX = 0.825f, starCenterY = 0.840f
            ),
            SafariMapStation(
                levelId = 10, title = "CVC Safari",
                x = 0.105f, y = 0.848f, w = 0.300f, h = 0.107f,
                archX = 0.188f, archY = 0.873f, archW = 0.165f, archH = 0.056f,
                badgeCenterX = 0.270f, badgeCenterY = 0.922f,
                starCenterX = 0.270f, starCenterY = 0.946f
            ),
            SafariMapStation(
                levelId = 11, title = "CVC Challenge",
                x = 0.620f, y = 0.848f, w = 0.305f, h = 0.107f,
                archX = 0.692f, archY = 0.875f, archW = 0.185f, archH = 0.062f,
                badgeCenterX = 0.694f, badgeCenterY = 0.935f,
                starCenterX = 0.780f, starCenterY = 0.938f
            )
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { _ ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(DeepJungle)
        ) {
            val w = maxWidth
            val h = maxHeight

            // Full-color Safari Map artwork: unlocked levels shine with zero locks or grayscale
            Image(
                painter = painterResource(id = R.drawable.img_safari_map_unlocked),
                contentDescription = "Sound Safari Map",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )

            // Live explorer greeting pill covering static "Hi, Safi!" text
            Surface(
                modifier = Modifier
                    .offset(x = w * 0.155f, y = h * 0.025f)
                    .size(width = w * 0.252f, height = (h * 0.048f).coerceAtLeast(32.dp)),
                shape = RoundedCornerShape(16.dp),
                color = SafariSand,
                border = BorderStroke(1.5.dp, WoodBrown)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Hi, ${progress.childName}!",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = BarkBrown,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                }
            }

            // Top-left Explorer Profile chip hitbox
            Box(
                modifier = Modifier
                    .offset(x = w * 0.015f, y = h * 0.008f)
                    .size(
                        width = (w * 0.40f).coerceAtLeast(48.dp),
                        height = (h * 0.085f).coerceAtLeast(48.dp)
                    )
                    .clip(RoundedCornerShape(28.dp))
                    .testTag("map_profile_chip")
                    .semantics {
                        contentDescription = "Open profile for ${progress.childName}"
                        role = Role.Button
                    }
                    .clickable(onClick = onOpenProfile)
            )

            // Top-left Home button hitbox
            Box(
                modifier = Modifier
                    .offset(x = w * 0.012f, y = h * 0.095f)
                    .size(
                        width = (w * 0.195f).coerceAtLeast(48.dp),
                        height = (h * 0.056f).coerceAtLeast(48.dp)
                    )
                    .clip(RoundedCornerShape(24.dp))
                    .testTag("map_home_button")
                    .semantics {
                        contentDescription = "Home"
                        role = Role.Button
                    }
                    .clickable(onClick = onOpenHome)
            )

            // Live Star & Coin numbers placed cleanly inside the artwork's brown wood bars (no overlapping pill frames)
            Box(
                modifier = Modifier
                    .offset(x = w * 0.594f, y = h * 0.017f)
                    .size(width = w * 0.074f, height = (h * 0.026f).coerceAtLeast(20.dp))
                    .testTag("map_stars_pill"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${progress.stars}",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = BarkBrown,
                            offset = Offset(1f, 2f),
                            blurRadius = 2f
                        )
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
            Box(
                modifier = Modifier
                    .offset(x = w * 0.796f, y = h * 0.017f)
                    .size(width = w * 0.074f, height = (h * 0.026f).coerceAtLeast(20.dp))
                    .testTag("map_coins_pill"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${progress.coins}",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = BarkBrown,
                            offset = Offset(1f, 2f),
                            blurRadius = 2f
                        )
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }

            // Top-right Settings gear button hitbox
            Box(
                modifier = Modifier
                    .offset(x = w * 0.892f, y = h * 0.004f)
                    .size(48.dp)
                    .clip(CircleShape)
                    .testTag("settings_button")
                    .semantics {
                        contentDescription = "Settings"
                        role = Role.Button
                    }
                    .clickable(onClick = onOpenSettings)
            )

            // Dynamic lock gates, completion stars/checks, and clickable hitboxes
            stations.forEach { station ->
                val isUnlocked = station.levelId <= progress.unlockedLevel
                val isCompleted = progress.completedLevels.contains(station.levelId)

                // Show arched dark locked gate + padlock ONLY while locked; once unlocked, reveal pure colorful art!
                if (!isUnlocked && station.archW > 0f) {
                    val archShape = RoundedCornerShape(
                        topStartPercent = 50,
                        topEndPercent = 50,
                        bottomStartPercent = 14,
                        bottomEndPercent = 14
                    )
                    Surface(
                        modifier = Modifier
                            .offset(x = w * station.archX, y = h * station.archY)
                            .size(width = w * station.archW, height = h * station.archH)
                            .testTag("level_lock_overlay_${station.levelId}"),
                        shape = archShape,
                        color = Color(0xFF23282E).copy(alpha = 0.72f),
                        border = BorderStroke(2.dp, Color(0xFFD5DAE0).copy(alpha = 0.9f)),
                        shadowElevation = 4.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFE9EDF2),
                                border = BorderStroke(1.5.dp, Color(0xFF5A626B)),
                                shadowElevation = 3.dp,
                                modifier = Modifier.size(
                                    if (station.levelId == 2) 44.dp
                                    else if (station.levelId <= 4) 30.dp
                                    else 22.dp
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "${station.title} locked",
                                        tint = Color(0xFF394047),
                                        modifier = Modifier.size(
                                            if (station.levelId == 2) 26.dp
                                            else if (station.levelId <= 4) 18.dp
                                            else 14.dp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // Completed green checkmark + 3 glowing gold stars
                if (isCompleted) {
                    val checkSize = if (station.levelId <= 2) 30.dp else 20.dp
                    Surface(
                        modifier = Modifier
                            .offset(
                                x = w * station.badgeCenterX - checkSize / 2,
                                y = h * station.badgeCenterY - checkSize / 2
                            )
                            .size(checkSize)
                            .testTag("level_completed_check_${station.levelId}"),
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(2.dp, SafariGreen),
                        shadowElevation = 4.dp
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "${station.title} completed",
                            tint = SafariGreen,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    val starSize = if (station.levelId <= 2) 16.dp else 11.dp
                    val pillHalfW = if (station.levelId <= 2) 32.dp else 22.dp
                    Surface(
                        modifier = Modifier
                            .offset(
                                x = w * station.starCenterX - pillHalfW,
                                y = h * station.starCenterY - 10.dp
                            )
                            .testTag("level_stars_${station.levelId}"),
                        shape = RoundedCornerShape(10.dp),
                        color = BarkBrown.copy(alpha = 0.86f),
                        border = BorderStroke(1.dp, SunGold),
                        shadowElevation = 3.dp
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)) {
                            StarRatingRow(earnedStars = 3, starSize = starSize)
                        }
                    }
                } else if (station.levelId == 1 && uiState.vowelValleyStars > 0) {
                    // Live partial star progress on Vowel Valley
                    Surface(
                        modifier = Modifier
                            .offset(
                                x = w * station.starCenterX - 32.dp,
                                y = h * station.starCenterY - 10.dp
                            )
                            .testTag("level_stars_1"),
                        shape = RoundedCornerShape(10.dp),
                        color = BarkBrown.copy(alpha = 0.86f),
                        border = BorderStroke(1.dp, SunGold),
                        shadowElevation = 3.dp
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)) {
                            StarRatingRow(earnedStars = uiState.vowelValleyStars, starSize = 15.dp)
                        }
                    }
                } else if (station.levelId == 3 && uiState.soundMissionStars > 0) {
                    // Live partial star progress on Sound Mission
                    Surface(
                        modifier = Modifier
                            .offset(
                                x = w * station.starCenterX - 22.dp,
                                y = h * station.starCenterY - 10.dp
                            )
                            .testTag("level_stars_3"),
                        shape = RoundedCornerShape(10.dp),
                        color = BarkBrown.copy(alpha = 0.86f),
                        border = BorderStroke(1.dp, SunGold),
                        shadowElevation = 3.dp
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)) {
                            StarRatingRow(earnedStars = uiState.soundMissionStars, starSize = 11.dp)
                        }
                    }
                }

                // Top clickable hitbox for the entire station
                Box(
                    modifier = Modifier
                        .offset(x = w * station.x, y = h * station.y)
                        .size(
                            width = (w * station.w).coerceAtLeast(48.dp),
                            height = (h * station.h).coerceAtLeast(48.dp)
                        )
                        .clip(RoundedCornerShape(24.dp))
                        .testTag("level_node_${station.levelId}")
                        .semantics {
                            contentDescription = if (isUnlocked) "Play ${station.title}" else "${station.title} locked"
                            role = Role.Button
                        }
                        .clickable {
                            if (!isUnlocked) {
                                scope.launch {
                                    snackbarHostState.showSnackbar("$lockedMsg 🔒")
                                }
                            } else {
                                onLaunchLevel(station.levelId)
                            }
                        }
                )
            }
        }
    }
}


@Composable
private fun SafariLevelNodeCard(
    level: SafariLevel,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    earnedStars: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .testTag("level_node_${level.id}")
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(26.dp),
        color = if (isUnlocked) SafariSand.copy(alpha = 0.96f) else Color(0xFFE0D7C6).copy(alpha = 0.90f),
        border = BorderStroke(
            width = 3.dp,
            color = if (isUnlocked) level.accentColor else Color(0xFF8D8374)
        ),
        shadowElevation = if (isUnlocked) 6.dp else 2.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(if (isUnlocked) level.accentColor else Color(0xFF9E9E9E)),
                contentAlignment = Alignment.Center
            ) {
                if (isUnlocked) {
                    Text(text = level.emoji, fontSize = 28.sp)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Locked level",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isUnlocked) level.accentColor.copy(alpha = 0.18f) else Color.Gray.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "LVL ${level.id}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isUnlocked) BarkBrown else Color.DarkGray,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = level.regionName,
                        style = MaterialTheme.typography.labelSmall.copy(color = WoodBrown),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = level.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = if (isUnlocked) BarkBrown else Color.DarkGray,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = level.subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (isUnlocked) WoodBrown else Color.Gray
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (isUnlocked && (earnedStars > 0 || isCompleted)) {
                    Spacer(modifier = Modifier.height(6.dp))
                    StarRatingRow(earnedStars = earnedStars.coerceAtLeast(if (isCompleted) 3 else 0), starSize = 18.dp)
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = CircleShape,
                color = if (isUnlocked) SafariGreen else Color.Gray.copy(alpha = 0.35f)
            ) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Rounded.PlayArrow else Icons.Rounded.Lock,
                    contentDescription = if (isUnlocked) "Play ${level.title}" else "Locked",
                    tint = Color.White,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(24.dp)
                )
            }
        }
    }
}
