package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ExplorerCharacter
import com.example.ui.theme.DeepJungle

@Composable
fun MissionCompleteScreen(
    childName: String,
    activeCharacter: ExplorerCharacter,
    missionTitle: String,
    starsEarned: Int,
    coinsEarned: Int,
    badgeTitle: String,
    badgeEmoji: String,
    onPlayCelebration: () -> Unit,
    onSpeakCelebration: (String) -> Unit,
    onNextAdventure: () -> Unit
) {
    BackHandler(onBack = onNextAdventure)

    LaunchedEffect(Unit) {
        onPlayCelebration()
        onSpeakCelebration("Amazing job, $childName! You earned $starsEarned stars!")
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepJungle)
    ) {
        val w = maxWidth
        val h = maxHeight

        Image(
            painter = painterResource(id = R.drawable.img_mission_complete),
            contentDescription = "Mission Complete! $missionTitle",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        // Invisible touch area aligned directly over the painted green "NEXT ADVENTURE ->" button
        Box(
            modifier = Modifier
                .offset(x = w * 0.14f, y = h * 0.875f)
                .size(width = w * 0.72f, height = h * 0.105f)
                .clip(RoundedCornerShape(36.dp))
                .testTag("next_adventure_button")
                .semantics {
                    contentDescription = "Next Adventure"
                    role = Role.Button
                }
                .clickable(onClick = onNextAdventure)
        )
    }
}
