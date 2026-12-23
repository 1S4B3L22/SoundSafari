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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.ExplorerCharacter
import com.example.data.SafariBadge
import com.example.data.SafariContent
import com.example.data.SafariLevel
import com.example.ui.components.BackCircleButton
import com.example.ui.components.CharacterAvatarBadge
import com.example.ui.components.SettingsCircleButton
import com.example.ui.components.StarRatingRow
import com.example.ui.components.WoodPanelCard
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.CanyonTerracotta
import com.example.ui.theme.CoralBerry
import com.example.ui.theme.CvcPurple
import com.example.ui.theme.DeepJungle
import com.example.ui.theme.LagoonBlue
import com.example.ui.theme.LagoonLight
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
fun MyProfileScreen(
    uiState: SafariUiState,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onEditProfile: () -> Unit,
    onUpdateName: (String) -> Unit = {},
    onLaunchLevel: (Int) -> Unit = {}
) {
    ProfileAndProgressScaffold(
        titleText = "MY PROFILE 🐾",
        uiState = uiState,
        showBadgesCard = false,
        onBack = onBack,
        onOpenSettings = onOpenSettings,
        onEditProfile = onEditProfile,
        onUpdateName = onUpdateName,
        onLaunchLevel = onLaunchLevel
    )
}

@Composable
fun ProgressScreen(
    uiState: SafariUiState,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit = {},
    onEditProfile: () -> Unit = {},
    onLaunchLevel: (Int) -> Unit = {}
) {
    val progress = uiState.progress
    val character = uiState.activeCharacter
    val totalLettersCount = (5 + SafariContent.consonants.size).toFloat()
    val completedLettersCount = progress.completedVowels.size + progress.completedConsonants.size

    val recallPercent = computeSkillPercent(
        lettersCompleted = completedLettersCount,
        totalLetters = totalLettersCount,
        levels = listOf(1, 3, 4),
        completedLevels = progress.completedLevels
    )
    val identificationPercent = computeSkillPercent(
        lettersCompleted = completedLettersCount,
        totalLetters = totalLettersCount,
        levels = listOf(3, 5, 7),
        completedLevels = progress.completedLevels
    )
    val productionPercent = computeSkillPercent(
        lettersCompleted = completedLettersCount,
        totalLetters = totalLettersCount,
        levels = listOf(2, 6),
        completedLevels = progress.completedLevels
    )
    val recognitionPercent = ((completedLettersCount / totalLettersCount) * 100f).toInt().coerceIn(0, 100)
    val cvcLevels = listOf(8, 9, 10, 11)
    val cvcDone = cvcLevels.count { progress.completedLevels.contains(it) }
    val cvcPercent = ((cvcDone / cvcLevels.size.toFloat()) * 100f).toInt().coerceIn(0, 100)

    val learnerRank = when {
        uiState.overallMissionsCompleted >= 10 -> "CVC Master"
        uiState.overallMissionsCompleted >= 4 -> "CVC Learner"
        else -> "Sound Explorer"
    }
    val celebrationSubtitle = when {
        uiState.overallMissionsCompleted >= 10 -> "You are now a CVC Master!"
        uiState.overallMissionsCompleted >= 4 -> "Awesome job, CVC Learner!"
        else -> "Keep exploring, ${progress.childName}!"
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_profile_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DeepJungle.copy(alpha = 0.20f))
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Top Bar + Wooden PROGRESS Banner
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        BackCircleButton(onClick = onBack)

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = WoodBrown,
                                border = BorderStroke(3.dp, WoodBorder),
                                shadowElevation = 6.dp
                            ) {
                                Text(
                                    text = "🐾 PROGRESS 🐾",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        color = SunGold,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SafariSand,
                                border = BorderStroke(2.dp, WoodBrown),
                                shadowElevation = 3.dp,
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Text(
                                    text = "Keep Learning, Keep Growing!",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = BarkBrown,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                                )
                            }
                        }

                        SettingsCircleButton(onClick = onOpenSettings)
                    }

                    // Wooden Explorer + Total Stars + Completed Missions Header Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = WoodBrown,
                        border = BorderStroke(3.dp, WoodBorder),
                        shadowElevation = 5.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Explorer Card
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable(onClick = onEditProfile),
                                shape = RoundedCornerShape(18.dp),
                                color = SafariCream,
                                border = BorderStroke(2.dp, WoodBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CharacterAvatarBadge(character = character, size = 68.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Explorer",
                                                style = MaterialTheme.typography.labelMedium.copy(color = WoodBrown)
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "Edit explorer profile",
                                                tint = BarkBrown,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            text = progress.childName,
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                color = BarkBrown,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = SafariSand,
                                            border = BorderStroke(1.5.dp, WoodBrown)
                                        ) {
                                            Text(
                                                text = "🐾 $learnerRank",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    color = BarkBrown,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Total Stars + Completed Missions Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ProgressTopStatCard(
                                    emoji = "⭐",
                                    value = "${progress.stars}",
                                    label = "Total Stars",
                                    modifier = Modifier.weight(1f)
                                )
                                ProgressTopStatCard(
                                    emoji = "🚩",
                                    value = "${uiState.overallMissionsCompleted}/11",
                                    label = "Completed Missions",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Wooden Learning Progress Section with 5 Skill Cards + Trophy Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        color = SafariSand,
                        border = BorderStroke(3.dp, WoodBrown),
                        shadowElevation = 5.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = WoodBrown,
                                border = BorderStroke(2.5.dp, WoodBorder)
                            ) {
                                Text(
                                    text = "🌿 Learning Progress 🌿",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                                )
                            }

                            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                val columns = if (maxWidth >= 560.dp) 3 else 2
                                val cards: List<@Composable (Modifier) -> Unit> = listOf(
                                    { mod ->
                                        SkillProgressCard(
                                            title = "Sound Recall",
                                            subtitle = "I can remember the sounds.",
                                            percent = recallPercent,
                                            accentColor = CoralBerry,
                                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                            modifier = mod
                                        )
                                    },
                                    { mod ->
                                        SkillProgressCard(
                                            title = "Sound Identification",
                                            subtitle = "I can identify the correct sound.",
                                            percent = identificationPercent,
                                            accentColor = LagoonBlue,
                                            icon = Icons.Rounded.Hearing,
                                            modifier = mod
                                        )
                                    },
                                    { mod ->
                                        SkillProgressCard(
                                            title = "Sound Production",
                                            subtitle = "I can say the sounds clearly.",
                                            percent = productionPercent,
                                            accentColor = SafariGreen,
                                            icon = Icons.Rounded.ChatBubble,
                                            modifier = mod
                                        )
                                    },
                                    { mod ->
                                        SkillProgressCard(
                                            title = "Letter Recognition",
                                            subtitle = "I can recognize the letters.",
                                            percent = recognitionPercent,
                                            accentColor = SunAmber,
                                            badgeLetter = "A",
                                            modifier = mod
                                        )
                                    },
                                    { mod ->
                                        SkillProgressCard(
                                            title = "CVC Reading",
                                            subtitle = "I can read CVC words.",
                                            percent = cvcPercent,
                                            accentColor = CvcPurple,
                                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                                            modifier = mod
                                        )
                                    },
                                    { mod ->
                                        ProgressTrophyCard(
                                            subtitle = celebrationSubtitle,
                                            modifier = mod
                                        )
                                    }
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    cards.chunked(columns).forEach { rowCards ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            rowCards.forEach { renderCard ->
                                                renderCard(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Keep Trophy Badges visible below so the Badges tab stays rewarding
                    TrophyBadgesCard(badges = uiState.badges)

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

private fun computeSkillPercent(
    lettersCompleted: Int,
    totalLetters: Float,
    levels: List<Int>,
    completedLevels: Set<Int>
): Int {
    val levelScore = levels.count { completedLevels.contains(it) } / levels.size.toFloat()
    val letterScore = (lettersCompleted / totalLetters).coerceIn(0f, 1f)
    return (((levelScore * 0.65f) + (letterScore * 0.35f)) * 100f).toInt().coerceIn(0, 100)
}

@Composable
private fun ProgressTopStatCard(
    emoji: String,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = SafariCream,
        border = BorderStroke(2.dp, WoodBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(text = emoji, fontSize = 24.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = BarkBrown,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = WoodBrown,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SkillProgressCard(
    title: String,
    subtitle: String,
    percent: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    badgeLetter: String? = null
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = SafariCream,
        border = BorderStroke(2.dp, accentColor.copy(alpha = 0.65f)),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = accentColor,
                    border = BorderStroke(2.dp, Color.White),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (badgeLetter != null) {
                            Text(
                                text = badgeLetter,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        } else if (icon != null) {
                            Icon(
                                imageVector = icon,
                                contentDescription = title,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = BarkBrown,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = WoodBrown,
                            lineHeight = 13.sp
                        ),
                        maxLines = 2,
                        minLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LinearProgressIndicator(
                    progress = { (percent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .weight(1f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = accentColor,
                    trackColor = accentColor.copy(alpha = 0.20f)
                )
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = BarkBrown,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ProgressTrophyCard(
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = SunGold.copy(alpha = 0.35f),
        border = BorderStroke(2.dp, SunAmber),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "🏆", fontSize = 36.sp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Amazing Progress!",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = BarkBrown,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = WoodBrown,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 14.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ProfileAndProgressScaffold(
    titleText: String,
    uiState: SafariUiState,
    showBadgesCard: Boolean,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onEditProfile: () -> Unit,
    onUpdateName: (String) -> Unit,
    onLaunchLevel: (Int) -> Unit
) {
    val progress = uiState.progress
    val character = uiState.activeCharacter
    val unlockedBadgeCount = uiState.badges.count { it.isUnlocked }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val lockedMsg = stringResource(R.string.level_locked_message)
    var showEditNameDialog by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_profile_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DeepJungle.copy(alpha = 0.20f))
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Top Wooden Header Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BackCircleButton(onClick = onBack)

                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = WoodBrown,
                            border = BorderStroke(3.dp, WoodBorder),
                            shadowElevation = 6.dp
                        ) {
                            Text(
                                text = titleText,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = SunGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp)
                            )
                        }

                        SettingsCircleButton(onClick = onOpenSettings)
                    }

                    // Profile Hero Banner (Avatar + Name Pill + Role Ribbon)
                    ProfileHeroBanner(
                        childName = progress.childName,
                        character = character,
                        onEditAvatar = onEditProfile,
                        onEditName = { showEditNameDialog = true }
                    )

                    // 4-Stat Summary Row (Stars, Coins, Badges, Completed Sessions)
                    FourStatSummaryRow(
                        stars = progress.stars,
                        coins = progress.coins,
                        unlockedBadges = unlockedBadgeCount,
                        totalBadges = uiState.badges.size,
                        completedSessions = uiState.overallMissionsCompleted
                    )

                    // LEARNING PROGRESS Card with Mission Grid
                    LearningProgressGridCard(
                        uiState = uiState,
                        onMissionClick = { level ->
                            val isUnlocked = level.id <= progress.unlockedLevel
                            if (isUnlocked) {
                                onLaunchLevel(level.id)
                            } else {
                                scope.launch {
                                    snackbarHostState.showSnackbar("$lockedMsg 🔒")
                                }
                            }
                        }
                    )

                    if (showBadgesCard) {
                        TrophyBadgesCard(badges = uiState.badges)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

    if (showEditNameDialog) {
        var tempName by remember(progress.childName) { mutableStateOf(progress.childName) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            containerColor = SafariSand,
            title = {
                Text(
                    text = stringResource(R.string.change_name_title),
                    color = BarkBrown,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                OutlinedTextField(
                    value = tempName,
                    onValueChange = { if (it.length <= 20) tempName = it },
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.enter_name_hint)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_name_dialog_input")
                )
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text(stringResource(R.string.action_cancel), color = WoodBrown)
                }
            },
            confirmButton = {
                TextButton(
                    modifier = Modifier.testTag("edit_name_save_button"),
                    onClick = {
                        val trimmed = tempName.trim()
                        if (trimmed.isNotEmpty()) {
                            onUpdateName(trimmed)
                            showEditNameDialog = false
                        }
                    }
                ) {
                    Text(
                        stringResource(R.string.action_save),
                        color = SafariGreenDeep,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        )
    }
}

@Composable
private fun ProfileHeroBanner(
    childName: String,
    character: ExplorerCharacter,
    onEditAvatar: () -> Unit,
    onEditName: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = WoodBrown,
        border = BorderStroke(3.dp, WoodBorder),
        shadowElevation = 5.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onEditAvatar),
                contentAlignment = Alignment.BottomEnd
            ) {
                CharacterAvatarBadge(character = character, size = 84.dp)
                Surface(
                    shape = CircleShape,
                    color = LagoonBlue,
                    border = BorderStroke(2.dp, Color.White),
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoCamera,
                            contentDescription = "Change avatar",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("change_guide_button")
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onEditName),
                    shape = RoundedCornerShape(18.dp),
                    color = SafariCream,
                    border = BorderStroke(2.5.dp, WoodBorder),
                    shadowElevation = 3.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = childName,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = BarkBrown,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 28.dp)
                        )
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit explorer name",
                            tint = SunAmber,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .size(24.dp)
                                .testTag("edit_name_pencil_button")
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SafariSand,
                    border = BorderStroke(2.dp, WoodBorder)
                ) {
                    Text(
                        text = "Jungle Explorer",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = BarkBrown,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FourStatSummaryRow(
    stars: Int,
    coins: Int,
    unlockedBadges: Int,
    totalBadges: Int,
    completedSessions: Int
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = WoodBrown,
        border = BorderStroke(3.dp, WoodBorder),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MiniWoodenStatTile(
                emoji = "⭐",
                value = "$stars",
                label = "Stars",
                modifier = Modifier.weight(1f)
            )
            MiniWoodenStatTile(
                emoji = "🪙",
                value = "$coins",
                label = "Coins",
                modifier = Modifier.weight(1f)
            )
            MiniWoodenStatTile(
                emoji = "🛡️",
                value = "$unlockedBadges/$totalBadges",
                label = "Badges",
                modifier = Modifier.weight(1f)
            )
            MiniWoodenStatTile(
                emoji = "📅",
                value = "$completedSessions",
                label = "Completed\nSessions",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MiniWoodenStatTile(
    emoji: String,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = SafariCream,
        border = BorderStroke(2.dp, WoodBrown.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = emoji, fontSize = 22.sp)
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = BarkBrown,
                    fontWeight = FontWeight.ExtraBold
                ),
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = WoodBrown,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 13.sp
                ),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LearningProgressGridCard(
    uiState: SafariUiState,
    onMissionClick: (SafariLevel) -> Unit
) {
    val progress = uiState.progress

    WoodPanelCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = SafariSand
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🌿", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "LEARNING PROGRESS",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = BarkBrown,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("🌿", fontSize = 20.sp)
            }

            // Overall Progress Bar Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${uiState.overallMissionsCompleted} of 11 Missions Completed",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = BarkBrown,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(WoodBrown.copy(alpha = 0.25f))
                        .border(1.5.dp, WoodBrown.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .padding(2.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { uiState.overallProgressPercent / 100f },
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp)),
                        color = SafariGreen,
                        trackColor = SafariCream
                    )
                }
                Text(
                    text = "${uiState.overallProgressPercent}%",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = SafariGreenDeep,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    maxLines = 1
                )
            }

            // Exact 2-row Mission Cards Setup: 4 on Row 1, 5 on Row 2
            val levelsById = remember { SafariContent.safariLevels.associateBy { it.id } }
            val topRowIds = listOf(1, 2, 3, 4)
            val bottomRowIds = listOf(5, 8, 9, 10, 11)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    topRowIds.forEach { levelId ->
                        val level = levelsById[levelId] ?: return@forEach
                        val isUnlocked = level.id <= progress.unlockedLevel
                        val isCompleted = progress.completedLevels.contains(level.id)
                        val earnedStars = when {
                            level.id == 1 -> uiState.vowelValleyStars
                            isCompleted -> 3
                            else -> 0
                        }
                        MissionProgressTile(
                            level = level,
                            isUnlocked = isUnlocked,
                            isCompleted = isCompleted,
                            earnedStars = earnedStars,
                            isCompact = false,
                            onClick = { onMissionClick(level) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    bottomRowIds.forEach { levelId ->
                        val level = levelsById[levelId] ?: return@forEach
                        val isUnlocked = level.id <= progress.unlockedLevel
                        val isCompleted = progress.completedLevels.contains(level.id)
                        val earnedStars = if (isCompleted) 3 else 0
                        MissionProgressTile(
                            level = level,
                            isUnlocked = isUnlocked,
                            isCompleted = isCompleted,
                            earnedStars = earnedStars,
                            isCompact = true,
                            onClick = { onMissionClick(level) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MissionProgressTile(
    level: SafariLevel,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    earnedStars: Int,
    isCompact: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradientColors = if (isUnlocked) {
        when (level.id) {
            1 -> listOf(SafariGreenBright.copy(alpha = 0.7f), SafariGreenDeep)
            2 -> listOf(SunGold.copy(alpha = 0.75f), CanyonTerracotta)
            4, 7 -> listOf(LagoonLight.copy(alpha = 0.8f), LagoonBlue)
            6, 11 -> listOf(CoralBerry.copy(alpha = 0.75f), SunAmber)
            else -> listOf(level.accentColor.copy(alpha = 0.65f), SafariGreenDeep)
        }
    } else {
        listOf(Color(0xFFCFC8B8), Color(0xFF9C9486))
    }

    Surface(
        modifier = modifier
            .testTag("progress_mission_${level.id}")
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = SafariCream,
        border = BorderStroke(2.dp, if (isUnlocked) WoodBrown else Color(0xFF8C8476)),
        shadowElevation = if (isUnlocked) 3.dp else 1.dp
    ) {
        Column(
            modifier = Modifier
                .background(Brush.verticalGradient(gradientColors))
                .padding(if (isCompact) 3.dp else 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (isCompact) 4.dp else 5.dp)
        ) {
            // Wooden Title Sign
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = SafariCream,
                border = BorderStroke(1.5.dp, WoodBrown)
            ) {
                Text(
                    text = level.title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = BarkBrown,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (isCompact) 8.sp else 9.5.sp,
                        lineHeight = if (isCompact) 9.5.sp else 11.sp
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 2.dp, vertical = 3.dp)
                )
            }

            // Center Visual Badge / Mini Tiles
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isCompact) 30.dp else 34.dp),
                contentAlignment = Alignment.Center
            ) {
                when (level.id) {
                    1 -> MiniLetterTiles(
                        letters = listOf("A", "E", "I", "O", "U"),
                        colors = listOf(LagoonBlue, SafariGreen, SunAmber, CoralBerry, CvcPurple),
                        tileSize = 13.dp
                    )
                    2 -> MiniLetterTiles(
                        letters = listOf("B", "C", "D"),
                        colors = listOf(CoralBerry, SunAmber, SafariGreen)
                    )
                    8 -> MiniLetterTiles(
                        letters = listOf("C", "A", "T"),
                        colors = listOf(LagoonBlue, SunGold, SafariGreen),
                        tileSize = if (isCompact) 14.dp else 16.dp
                    )
                    10 -> Text(
                        text = if (isUnlocked) "🚙" else "🔒",
                        fontSize = if (isCompact) 20.sp else 24.sp
                    )
                    else -> Text(
                        text = if (isUnlocked) level.emoji else "🔒",
                        fontSize = if (isCompact) 20.sp else 24.sp
                    )
                }
            }

            // Bottom Stars + Green Checkmark Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SafariCream.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, WoodBrown.copy(alpha = 0.5f))
                ) {
                    Box(modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)) {
                        StarRatingRow(
                            earnedStars = earnedStars,
                            starSize = if (isCompact) 8.5.dp else 10.dp
                        )
                    }
                }

                if (isCompleted) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        modifier = Modifier.size(if (isCompact) 15.dp else 18.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Completed",
                            tint = SafariGreen,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else if (!isUnlocked) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.75f),
                        modifier = Modifier.size(if (isCompact) 15.dp else 18.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Locked",
                                tint = Color.DarkGray,
                                modifier = Modifier.size(if (isCompact) 9.dp else 11.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniLetterTiles(
    letters: List<String>,
    colors: List<Color>,
    tileSize: androidx.compose.ui.unit.Dp = 16.dp
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(1.5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        letters.forEachIndexed { idx, letter ->
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = colors[idx % colors.size],
                border = BorderStroke(1.dp, Color.White),
                modifier = Modifier.size(tileSize)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = letter,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (tileSize < 15.dp) 7.5.sp else 9.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun TrophyBadgesCard(badges: List<SafariBadge>) {
    WoodPanelCard(modifier = Modifier.fillMaxWidth(), backgroundColor = SafariSand) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Safari Trophy Badges",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = BarkBrown,
                    fontWeight = FontWeight.ExtraBold
                )
            )
            Spacer(modifier = Modifier.height(10.dp))

            badges.chunked(2).forEachIndexed { idx, rowBadges ->
                if (idx > 0) Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowBadges.forEach { badge ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            color = if (badge.isUnlocked) Color.White else Color.White.copy(alpha = 0.5f),
                            border = BorderStroke(
                                2.dp,
                                if (badge.isUnlocked) SunGold else Color.Gray.copy(alpha = 0.35f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (badge.isUnlocked) badge.emoji else "🔒",
                                    fontSize = 28.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = badge.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = if (badge.isUnlocked) BarkBrown else Color.Gray,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = badge.description,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (badge.isUnlocked) WoodBrown else Color.Gray
                                    ),
                                    textAlign = TextAlign.Center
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
fun SettingsScreen(
    uiState: SafariUiState,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleVoice: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onUpdateName: (String) -> Unit,
    onResetProgress: () -> Unit
) {
    val progress = uiState.progress
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showInstructions by remember { mutableStateOf(false) }
    var showChangeName by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(SafariGreen.copy(alpha = 0.25f), MaterialTheme.colorScheme.background)
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 580.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BackCircleButton(onClick = onBack)
                        Text(
                            text = stringResource(R.string.settings_title),
                            style = MaterialTheme.typography.headlineMedium.copy(color = MaterialTheme.colorScheme.onBackground)
                        )
                        Spacer(modifier = Modifier.size(76.dp))
                    }

                    // Audio & Display Toggles
                    WoodPanelCard(modifier = Modifier.fillMaxWidth(), backgroundColor = SafariSand) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Audio & Theme",
                                style = MaterialTheme.typography.titleLarge.copy(color = BarkBrown)
                            )
                            SettingsToggleRow(
                                icon = Icons.Rounded.VolumeUp,
                                title = "Sound Effects",
                                subtitle = "Chimes and reward fanfare",
                                checked = progress.soundEnabled,
                                testTag = "toggle_sound",
                                onCheckedChange = onToggleSound
                            )
                            SettingsToggleRow(
                                icon = Icons.Rounded.MusicNote,
                                title = "Jungle Music",
                                subtitle = "Gentle marimba melody",
                                checked = progress.musicEnabled,
                                testTag = "toggle_music",
                                onCheckedChange = onToggleMusic
                            )
                            SettingsToggleRow(
                                icon = Icons.Rounded.RecordVoiceOver,
                                title = "Phonics Voice",
                                subtitle = "Spoken letters and words",
                                checked = progress.voiceEnabled,
                                testTag = "toggle_voice",
                                onCheckedChange = onToggleVoice
                            )
                            SettingsToggleRow(
                                icon = Icons.Rounded.DarkMode,
                                title = "Night Jungle Theme",
                                subtitle = "Cozy dark mode colors",
                                checked = progress.darkMode,
                                testTag = "toggle_dark_mode",
                                onCheckedChange = onToggleDarkMode
                            )
                        }
                    }

                    // Language Selection
                    WoodPanelCard(modifier = Modifier.fillMaxWidth(), backgroundColor = SafariSand) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Greeting Language",
                                style = MaterialTheme.typography.titleLarge.copy(color = BarkBrown)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppLanguage.entries.forEach { lang ->
                                    val selected = progress.language == lang
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("lang_${lang.name.lowercase()}")
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable {
                                                onSelectLanguage(lang)
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("${lang.displayName} selected (${lang.greetingWord}!)")
                                                }
                                            },
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (selected) SafariGreen else Color.White,
                                        border = BorderStroke(
                                            2.dp,
                                            if (selected) SafariGreenDeep else WoodBrown.copy(alpha = 0.4f)
                                        )
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 14.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = lang.displayName,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    color = if (selected) Color.White else BarkBrown,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Explorer Management & Help
                    WoodPanelCard(modifier = Modifier.fillMaxWidth(), backgroundColor = SafariSand) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SettingsActionRow(
                                icon = Icons.Rounded.Edit,
                                title = "Change Explorer Name",
                                subtitle = "Currently: ${progress.childName}",
                                testTag = "change_name_row",
                                onClick = { showChangeName = true }
                            )
                            SettingsActionRow(
                                icon = Icons.Rounded.HelpOutline,
                                title = "How to Play",
                                subtitle = "Tips for young explorers & parents",
                                testTag = "instructions_row",
                                onClick = { showInstructions = true }
                            )
                            SettingsActionRow(
                                icon = Icons.Rounded.RestartAlt,
                                title = "Reset Progress",
                                subtitle = "Clear stars, coins & unlocked levels",
                                accent = CoralBerry,
                                testTag = "reset_progress_row",
                                onClick = { showResetConfirm = true }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showInstructions) {
        AlertDialog(
            onDismissRequest = { showInstructions = false },
            title = { Text(stringResource(R.string.instructions_title)) },
            text = { Text(stringResource(R.string.instructions_body)) },
            confirmButton = {
                TextButton(onClick = { showInstructions = false }) {
                    Text(stringResource(R.string.action_got_it))
                }
            }
        )
    }

    if (showChangeName) {
        var tempName by remember(progress.childName) { mutableStateOf(progress.childName) }
        AlertDialog(
            onDismissRequest = { showChangeName = false },
            title = { Text(stringResource(R.string.change_name_title)) },
            text = {
                OutlinedTextField(
                    value = tempName,
                    onValueChange = { if (it.length <= 20) tempName = it },
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.enter_name_hint)) }
                )
            },
            dismissButton = {
                TextButton(onClick = { showChangeName = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (tempName.trim().isNotEmpty()) {
                            onUpdateName(tempName.trim())
                            showChangeName = false
                        }
                    }
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text(stringResource(R.string.reset_progress_title)) },
            text = { Text(stringResource(R.string.reset_progress_body)) },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetProgress()
                        showResetConfirm = false
                        scope.launch {
                            snackbarHostState.showSnackbar("Progress reset!")
                        }
                    }
                ) {
                    Text(stringResource(R.string.action_reset), color = CoralBerry)
                }
            }
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onCheckedChange),
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.85f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(SafariGreen.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = SafariGreenDeep)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(color = BarkBrown))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium.copy(color = WoodBrown))
            }
            Switch(
                checked = checked,
                onCheckedChange = { onCheckedChange() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = SafariGreen
                )
            )
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color = SafariGreenDeep,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.85f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(color = BarkBrown))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium.copy(color = WoodBrown))
            }
        }
    }
}
