package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SafariContent
import com.example.ui.components.BackCircleButton
import com.example.ui.components.CharacterAvatarBadge
import com.example.ui.components.SafariChunkyButton
import com.example.ui.components.SpeakerPillButton
import com.example.ui.components.WoodPanelCard
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.DeepJungle
import com.example.ui.theme.SafariGreen
import com.example.ui.theme.SafariGreenBright
import com.example.ui.theme.SafariGreenDeep
import com.example.ui.theme.SafariSand
import com.example.ui.theme.SunGold
import com.example.ui.theme.WoodBorder
import com.example.ui.theme.WoodBrown
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LoadingScreen(
    onFinished: () -> Unit
) {
    val progressAnim = remember { Animatable(0.05f) }

    LaunchedEffect(Unit) {
        progressAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 5_000, easing = LinearEasing)
        )
        onFinished()
    }
    val progress = progressAnim.value

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_loading_bg),
            contentDescription = "Sound Safari loading screen",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            Color.Transparent,
                            DeepJungle.copy(alpha = 0.65f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 260.dp)
                    .fillMaxWidth()
                    .height(32.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(WoodBrown)
                    .border(3.dp, WoodBorder, RoundedCornerShape(20.dp))
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(SafariGreenBright, SafariGreen, SafariGreenDeep)
                            )
                        )
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Loading...",
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun StartScreen(
    onStartClick: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepJungle)
    ) {
        val containerW = maxWidth
        val containerH = maxHeight
        val imageRatio = 941f / 1671f
        val containerRatio = containerW / containerH

        val renderedW = if (containerRatio > imageRatio) containerW else containerH * imageRatio
        val renderedH = if (containerRatio > imageRatio) containerW / imageRatio else containerH
        val offsetX = (containerW - renderedW) / 2f
        val offsetY = (containerH - renderedH) / 2f

        Image(
            painter = painterResource(id = R.drawable.img_start_welcome),
            contentDescription = "Sound Safari Welcome, Explorer start screen",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Single invisible hit area aligned directly over the painted wooden & green START button
        Box(
            modifier = Modifier
                .offset(
                    x = offsetX + renderedW * 0.16f,
                    y = offsetY + renderedH * 0.78f
                )
                .size(
                    width = renderedW * 0.68f,
                    height = renderedH * 0.15f
                )
                .clip(RoundedCornerShape(44.dp))
                .testTag("start_button")
                .semantics {
                    contentDescription = "Start Sound Safari"
                    role = Role.Button
                }
                .clickable(onClick = onStartClick)
        )
    }
}

