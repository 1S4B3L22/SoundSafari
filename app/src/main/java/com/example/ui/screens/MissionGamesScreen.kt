package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SafariContent
import com.example.data.WordExample
import com.example.ui.components.BackCircleButton
import com.example.ui.components.SafariChunkyButton
import com.example.ui.components.SpeakerPillButton
import com.example.ui.components.WoodPanelCard
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.CanyonTerracotta
import com.example.ui.theme.CoralBerry
import com.example.ui.theme.LagoonBlue
import com.example.ui.theme.SafariCream
import com.example.ui.theme.SafariGreen
import com.example.ui.theme.SafariGreenDeep
import com.example.ui.theme.SafariSand
import com.example.ui.theme.SunAmber
import com.example.ui.theme.SunGold
import com.example.ui.theme.WoodBrown
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MissionLevelRouterScreen(
    levelId: Int,
    stars: Int = 0,
    coins: Int = 0,
    isAlreadyCompleted: Boolean = false,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlayTap: () -> Unit,
    onPlaySuccess: () -> Unit,
    onPlayTryAgain: () -> Unit,
    onActivityComplete: (Int) -> Unit = {},
    onLevelComplete: (Int, Int, Int) -> Unit
) {
    when (levelId) {
        3 -> SoundMissionStageScreen(
            missionNumber = 1,
            onBack = onBack,
            onSpeak = onSpeak,
            onPlaySuccess = onPlaySuccess,
            onPlayTryAgain = onPlayTryAgain,
            onMissionComplete = { onLevelComplete(3, 3, 10) }
        )
        6 -> RoarAndSayMapScreen(
            stars = stars,
            coins = coins,
            isAlreadyCompleted = isAlreadyCompleted,
            onBack = onBack,
            onSpeak = onSpeak,
            onPlayTap = onPlayTap,
            onPlaySuccess = onPlaySuccess,
            onPlayTryAgain = onPlayTryAgain,
            onActivityComplete = { onActivityComplete(1) },
            onLevelComplete = { onLevelComplete(6, 20, 15) }
        )
        7 -> SoundMatchGame(
            onBack = onBack,
            onSpeak = onSpeak,
            onPlayTap = onPlayTap,
            onPlaySuccess = onPlaySuccess,
            onPlayTryAgain = onPlayTryAgain,
            onComplete = { onLevelComplete(7, 3, 12) }
        )
        8, 10 -> WordBuilderCvcGame(
            levelId = levelId,
            title = if (levelId == 8) "Sound Builder" else "CVC Safari",
            puzzles = if (levelId == 8) SafariContent.cvcPuzzles.take(10) else SafariContent.cvcPuzzles.drop(10).take(5),
            onBack = onBack,
            onSpeak = onSpeak,
            onPlayTap = onPlayTap,
            onPlaySuccess = onPlaySuccess,
            onPlayTryAgain = onPlayTryAgain,
            onComplete = { onLevelComplete(levelId, 3, 15) }
        )
        9 -> WordTrailGame(
            onBack = onBack,
            onSpeak = onSpeak,
            onPlaySuccess = onPlaySuccess,
            onPlayTryAgain = onPlayTryAgain,
            onComplete = { onLevelComplete(9, 3, 15) }
        )
        else -> CvcChallengeGame(
            onBack = onBack,
            onSpeak = onSpeak,
            onPlaySuccess = onPlaySuccess,
            onPlayTryAgain = onPlayTryAgain,
            onComplete = { onLevelComplete(11, 5, 25) }
        )
    }
}

