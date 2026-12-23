package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.CanyonTerracotta
import com.example.ui.theme.CharEllieBg
import com.example.ui.theme.CharLumiBg
import com.example.ui.theme.CharMomoBg
import com.example.ui.theme.CharRioBg
import com.example.ui.theme.CharSaffiBg
import com.example.ui.theme.CharShawnBg
import com.example.ui.theme.CoralBerry
import com.example.ui.theme.LagoonBlue
import com.example.ui.theme.SafariGreen
import com.example.ui.theme.SunAmber

enum class AppLanguage(val displayName: String, val greetingWord: String, val greatJobWord: String) {
    ENGLISH("English", "Hi", "Great job!"),
    BISAYA("Bisaya", "Kumusta", "Maayo kaayo!"),
    TAGALOG("Tagalog", "Kamusta", "Magaling!")
}

data class ExplorerCharacter(
    val id: Int,
    val name: String,
    val emoji: String,
    @DrawableRes val avatarRes: Int,
    @DrawableRes val introRes: Int,
    val role: String,
    val greeting: String,
    val dialogue1: String,
    val dialogue2: String,
    val bgColor: Color
)

data class WordExample(
    val word: String,
    val emoji: String,
    val highlightLetter: Char
)

data class LetterLesson(
    val letter: String,
    val isVowel: Boolean,
    val phoneticSymbol: String,
    val spokenSound: String,
    val soundDescription: String,
    val anchorWord: String,
    val anchorEmoji: String,
    val examples: List<WordExample>,
    val quizPrompt: String,
    val quizChoices: List<WordExample>,
    val correctQuizIndex: Int
)

data class SafariLevel(
    val id: Int,
    val title: String,
    val subtitle: String,
    val regionName: String,
    val emoji: String,
    val accentColor: Color
)

data class ListeningStage(
    val title: String,
    val instruction: String,
    val targetWord: String,
    val items: List<WordExample>,
    val correctIndex: Int
)

data class SoundHuntTarget(
    val prompt: String,
    val spokenHint: String,
    val items: List<WordExample>,
    val correctIndex: Int
)

data class CvcPuzzle(
    val word: String,
    val emoji: String,
    val hint: String,
    val letters: List<Char>,
    val distractors: List<Char>
)

data class SafariBadge(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val isUnlocked: Boolean
)

object SafariContent {

    val characters: List<ExplorerCharacter> = listOf(
        ExplorerCharacter(
            id = 0,
            name = "Saffi",
            emoji = "👧🏻",
            avatarRes = R.drawable.img_avatar_saffi,
            introRes = R.drawable.img_intro_saffi,
            role = "Safari Explorer",
            greeting = "Let's Play!",
            dialogue1 = "I'm your safari explorer!",
            dialogue2 = "Are you ready to explore the jungle with me?",
            bgColor = CharSaffiBg
        ),
        ExplorerCharacter(
            id = 1,
            name = "Shawn",
            emoji = "👦🏻",
            avatarRes = R.drawable.img_avatar_shawn,
            introRes = R.drawable.img_intro_shawn,
            role = "Jungle Scout",
            greeting = "Let's Explore!",
            dialogue1 = "Let's explore the jungle together!",
            dialogue2 = "Are you ready to discover amazing sounds and words with me?",
            bgColor = CharShawnBg
        ),
        ExplorerCharacter(
            id = 2,
            name = "Momo",
            emoji = "🐵",
            avatarRes = R.drawable.img_avatar_momo,
            introRes = R.drawable.img_intro_momo,
            role = "Sound Guide",
            greeting = "Let's Learn!",
            dialogue1 = "I'm so excited to explore with you!",
            dialogue2 = "Let's learn new sounds and amazing words together!",
            bgColor = CharMomoBg
        ),
        ExplorerCharacter(
            id = 3,
            name = "Lumi",
            emoji = "🦁",
            avatarRes = R.drawable.img_avatar_lumi,
            introRes = R.drawable.img_intro_lumi,
            role = "Reading Guide",
            greeting = "Let's Read!",
            dialogue1 = "I'll help you discover amazing sounds and words!",
            dialogue2 = "Are you ready to explore the jungle with me?",
            bgColor = CharLumiBg
        ),
        ExplorerCharacter(
            id = 4,
            name = "Ellie",
            emoji = "🐘",
            avatarRes = R.drawable.img_avatar_ellie,
            introRes = R.drawable.img_intro_ellie,
            role = "Word Builder",
            greeting = "Let's Build!",
            dialogue1 = "Let's Explore!",
            dialogue2 = "Discover new words together!",
            bgColor = CharEllieBg
        ),
        ExplorerCharacter(
            id = 5,
            name = "Rio",
            emoji = "🦜",
            avatarRes = R.drawable.img_avatar_rio,
            introRes = R.drawable.img_intro_rio,
            role = "Listening Guide",
            greeting = "Let's Listen!",
            dialogue1 = "Are you ready to explore with me?",
            dialogue2 = "Let's discover something new!",
            bgColor = CharRioBg
        )
    )

