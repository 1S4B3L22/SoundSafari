package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

private enum class AnimalSoundKind {
    LION,
    TIGER,
    BEAR,
    RHINO,
    MONKEY,
    ELEPHANT,
    DOG,
    CAT,
    DUCK,
    FROG,
    PIG,
    GOAT,
    SNAKE,
    BEE,
    PARROT,
    OWL,
    WHALE,
    ZEBRA,
    FISH,
    HOPPER,
    CRITTER
}

private data class AnimalVoiceProfile(
    val kind: AnimalSoundKind,
    val ttsPitch: Float,
    val ttsRate: Float,
    val speechDelayMs: Long = 280L
)

/**
 * Self-contained audio engine combining synthesized animal sound effects,
 * playful jungle UI chimes, and animal-matched TextToSpeech voices.
 */
class SafariAudioEngine(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val ttsLock = Any()
    private val musicLock = Any()

    private var tts: TextToSpeech? = null
    private var bgMusicPlayer: MediaPlayer? = null
    @Volatile
    private var ttsReady = false

    @Volatile
    var activeCharacterId: Int = 0

    @Volatile
    var soundEnabled: Boolean = true
    @Volatile
    var voiceEnabled: Boolean = true
    @Volatile
    var musicEnabled: Boolean = true
        set(value) {
            field = value
            if (value) {
                startBackgroundMelody()
            } else {
                stopBackgroundMelody()
            }
        }

    private var animalSoundJob: Job? = null
    private var ttsJob: Job? = null

    @Volatile
    private var lastSpokenText: String = ""
    @Volatile
    private var lastSpokenAtMs: Long = 0L

    private val animalMatchers: List<Pair<Regex, AnimalVoiceProfile>> = listOf(
        wordRegex("lion|lumi") to AnimalVoiceProfile(AnimalSoundKind.LION, ttsPitch = 1.18f, ttsRate = 0.80f, speechDelayMs = 340L),
        wordRegex("tiger") to AnimalVoiceProfile(AnimalSoundKind.TIGER, ttsPitch = 1.18f, ttsRate = 0.80f, speechDelayMs = 320L),
        wordRegex("bear") to AnimalVoiceProfile(AnimalSoundKind.BEAR, ttsPitch = 1.18f, ttsRate = 0.80f, speechDelayMs = 340L),
        wordRegex("rhino|hippo|alligator") to AnimalVoiceProfile(AnimalSoundKind.RHINO, ttsPitch = 1.18f, ttsRate = 0.80f, speechDelayMs = 320L),
        wordRegex("monkey|momo") to AnimalVoiceProfile(AnimalSoundKind.MONKEY, ttsPitch = 1.22f, ttsRate = 0.82f, speechDelayMs = 340L),
        wordRegex("elephant|ellie") to AnimalVoiceProfile(AnimalSoundKind.ELEPHANT, ttsPitch = 1.18f, ttsRate = 0.80f, speechDelayMs = 340L),
        wordRegex("dog|puppy") to AnimalVoiceProfile(AnimalSoundKind.DOG, ttsPitch = 1.20f, ttsRate = 0.80f, speechDelayMs = 300L),
        wordRegex("cat|meow|jaguar") to AnimalVoiceProfile(AnimalSoundKind.CAT, ttsPitch = 1.22f, ttsRate = 0.80f, speechDelayMs = 320L),
        wordRegex("duck") to AnimalVoiceProfile(AnimalSoundKind.DUCK, ttsPitch = 1.22f, ttsRate = 0.82f, speechDelayMs = 300L),
        wordRegex("frog") to AnimalVoiceProfile(AnimalSoundKind.FROG, ttsPitch = 1.20f, ttsRate = 0.80f, speechDelayMs = 300L),
        wordRegex("pig") to AnimalVoiceProfile(AnimalSoundKind.PIG, ttsPitch = 1.20f, ttsRate = 0.80f, speechDelayMs = 300L),
        wordRegex("goat") to AnimalVoiceProfile(AnimalSoundKind.GOAT, ttsPitch = 1.20f, ttsRate = 0.80f, speechDelayMs = 320L),
        wordRegex("snake") to AnimalVoiceProfile(AnimalSoundKind.SNAKE, ttsPitch = 1.20f, ttsRate = 0.78f, speechDelayMs = 300L),
        wordRegex("bug|bee|insect") to AnimalVoiceProfile(AnimalSoundKind.BEE, ttsPitch = 1.22f, ttsRate = 0.82f, speechDelayMs = 300L),
        wordRegex("parrot|rio|bird") to AnimalVoiceProfile(AnimalSoundKind.PARROT, ttsPitch = 1.22f, ttsRate = 0.82f, speechDelayMs = 300L),
        wordRegex("owl") to AnimalVoiceProfile(AnimalSoundKind.OWL, ttsPitch = 1.18f, ttsRate = 0.80f, speechDelayMs = 320L),
        wordRegex("whale") to AnimalVoiceProfile(AnimalSoundKind.WHALE, ttsPitch = 1.18f, ttsRate = 0.78f, speechDelayMs = 340L),
        wordRegex("zebra") to AnimalVoiceProfile(AnimalSoundKind.ZEBRA, ttsPitch = 1.20f, ttsRate = 0.80f, speechDelayMs = 320L),
        wordRegex("fish|octopus") to AnimalVoiceProfile(AnimalSoundKind.FISH, ttsPitch = 1.20f, ttsRate = 0.80f, speechDelayMs = 280L),
        wordRegex("rabbit|kangaroo") to AnimalVoiceProfile(AnimalSoundKind.HOPPER, ttsPitch = 1.22f, ttsRate = 0.82f, speechDelayMs = 260L),
        wordRegex("fox|bat|koala|turtle|iguana|ant") to AnimalVoiceProfile(AnimalSoundKind.CRITTER, ttsPitch = 1.20f, ttsRate = 0.80f, speechDelayMs = 260L)
    )

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                val result = engine.setLanguage(Locale.US)
                try {
                    val usVoices = engine.voices
                        ?.filter { it.locale.language == "en" && it.locale.country.equals("US", ignoreCase = true) }
                        .orEmpty()
                    val preferredVoice =
                        usVoices.firstOrNull { it.name.contains("tpf", ignoreCase = true) }
                            ?: usVoices.firstOrNull { it.name.contains("sfg", ignoreCase = true) }
                            ?: usVoices.firstOrNull { it.name.contains("iog", ignoreCase = true) }
                            ?: usVoices.firstOrNull { it.name.contains("iob", ignoreCase = true) }
                            ?: usVoices.firstOrNull { it.name.contains("female", ignoreCase = true) }
                            ?: usVoices.firstOrNull {
                                val n = it.name.lowercase()
                                !n.contains("male") && !n.contains("tpd") && !n.contains("iom") && !n.contains("iol")
                            }
                    if (preferredVoice != null) {
                        engine.voice = preferredVoice
                    }
                } catch (_: Throwable) {
                    // Fallback gracefully to default Locale.US voice
                }
                engine.setSpeechRate(0.82f)
                engine.setPitch(1.20f)
                ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
            }
        }
    }

    fun speak(text: String) {
        if (!voiceEnabled) return
        val normalized = text.trim()
        if (normalized.isEmpty()) return
        val now = System.currentTimeMillis()
        if (normalized == lastSpokenText && (now - lastSpokenAtMs) < 400L) {
            return
        }
        lastSpokenText = normalized
        lastSpokenAtMs = now

        val profile = detectAnimalProfile(normalized)
        val pitch = profile?.ttsPitch ?: 1.20f
        val isShortWord = normalized.split(Regex("\\s+")).size <= 3
        val rate = if (isShortWord) {
            (profile?.ttsRate ?: 0.78f).coerceAtMost(0.80f)
        } else {
            (profile?.ttsRate ?: 0.86f).coerceAtMost(0.88f)
        }

        animalSoundJob?.cancel()
        ttsJob?.cancel()

        if (profile != null && soundEnabled) {
            animalSoundJob = scope.launch {
                playAnimalSound(profile.kind)
            }
            ttsJob = scope.launch {
                delay(profile.speechDelayMs)
                speakWithProfile(normalized, pitch, rate)
            }
        } else {
            speakWithProfile(normalized, pitch, rate)
        }
    }

    fun playTapChime() {
        if (!soundEnabled) return
        scope.launch {
            playSweep(startHz = 360.0, endHz = 680.0, durationMs = 65, volume = 0.20, harmonics = 1)
        }
    }

    fun playSuccessFanfare() {
        if (!soundEnabled) return
        scope.launch {
            playSweep(startHz = 1200.0, endHz = 1850.0, durationMs = 95, volume = 0.22, harmonics = 1)
            delay(20)
            val notes = listOf(523.25, 659.25, 783.99, 1046.50)
            for (note in notes) {
                playTone(freqHz = note, durationMs = 100, volume = 0.26)
                delay(30)
            }
        }
    }

    fun playTryAgainTone() {
        if (!soundEnabled) return
        scope.launch {
            playSweep(startHz = 420.0, endHz = 280.0, durationMs = 140, volume = 0.22, harmonics = 2)
            delay(35)
            playSweep(startHz = 360.0, endHz = 220.0, durationMs = 170, volume = 0.20, harmonics = 2)
        }
    }

    fun startBackgroundMelody() {
        if (!musicEnabled) return
        synchronized(musicLock) {
            val existing = bgMusicPlayer
            if (existing != null) {
                try {
                    if (!existing.isPlaying) {
                        existing.start()
                    }
                    return
                } catch (_: Throwable) {
                    runCatching { existing.release() }
                    bgMusicPlayer = null
                }
            }
            try {
                val player = MediaPlayer.create(appContext, R.raw.bg_happy_childrens_day) ?: return
                player.isLooping = true
                player.setVolume(0.24f, 0.24f)
                player.start()
                bgMusicPlayer = player
            } catch (_: Throwable) {
                // Ignore audio playback failure in headless test environments
            }
        }
    }

    fun stopBackgroundMelody() {
        synchronized(musicLock) {
            try {
                bgMusicPlayer?.let { player ->
                    if (player.isPlaying) {
                        player.pause()
                    }
                }
            } catch (_: Throwable) {
            }
        }
    }

    private fun speakWithProfile(text: String, pitch: Float, rate: Float) {
        if (!voiceEnabled || !ttsReady) return
        synchronized(ttsLock) {
            val engine = tts ?: return
            engine.setPitch(pitch)
            engine.setSpeechRate(rate)
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "safari_${System.nanoTime()}")
        }
    }

    private fun detectAnimalProfile(text: String): AnimalVoiceProfile? {
        for ((regex, profile) in animalMatchers) {
            if (regex.containsMatchIn(text)) {
                return profile
            }
        }
        return null
    }

    private suspend fun playAnimalSound(kind: AnimalSoundKind) {
        when (kind) {
            AnimalSoundKind.LION -> playRoar(baseHz = 105.0, durationMs = 460)
            AnimalSoundKind.TIGER -> playRoar(baseHz = 132.0, durationMs = 420)
            AnimalSoundKind.BEAR -> playRoar(baseHz = 86.0, durationMs = 460)
            AnimalSoundKind.RHINO -> playRoar(baseHz = 95.0, durationMs = 360)
            AnimalSoundKind.MONKEY -> playMonkeyChatter()
            AnimalSoundKind.ELEPHANT -> playElephantTrumpet()
            AnimalSoundKind.DOG -> playDogBark()
            AnimalSoundKind.CAT -> playCatMeow()
            AnimalSoundKind.DUCK -> playDuckQuack()
            AnimalSoundKind.FROG -> playFrogRibbit()
            AnimalSoundKind.PIG -> playPigOink()
            AnimalSoundKind.GOAT -> playGoatBleat()
            AnimalSoundKind.SNAKE -> playSnakeHiss()
            AnimalSoundKind.BEE -> playBeeBuzz()
            AnimalSoundKind.PARROT -> playParrotChirp()
            AnimalSoundKind.OWL -> playOwlHoot()
            AnimalSoundKind.WHALE -> playWhaleSong()
            AnimalSoundKind.ZEBRA -> playZebraWhinny()
            AnimalSoundKind.FISH -> playFishBloop()
            AnimalSoundKind.HOPPER -> playHopperBoing()
            AnimalSoundKind.CRITTER -> playCritterSqueak()
        }
    }

    private suspend fun playRoar(baseHz: Double, durationMs: Int) {
        val sampleRate = 22050
        val count = (sampleRate * durationMs / 1000.0).toInt()
        val samples = ShortArray(count)
        val rng = Random(42)
        var phase = 0.0
        var smoothNoise = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val t = i.toDouble() / sampleRate
            val env = fadeEnvelope(p, attack = 0.14, release = 0.35) * (0.75 + 0.25 * sin(2.0 * PI * 22.0 * t))
            val freq = baseHz * (1.15 - 0.38 * p)
            phase += 2.0 * PI * freq / sampleRate
            val rawNoise = rng.nextDouble(-1.0, 1.0)
            smoothNoise = smoothNoise * 0.72 + rawNoise * 0.28
            val growl = 0.55 * sin(phase) + 0.30 * sin(phase * 2.0) + 0.18 * sin(phase * 3.0) + 0.35 * smoothNoise
            samples[i] = clampSample(growl * env * 0.36)
        }
        playPcmSamples(samples, sampleRate)
    }

    private suspend fun playMonkeyChatter() {
        val calls = listOf(520.0 to 880.0, 560.0 to 940.0, 480.0 to 760.0, 620.0 to 990.0)
        for ((idx, pair) in calls.withIndex()) {
            playSweep(startHz = pair.first, endHz = pair.second, durationMs = 75, volume = 0.26, harmonics = 2)
            if (idx < calls.lastIndex) delay(28)
        }
    }

    private suspend fun playElephantTrumpet() {
        val sampleRate = 22050
        val durationMs = 460
        val count = (sampleRate * durationMs / 1000.0).toInt()
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val t = i.toDouble() / sampleRate
            val freq = when {
                p < 0.35 -> 300.0 + (420.0 * (p / 0.35))
                p < 0.75 -> 720.0 + 18.0 * sin(2.0 * PI * 14.0 * t)
                else -> 720.0 - 340.0 * ((p - 0.75) / 0.25)
            }
            phase += 2.0 * PI * freq / sampleRate
            val env = fadeEnvelope(p, attack = 0.08, release = 0.25)
            val brass = 0.50 * sin(phase) + 0.35 * sin(phase * 2.0) + 0.22 * sin(phase * 3.0) + 0.14 * sin(phase * 4.0)
            samples[i] = clampSample(brass * env * 0.28)
        }
        playPcmSamples(samples, sampleRate)
    }

    private suspend fun playDogBark() {
        repeat(2) { idx ->
            playSweep(startHz = 460.0, endHz = 145.0, durationMs = 115, volume = 0.30, harmonics = 3)
            if (idx == 0) delay(70)
        }
    }

    private suspend fun playCatMeow() {
        val sampleRate = 22050
        val durationMs = 430
        val count = (sampleRate * durationMs / 1000.0).toInt()
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val freq = if (p < 0.42) {
                510.0 + 360.0 * (p / 0.42)
            } else {
                870.0 - 440.0 * ((p - 0.42) / 0.58)
            }
            phase += 2.0 * PI * freq / sampleRate
            val env = fadeEnvelope(p, attack = 0.12, release = 0.30)
            val nasal = 0.55 * sin(phase) + 0.32 * sin(phase * 2.0) + 0.15 * sin(phase * 3.0)
            samples[i] = clampSample(nasal * env * 0.28)
        }
        playPcmSamples(samples, sampleRate)
    }

    private suspend fun playDuckQuack() {
        repeat(2) { idx ->
            playSweep(startHz = 430.0, endHz = 285.0, durationMs = 125, volume = 0.28, harmonics = 5)
            if (idx == 0) delay(60)
        }
    }

    private suspend fun playFrogRibbit() {
        val pulses = listOf(155.0 to 360.0, 175.0 to 430.0)
        for ((idx, pair) in pulses.withIndex()) {
            val sampleRate = 22050
            val durationMs = 125
            val count = (sampleRate * durationMs / 1000.0).toInt()
            val samples = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val p = i.toDouble() / count
                val t = i.toDouble() / sampleRate
                val freq = pair.first + (pair.second - pair.first) * p
                phase += 2.0 * PI * freq / sampleRate
                val pulseMod = 0.55 + 0.45 * sin(2.0 * PI * 42.0 * t)
                val env = fadeEnvelope(p, attack = 0.10, release = 0.25) * pulseMod
                val croak = 0.60 * sin(phase) + 0.35 * sin(phase * 2.0)
                samples[i] = clampSample(croak * env * 0.30)
            }
            playPcmSamples(samples, sampleRate)
            if (idx == 0) delay(55)
        }
    }

    private suspend fun playPigOink() {
        repeat(2) { idx ->
            playSweep(startHz = 165.0, endHz = 275.0, durationMs = 115, volume = 0.28, harmonics = 4)
            if (idx == 0) delay(65)
        }
    }

    private suspend fun playGoatBleat() {
        val sampleRate = 22050
        val durationMs = 400
        val count = (sampleRate * durationMs / 1000.0).toInt()
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val t = i.toDouble() / sampleRate
            val freq = 315.0 + 25.0 * sin(2.0 * PI * 18.0 * t)
            phase += 2.0 * PI * freq / sampleRate
            val tremolo = 0.55 + 0.45 * sin(2.0 * PI * 18.0 * t)
            val env = fadeEnvelope(p, attack = 0.10, release = 0.25) * tremolo
            val tone = 0.55 * sin(phase) + 0.32 * sin(phase * 2.0) + 0.18 * sin(phase * 3.0)
            samples[i] = clampSample(tone * env * 0.28)
        }
        playPcmSamples(samples, sampleRate)
    }

    private suspend fun playSnakeHiss() {
        val sampleRate = 22050
        val durationMs = 400
        val count = (sampleRate * durationMs / 1000.0).toInt()
        val samples = ShortArray(count)
        val rng = Random(7)
        var prev = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val noise = rng.nextDouble(-1.0, 1.0)
            val highPassed = noise - 0.72 * prev
            prev = noise
            val env = fadeEnvelope(p, attack = 0.15, release = 0.35)
            samples[i] = clampSample(highPassed * env * 0.22)
        }
        playPcmSamples(samples, sampleRate)
    }

    private suspend fun playBeeBuzz() {
        val sampleRate = 22050
        val durationMs = 380
        val count = (sampleRate * durationMs / 1000.0).toInt()
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val t = i.toDouble() / sampleRate
            val freq = 195.0 + 18.0 * sin(2.0 * PI * 12.0 * t)
            phase += 2.0 * PI * freq / sampleRate
            val flutter = 0.70 + 0.30 * sin(2.0 * PI * 28.0 * t)
            val env = fadeEnvelope(p, attack = 0.10, release = 0.25) * flutter
            val buzz = 0.45 * sin(phase) + 0.30 * sin(phase * 2.0) + 0.20 * sin(phase * 3.0) + 0.12 * sin(phase * 4.0)
            samples[i] = clampSample(buzz * env * 0.26)
        }
        playPcmSamples(samples, sampleRate)
    }

    private suspend fun playParrotChirp() {
        playSweep(startHz = 1450.0, endHz = 2450.0, durationMs = 95, volume = 0.24, harmonics = 1)
        delay(45)
        playSweep(startHz = 2150.0, endHz = 1350.0, durationMs = 75, volume = 0.22, harmonics = 1)
        delay(25)
        playSweep(startHz = 1550.0, endHz = 2650.0, durationMs = 95, volume = 0.24, harmonics = 1)
    }

    private suspend fun playOwlHoot() {
        playSweep(startHz = 470.0, endHz = 415.0, durationMs = 135, volume = 0.26, harmonics = 1)
        delay(70)
        playSweep(startHz = 445.0, endHz = 365.0, durationMs = 230, volume = 0.26, harmonics = 1)
    }

    private suspend fun playWhaleSong() {
        playSweep(startHz = 240.0, endHz = 450.0, durationMs = 220, volume = 0.24, harmonics = 2)
        playSweep(startHz = 450.0, endHz = 195.0, durationMs = 240, volume = 0.24, harmonics = 2)
    }

    private suspend fun playZebraWhinny() {
        val steps = listOf(880.0 to 760.0, 780.0 to 650.0, 680.0 to 540.0, 560.0 to 410.0)
        for ((idx, pair) in steps.withIndex()) {
            playSweep(startHz = pair.first, endHz = pair.second, durationMs = 70, volume = 0.23, harmonics = 2)
            if (idx < steps.lastIndex) delay(15)
        }
    }

    private suspend fun playFishBloop() {
        playSweep(startHz = 280.0, endHz = 660.0, durationMs = 90, volume = 0.24, harmonics = 1)
        delay(35)
        playSweep(startHz = 360.0, endHz = 840.0, durationMs = 90, volume = 0.24, harmonics = 1)
    }

    private suspend fun playHopperBoing() {
        repeat(2) { idx ->
            playSweep(startHz = 240.0, endHz = 720.0, durationMs = 110, volume = 0.24, harmonics = 1)
            if (idx == 0) delay(45)
        }
    }

    private suspend fun playCritterSqueak() {
        playSweep(startHz = 1050.0, endHz = 1720.0, durationMs = 85, volume = 0.22, harmonics = 1)
        delay(35)
        playSweep(startHz = 1380.0, endHz = 980.0, durationMs = 85, volume = 0.20, harmonics = 1)
    }

    private suspend fun playSweep(
        startHz: Double,
        endHz: Double,
        durationMs: Int,
        volume: Double,
        harmonics: Int
    ) {
        val sampleRate = 22050
        val count = (sampleRate * durationMs / 1000.0).toInt().coerceAtLeast(1)
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val freq = startHz + (endHz - startHz) * p
            phase += 2.0 * PI * freq / sampleRate
            var wave = 0.0
            var norm = 0.0
            for (h in 1..harmonics.coerceAtLeast(1)) {
                val amp = 1.0 / h
                wave += amp * sin(phase * h)
                norm += amp
            }
            val env = fadeEnvelope(p, attack = 0.08, release = 0.28)
            samples[i] = clampSample((wave / norm) * env * volume)
        }
        playPcmSamples(samples, sampleRate)
    }

    private suspend fun playTone(freqHz: Double, durationMs: Int, volume: Double) {
        val sampleRate = 22050
        val numSamples = (sampleRate * durationMs / 1000.0).toInt().coerceAtLeast(1)
        val samples = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val envelope = exp(-4.5 * i.toDouble() / numSamples)
            val wave = sin(2.0 * PI * freqHz * t)
            samples[i] = clampSample(wave * envelope * volume)
        }
        playPcmSamples(samples, sampleRate)
    }

    private suspend fun playPcmSamples(samples: ShortArray, sampleRate: Int) {
        var track: AudioTrack? = null
        try {
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(samples.size * 2)

            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(samples, 0, samples.size)
            track.play()
            val durationMs = (samples.size * 1000L) / sampleRate
            delay(durationMs + 25L)
        } catch (_: Throwable) {
            try {
                ToneGenerator(android.media.AudioManager.STREAM_MUSIC, 30)
                    .startTone(ToneGenerator.TONE_PROP_BEEP, 60)
            } catch (_: Throwable) {
                // Ignore audio hardware unavailability in headless test environments
            }
        } finally {
            try {
                track?.stop()
            } catch (_: Throwable) {
            }
            try {
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }

    private fun fadeEnvelope(progress: Double, attack: Double, release: Double): Double {
        return when {
            progress < attack -> (progress / attack).coerceIn(0.0, 1.0)
            progress > (1.0 - release) -> ((1.0 - progress) / release).coerceIn(0.0, 1.0)
            else -> 1.0
        }
    }

    private fun clampSample(value: Double): Short {
        return (value * Short.MAX_VALUE).toInt()
            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            .toShort()
    }

    private fun wordRegex(pattern: String): Regex =
        Regex("\\b($pattern)\\b", RegexOption.IGNORE_CASE)

    fun release() {
        synchronized(musicLock) {
            runCatching { bgMusicPlayer?.stop() }
            runCatching { bgMusicPlayer?.release() }
            bgMusicPlayer = null
        }
        animalSoundJob?.cancel()
        ttsJob?.cancel()
        tts?.stop()
        tts?.shutdown()
        tts = null
        scope.cancel()
    }
}