@Composable
private fun SoundMatchGame(
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlayTap: () -> Unit,
    onPlaySuccess: () -> Unit,
    onPlayTryAgain: () -> Unit,
    onComplete: () -> Unit
) {
    val levels = remember {
        listOf(
            listOf(
                "A" to WordExample("Apple", "🍎", 'A'),
                "D" to WordExample("Dog", "🐶", 'D'),
                "F" to WordExample("Fox", "🦊", 'F'),
                "T" to WordExample("Tiger", "🐯", 'T')
            ),
            listOf(
                "B" to WordExample("Banana", "🍌", 'B'),
                "L" to WordExample("Lion", "🦁", 'L'),
                "M" to WordExample("Monkey", "🐒", 'M'),
                "S" to WordExample("Sun", "☀️", 'S')
            ),
            listOf(
                "E" to WordExample("Elephant", "🐘", 'E'),
                "G" to WordExample("Goat", "🐐", 'G'),
                "K" to WordExample("Koala", "🐨", 'K'),
                "P" to WordExample("Parrot", "🦜", 'P')
            ),
            listOf(
                "O" to WordExample("Octopus", "🐙", 'O'),
                "R" to WordExample("Rabbit", "🐰", 'R'),
                "W" to WordExample("Whale", "🐳", 'W'),
                "Z" to WordExample("Zebra", "🦓", 'Z')
            ),
            listOf(
                "C" to WordExample("Cat", "🐱", 'C'),
                "H" to WordExample("Hippo", "🦛", 'H'),
                "I" to WordExample("Iguana", "🦎", 'I'),
                "N" to WordExample("Nest", "🪺", 'N')
            ),
            listOf(
                "J" to WordExample("Jam", "🍓", 'J'),
                "U" to WordExample("Umbrella", "☂️", 'U'),
                "V" to WordExample("Van", "🚐", 'V'),
                "Y" to WordExample("Yarn", "🧶", 'Y')
            ),
            listOf(
                "A" to WordExample("Ant", "🐜", 'A'),
                "B" to WordExample("Bear", "🐻", 'B'),
                "C" to WordExample("Cup", "🥤", 'C'),
                "D" to WordExample("Duck", "🦆", 'D')
            ),
            listOf(
                "E" to WordExample("Egg", "🥚", 'E'),
                "F" to WordExample("Frog", "🐸", 'F'),
                "G" to WordExample("Grapes", "🍇", 'G'),
                "H" to WordExample("Hat", "🎩", 'H')
            ),
            listOf(
                "I" to WordExample("Igloo", "🏠", 'I'),
                "J" to WordExample("Jet", "✈️", 'J'),
                "K" to WordExample("Kite", "🪁", 'K'),
                "L" to WordExample("Leaf", "🍃", 'L')
            ),
            listOf(
                "M" to WordExample("Moon", "🌙", 'M'),
                "N" to WordExample("Net", "🥅", 'N'),
                "O" to WordExample("Owl", "🦉", 'O'),
                "P" to WordExample("Pig", "🐷", 'P')
            ),
            listOf(
                "R" to WordExample("Rhino", "🦏", 'R'),
                "S" to WordExample("Snake", "🐍", 'S'),
                "T" to WordExample("Turtle", "🐢", 'T'),
                "W" to WordExample("Water", "💧", 'W')
            ),
            listOf(
                "B" to WordExample("Ball", "⚽", 'B'),
                "M" to WordExample("Mango", "🥭", 'M'),
                "O" to WordExample("Orange", "🍊", 'O'),
                "S" to WordExample("Star", "⭐", 'S')
            ),
            listOf(
                "C" to WordExample("Car", "🚗", 'C'),
                "K" to WordExample("Key", "🔑", 'K'),
                "L" to WordExample("Lemon", "🍋", 'L'),
                "P" to WordExample("Pear", "🍐", 'P')
            ),
            listOf(
                "D" to WordExample("Drum", "🥁", 'D'),
                "F" to WordExample("Fish", "🐟", 'F'),
                "G" to WordExample("Guitar", "🎸", 'G'),
                "T" to WordExample("Tree", "🌴", 'T')
            ),
            listOf(
                "H" to WordExample("Heart", "❤️", 'H'),
                "N" to WordExample("Nut", "🥜", 'N'),
                "R" to WordExample("Rocket", "🚀", 'R'),
                "U" to WordExample("Unicorn", "🦄", 'U')
            ),
            listOf(
                "A" to WordExample("Alligator", "🐊", 'A'),
                "I" to WordExample("Insect", "🐞", 'I'),
                "V" to WordExample("Violin", "🎻", 'V'),
                "Z" to WordExample("Zipper", "🤐", 'Z')
            ),
            listOf(
                "E" to WordExample("Envelope", "✉️", 'E'),
                "J" to WordExample("Juice", "🧃", 'J'),
                "W" to WordExample("Watch", "⌚", 'W'),
                "Y" to WordExample("Yellow", "💛", 'Y')
            ),
            listOf(
                "B" to WordExample("Bug", "🐝", 'B'),
                "C" to WordExample("Cat", "🐱", 'C'),
                "K" to WordExample("Kangaroo", "🦘", 'K'),
                "V" to WordExample("Volcano", "🌋", 'V')
            ),
            listOf(
                "D" to WordExample("Dog", "🐶", 'D'),
                "F" to WordExample("Fox", "🦊", 'F'),
                "H" to WordExample("Hippo", "🦛", 'H'),
                "R" to WordExample("Rainbow", "🌈", 'R')
            ),
            listOf(
                "L" to WordExample("Lion", "🦁", 'L'),
                "M" to WordExample("Monkey", "🐒", 'M'),
                "P" to WordExample("Parrot", "🦜", 'P'),
                "Z" to WordExample("Zebra", "🦓", 'Z')
            )
        )
    }

    var levelIdx by remember { mutableIntStateOf(0) }
    val pairs = levels[levelIdx]
    val shuffledWords = remember(levelIdx) {
        listOf(pairs[2].second, pairs[0].second, pairs[3].second, pairs[1].second)
    }

    var selectedLetter by remember { mutableStateOf<String?>(null) }
    var matchedLetters by remember { mutableStateOf(setOf<String>()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(levelIdx) {
        onSpeak("Level ${levelIdx + 1}! Tap a letter on the left, then tap its matching picture on the right!")
    }

    MissionShell(
        title = "Sound Match",
        progress = (levelIdx + (matchedLetters.size / pairs.size.toFloat())) / levels.size.toFloat(),
        gradient = listOf(LagoonBlue.copy(alpha = 0.85f), SafariCream),
        onBack = {
            if (levelIdx > 0) {
                levelIdx--
                matchedLetters = emptySet()
                selectedLetter = null
            } else {
                onBack()
            }
        },
        bottomBar = {
            val allMatched = matchedLetters.size == pairs.size
            SafariChunkyButton(
                text = when {
                    !allMatched -> "MATCHED ${matchedLetters.size} OF ${pairs.size}"
                    levelIdx < levels.lastIndex -> "NEXT LEVEL (${levelIdx + 2}/${levels.size})"
                    else -> "ALL MATCHED! FINISH"
                },
                leadingEmoji = "🃏",
                enabled = allMatched,
                testTag = "sound_match_next_button",
                onClick = {
                    onPlaySuccess()
                    if (levelIdx < levels.lastIndex) {
                        levelIdx++
                        matchedLetters = emptySet()
                        selectedLetter = null
                    } else {
                        onComplete()
                    }
                }
            )
        }
    ) {
        WoodPanelCard(modifier = Modifier.fillMaxWidth(), backgroundColor = SafariSand) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Level ${levelIdx + 1} of ${levels.size}",
                    style = MaterialTheme.typography.labelLarge.copy(color = SafariGreenDeep)
                )
                Text(
                    text = "Match Each Letter to Its Friend",
                    style = MaterialTheme.typography.headlineMedium.copy(color = BarkBrown),
                    textAlign = TextAlign.Center
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pairs.forEach { (letter, _) ->
                            val isMatched = matchedLetters.contains(letter)
                            val isSelected = selectedLetter == letter
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable(enabled = !isMatched) {
                                        onPlayTap()
                                        selectedLetter = letter
                                        onSpeak(letter)
                                    },
                                shape = RoundedCornerShape(18.dp),
                                color = when {
                                    isMatched -> Color(0xFFE8F5E9)
                                    isSelected -> SunGold
                                    else -> Color.White
                                },
                                border = BorderStroke(2.5.dp, if (isMatched) SafariGreen else WoodBrown)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(letter, style = MaterialTheme.typography.headlineLarge.copy(color = BarkBrown))
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        shuffledWords.forEach { word ->
                            val letterKey = word.highlightLetter.toString()
                            val isMatched = matchedLetters.contains(letterKey)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable(enabled = !isMatched && selectedLetter != null) {
                                        val picked = selectedLetter ?: return@clickable
                                        if (picked == letterKey) {
                                            matchedLetters = matchedLetters + letterKey
                                            selectedLetter = null
                                            onPlayTap()
                                            onSpeak("Yes! $letterKey is for ${word.word}!")
                                            if (matchedLetters.size == pairs.size) {
                                                scope.launch {
                                                    delay(700)
                                                    onPlaySuccess()
                                                }
                                            }
                                        } else {
                                            onPlayTryAgain()
                                            selectedLetter = null
                                        }
                                    },
                                shape = RoundedCornerShape(18.dp),
                                color = if (isMatched) Color(0xFFE8F5E9) else Color.White,
                                border = BorderStroke(2.5.dp, if (isMatched) SafariGreen else WoodBrown)
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 16.dp, horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(word.emoji, fontSize = 28.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(word.word, style = MaterialTheme.typography.titleMedium.copy(color = BarkBrown))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WordBuilderCvcGame(
    levelId: Int,
    title: String,
    puzzles: List<com.example.data.CvcPuzzle>,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlayTap: () -> Unit,
    onPlaySuccess: () -> Unit,
    onPlayTryAgain: () -> Unit,
    onComplete: () -> Unit
) {
    var puzzleIdx by remember { mutableIntStateOf(0) }
    var builtLetters by remember { mutableStateOf(listOf<Char>()) }
    var solved by remember { mutableStateOf(false) }
    var wrongShake by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val puzzle = puzzles[puzzleIdx]
    val availableTiles = remember(puzzle.word) {
        (puzzle.letters + puzzle.distractors).sorted()
    }

    LaunchedEffect(puzzleIdx) {
        onSpeak("Build the word ${puzzle.word}! ${puzzle.hint}")
    }

    MissionShell(
        title = title,
        progress = (puzzleIdx + 1) / puzzles.size.toFloat(),
        gradient = listOf(CanyonTerracotta.copy(alpha = 0.85f), SafariCream),
        onBack = onBack,
        bottomBar = {
            SafariChunkyButton(
                text = if (puzzleIdx == puzzles.lastIndex) "CHECK & FINISH" else "CHECK WORD",
                leadingEmoji = "🧱",
                enabled = builtLetters.size == 3 && !solved,
                onClick = {
                    val wordAttempt = builtLetters.joinToString("")
                    if (wordAttempt == puzzle.word) {
                        solved = true
                        onPlaySuccess()
                        onSpeak("${puzzle.word}! Great blending!")
                        scope.launch {
                            delay(900)
                            if (puzzleIdx < puzzles.lastIndex) {
                                puzzleIdx++
                                builtLetters = emptyList()
                                solved = false
                            } else {
                                onComplete()
                            }
                        }
                    } else {
                        wrongShake = true
                        onPlayTryAgain()
                        onSpeak("Almost! Try spelling ${puzzle.word} again.")
                        scope.launch {
                            delay(800)
                            wrongShake = false
                            builtLetters = emptyList()
                        }
                    }
                }
            )
        }
    ) {
        WoodPanelCard(modifier = Modifier.fillMaxWidth(), backgroundColor = SafariSand) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Level ${puzzleIdx + 1} of ${puzzles.size}",
                    style = MaterialTheme.typography.labelLarge.copy(color = CanyonTerracotta)
                )
                Text(puzzle.emoji, fontSize = 68.sp)
                Text(
                    text = puzzle.hint,
                    style = MaterialTheme.typography.titleMedium.copy(color = BarkBrown),
                    textAlign = TextAlign.Center
                )
                SpeakerPillButton(
                    label = "Hear Word",
                    onClick = { onSpeak(puzzle.word) }
                )

                // Word Slots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (slot in 0 until 3) {
                        val charInSlot = builtLetters.getOrNull(slot)
                        Surface(
                            modifier = Modifier.size(64.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = when {
                                solved -> Color(0xFFE8F5E9)
                                wrongShake -> Color(0xFFFFEBEE)
                                else -> Color.White
                            },
                            border = BorderStroke(
                                3.dp,
                                when {
                                    solved -> SafariGreen
                                    wrongShake -> CoralBerry
                                    else -> WoodBrown
                                }
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = charInSlot?.toString() ?: "_",
                                    style = MaterialTheme.typography.displayMedium.copy(color = BarkBrown)
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = {
                            if (builtLetters.isNotEmpty() && !solved) {
                                builtLetters = builtLetters.dropLast(1)
                            }
                        }
                    ) {
                        Icon(Icons.Rounded.Backspace, contentDescription = "Remove last letter", tint = BarkBrown)
                    }
                }

                // Letter Tiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableTiles.forEach { letter ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = builtLetters.size < 3 && !solved) {
                                    onPlayTap()
                                    onSpeak(letter.toString())
                                    builtLetters = builtLetters + letter
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = SunGold,
                            border = BorderStroke(2.5.dp, WoodBrown),
                            shadowElevation = 3.dp
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = letter.toString(),
                                    style = MaterialTheme.typography.headlineMedium.copy(color = BarkBrown)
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
private fun WordTrailGame(
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlaySuccess: () -> Unit,
    onPlayTryAgain: () -> Unit,
    onComplete: () -> Unit
) {
    val steps = remember {
        listOf(
            "CAT" to listOf("CAT", "DOG", "BUS"),
            "SUN" to listOf("MAP", "SUN", "HAT"),
            "PIG" to listOf("FOX", "BED", "PIG"),
            "HAT" to listOf("HAT", "PEN", "BUG"),
            "BOX" to listOf("NET", "BOX", "CUP")
        )
    }
    var stepIdx by remember { mutableIntStateOf(0) }
    var wrongWord by remember { mutableStateOf<String?>(null) }
    var hopDone by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val (targetWord, stones) = steps[stepIdx]

    LaunchedEffect(stepIdx) {
        onSpeak("Hop onto the stone that says $targetWord!")
    }

    MissionShell(
        title = "Word Trail",
        progress = (stepIdx + 1) / steps.size.toFloat(),
        gradient = listOf(SafariGreen.copy(alpha = 0.85f), SafariCream),
        onBack = onBack,
        bottomBar = {}
    ) {
        WoodPanelCard(modifier = Modifier.fillMaxWidth(), backgroundColor = SafariSand) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "River Step ${stepIdx + 1} of ${steps.size}",
                    style = MaterialTheme.typography.labelLarge.copy(color = SafariGreenDeep)
                )
                Text(
                    text = "Hop on the stone for: $targetWord",
                    style = MaterialTheme.typography.headlineMedium.copy(color = BarkBrown),
                    textAlign = TextAlign.Center
                )
                SpeakerPillButton(
                    label = "Hear Word",
                    onClick = { onSpeak(targetWord) }
                )

                stones.forEach { word ->
                    val isTarget = word == targetWord
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(enabled = !hopDone) {
                                onSpeak(word)
                                if (isTarget) {
                                    hopDone = true
                                    onPlaySuccess()
                                    scope.launch {
                                        delay(850)
                                        if (stepIdx < steps.lastIndex) {
                                            stepIdx++
                                            hopDone = false
                                            wrongWord = null
                                        } else {
                                            onComplete()
                                        }
                                    }
                                } else {
                                    wrongWord = word
                                    onPlayTryAgain()
                                    scope.launch {
                                        delay(700)
                                        wrongWord = null
                                    }
                                }
                            },
                        shape = RoundedCornerShape(24.dp),
                        color = when {
                            hopDone && isTarget -> Color(0xFFE8F5E9)
                            wrongWord == word -> Color(0xFFFFEBEE)
                            else -> Color.White
                        },
                        border = BorderStroke(
                            3.dp,
                            when {
                                hopDone && isTarget -> SafariGreen
                                wrongWord == word -> CoralBerry
                                else -> WoodBrown
                            }
                        )
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "🐾 $word",
                                style = MaterialTheme.typography.headlineMedium.copy(color = BarkBrown)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CvcChallengeGame(
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlaySuccess: () -> Unit,
    onPlayTryAgain: () -> Unit,
    onComplete: () -> Unit
) {
    val puzzles = remember { SafariContent.cvcPuzzles.take(10) }
    var roundIdx by remember { mutableIntStateOf(0) }
    var selectedWord by remember { mutableStateOf<String?>(null) }
    var evaluated by remember { mutableStateOf(false) }
    var isCorrect by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val current = puzzles[roundIdx]
    val options = remember(roundIdx) {
        val others = listOf(
            puzzles[(roundIdx + 2) % puzzles.size].word,
            puzzles[(roundIdx + 5) % puzzles.size].word
        )
        (listOf(current.word) + others).sorted()
    }

    LaunchedEffect(roundIdx) {
        onSpeak("Final Challenge! Which word matches ${current.hint}?")
    }

    MissionShell(
        title = "CVC Challenge",
        progress = (roundIdx + 1) / puzzles.size.toFloat(),
        gradient = listOf(CoralBerry.copy(alpha = 0.85f), SafariCream),
        onBack = onBack,
        bottomBar = {
            SafariChunkyButton(
                text = if (roundIdx == puzzles.lastIndex) "CLAIM CHAMPION TROPHY" else "NEXT CHALLENGE",
                leadingEmoji = "🏆",
                enabled = selectedWord != null && !evaluated,
                onClick = {
                    val chosen = selectedWord ?: return@SafariChunkyButton
                    evaluated = true
                    isCorrect = chosen == current.word
                    if (isCorrect) {
                        onPlaySuccess()
                        scope.launch {
                            delay(850)
                            if (roundIdx < puzzles.lastIndex) {
                                roundIdx++
                                selectedWord = null
                                evaluated = false
                                isCorrect = false
                            } else {
                                onComplete()
                            }
                        }
                    } else {
                        onPlayTryAgain()
                        scope.launch {
                            delay(1000)
                            evaluated = false
                            selectedWord = null
                        }
                    }
                }
            )
        }
    ) {
        WoodPanelCard(modifier = Modifier.fillMaxWidth(), backgroundColor = SafariSand) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Champion Round ${roundIdx + 1} of ${puzzles.size}",
                    style = MaterialTheme.typography.labelLarge.copy(color = CoralBerry)
                )
                Text(current.emoji, fontSize = 70.sp)
                Text(
                    text = current.hint,
                    style = MaterialTheme.typography.titleLarge.copy(color = BarkBrown),
                    textAlign = TextAlign.Center
                )
                SpeakerPillButton(
                    label = "Hear Word",
                    onClick = { onSpeak(current.word) },
                    accentColor = CoralBerry
                )

                options.forEach { word ->
                    val isSel = selectedWord == word
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(enabled = !evaluated) {
                                selectedWord = word
                                onSpeak(word)
                            },
                        shape = RoundedCornerShape(20.dp),
                        color = when {
                            evaluated && isSel && isCorrect -> Color(0xFFE8F5E9)
                            evaluated && isSel && !isCorrect -> Color(0xFFFFEBEE)
                            isSel -> Color(0xFFFFF8E1)
                            else -> Color.White
                        },
                        border = BorderStroke(
                            if (isSel) 3.dp else 2.dp,
                            when {
                                evaluated && isSel && isCorrect -> SafariGreen
                                evaluated && isSel && !isCorrect -> CoralBerry
                                isSel -> SunAmber
                                else -> WoodBrown
                            }
                        )
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = word,
                                style = MaterialTheme.typography.headlineMedium.copy(color = BarkBrown)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MissionShell(
    title: String,
    progress: Float,
    gradient: List<Color>,
    onBack: () -> Unit,
    bottomBar: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(gradient))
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
                        BackCircleButton(onClick = onBack)
                        WoodPanelCard(backgroundColor = SafariSand) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.headlineMedium.copy(color = BarkBrown),
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                            )
                        }
                        Spacer(modifier = Modifier.size(48.dp))
                    }

                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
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
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    content()
                }

                bottomBar()
            }
        }
    }
}