    val vowels: List<LetterLesson> = listOf(
        LetterLesson(
            letter = "A",
            isVowel = true,
            phoneticSymbol = "/æ/",
            spokenSound = "ah, apple",
            soundDescription = "Open your mouth wide and say 'ah' like Apple!",
            anchorWord = "Apple",
            anchorEmoji = "🍎",
            examples = listOf(
                WordExample("Apple", "🍎", 'A'),
                WordExample("Ant", "🐜", 'A'),
                WordExample("Alligator", "🐊", 'A')
            ),
            quizPrompt = "Tap the picture that starts with A!",
            quizChoices = listOf(
                WordExample("Apple", "🍎", 'A'),
                WordExample("Ball", "⚽", 'B'),
                WordExample("Sun", "☀️", 'S')
            ),
            correctQuizIndex = 0
        ),
        LetterLesson(
            letter = "E",
            isVowel = true,
            phoneticSymbol = "/ɛ/",
            spokenSound = "eh, elephant",
            soundDescription = "Smile slightly and say 'eh' like Elephant!",
            anchorWord = "Elephant",
            anchorEmoji = "🐘",
            examples = listOf(
                WordExample("Elephant", "🐘", 'E'),
                WordExample("Egg", "🥚", 'E'),
                WordExample("Envelope", "✉️", 'E')
            ),
            quizPrompt = "Tap the picture that starts with E!",
            quizChoices = listOf(
                WordExample("Moon", "🌙", 'M'),
                WordExample("Cat", "🐱", 'C'),
                WordExample("Elephant", "🐘", 'E')
            ),
            correctQuizIndex = 2
        ),
        LetterLesson(
            letter = "I",
            isVowel = true,
            phoneticSymbol = "/ɪ/",
            spokenSound = "ih, iguana",
            soundDescription = "Make a quick short 'ih' sound like Iguana!",
            anchorWord = "Iguana",
            anchorEmoji = "🦎",
            examples = listOf(
                WordExample("Iguana", "🦎", 'I'),
                WordExample("Igloo", "🏠", 'I'),
                WordExample("Insect", "🐞", 'I')
            ),
            quizPrompt = "Tap the picture that starts with I!",
            quizChoices = listOf(
                WordExample("Iguana", "🦎", 'I'),
                WordExample("Banana", "🍌", 'B'),
                WordExample("Lion", "🦁", 'L')
            ),
            correctQuizIndex = 0
        ),
        LetterLesson(
            letter = "O",
            isVowel = true,
            phoneticSymbol = "/ɒ/",
            spokenSound = "aw, octopus",
            soundDescription = "Round your lips into an O and say 'aw' like Octopus!",
            anchorWord = "Octopus",
            anchorEmoji = "🐙",
            examples = listOf(
                WordExample("Octopus", "🐙", 'O'),
                WordExample("Orange", "🍊", 'O'),
                WordExample("Owl", "🦉", 'O')
            ),
            quizPrompt = "Tap the picture that starts with O!",
            quizChoices = listOf(
                WordExample("Octopus", "🐙", 'O'),
                WordExample("Tree", "🌴", 'T'),
                WordExample("Dog", "🐶", 'D')
            ),
            correctQuizIndex = 0
        ),
        LetterLesson(
            letter = "U",
            isVowel = true,
            phoneticSymbol = "/ʌ/",
            spokenSound = "uh, umbrella",
            soundDescription = "Relax and say 'uh' like Umbrella!",
            anchorWord = "Umbrella",
            anchorEmoji = "☂️",
            examples = listOf(
                WordExample("Umbrella", "☂️", 'U'),
                WordExample("Up", "⬆️", 'U'),
                WordExample("Unicorn", "🦄", 'U')
            ),
            quizPrompt = "Tap the picture that starts with U!",
            quizChoices = listOf(
                WordExample("Umbrella", "☂️", 'U'),
                WordExample("Fish", "🐟", 'F'),
                WordExample("Apple", "🍎", 'A')
            ),
            correctQuizIndex = 0
        )
    )

