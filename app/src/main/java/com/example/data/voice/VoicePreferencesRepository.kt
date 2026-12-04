package com.example.data.voice

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DefaultVoiceCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.voiceDataStore by preferencesDataStore(name = "kitt_voice_settings")

data class StoredVoiceSettings(
    val selectedProfileId: String = DefaultVoiceCatalog.profiles.first().id,
    val customFishReferenceId: String = "",
    val fishAudioModel: String = "s2.1-pro",
    val selectedSystemVoiceName: String? = null,
    val isMuted: Boolean = false
)

class VoicePreferencesRepository(private val context: Context) {
    private object Keys {
        val PROFILE_ID = stringPreferencesKey("selected_profile_id")
        val FISH_REF_ID = stringPreferencesKey("custom_fish_reference_id")
        val FISH_MODEL = stringPreferencesKey("fish_audio_model")
        val SYSTEM_VOICE = stringPreferencesKey("selected_system_voice_name")
        val MUTED = booleanPreferencesKey("is_muted")
    }

    val settingsFlow: Flow<StoredVoiceSettings> = context.voiceDataStore.data.map { prefs ->
        StoredVoiceSettings(
            selectedProfileId = prefs[Keys.PROFILE_ID] ?: DefaultVoiceCatalog.profiles.first().id,
            customFishReferenceId = prefs[Keys.FISH_REF_ID].orEmpty(),
            fishAudioModel = prefs[Keys.FISH_MODEL] ?: "s3-pro",
            selectedSystemVoiceName = prefs[Keys.SYSTEM_VOICE],
            isMuted = prefs[Keys.MUTED] ?: false
        )
    }

    suspend fun saveProfileId(profileId: String) {
        context.voiceDataStore.edit { it[Keys.PROFILE_ID] = profileId }
    }

    suspend fun saveCustomFishReferenceId(referenceId: String) {
        context.voiceDataStore.edit { it[Keys.FISH_REF_ID] = referenceId.trim() }
    }

    suspend fun saveFishAudioModel(model: String) {
        context.voiceDataStore.edit { it[Keys.FISH_MODEL] = model }
    }

    suspend fun saveSystemVoiceName(voiceName: String?) {
        context.voiceDataStore.edit {
            if (voiceName.isNullOrBlank()) {
                it.remove(Keys.SYSTEM_VOICE)
            } else {
                it[Keys.SYSTEM_VOICE] = voiceName
            }
        }
    }

    suspend fun setMuted(muted: Boolean) {
        context.voiceDataStore.edit { it[Keys.MUTED] = muted }
    }
}
