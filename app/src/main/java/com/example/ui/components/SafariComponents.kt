package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ExplorerCharacter
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.SafariGreen
import com.example.ui.theme.SafariGreenBright
import com.example.ui.theme.SafariGreenDeep
import com.example.ui.theme.SafariSand
import com.example.ui.theme.SunGold
import com.example.ui.theme.WoodBorder
import com.example.ui.theme.WoodBrown

private fun jungleButtonDrawableFor(label: String): Int? {
    val normalized = label.trim().lowercase().replace("!", "").replace("→", "").trim()
    return when {
        normalized == "home" -> R.drawable.btn_jungle_home
        normalized == "back" -> R.drawable.btn_jungle_back
        normalized == "next" -> R.drawable.btn_jungle_next
        normalized == "replay" || normalized == "play again" -> R.drawable.btn_jungle_replay
        normalized == "map" || normalized == "safari map" -> R.drawable.btn_jungle_map
        normalized == "continue" || normalized == "continue safari" -> R.drawable.btn_jungle_continue
        normalized == "start mission" -> R.drawable.btn_jungle_start_mission
        normalized == "try again" -> R.drawable.btn_jungle_try_again
        normalized == "let's adventure" || normalized == "lets adventure" -> R.drawable.btn_jungle_lets_adventure
        else -> null
    }
}

@Composable
fun SafariChunkyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "chunky_button",
    leadingEmoji: String? = null,
    gradientColors: List<Color> = listOf(SafariGreenBright, SafariGreen, SafariGreenDeep),
    enabled: Boolean = true,
    artHeight: Dp? = null
) {
    val jungleArt = if (enabled) jungleButtonDrawableFor(text) else null
    if (jungleArt != null) {
        val defaultHeight = when (jungleArt) {
            R.drawable.btn_jungle_lets_adventure,
            R.drawable.btn_jungle_continue,
            R.drawable.btn_jungle_try_again,
            R.drawable.btn_jungle_start_mission -> 104.dp
            else -> 76.dp
        }
        Box(
            modifier = modifier
                .testTag(testTag)
                .clip(RoundedCornerShape(32.dp))
                .semantics {
                    contentDescription = text
                    role = Role.Button
                }
                .clickable(enabled = enabled, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = jungleArt),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(artHeight ?: defaultHeight)
            )
        }
        return
    }

    val frameColor = if (enabled) WoodBrown else Color(0xFF9E9E9E)
    val borderColor = if (enabled) WoodBorder else Color(0xFF616161)
    val innerGradient = if (enabled) {
        gradientColors
    } else {
        listOf(Color(0xFFBDBDBD), Color(0xFF9E9E9E), Color(0xFF757575))
    }

    Box(
        modifier = modifier
            .testTag(testTag)
            .shadow(6.dp, RoundedCornerShape(36.dp))
            .clip(RoundedCornerShape(36.dp))
            .background(frameColor)
            .border(3.dp, borderColor, RoundedCornerShape(36.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(Brush.verticalGradient(innerGradient))
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leadingEmoji != null) {
                    Text(text = leadingEmoji, fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun WoodPanelCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = SafariSand,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = backgroundColor,
        border = BorderStroke(3.dp, WoodBrown),
        shadowElevation = 4.dp
    ) {
        content()
    }
}

@Composable
fun BackCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "back_button",
    contentDescription: String = "Go back"
) {
    Box(
        modifier = modifier
            .size(76.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(22.dp))
            .semantics {
                this.contentDescription = contentDescription
                role = Role.Button
            }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.btn_jungle_back),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun SettingsCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.testTag("settings_button"),
        shape = CircleShape,
        color = SafariSand,
        border = BorderStroke(2.5.dp, WoodBrown),
        shadowElevation = 4.dp
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = "Open settings",
                tint = BarkBrown,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun SpeakerPillButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "speaker_button",
    accentColor: Color = SafariGreen
) {
    Surface(
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        color = accentColor,
        border = BorderStroke(2.5.dp, WoodBorder),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(color = Color.White),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CharacterAvatarBadge(
    character: ExplorerCharacter,
    size: Dp = 52.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(character.bgColor)
            .border(2.5.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = character.avatarRes),
            contentDescription = character.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun ExplorerTopChip(
    name: String,
    character: ExplorerCharacter,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .testTag("profile_chip")
            .clip(RoundedCornerShape(32.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(32.dp),
        color = SafariSand,
        border = BorderStroke(2.5.dp, WoodBrown),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, end = 14.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CharacterAvatarBadge(character = character, size = 40.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Hi, $name!",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = BarkBrown,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${character.name} • ${character.role}",
                    style = MaterialTheme.typography.labelSmall.copy(color = WoodBrown),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun StatPill(
    emoji: String,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.88f),
        border = BorderStroke(2.dp, WoodBrown.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = emoji, fontSize = 18.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = BarkBrown,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = WoodBrown)
            )
        }
    }
}

@Composable
fun StarRatingRow(
    earnedStars: Int,
    maxStars: Int = 3,
    starSize: Dp = 20.dp
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until maxStars) {
            Icon(
                imageVector = if (i < earnedStars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                contentDescription = if (i < earnedStars) "Earned star" else "Empty star",
                tint = if (i < earnedStars) SunGold else Color.Gray.copy(alpha = 0.45f),
                modifier = Modifier.size(starSize)
            )
        }
    }
}