    val consonants: List<LetterLesson> = listOf(
        consonant("B", "/b/", "buh, ball", "Press both lips together and pop 'buh'!", "Ball", "⚽",
            listOf(WordExample("Ball", "⚽", 'B'), WordExample("Banana", "🍌", 'B'), WordExample("Bear", "🐻", 'B')),
            WordExample("Sun", "☀️", 'S'), WordExample("Moon", "🌙", 'M')
        ),
        consonant("C", "/k/", "kuh, cat", "Tap the back of your tongue to say 'kuh'!", "Cat", "🐱",
            listOf(WordExample("Cat", "🐱", 'C'), WordExample("Cup", "🥤", 'C'), WordExample("Car", "🚗", 'C')),
            WordExample("Dog", "🐶", 'D'), WordExample("Egg", "🥚", 'E')
        ),
        consonant("D", "/d/", "duh, dog", "Tap your tongue behind your teeth and say 'duh'!", "Dog", "🐶",
            listOf(WordExample("Dog", "🐶", 'D'), WordExample("Duck", "🦆", 'D'), WordExample("Drum", "🥁", 'D')),
            WordExample("Apple", "🍎", 'A'), WordExample("Frog", "🐸", 'F')
        ),
        consonant("F", "/f/", "fff, fox", "Gently blow air over your bottom lip: 'fff'!", "Fox", "🦊",
            listOf(WordExample("Fox", "🦊", 'F'), WordExample("Fish", "🐟", 'F'), WordExample("Frog", "🐸", 'F')),
            WordExample("Bear", "🐻", 'B'), WordExample("Hat", "🎩", 'H')
        ),
        consonant("G", "/g/", "guh, goat", "Make a strong 'guh' sound in your throat!", "Goat", "🐐",
            listOf(WordExample("Goat", "🐐", 'G'), WordExample("Grapes", "🍇", 'G'), WordExample("Guitar", "🎸", 'G')),
            WordExample("Lion", "🦁", 'L'), WordExample("Ant", "🐜", 'A')
        ),
        consonant("H", "/h/", "hhh, hippo", "Breathe out a soft warm 'hhh' sound!", "Hippo", "🦛",
            listOf(WordExample("Hippo", "🦛", 'H'), WordExample("Hat", "🎩", 'H'), WordExample("Heart", "❤️", 'H')),
            WordExample("Kite", "🪁", 'K'), WordExample("Owl", "🦉", 'O')
        ),
        consonant("J", "/dʒ/", "juh, jam", "Bounce your voice cleanly with 'juh'!", "Jam", "🍓",
            listOf(WordExample("Jam", "🍓", 'J'), WordExample("Jet", "✈️", 'J'), WordExample("Juice", "🧃", 'J')),
            WordExample("Cat", "🐱", 'C'), WordExample("Pig", "🐷", 'P')
        ),
        consonant("K", "/k/", "kuh, kangaroo", "Crisp and light 'kuh' like Kangaroo!", "Kangaroo", "🦘",
            listOf(WordExample("Kangaroo", "🦘", 'K'), WordExample("Kite", "🪁", 'K'), WordExample("Key", "🔑", 'K')),
            WordExample("Monkey", "🐒", 'M'), WordExample("Sun", "☀️", 'S')
        ),
        consonant("L", "/l/", "lll, lion", "Touch the roof of your mouth with your tongue: 'lll'!", "Lion", "🦁",
            listOf(WordExample("Lion", "🦁", 'L'), WordExample("Leaf", "🍃", 'L'), WordExample("Lemon", "🍋", 'L')),
            WordExample("Bear", "🐻", 'B'), WordExample("Egg", "🥚", 'E')
        ),
        consonant("M", "/m/", "mmm, monkey", "Hum with your lips closed: 'mmm'!", "Monkey", "🐒",
            listOf(WordExample("Monkey", "🐒", 'M'), WordExample("Moon", "🌙", 'M'), WordExample("Mango", "🥭", 'M')),
            WordExample("Duck", "🦆", 'D'), WordExample("Zebra", "🦓", 'Z')
        ),
        consonant("N", "/n/", "nnn, nest", "Hum gently with your tongue up: 'nnn'!", "Nest", "🪺",
            listOf(WordExample("Nest", "🪺", 'N'), WordExample("Nut", "🥜", 'N'), WordExample("Net", "🥅", 'N')),
            WordExample("Fox", "🦊", 'F'), WordExample("Orange", "🍊", 'O')
        ),
        consonant("P", "/p/", "puh, parrot", "Pop a puff of air from your lips: 'puh'!", "Parrot", "🦜",
            listOf(WordExample("Parrot", "🦜", 'P'), WordExample("Pig", "🐷", 'P'), WordExample("Pear", "🍐", 'P')),
            WordExample("Tiger", "🐯", 'T'), WordExample("Ant", "🐜", 'A')
        ),
        consonant("R", "/r/", "rrr, rhino", "Curl your tongue back and roar 'rrr'!", "Rhino", "🦏",
            listOf(WordExample("Rhino", "🦏", 'R'), WordExample("Rainbow", "🌈", 'R'), WordExample("Rocket", "🚀", 'R')),
            WordExample("Whale", "🐳", 'W'), WordExample("Cup", "🥤", 'C')
        ),
        consonant("S", "/s/", "sss, sun", "Hiss like a friendly jungle snake: 'sss'!", "Sun", "☀️",
            listOf(WordExample("Sun", "☀️", 'S'), WordExample("Snake", "🐍", 'S'), WordExample("Star", "⭐", 'S')),
            WordExample("Ball", "⚽", 'B'), WordExample("Goat", "🐐", 'G')
        ),
        consonant("T", "/t/", "tuh, tiger", "Quick tip-of-tongue tap: 'tuh'!", "Tiger", "🐯",
            listOf(WordExample("Tiger", "🐯", 'T'), WordExample("Tree", "🌴", 'T'), WordExample("Turtle", "🐢", 'T')),
            WordExample("Monkey", "🐒", 'M'), WordExample("Igloo", "🏠", 'I')
        ),
        consonant("V", "/v/", "vvv, van", "Buzz your bottom lip like a bee: 'vvv'!", "Van", "🚐",
            listOf(WordExample("Van", "🚐", 'V'), WordExample("Violin", "🎻", 'V'), WordExample("Volcano", "🌋", 'V')),
            WordExample("Hat", "🎩", 'H'), WordExample("Lemon", "🍋", 'L')
        ),
        consonant("W", "/w/", "wuh, whale", "Round your lips small and glide 'wuh'!", "Whale", "🐳",
            listOf(WordExample("Whale", "🐳", 'W'), WordExample("Water", "💧", 'W'), WordExample("Watch", "⌚", 'W')),
            WordExample("Parrot", "🦜", 'P'), WordExample("Apple", "🍎", 'A')
        ),
        consonant("Y", "/j/", "yuh, yarn", "Say a bright happy 'yuh' sound!", "Yarn", "🧶",
            listOf(WordExample("Yarn", "🧶", 'Y'), WordExample("Yawn", "🥱", 'Y'), WordExample("Yellow", "💛", 'Y')),
            WordExample("Rhino", "🦏", 'R'), WordExample("Duck", "🦆", 'D')
        ),
        consonant("Z", "/z/", "zzz, zebra", "Buzz like a sleepy zebra: 'zzz'!", "Zebra", "🦓",
            listOf(WordExample("Zebra", "🦓", 'Z'), WordExample("Zipper", "🤐", 'Z'), WordExample("Zoo", "🦁", 'Z')),
            WordExample("Turtle", "🐢", 'T'), WordExample("Banana", "🍌", 'B')
        )
    )