@Composable
fun ExplorerProfileScreen(
    initialName: String,
    initialCharacterIndex: Int,
    onContinue: (name: String, characterIndex: Int) -> Unit
) {
    var nameText by remember {
        mutableStateOf(if (initialName == "Explorer") "" else initialName)
    }
    var selectedIdx by remember { mutableIntStateOf(initialCharacterIndex) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val errorEmptyName = stringResource(R.string.error_enter_name)

    fun submitProfile() {
        val trimmed = nameText.trim()
        if (trimmed.isEmpty()) {
            scope.launch {
                snackbarHostState.showSnackbar(errorEmptyName)
            }
        } else {
            keyboardController?.hide()
            onContinue(trimmed, selectedIdx)
        }
    }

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
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(12.dp))

                    WoodPanelCard(backgroundColor = SafariSand) {
                        Text(
                            text = stringResource(R.string.create_profile_title),
                            style = MaterialTheme.typography.headlineMedium.copy(color = BarkBrown),
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    WoodPanelCard(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = SafariSand
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🍃", fontSize = 22.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.enter_name_label),
                                    style = MaterialTheme.typography.titleLarge.copy(color = BarkBrown)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = nameText,
                                onValueChange = { if (it.length <= 20) nameText = it },
                                placeholder = { Text(stringResource(R.string.enter_name_hint)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { submitProfile() }),
                                shape = RoundedCornerShape(24.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedTextColor = BarkBrown,
                                    unfocusedTextColor = BarkBrown,
                                    focusedBorderColor = SafariGreen,
                                    unfocusedBorderColor = WoodBrown.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("explorer_name_input")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    WoodPanelCard(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = SafariSand
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🐾", fontSize = 22.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.choose_avatar_label),
                                    style = MaterialTheme.typography.titleLarge.copy(color = BarkBrown)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            // 2 rows of 3 avatars for comfortable 48dp+ touch targets
                            val rows = SafariContent.characters.chunked(3)
                            rows.forEachIndexed { rowIndex, rowChars ->
                                if (rowIndex > 0) Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowChars.forEach { character ->
                                        val isSelected = selectedIdx == character.id
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("avatar_card_${character.name.lowercase()}")
                                                .clip(RoundedCornerShape(18.dp))
                                                .clickable { selectedIdx = character.id },
                                            shape = RoundedCornerShape(18.dp),
                                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.72f),
                                            border = BorderStroke(
                                                width = if (isSelected) 3.dp else 1.5.dp,
                                                color = if (isSelected) SafariGreen else WoodBrown.copy(alpha = 0.4f)
                                            ),
                                            shadowElevation = if (isSelected) 5.dp else 1.dp
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(10.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .aspectRatio(1f)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(character.bgColor),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Image(
                                                        painter = painterResource(id = character.avatarRes),
                                                        contentDescription = "${character.name}, ${character.role}",
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = character.name,
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        color = BarkBrown,
                                                        fontWeight = FontWeight.ExtraBold
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = character.role,
                                                    style = MaterialTheme.typography.labelSmall.copy(color = WoodBrown),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    SafariChunkyButton(
                        text = stringResource(R.string.lets_adventure_button),
                        leadingEmoji = "🚀",
                        onClick = { submitProfile() },
                        testTag = "lets_adventure_button",
                        artHeight = 124.dp,
                        modifier = Modifier
                            .widthIn(max = 460.dp)
                            .fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun CharacterIntroScreen(
    childName: String,
    characterIndex: Int,
    onSpeakIntro: (String) -> Unit,
    onBackToProfile: () -> Unit,
    onEnterJungle: () -> Unit
) {
    val character = SafariContent.characters[characterIndex.coerceIn(0, SafariContent.characters.lastIndex)]
    val spokenIntro = "Hi $childName! I am ${character.name}. ${character.dialogue1} ${character.dialogue2}"

    LaunchedEffect(character.id) {
        onSpeakIntro(spokenIntro)
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val containerW = maxWidth
        val containerH = maxHeight

        Image(
            painter = painterResource(id = character.introRes),
            contentDescription = "${character.name} character introduction",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        // Top-left wooden Home button hitbox
        Box(
            modifier = Modifier
                .offset(
                    x = containerW * 0.01f,
                    y = containerH * 0.005f
                )
                .size(
                    width = (containerW * 0.16f).coerceAtLeast(52.dp),
                    height = (containerH * 0.09f).coerceAtLeast(52.dp)
                )
                .clip(CircleShape)
                .testTag("back_button")
                .semantics {
                    contentDescription = "Back to profile creation"
                    role = Role.Button
                }
                .clickable(onClick = onBackToProfile)
        )

        // Speech bubbles tap area to replay character voice intro
        Box(
            modifier = Modifier
                .offset(
                    x = containerW * 0.56f,
                    y = containerH * 0.30f
                )
                .size(
                    width = containerW * 0.43f,
                    height = containerH * 0.36f
                )
                .clip(RoundedCornerShape(24.dp))
                .testTag("hear_intro_button")
                .semantics {
                    contentDescription = "Hear ${character.name}"
                    role = Role.Button
                }
                .clickable { onSpeakIntro(spokenIntro) }
        )

        // Bottom "LET'S ADVENTURE!" button hitbox
        Box(
            modifier = Modifier
                .offset(
                    x = containerW * 0.10f,
                    y = containerH * 0.77f
                )
                .size(
                    width = containerW * 0.80f,
                    height = containerH * 0.15f
                )
                .clip(RoundedCornerShape(44.dp))
                .testTag("enter_jungle_button")
                .semantics {
                    contentDescription = "Let's Adventure with ${character.name}"
                    role = Role.Button
                }
                .clickable(onClick = onEnterJungle)
        )
    }
}
