package com.streamvault.player.tracks

import android.content.Context
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MimeTypes
import androidx.media3.common.TrackGroup
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.common.Tracks
import androidx.media3.exoplayer.ExoPlayer
import com.google.common.truth.Truth.assertThat
import com.streamvault.domain.settings.VodTrackPreference
import com.streamvault.domain.settings.VodTrackPreferences
import java.lang.reflect.Proxy
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class PlayerTrackControllerAudioSelectionTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val controller = PlayerTrackController(context)

    private val englishGroup = audioGroup(id = "audio-en", language = "en", label = "English")
    private val arabicGroup = audioGroup(id = "audio-ar", language = "ar", label = "Arabic")
    private val tracks = Tracks(
        listOf(
            Tracks.Group(englishGroup, false, intArrayOf(C.FORMAT_HANDLED), booleanArrayOf(true)),
            Tracks.Group(arabicGroup, false, intArrayOf(C.FORMAT_HANDLED), booleanArrayOf(false))
        )
    )

    private var parameters = TrackSelectionParameters.Builder(context).build()
    private val player = Proxy.newProxyInstance(ExoPlayer::class.java.classLoader, arrayOf(ExoPlayer::class.java)) { _, method, args ->
        when (method.name) {
            "getCurrentTracks" -> tracks
            "getTrackSelectionParameters" -> parameters
            "setTrackSelectionParameters" -> {
                parameters = args!![0] as TrackSelectionParameters
                null
            }
            else -> when (method.returnType) {
                java.lang.Boolean.TYPE -> false
                java.lang.Integer.TYPE -> 0
                java.lang.Long.TYPE -> 0L
                java.lang.Float.TYPE -> 0f
                else -> null
            }
        }
    } as ExoPlayer

    @Test
    fun `picked audio track survives the preference reapply that follows a tracks change`() {
        controller.setVodTrackPreferences(
            player,
            VodTrackPreferences(audio = VodTrackPreference(trackId = "audio-en", language = "en", label = "English"))
        )
        controller.onTracksChanged(tracks)

        controller.selectAudioTrack(player, "audio-ar")
        // ExoPlayer reports a tracks change after the override lands, and the engine reapplies preferences.
        controller.applyVodTrackPreferences(player)

        assertThat(parameters.overrides[arabicGroup]?.trackIndices).containsExactly(0)
        assertThat(parameters.overrides).doesNotContainKey(englishGroup)
        assertThat(controller.availableAudioTracks.value.single { it.isSelected }.id).isEqualTo("audio-ar")
    }

    @Test
    fun `picked audio track holds without a stored preference`() {
        controller.onTracksChanged(tracks)

        controller.selectAudioTrack(player, "audio-ar")
        controller.applyVodTrackPreferences(player)

        assertThat(parameters.overrides[arabicGroup]?.trackIndices).containsExactly(0)
    }

    @Test
    fun `picking an audio track keeps the stored subtitle preference`() {
        val subtitle = VodTrackPreference(disabled = true)
        controller.setVodTrackPreferences(
            player,
            VodTrackPreferences(
                audio = VodTrackPreference(trackId = "audio-en"),
                subtitle = subtitle
            )
        )
        controller.onTracksChanged(tracks)

        controller.selectAudioTrack(player, "audio-ar")
        controller.applyVodTrackPreferences(player)

        assertThat(parameters.disabledTrackTypes).contains(C.TRACK_TYPE_TEXT)
    }

    private fun audioGroup(id: String, language: String, label: String) = TrackGroup(
        id,
        Format.Builder()
            .setId(id)
            .setSampleMimeType(MimeTypes.AUDIO_AAC)
            .setLanguage(language)
            .setLabel(label)
            .build()
    )
}