    private fun consonant(
        letter: String,
        phonetic: String,
        spoken: String,
        desc: String,
        anchorWord: String,
        anchorEmoji: String,
        examples: List<WordExample>,
        distractor1: WordExample,
        distractor2: WordExample
    ): LetterLesson {
        return LetterLesson(
            letter = letter,
            isVowel = false,
            phoneticSymbol = phonetic,
            spokenSound = spoken,
            soundDescription = desc,
            anchorWord = anchorWord,
            anchorEmoji = anchorEmoji,
            examples = examples,
            quizPrompt = "Which picture starts with $letter?",
            quizChoices = listOf(examples.first(), distractor1, distractor2),
            correctQuizIndex = 0
        )
    }

    val safariLevels: List<SafariLevel> = listOf(
        SafariLevel(1, "Vowel Valley", "Master A, E, I, O, U sounds", "Emerald Valley", "🍎", SafariGreen),
        SafariLevel(2, "Consonant Canyon", "Explore 19 consonant sounds", "Sandstone Canyon", "🦁", CanyonTerracotta),
        SafariLevel(3, "Sound Mission", "Match spoken sounds to pictures", "Jungle Crossing", "🎯", SunAmber),
        SafariLevel(4, "Listening Lagoon", "Tap & hear jungle favorites", "Sparkling Lagoon", "🏝️", LagoonBlue),
        SafariLevel(5, "Sound Hunt", "Find the hidden jungle sound", "Palm Clearing", "🔎", SafariGreen),
        SafariLevel(6, "Roar & Say", "Echo phonics aloud with Lumi", "Lion Rock", "📣", CoralBerry),
        SafariLevel(7, "Sound Match", "Pair letters with jungle friends", "Bamboo Grove", "🃏", LagoonBlue),
        SafariLevel(8, "Sound Builder", "Snap letter tiles into words", "Elephant Workshop", "🧱", CanyonTerracotta),
        SafariLevel(9, "Word Trail", "Hop across the word river", "Stepping Stones", "🐾", SafariGreen),
        SafariLevel(10, "CVC Safari", "Blend 3-letter safari words", "Golden Savanna", "🦓", SunAmber),
        SafariLevel(11, "CVC Challenge", "Final champion reading quest", "Summit Peak", "🏆", CoralBerry)
    )

