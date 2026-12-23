package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.safariDataStore: DataStore<Preferences> by preferencesDataStore(name = "sound_safari_prefs")

data class SafariProgressData(
    val childName: String = "Explorer",
    val hasCreatedProfile: Boolean = false,
    val selectedCharacter: Int = 1,
    val unlockedLevel: Int = 1,
    val stars: Int = 0,
    val coins: Int = 0,
    val darkMode: Boolean = false,
    val musicEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val voiceEnabled: Boolean = true,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val lastPlayed: String = "Vowel Valley - A",
    val completedVowels: Set<String> = emptySet(),
    val completedConsonants: Set<String> = emptySet(),
    val completedSoundMissions: Set<Int> = emptySet(),
    val completedLevels: Set<Int> = emptySet()
)

class SafariPreferencesRepository(private val context: Context) {

    private object Keys {
        val CHILD_NAME = stringPreferencesKey("child_name")
        val HAS_CREATED_PROFILE = booleanPreferencesKey("has_created_profile")
        val SELECTED_CHARACTER = intPreferencesKey("selected_character")
        val UNLOCKED_LEVEL = intPreferencesKey("unlocked_level")
        val STARS = intPreferencesKey("stars")
        val COINS = intPreferencesKey("coins")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VOICE_ENABLED = booleanPreferencesKey("voice_enabled")
        val LANGUAGE = stringPreferencesKey("language")
        val LAST_PLAYED = stringPreferencesKey("last_played")
        val COMPLETED_VOWELS = stringSetPreferencesKey("completed_vowels")
        val COMPLETED_CONSONANTS = stringSetPreferencesKey("completed_consonants")
        val COMPLETED_SOUND_MISSIONS = stringSetPreferencesKey("completed_sound_missions")
        val COMPLETED_LEVELS = stringSetPreferencesKey("completed_levels")
    }

    val progressFlow: Flow<SafariProgressData> = context.safariDataStore.data.map { prefs ->
        val languageName = prefs[Keys.LANGUAGE] ?: AppLanguage.ENGLISH.name
        val language = AppLanguage.entries.firstOrNull { it.name == languageName } ?: AppLanguage.ENGLISH
        val levelStrings = prefs[Keys.COMPLETED_LEVELS] ?: emptySet()
        val soundMissionStrings = prefs[Keys.COMPLETED_SOUND_MISSIONS] ?: emptySet()
        SafariProgressData(
            childName = prefs[Keys.CHILD_NAME] ?: "Explorer",
            hasCreatedProfile = prefs[Keys.HAS_CREATED_PROFILE] ?: false,
            selectedCharacter = (prefs[Keys.SELECTED_CHARACTER] ?: 1).coerceIn(0, SafariContent.characters.lastIndex),
            unlockedLevel = (prefs[Keys.UNLOCKED_LEVEL] ?: 1).coerceIn(1, 11),
            stars = prefs[Keys.STARS] ?: 0,
            coins = prefs[Keys.COINS] ?: 0,
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            voiceEnabled = prefs[Keys.VOICE_ENABLED] ?: true,
            language = language,
            lastPlayed = prefs[Keys.LAST_PLAYED] ?: "Vowel Valley - A",
            completedVowels = prefs[Keys.COMPLETED_VOWELS] ?: emptySet(),
            completedConsonants = prefs[Keys.COMPLETED_CONSONANTS] ?: emptySet(),
            completedSoundMissions = soundMissionStrings.mapNotNull { it.toIntOrNull() }.toSet(),
            completedLevels = levelStrings.mapNotNull { it.toIntOrNull() }.toSet()
        )
    }

    suspend fun saveProfile(name: String, characterIndex: Int) {
        context.safariDataStore.edit { prefs ->
            prefs[Keys.CHILD_NAME] = name.trim().ifEmpty { "Explorer" }
            prefs[Keys.SELECTED_CHARACTER] = characterIndex
            prefs[Keys.HAS_CREATED_PROFILE] = true
        }
    }

    suspend fun updateChildName(name: String) {
        context.safariDataStore.edit { prefs ->
            prefs[Keys.CHILD_NAME] = name.trim().ifEmpty { "Explorer" }
        }
    }

