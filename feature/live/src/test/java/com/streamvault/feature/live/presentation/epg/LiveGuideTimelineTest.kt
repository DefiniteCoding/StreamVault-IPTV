package com.streamvault.feature.live.presentation.epg

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class LiveGuideTimelineTest {
    @Test
    fun `timeline markers start at the first boundary after an unaligned window start`() {
        assertThat(liveGuideTimelineMarkers(20 * MINUTE_MS, 100 * MINUTE_MS, HALF_HOUR_MS))
            .containsExactly(30 * MINUTE_MS, 60 * MINUTE_MS, 90 * MINUTE_MS)
            .inOrder()
    }

    @Test
    fun `timeline markers keep an aligned window start and end`() {
        assertThat(liveGuideTimelineMarkers(0L, 60 * MINUTE_MS, HALF_HOUR_MS))
            .containsExactly(0L, 30 * MINUTE_MS, 60 * MINUTE_MS)
            .inOrder()
    }

    @Test
    fun `timeline markers drop a window end just past a boundary`() {
        assertThat(liveGuideTimelineMarkers(0L, 65 * MINUTE_MS, HALF_HOUR_MS))
            .containsExactly(0L, 30 * MINUTE_MS, 60 * MINUTE_MS)
            .inOrder()
    }

    @Test
    fun `timeline markers are empty when no boundary falls inside the window`() {
        assertThat(liveGuideTimelineMarkers(5 * MINUTE_MS, 25 * MINUTE_MS, HALF_HOUR_MS)).isEmpty()
    }

    private companion object {
        const val MINUTE_MS = 60_000L
        const val HALF_HOUR_MS = 30 * MINUTE_MS
    }
}