    val listeningStages: List<ListeningStage> = listOf(
        ListeningStage(
            title = "Activity 1 of 4",
            instruction = "Listen to the clue, then tap the matching picture!",
            targetWord = "Monkey",
            items = listOf(
                WordExample("Monkey", "🐒", 'M'),
                WordExample("Moon", "🌙", 'M'),
                WordExample("Sun", "☀️", 'S')
            ),
            correctIndex = 0
        ),
        ListeningStage(
            title = "Activity 2 of 4",
            instruction = "Listen closely and tap the matching picture!",
            targetWord = "Banana",
            items = listOf(
                WordExample("Ball", "⚽", 'B'),
                WordExample("Banana", "🍌", 'B'),
                WordExample("Monkey", "🐒", 'M')
            ),
            correctIndex = 1
        ),
        ListeningStage(
            title = "Activity 3 of 4",
            instruction = "Listen carefully and find the right picture!",
            targetWord = "Sun",
            items = listOf(
                WordExample("Sun", "☀️", 'S'),
                WordExample("Monkey", "🐒", 'M'),
                WordExample("Ball", "⚽", 'B')
            ),
            correctIndex = 0
        ),
        ListeningStage(
            title = "Activity 4 of 4",
            instruction = "Listen to the final clue to finish!",
            targetWord = "Moon",
            items = listOf(
                WordExample("Moon", "🌙", 'M'),
                WordExample("Monkey", "🐒", 'M')
            ),
            correctIndex = 0
        )
    )

