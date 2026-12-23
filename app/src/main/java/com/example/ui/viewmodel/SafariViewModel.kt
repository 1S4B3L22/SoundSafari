package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SafariAudioEngine
import com.example.data.AppLanguage
import com.example.data.ExplorerCharacter
import com.example.data.SafariBadge
import com.example.data.SafariContent
import com.example.data.SafariPreferencesRepository
import com.example.data.SafariProgressData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MissionReward(
    val missionTitle: String = "Mission Complete!",
    val starsEarned: Int = 3,
    val coinsEarned: Int = 10,
    val badgeTitle: String = "Safari Explorer Badge!",
    val badgeEmoji: String = "🏆",
    val goToMap: Boolean = true
)

data class SafariUiState(
    val progress: SafariProgressData = SafariProgressData(),
    val isLoaded: Boolean = false
) {
    val activeCharacter: ExplorerCharacter
        get() = SafariContent.characters[progress.selectedCharacter.coerceIn(0, SafariContent.characters.lastIndex)]

    val vowelsProgress: Float
        get() = (progress.completedVowels.size / 5f).coerceIn(0f, 1f)

    val consonantsProgress: Float
        get() = (progress.completedConsonants.size / SafariContent.consonants.size.toFloat()).coerceIn(0f, 1f)

    val overallMissionsCompleted: Int
        get() = progress.completedLevels.size.coerceIn(0, 11)

    val overallProgressPercent: Int
        get() = ((overallMissionsCompleted / 11f) * 100f).toInt().coerceIn(0, 100)

    val vowelValleyStars: Int
        get() = when {
            progress.completedVowels.size >= 5 -> 3
            progress.completedVowels.size >= 3 -> 2
            progress.completedVowels.isNotEmpty() -> 1
            else -> 0
        }

    val soundMissionStars: Int
        get() = when {
            progress.completedSoundMissions.size >= 15 -> 3
            progress.completedSoundMissions.size >= 8 -> 2
            progress.completedSoundMissions.isNotEmpty() -> 1
            else -> 0
        }

    val badges: List<SafariBadge>
        get() = listOf(
            SafariBadge(
                id = "first_steps",
                title = "Jungle Starter",
                description = "Create your explorer profile",
                emoji = "🌿",
                isUnlocked = progress.hasCreatedProfile
            ),
            SafariBadge(
                id = "vowel_explorer",
                title = "Vowel Explorer",
                description = "Complete 3 vowels in Vowel Valley",
                emoji = "🍎",
                isUnlocked = progress.completedVowels.size >= 3
            ),
            SafariBadge(
                id = "vowel_master",
                title = "Vowel Master",
                description = "Master all 5 vowels A, E, I, O, U",
                emoji = "🌈",
                isUnlocked = progress.completedVowels.size >= 5
            ),
            SafariBadge(
                id = "consonant_scout",
                title = "Canyon Scout",
                description = "Complete 3 consonants in Consonant Canyon",
                emoji = "🦁",
                isUnlocked = progress.completedConsonants.size >= 3
            ),
            SafariBadge(
                id = "lagoon_listener",
                title = "Golden Ears",
                description = "Finish Listening Lagoon",
                emoji = "🏝️",
                isUnlocked = progress.completedLevels.contains(4)
            ),
            SafariBadge(
                id = "safari_champion",
                title = "Safari Champion",
                description = "Complete all 11 Safari Map levels",
                emoji = "🏆",
                isUnlocked = progress.completedLevels.size >= 11
            )
        )
}

class SafariViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SafariPreferencesRepository(application)
    val audio = SafariAudioEngine(application)

    val uiState: StateFlow<SafariUiState> = repository.progressFlow
        .map { data ->
            audio.activeCharacterId = data.selectedCharacter
            audio.soundEnabled = data.soundEnabled
            audio.voiceEnabled = data.voiceEnabled
            if (audio.musicEnabled != data.musicEnabled) {
                audio.musicEnabled = data.musicEnabled
            }
            SafariUiState(progress = data, isLoaded = true)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SafariUiState()
        )

    fun startMusicIfEnabled() {
        if (uiState.value.progress.musicEnabled) {
            audio.startBackgroundMelody()
        }
    }

    fun pauseMusic() {
        audio.stopBackgroundMelody()
    }

    fun speak(text: String) {
        audio.speak(text)
    }

    fun playTap() {
        audio.playTapChime()
    }

    fun playSuccess() {
        audio.playSuccessFanfare()
    }

    fun playTryAgain() {
        audio.playTryAgainTone()
    }

    fun saveProfile(name: String, characterIndex: Int) {
        viewModelScope.launch {
            repository.saveProfile(name, characterIndex)
        }
    }

    fun updateChildName(name: String) {
        viewModelScope.launch {
            repository.updateChildName(name)
        }
    }

    fun completeVowel(letter: String) {
        viewModelScope.launch {
            repository.recordVowelCompleted(letter)
        }
    }

    fun completeConsonant(letter: String) {
        viewModelScope.launch {
            repository.recordConsonantCompleted(letter)
        }
    }

    fun completeSoundMission(missionNumber: Int, starsEarned: Int = 3, coinsEarned: Int = 10) {
        viewModelScope.launch {
            repository.recordSoundMissionCompleted(missionNumber, starsEarned, coinsEarned)
        }
    }

    fun completeLevel(levelId: Int, starsEarned: Int = 3, coinsEarned: Int = 10) {
        viewModelScope.launch {
            repository.recordLevelCompleted(levelId, starsEarned, coinsEarned)
        }
    }

    private val _pendingCelebration = MutableStateFlow<MissionReward?>(null)
    val pendingCelebration: StateFlow<MissionReward?> = _pendingCelebration.asStateFlow()

    fun setMissionCelebration(reward: MissionReward) {
        _pendingCelebration.value = reward
    }

    fun clearMissionCelebration() {
        _pendingCelebration.value = null
    }

    fun addActivityReward(starsEarned: Int = 5, coinsEarned: Int = 0) {
        viewModelScope.launch {
            repository.addStarsAndCoins(starsEarned, coinsEarned)
        }
    }

    fun toggleSound() {
        val next = !uiState.value.progress.soundEnabled
        audio.soundEnabled = next
        viewModelScope.launch { repository.setSoundEnabled(next) }
    }

    fun toggleMusic() {
        val next = !uiState.value.progress.musicEnabled
        audio.musicEnabled = next
        viewModelScope.launch { repository.setMusicEnabled(next) }
    }

    fun toggleVoice() {
        val next = !uiState.value.progress.voiceEnabled
        audio.voiceEnabled = next
        viewModelScope.launch { repository.setVoiceEnabled(next) }
    }

    fun toggleDarkMode() {
        val next = !uiState.value.progress.darkMode
        viewModelScope.launch { repository.setDarkMode(next) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun resetProgress() {
        viewModelScope.launch { repository.resetProgress() }
    }

    override fun onCleared() {
        super.onCleared()
        audio.release()
    }
}
