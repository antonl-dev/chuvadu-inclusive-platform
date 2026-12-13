package com.saksham.inclusive

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.accessibility.AccessibilityManager
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.saksham.inclusive.ui.ChuvaduApp
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var prefs: PrefsManager
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingSpeech: String? = null

    private val voiceTargetCallback = mutableStateOf<((String) -> Unit)?>(null)
    private val pickedVideoUriState = mutableStateOf<Uri?>(null)
    private val pickedAvatarUriState = mutableStateOf<Uri?>(null)

    private val videoPickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            pickedVideoUriState.value = uri
        }
    }

    private val avatarPickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            pickedAvatarUriState.value = uri
        }
    }

    private val voiceSearchLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull().orEmpty()
            if (spoken.isNotEmpty()) {
                voiceTargetCallback.value?.invoke(spoken)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = PrefsManager(this)
        tts = TextToSpeech(this, this)

        val am = getSystemService(ACCESSIBILITY_SERVICE) as? AccessibilityManager
        if (am?.isTouchExplorationEnabled == true && prefs.experienceMode == ExperienceMode.STANDARD) {
            prefs.experienceMode = ExperienceMode.ACCESSIBLE
        }

        setContent {
            var pickedVideoUri by pickedVideoUriState
            var pickedAvatarUri by pickedAvatarUriState

            ChuvaduApp(
                prefs = prefs,
                pickedVideoUri = pickedVideoUri,
                pickedAvatarUri = pickedAvatarUri,
                onClearPickedVideo = { pickedVideoUri = null },
                onClearPickedAvatar = { pickedAvatarUri = null },
                onPickVideo = { videoPickerLauncher.launch("video/*") },
                onPickAvatar = { avatarPickerLauncher.launch("image/*") },
                onVoiceInput = { callback -> launchVoiceInput(callback) },
                onSpeak = { speak(it) }
            )
        }
    }

    private fun launchVoiceInput(onResult: (String) -> Unit) {
        voiceTargetCallback.value = onResult
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_prompt))
        }
        if (intent.resolveActivity(packageManager) != null) {
            voiceSearchLauncher.launch(intent)
        } else {
            Toast.makeText(this, R.string.voice_unavailable, Toast.LENGTH_LONG).show()
        }
    }

    private fun speak(text: String) {
        if (text.isBlank()) {
            pendingSpeech = null
            tts?.stop()
            return
        }
        if (!ttsReady) {
            pendingSpeech = text
            return
        }
        val localeTag = AppCompatDelegate.getApplicationLocales().toLanguageTags().ifEmpty { "en" }
        val locale = when {
            localeTag.startsWith("hi") -> Locale.forLanguageTag("hi-IN")
            localeTag.startsWith("ml") -> Locale.forLanguageTag("ml-IN")
            else -> Locale.forLanguageTag("en-IN")
        }
        tts?.language = locale
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "chuvadu_tts")
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = true
            val queued = pendingSpeech
            pendingSpeech = null
            if (!queued.isNullOrBlank()) {
                speak(queued)
            }
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