    val soundHuntTargets: List<SoundHuntTarget> = listOf(
        SoundHuntTarget(
            prompt = "Find what starts with /m/ — Monkey!",
            spokenHint = "Find the monkey! mmm, monkey!",
            items = listOf(
                WordExample("Banana", "🍌", 'B'),
                WordExample("Monkey", "🐒", 'M'),
                WordExample("Sun", "☀️", 'S'),
                WordExample("Lion", "🦁", 'L')
            ),
            correctIndex = 1
        ),
        SoundHuntTarget(
            prompt = "Find what starts with /l/ — Lion!",
            spokenHint = "Find the lion! lll, lion!",
            items = listOf(
                WordExample("Apple", "🍎", 'A'),
                WordExample("Frog", "🐸", 'F'),
                WordExample("Lion", "🦁", 'L'),
                WordExample("Zebra", "🦓", 'Z')
            ),
            correctIndex = 2
        ),
        SoundHuntTarget(
            prompt = "Find what starts with /s/ — Sun!",
            spokenHint = "Find the sun! sss, sun!",
            items = listOf(
                WordExample("Sun", "☀️", 'S'),
                WordExample("Elephant", "🐘", 'E'),
                WordExample("Parrot", "🦜", 'P'),
                WordExample("Ball", "⚽", 'B')
            ),
            correctIndex = 0
        ),
        SoundHuntTarget(
            prompt = "Find what starts with /b/ — Banana!",
            spokenHint = "Find the banana! buh, banana!",
            items = listOf(
                WordExample("Tiger", "🐯", 'T'),
                WordExample("Dog", "🐶", 'D'),
                WordExample("Mango", "🥭", 'M'),
                WordExample("Banana", "🍌", 'B')
            ),
            correctIndex = 3
        ),
        SoundHuntTarget(
            prompt = "Find what starts with /f/ — Frog!",
            spokenHint = "Find the frog! fff, frog!",
            items = listOf(
                WordExample("Frog", "🐸", 'F'),
                WordExample("Owl", "🦉", 'O'),
                WordExample("Koala", "🐨", 'K'),
                WordExample("Whale", "🐳", 'W')
            ),
            correctIndex = 0
        ),
        SoundHuntTarget(
            prompt = "Find what starts with /t/ — Tiger!",
            spokenHint = "Find the tiger! tuh, tiger!",
            items = listOf(
                WordExample("Bear", "🐻", 'B'),
                WordExample("Tiger", "🐯", 'T'),
                WordExample("Duck", "🦆", 'D'),
                WordExample("Apple", "🍎", 'A')
            ),
            correctIndex = 1
        ),
        SoundHuntTarget(
            prompt = "Find what starts with /p/ — Parrot!",
            spokenHint = "Find the parrot! puh, parrot!",
            items = listOf(
                WordExample("Zebra", "🦓", 'Z'),
                WordExample("Moon", "🌙", 'M'),
                WordExample("Parrot", "🦜", 'P'),
                WordExample("Goat", "🐐", 'G')
            ),
            correctIndex = 2
        ),
        SoundHuntTarget(
            prompt = "Find what starts with /d/ — Duck!",
            spokenHint = "Find the duck! duh, duck!",
            items = listOf(
                WordExample("Car", "🚗", 'C'),
                WordExample("Leaf", "🍃", 'L'),
                WordExample("Sun", "☀️", 'S'),
                WordExample("Duck", "🦆", 'D')
            ),
            correctIndex = 3
        ),
        SoundHuntTarget(
            prompt = "Find what starts with /k/ — Koala!",
            spokenHint = "Find the koala! kuh, koala!",
            items = listOf(
                WordExample("Koala", "🐨", 'K'),
                WordExample("Hippo", "🦛", 'H'),
                WordExample("Pig", "🐷", 'P'),
                WordExample("Fish", "🐟", 'F')
            ),
            correctIndex = 0
        ),
        SoundHuntTarget(
            prompt = "Find what starts with /w/ — Whale!",
            spokenHint = "Find the whale! wuh, whale!",
            items = listOf(
                WordExample("Elephant", "🐘", 'E'),
                WordExample("Whale", "🐳", 'W'),
                WordExample("Hat", "🎩", 'H'),
                WordExample("Rabbit", "🐰", 'R')
            ),
            correctIndex = 1
        ),
        SoundHuntTarget(
            prompt = "Find what starts with /z/ — Zebra!",
            spokenHint = "Find the zebra! zzz, zebra!",
            items = listOf(
                WordExample("Turtle", "🐢", 'T'),
                WordExample("Mango", "🥭", 'M'),
                WordExample("Zebra", "🦓", 'Z'),
                WordExample("Lion", "🦁", 'L')
            ),
            correctIndex = 2
        ),
        SoundHuntTarget(
            prompt = "Find what starts with /g/ — Goat!",
            spokenHint = "Find the goat! guh, goat!",
            items = listOf(
                WordExample("Goat", "🐐", 'G'),
                WordExample("Apple", "🍎", 'A'),
                WordExample("Sun", "☀️", 'S'),
                WordExample("Duck", "🦆", 'D')
            ),
            correctIndex = 0
        ),
        SoundHuntTarget(
            prompt = "Find what starts with /h/ — Hippo!",
            spokenHint = "Find the hippo! hhh, hippo!",
            items = listOf(
                WordExample("Cat", "🐱", 'C'),
                WordExample("Hippo", "🦛", 'H'),
                WordExample("Ball", "⚽", 'B'),
                WordExample("Owl", "🦉", 'O')
            ),
            correctIndex = 1
        ),
        SoundHuntTarget(
            prompt = "Find what starts with /r/ — Rabbit!",
            spokenHint = "Find the rabbit! rrr, rabbit!",
            items = listOf(
                WordExample("Fish", "🐟", 'F'),
                WordExample("Bear", "🐻", 'B'),
                WordExample("Monkey", "🐒", 'M'),
                WordExample("Rabbit", "🐰", 'R')
            ),
            correctIndex = 3
        ),
        SoundHuntTarget(
            prompt = "Find what starts with /j/ — Jam!",
            spokenHint = "Find the jam! juh, jam!",
            items = listOf(
                WordExample("Tree", "🌴", 'T'),
                WordExample("Jam", "🍓", 'J'),
                WordExample("Kite", "🪁", 'K'),
                WordExample("Pig", "🐷", 'P')
            ),
            correctIndex = 1
        ),
        SoundHuntTarget(
            prompt = "Find what starts with /n/ — Nest!",
            spokenHint = "Find the nest! nnn, nest!",
            items = listOf(
                WordExample("Nest", "🪺", 'N'),
                WordExample("Dog", "🐶", 'D'),
                WordExample("Lemon", "🍋", 'L'),
                WordExample("Van", "🚐", 'V')
            ),
            correctIndex = 0
        ),
        SoundHuntTarget(
            prompt = "Find what starts with /v/ — Van!",
            spokenHint = "Find the van! vvv, van!",
            items = listOf(
                WordExample("Hat", "🎩", 'H'),
                WordExample("Elephant", "🐘", 'E'),
                WordExample("Van", "🚐", 'V'),
                WordExample("Snake", "🐍", 'S')
            ),
            correctIndex = 2
        ),
        SoundHuntTarget(
            prompt = "Find what starts with /a/ — Apple!",
            spokenHint = "Find the apple! ah, apple!",
            items = listOf(
                WordExample("Whale", "🐳", 'W'),
                WordExample("Tiger", "🐯", 'T'),
                WordExample("Goat", "🐐", 'G'),
                WordExample("Apple", "🍎", 'A')
            ),
            correctIndex = 3
        ),
        SoundHuntTarget(
            prompt = "Find what starts with /o/ — Octopus!",
            spokenHint = "Find the octopus! aw, octopus!",
            items = listOf(
                WordExample("Octopus", "🐙", 'O'),
                WordExample("Banana", "🍌", 'B'),
                WordExample("Frog", "🐸", 'F'),
                WordExample("Zebra", "🦓", 'Z')
            ),
            correctIndex = 0
        ),
        SoundHuntTarget(
            prompt = "Find what starts with /e/ — Elephant!",
            spokenHint = "Find the elephant! eh, elephant!",
            items = listOf(
                WordExample("Parrot", "🦜", 'P'),
                WordExample("Elephant", "🐘", 'E'),
                WordExample("Car", "🚗", 'C'),
                WordExample("Moon", "🌙", 'M')
            ),
            correctIndex = 1
        )
    )