    suspend fun recordVowelCompleted(letter: String) {
        context.safariDataStore.edit { prefs ->
            val currentVowels = (prefs[Keys.COMPLETED_VOWELS] ?: emptySet()) + letter
            val currentLevels = (prefs[Keys.COMPLETED_LEVELS] ?: emptySet()) + "1"
            val currentUnlocked = prefs[Keys.UNLOCKED_LEVEL] ?: 1
            prefs[Keys.COMPLETED_VOWELS] = currentVowels
            prefs[Keys.COMPLETED_LEVELS] = currentLevels
            prefs[Keys.LAST_PLAYED] = "Vowel Valley - $letter"
            prefs[Keys.STARS] = (prefs[Keys.STARS] ?: 0) + 3
            prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 0) + 10
            if (currentUnlocked < 2) {
                prefs[Keys.UNLOCKED_LEVEL] = 2
            }
        }
    }

    suspend fun recordConsonantCompleted(letter: String) {
        context.safariDataStore.edit { prefs ->
            val currentConsonants = (prefs[Keys.COMPLETED_CONSONANTS] ?: emptySet()) + letter
            val currentLevels = (prefs[Keys.COMPLETED_LEVELS] ?: emptySet()) + "2"
            val currentUnlocked = prefs[Keys.UNLOCKED_LEVEL] ?: 1
            prefs[Keys.COMPLETED_CONSONANTS] = currentConsonants
            prefs[Keys.COMPLETED_LEVELS] = currentLevels
            prefs[Keys.LAST_PLAYED] = "Consonant Canyon - $letter"
            prefs[Keys.STARS] = (prefs[Keys.STARS] ?: 0) + 3
            prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 0) + 10
            if (currentUnlocked < 3) {
                prefs[Keys.UNLOCKED_LEVEL] = 3
            }
        }
    }

    suspend fun recordSoundMissionCompleted(
        missionNumber: Int,
        starsEarned: Int = 3,
        coinsEarned: Int = 10
    ) {
        context.safariDataStore.edit { prefs ->
            val updatedMissions = (prefs[Keys.COMPLETED_SOUND_MISSIONS] ?: emptySet()) + missionNumber.toString()
            prefs[Keys.COMPLETED_SOUND_MISSIONS] = updatedMissions
            prefs[Keys.STARS] = (prefs[Keys.STARS] ?: 0) + starsEarned
            prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 0) + coinsEarned
            prefs[Keys.LAST_PLAYED] = "Sound Mission $missionNumber"
            val completedCount = updatedMissions.mapNotNull { it.toIntOrNull() }.toSet().size
            if (completedCount >= 15) {
                prefs[Keys.COMPLETED_LEVELS] = (prefs[Keys.COMPLETED_LEVELS] ?: emptySet()) + "3"
                val currentUnlocked = prefs[Keys.UNLOCKED_LEVEL] ?: 1
                if (currentUnlocked < 4) {
                    prefs[Keys.UNLOCKED_LEVEL] = 4
                }
            }
        }
    }

    suspend fun recordLevelCompleted(levelId: Int, starsEarned: Int = 3, coinsEarned: Int = 10) {
        context.safariDataStore.edit { prefs ->
            val currentLevels = (prefs[Keys.COMPLETED_LEVELS] ?: emptySet()) + levelId.toString()
            val currentUnlocked = prefs[Keys.UNLOCKED_LEVEL] ?: 1
            prefs[Keys.COMPLETED_LEVELS] = currentLevels
            prefs[Keys.STARS] = (prefs[Keys.STARS] ?: 0) + starsEarned
            prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 0) + coinsEarned
            val levelTitle = SafariContent.safariLevels.firstOrNull { it.id == levelId }?.title ?: "Mission $levelId"
            prefs[Keys.LAST_PLAYED] = levelTitle
            if (levelId >= currentUnlocked && currentUnlocked < 11) {
                prefs[Keys.UNLOCKED_LEVEL] = levelId + 1
            }
        }
    }

    suspend fun addStarsAndCoins(starsEarned: Int, coinsEarned: Int = 0) {
        context.safariDataStore.edit { prefs ->
            prefs[Keys.STARS] = (prefs[Keys.STARS] ?: 0) + starsEarned
            if (coinsEarned != 0) {
                prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 0) + coinsEarned
            }
        }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.safariDataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.safariDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setVoiceEnabled(enabled: Boolean) {
        context.safariDataStore.edit { it[Keys.VOICE_ENABLED] = enabled }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.safariDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.safariDataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun resetProgress() {
        context.safariDataStore.edit { prefs ->
            prefs[Keys.STARS] = 0
            prefs[Keys.COINS] = 0
            prefs[Keys.UNLOCKED_LEVEL] = 1
            prefs[Keys.COMPLETED_VOWELS] = emptySet()
            prefs[Keys.COMPLETED_CONSONANTS] = emptySet()
            prefs[Keys.COMPLETED_SOUND_MISSIONS] = emptySet()
            prefs[Keys.COMPLETED_LEVELS] = emptySet()
            prefs[Keys.LAST_PLAYED] = "Vowel Valley - A"
        }
    }
}