    val cvcPuzzles: List<CvcPuzzle> = listOf(
        CvcPuzzle("CAT", "🐱", "A furry friend that says meow", listOf('C', 'A', 'T'), listOf('B', 'O')),
        CvcPuzzle("DOG", "🐶", "A happy puppy that wags its tail", listOf('D', 'O', 'G'), listOf('M', 'I')),
        CvcPuzzle("SUN", "☀️", "Shines brightly in the sky", listOf('S', 'U', 'N'), listOf('P', 'E')),
        CvcPuzzle("BUG", "🐝", "A tiny insect that buzzes", listOf('B', 'U', 'G'), listOf('M', 'A')),
        CvcPuzzle("PIG", "🐷", "Pink farm animal that says oink", listOf('P', 'I', 'G'), listOf('T', 'A')),
        CvcPuzzle("HAT", "🎩", "You wear it on your head", listOf('H', 'A', 'T'), listOf('Z', 'U')),
        CvcPuzzle("FOX", "🦊", "Clever orange forest animal", listOf('F', 'O', 'X'), listOf('L', 'E')),
        CvcPuzzle("BAT", "🦇", "Flies softly in the night sky", listOf('B', 'A', 'T'), listOf('R', 'O')),
        CvcPuzzle("CUP", "🥤", "You sip juice or water from it", listOf('C', 'U', 'P'), listOf('N', 'A')),
        CvcPuzzle("PEN", "🖊️", "You use it to write and draw", listOf('P', 'E', 'N'), listOf('K', 'I')),
        CvcPuzzle("MAP", "🗺️", "Helps explorers find the trail", listOf('M', 'A', 'P'), listOf('D', 'O')),
        CvcPuzzle("BED", "🛏️", "Cozy place where you sleep", listOf('B', 'E', 'D'), listOf('S', 'U')),
        CvcPuzzle("JAM", "🍓", "Sweet fruit spread on toast", listOf('J', 'A', 'M'), listOf('T', 'I')),
        CvcPuzzle("NET", "🥅", "Catches balls or butterflies", listOf('N', 'E', 'T'), listOf('G', 'O')),
        CvcPuzzle("VAN", "🚐", "A big car for safari trips", listOf('V', 'A', 'N'), listOf('L', 'U'))
    )

    fun getVowel(letter: String): LetterLesson =
        vowels.firstOrNull { it.letter == letter } ?: vowels.first()

    fun getConsonant(letter: String): LetterLesson =
        consonants.firstOrNull { it.letter == letter } ?: consonants.first()
}
